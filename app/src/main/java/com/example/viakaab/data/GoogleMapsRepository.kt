package com.example.viakaab.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.viakaab.BuildConfig
import com.example.viakaab.model.GoogleNearbyPlace
import com.example.viakaab.model.GooglePlacePrediction
import com.example.viakaab.model.NavigationStep
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.model.StreetNavigationRoute
import com.example.viakaab.model.StreetViewPreviewData
import com.example.viakaab.util.ViaKaabValidation
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class GeocodeResult(
    val lat: Double,
    val lng: Double,
    val formattedAddress: String,
    val locationId: String? = null,
    val isVerifiedCatalog: Boolean = false
)

data class CarrilloLandmark(
    val id: String,
    val label: String,
    val query: String,
    val zone: String,
    val latLng: LatLng
)

data class AutocompleteSearchResponse(
    val predictions: List<GooglePlacePrediction>,
    val diagnosticMessage: String? = null
)

class GoogleMapsRepository(
    private val appContext: Context? = null
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val cachedGeocoderPredictions = ConcurrentHashMap<String, GeocodeResult>()

    val quickLandmarks: List<CarrilloLandmark> = VerifiedLocationCatalog.quickMapDestinations.map { loc ->
        CarrilloLandmark(
            id = loc.id,
            label = loc.shortLabel,
            query = loc.name,
            zone = loc.zone,
            latLng = loc.latLng
        )
    }

    val verifiedOriginCatalog: List<VerifiedLocation>
        get() = VerifiedLocationCatalog.felipeCarrilloPuertoLocations

    private fun configuredApiKey(): String? {
        val key = BuildConfig.MAPS_API_KEY.trim().trim('"').trim()
        return key.takeIf {
            it.isNotEmpty() &&
                !it.startsWith("YOUR_", ignoreCase = true) &&
                !it.equals("null", ignoreCase = true)
        }
    }

    private fun scopeQueryToQuintanaRoo(trimmedQuery: String): String {
        val lower = trimmedQuery.lowercase()
        return if (
            "carrillo" in lower ||
            "tulum" in lower ||
            "chetumal" in lower ||
            "playa" in lower ||
            "cancun" in lower ||
            "cancún" in lower ||
            "quintana roo" in lower
        ) {
            "$trimmedQuery, Quintana Roo, México"
        } else {
            "$trimmedQuery, Felipe Carrillo Puerto, Quintana Roo, México"
        }
    }

    private fun formatAndroidAddress(address: Address, fallback: String = ""): String {
        val street = listOfNotNull(
            address.thoroughfare?.takeIf { it.isNotBlank() },
            address.subThoroughfare?.takeIf { it.isNotBlank() }
        ).joinToString(" ")
        val area = address.subLocality?.takeIf { it.isNotBlank() }
            ?: address.locality?.takeIf { it.isNotBlank() }
        val parts = listOfNotNull(
            street.takeIf { it.isNotBlank() } ?: address.featureName?.takeIf { it.isNotBlank() },
            area
        ).distinct()
        if (parts.isNotEmpty()) return parts.joinToString(", ")
        val maxLine = address.maxAddressLineIndex
        if (maxLine >= 0) {
            val line0 = address.getAddressLine(0)?.trim().orEmpty()
            if (line0.isNotBlank()) return line0
        }
        return fallback
    }

    @Suppress("DEPRECATION")
    private suspend fun androidForwardGeocode(query: String, maxResults: Int = 4): List<Address> {
        val ctx = appContext ?: return emptyList()
        if (!Geocoder.isPresent()) return emptyList()
        val geocoder = Geocoder(ctx, Locale.forLanguageTag("es-MX"))
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocationName(
                        query,
                        maxResults,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (cont.isActive) cont.resume(addresses)
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(emptyList())
                            }
                        }
                    )
                }
            } else {
                geocoder.getFromLocationName(query, maxResults).orEmpty()
            }
        }.getOrDefault(emptyList())
    }

    @Suppress("DEPRECATION")
    private suspend fun androidReverseGeocode(lat: Double, lng: Double): String? {
        val ctx = appContext ?: return null
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(ctx, Locale.forLanguageTag("es-MX"))
        val addresses = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(
                        lat,
                        lng,
                        1,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (cont.isActive) cont.resume(addresses)
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(emptyList())
                            }
                        }
                    )
                }
            } else {
                geocoder.getFromLocation(lat, lng, 1).orEmpty()
            }
        }.getOrDefault(emptyList())
        val first = addresses.firstOrNull() ?: return null
        return formatAndroidAddress(first).takeIf { it.isNotBlank() }
    }

    suspend fun geocodeAddress(query: String): Result<GeocodeResult> = withContext(Dispatchers.IO) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Ingresa un lugar o dirección válida."))
        }

        // First check exact verified catalog match for fast & exact FCP/regional hits
        VerifiedLocationCatalog.findBestMatch(trimmedQuery)?.let { match ->
            return@withContext Result.success(
                GeocodeResult(
                    lat = match.lat,
                    lng = match.lng,
                    formattedAddress = match.name,
                    locationId = match.id,
                    isVerifiedCatalog = true
                )
            )
        }

        // Check exact loaded commerce match
        CarrilloCommerceCatalog.commerces
            .firstOrNull {
                it.name.equals(trimmedQuery, ignoreCase = true) &&
                    ViaKaabValidation.isValidCoordinate(it.lat, it.lng)
            }?.let { store ->
                return@withContext Result.success(
                    GeocodeResult(
                        lat = store.lat,
                        lng = store.lng,
                        formattedAddress = store.name,
                        locationId = store.id,
                        isVerifiedCatalog = true
                    )
                )
            }

        var googleDiagnostic: String? = null
        val scopedQuery = scopeQueryToQuintanaRoo(trimmedQuery)
        val apiKey = configuredApiKey()
        if (apiKey != null) {
            try {
                val encodedQuery = URLEncoder.encode(scopedQuery, "UTF-8")
                val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
                val url = "https://maps.googleapis.com/maps/api/geocode/json" +
                    "?address=$encodedQuery&language=es&region=mx&key=$encodedKey"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        googleDiagnostic = "HTTP ${response.code} en Google Geocoding"
                    } else {
                        val json = JSONObject(body)
                        val status = json.optString("status")
                        if (status == "OK") {
                            val results = json.optJSONArray("results")
                            if (results != null && results.length() > 0) {
                                val first = results.getJSONObject(0)
                                val formatted = first.optString("formatted_address", trimmedQuery)
                                val location = first.getJSONObject("geometry").getJSONObject("location")
                                val lat = location.getDouble("lat")
                                val lng = location.getDouble("lng")
                                if (ViaKaabValidation.isValidCoordinate(lat, lng)) {
                                    return@withContext Result.success(
                                        GeocodeResult(
                                            lat = lat,
                                            lng = lng,
                                            formattedAddress = formatted,
                                            isVerifiedCatalog = false
                                        )
                                    )
                                }
                            }
                        } else if (status != "ZERO_RESULTS") {
                            val errMsg = json.optString("error_message").takeIf { it.isNotBlank() }
                            googleDiagnostic = listOfNotNull("Geocoding $status", errMsg).joinToString(": ")
                        }
                    }
                }
            } catch (e: Exception) {
                googleDiagnostic = e.localizedMessage
            }
        }

        // Off-main-thread native Android Geocoder fallback
        val androidMatches = androidForwardGeocode(scopedQuery, maxResults = 3)
        val firstValidAndroid = androidMatches.firstOrNull {
            it.hasLatitude() && it.hasLongitude() && ViaKaabValidation.isValidCoordinate(it.latitude, it.longitude)
        }
        if (firstValidAndroid != null) {
            return@withContext Result.success(
                GeocodeResult(
                    lat = firstValidAndroid.latitude,
                    lng = firstValidAndroid.longitude,
                    formattedAddress = formatAndroidAddress(firstValidAndroid, trimmedQuery),
                    isVerifiedCatalog = false
                )
            )
        }

        val reason = googleDiagnostic
            ?: if (apiKey == null) {
                "Configura MAPS_API_KEY o elige una sugerencia / toca el punto exacto en el mapa."
            } else {
                "No pudimos ubicar \"$trimmedQuery\". Elige una sugerencia o toca el mapa."
            }
        Result.failure(IllegalStateException(reason))
    }

    suspend fun reverseGeocode(lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) {
            return@withContext "Coordenadas no disponibles"
        }
        val apiKey = configuredApiKey()
        if (apiKey != null) {
            try {
                val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
                val url = "https://maps.googleapis.com/maps/api/geocode/json" +
                    "?latlng=$lat,$lng&language=es&key=$encodedKey"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (response.isSuccessful) {
                        val json = JSONObject(body)
                        if (json.optString("status") == "OK") {
                            val results = json.optJSONArray("results")
                            if (results != null && results.length() > 0) {
                                return@withContext results.getJSONObject(0)
                                    .optString("formatted_address", "Ubicación GPS")
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Fall back to Android Geocoder below
            }
        }

        androidReverseGeocode(lat, lng)?.let { streetLabel ->
            return@withContext streetLabel
        }

        val nearest = VerifiedLocationCatalog.nearestTo(lat, lng, maxDistanceMeters = 500.0)
        if (nearest != null) {
            "Cerca de ${nearest.shortLabel}"
        } else {
            String.format(Locale.US, "GPS %.4f, %.4f", lat, lng)
        }
    }

    fun getCoordinatesForLandmark(query: String): LatLng? =
        VerifiedLocationCatalog.findBestMatch(query)?.latLng

    fun calculateDistanceKm(from: LatLng, to: LatLng): Double {
        val r = 6371.0
        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLng = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(from.latitude)) * cos(Math.toRadians(to.latitude)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun suggestFareMxn(
        distanceKm: Double,
        mode: ServiceMode,
        isStudentDiscount: Boolean = false
    ): Int {
        val raw = when (mode) {
            ServiceMode.ECONOMY_MOTOTAXI -> 15.0 + distanceKm * 5.5
            ServiceMode.FLASH_MOTO -> 18.0 + distanceKm * 6.5
            ServiceMode.STANDARD -> 20.0 + distanceKm * 8.0
            ServiceMode.COMFORT -> 30.0 + distanceKm * 11.0
            ServiceMode.DELIVERY -> 25.0 + distanceKm * 9.0
            ServiceMode.INTERCITY -> 80.0 + distanceKm * 8.5
        }
        val roundedBase = when (mode) {
            ServiceMode.ECONOMY_MOTOTAXI -> ((raw / 5.0).roundToInt() * 5).coerceAtLeast(15)
            ServiceMode.FLASH_MOTO -> ((raw / 5.0).roundToInt() * 5).coerceAtLeast(18)
            ServiceMode.STANDARD -> ((raw / 5.0).roundToInt() * 5).coerceAtLeast(25)
            ServiceMode.COMFORT -> ((raw / 5.0).roundToInt() * 5).coerceAtLeast(35)
            ServiceMode.DELIVERY -> ((raw / 5.0).roundToInt() * 5).coerceAtLeast(25)
            ServiceMode.INTERCITY -> ((raw / 5.0).roundToInt() * 5).coerceAtLeast(60)
        }
        return if (isStudentDiscount && mode != ServiceMode.DELIVERY) {
            val discounted = (roundedBase * 0.80).roundToInt()
            val minStudent = when (mode) {
                ServiceMode.ECONOMY_MOTOTAXI -> 15
                ServiceMode.FLASH_MOTO -> 16
                ServiceMode.STANDARD -> 20
                ServiceMode.COMFORT -> 28
                ServiceMode.INTERCITY -> 50
                ServiceMode.DELIVERY -> 25
            }
            discounted.coerceAtLeast(minStudent)
        } else {
            roundedBase
        }
    }

    fun estimateEtaMinutes(
        distanceKm: Double,
        baseDurationSeconds: Int?,
        mode: ServiceMode
    ): Int {
        val baseMins = if (baseDurationSeconds != null && baseDurationSeconds > 0) {
            (baseDurationSeconds / 60.0)
        } else {
            (distanceKm * 2.6).coerceAtLeast(2.0)
        }
        return (baseMins * mode.etaMultiplier).roundToInt().coerceAtLeast(2)
    }

    fun calculateDistanceMeters(from: LatLng, to: LatLng): Double =
        calculateDistanceKm(from, to) * 1000.0

    fun distancePointToRouteMeters(point: LatLng, route: List<LatLng>): Double {
        if (route.isEmpty()) return Double.MAX_VALUE
        if (route.size == 1) return calculateDistanceMeters(point, route.first())
        val latFactor = 111_132.0
        val lngFactor = 111_320.0 * cos(Math.toRadians(point.latitude)).coerceAtLeast(0.1)
        var best = Double.MAX_VALUE
        for (i in 0 until route.lastIndex) {
            val a = route[i]
            val b = route[i + 1]
            val ax = (a.longitude - point.longitude) * lngFactor
            val ay = (a.latitude - point.latitude) * latFactor
            val bx = (b.longitude - point.longitude) * lngFactor
            val by = (b.latitude - point.latitude) * latFactor
            val dx = bx - ax
            val dy = by - ay
            val lenSq = dx * dx + dy * dy
            val t = if (lenSq > 1e-6) (-(ax * dx + ay * dy) / lenSq).coerceIn(0.0, 1.0) else 0.0
            val px = ax + t * dx
            val py = ay + t * dy
            val d = hypot(px, py)
            if (d < best) best = d
        }
        return best
    }

    suspend fun searchPlacesAutocomplete(
        query: String,
        biasLatLng: LatLng? = null
    ): List<GooglePlacePrediction> = searchPlacesAutocompleteWithStatus(query, biasLatLng).predictions

    suspend fun searchPlacesAutocompleteWithStatus(
        query: String,
        biasLatLng: LatLng? = null
    ): AutocompleteSearchResponse = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext AutocompleteSearchResponse(emptyList(), null)

        val catalogMatches = VerifiedLocationCatalog.search(clean)
            .take(3)
            .map { loc ->
                GooglePlacePrediction(
                    placeId = "catalog_${loc.id}",
                    primaryText = loc.name,
                    secondaryText = loc.zone,
                    isVerifiedCatalog = true,
                    catalogLocationId = loc.id
                )
            }

        val commerceMatches = CarrilloCommerceCatalog.commerces
            .filter { store ->
                ViaKaabValidation.isValidCoordinate(store.lat, store.lng) && (
                    store.name.contains(clean, ignoreCase = true) ||
                        store.neighborhood.contains(clean, ignoreCase = true)
                    )
            }
            .take(3)
            .map { store ->
                GooglePlacePrediction(
                    placeId = "commerce_${store.id}",
                    primaryText = store.name,
                    secondaryText = "${store.category.label} · ${store.neighborhood}",
                    isVerifiedCatalog = true,
                    catalogLocationId = store.id
                )
            }

        val apiKey = configuredApiKey()
        var remoteDiagnostic: String? = null
        val remotePredictions: List<GooglePlacePrediction> = if (apiKey == null) {
            remoteDiagnostic = "Falta configurar MAPS_API_KEY en .env para sugerencias de Google Places."
            emptyList()
        } else {
            runCatching {
                val anchor = biasLatLng?.takeIf { ViaKaabValidation.isValidLatLng(it) }
                    ?: VerifiedLocationCatalog.mapCenterFcp.latLng
                val encodedInput = URLEncoder.encode(clean, "UTF-8")
                val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
                val url = "https://maps.googleapis.com/maps/api/place/autocomplete/json" +
                    "?input=$encodedInput" +
                    "&location=${anchor.latitude},${anchor.longitude}" +
                    "&radius=30000" +
                    "&components=country:mx" +
                    "&language=es" +
                    "&key=$encodedKey"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        remoteDiagnostic = "Google Places HTTP ${response.code}"
                        return@use emptyList()
                    }
                    val json = JSONObject(body)
                    val status = json.optString("status")
                    if (status != "OK" && status != "ZERO_RESULTS") {
                        val msg = json.optString("error_message").takeIf { it.isNotBlank() }
                        remoteDiagnostic = listOfNotNull("Google Places ($status)", msg).joinToString(": ")
                        return@use emptyList()
                    }
                    val arr = json.optJSONArray("predictions") ?: return@use emptyList()
                    buildList {
                        for (i in 0 until arr.length().coerceAtMost(5)) {
                            val item = arr.getJSONObject(i)
                            val placeId = item.optString("place_id", "").trim()
                            if (placeId.isEmpty()) continue
                            val sf = item.optJSONObject("structured_formatting")
                            val primary = sf?.optString("main_text")?.takeIf { it.isNotBlank() }
                                ?: item.optString("description")
                            val secondary = sf?.optString("secondary_text").orEmpty()
                            add(
                                GooglePlacePrediction(
                                    placeId = placeId,
                                    primaryText = primary,
                                    secondaryText = secondary.ifBlank { "Quintana Roo, México" },
                                    isVerifiedCatalog = false
                                )
                            )
                        }
                    }
                }
            }.getOrElse { err ->
                remoteDiagnostic = err.localizedMessage ?: "Error de red al consultar Google Places"
                emptyList()
            }
        }

        val fallbackGeocoderPredictions: List<GooglePlacePrediction> = if (remotePredictions.isEmpty() && clean.length >= 3) {
            androidForwardGeocode(scopeQueryToQuintanaRoo(clean), maxResults = 3)
                .filter { it.hasLatitude() && it.hasLongitude() && ViaKaabValidation.isValidCoordinate(it.latitude, it.longitude) }
                .mapIndexed { idx, addr ->
                    val label = formatAndroidAddress(addr, clean)
                    val key = "geocoder_${idx}_${addr.latitude}_${addr.longitude}"
                    cachedGeocoderPredictions[key] = GeocodeResult(
                        lat = addr.latitude,
                        lng = addr.longitude,
                        formattedAddress = label,
                        isVerifiedCatalog = false
                    )
                    GooglePlacePrediction(
                        placeId = key,
                        primaryText = label,
                        secondaryText = addr.locality ?: "Felipe Carrillo Puerto, Q. Roo",
                        isVerifiedCatalog = false
                    )
                }
        } else {
            emptyList()
        }

        val combined = mutableListOf<GooglePlacePrediction>()
        val seenLabels = mutableSetOf<String>()
        (commerceMatches + remotePredictions + catalogMatches + fallbackGeocoderPredictions).forEach { pred ->
            if (seenLabels.add(pred.primaryText.lowercase())) {
                combined.add(pred)
            }
        }
        AutocompleteSearchResponse(
            predictions = combined.take(6),
            diagnosticMessage = if (remotePredictions.isEmpty()) remoteDiagnostic else null
        )
    }

    suspend fun fetchPlaceDetails(placeId: String): Result<GeocodeResult> = withContext(Dispatchers.IO) {
        if (placeId.startsWith("catalog_")) {
            val id = placeId.removePrefix("catalog_")
            val loc = VerifiedLocationCatalog.findById(id)
                ?: return@withContext Result.failure(IllegalArgumentException("Ubicación de catálogo no encontrada."))
            return@withContext Result.success(
                GeocodeResult(
                    lat = loc.lat,
                    lng = loc.lng,
                    formattedAddress = loc.name,
                    locationId = loc.id,
                    isVerifiedCatalog = true
                )
            )
        }

        if (placeId.startsWith("commerce_")) {
            val id = placeId.removePrefix("commerce_")
            val store = CarrilloCommerceCatalog.findById(id)
                ?: return@withContext Result.failure(IllegalArgumentException("Comercio no encontrado."))
            return@withContext Result.success(
                GeocodeResult(
                    lat = store.lat,
                    lng = store.lng,
                    formattedAddress = store.name,
                    locationId = store.id,
                    isVerifiedCatalog = true
                )
            )
        }

        if (placeId.startsWith("geocoder_")) {
            val cached = cachedGeocoderPredictions[placeId]
                ?: return@withContext Result.failure(IllegalArgumentException("La sugerencia ya expiró, vuelve a buscar."))
            return@withContext Result.success(cached)
        }

        val apiKey = configuredApiKey()
            ?: return@withContext Result.failure(IllegalStateException("Configura tu MAPS_API_KEY para consultar Google Places."))

        runCatching {
            val encodedId = URLEncoder.encode(placeId, "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val url = "https://maps.googleapis.com/maps/api/place/details/json" +
                "?place_id=$encodedId" +
                "&fields=name,formatted_address,geometry" +
                "&language=es" +
                "&key=$encodedKey"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Error HTTP ${response.code} al consultar detalle del lugar.")
                }
                val json = JSONObject(body)
                val status = json.optString("status")
                if (status != "OK") {
                    val apiMsg = json.optString("error_message").takeIf { it.isNotBlank() }
                    error(apiMsg ?: "Google Places Details respondió: $status")
                }
                val result = json.getJSONObject("result")
                val name = result.optString("name", "").trim()
                val formatted = result.optString("formatted_address", name).trim()
                val loc = result.getJSONObject("geometry").getJSONObject("location")
                val lat = loc.getDouble("lat")
                val lng = loc.getDouble("lng")
                if (!ViaKaabValidation.isValidCoordinate(lat, lng)) {
                    error("Coordenadas inválidas del lugar.")
                }
                val displayName = if (name.isNotBlank() && !formatted.startsWith(name, ignoreCase = true)) {
                    "$name · $formatted"
                } else {
                    formatted.ifBlank { name }
                }
                GeocodeResult(
                    lat = lat,
                    lng = lng,
                    formattedAddress = displayName,
                    isVerifiedCatalog = false
                )
            }
        }
    }

    suspend fun searchNearbyPlaces(
        center: LatLng,
        placeType: String,
        categoryLabel: String
    ): Result<List<GoogleNearbyPlace>> = withContext(Dispatchers.IO) {
        if (!ViaKaabValidation.isValidLatLng(center)) {
            return@withContext Result.failure(IllegalArgumentException("Ubicación inválida para buscar lugares cercanos."))
        }
        val apiKey = configuredApiKey()
            ?: return@withContext Result.failure(IllegalStateException("Configura MAPS_API_KEY para explorar lugares cercanos en Google Maps."))

        runCatching {
            val encodedType = URLEncoder.encode(placeType, "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                "?location=${center.latitude},${center.longitude}" +
                "&radius=3500" +
                "&type=$encodedType" +
                "&language=es" +
                "&key=$encodedKey"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val status = json.optString("status")
                if (status != "OK" && status != "ZERO_RESULTS") {
                    error("Google Places respondió: $status")
                }
                val results = json.optJSONArray("results") ?: return@use emptyList()
                buildList {
                    for (i in 0 until results.length().coerceAtMost(8)) {
                        val item = results.getJSONObject(i)
                        val loc = item.optJSONObject("geometry")?.optJSONObject("location") ?: continue
                        val lat = loc.optDouble("lat")
                        val lng = loc.optDouble("lng")
                        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) continue
                        val placeId = item.optString("place_id", "nearby_$i")
                        val name = item.optString("name", "").trim()
                        if (name.isEmpty()) continue
                        val vicinity = item.optString("vicinity", "Felipe Carrillo Puerto")
                        val rating = if (item.has("rating")) item.optDouble("rating") else null
                        val openNow = item.optJSONObject("opening_hours")?.let {
                            if (it.has("open_now")) it.optBoolean("open_now") else null
                        }
                        add(
                            GoogleNearbyPlace(
                                placeId = placeId,
                                name = name,
                                vicinity = vicinity,
                                lat = lat,
                                lng = lng,
                                rating = rating,
                                isOpenNow = openNow,
                                categoryLabel = categoryLabel
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchDrivingEtaMatrix(
        origin: LatLng,
        destinations: List<LatLng>
    ): Map<Int, Pair<Int, Int>> = withContext(Dispatchers.IO) {
        if (!ViaKaabValidation.isValidLatLng(origin) || destinations.isEmpty()) return@withContext emptyMap()
        val apiKey = configuredApiKey() ?: return@withContext emptyMap()
        runCatching {
            val capped = destinations.take(10)
            val destParam = capped.joinToString("|") { "${it.latitude},${it.longitude}" }
            val encodedDest = URLEncoder.encode(destParam, "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val url = "https://maps.googleapis.com/maps/api/distancematrix/json" +
                "?origins=${origin.latitude},${origin.longitude}" +
                "&destinations=$encodedDest" +
                "&mode=driving" +
                "&departure_time=now" +
                "&language=es" +
                "&key=$encodedKey"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                if (json.optString("status") != "OK") return@use emptyMap()
                val rows = json.optJSONArray("rows") ?: return@use emptyMap()
                if (rows.length() == 0) return@use emptyMap()
                val elements = rows.getJSONObject(0).optJSONArray("elements") ?: return@use emptyMap()
                buildMap {
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        if (el.optString("status") == "OK") {
                            val distM = el.optJSONObject("distance")?.optInt("value") ?: continue
                            val durSec = el.optJSONObject("duration_in_traffic")?.optInt("value")
                                ?: el.optJSONObject("duration")?.optInt("value")
                                ?: continue
                            put(i, distM to durSec)
                        }
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    suspend fun snapLocationToRoad(latLng: LatLng): LatLng? = withContext(Dispatchers.IO) {
        if (!ViaKaabValidation.isValidLatLng(latLng)) return@withContext null
        val apiKey = configuredApiKey() ?: return@withContext null
        runCatching {
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val url = "https://roads.googleapis.com/v1/snapToRoads" +
                "?path=${latLng.latitude},${latLng.longitude}&key=$encodedKey"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val json = JSONObject(response.body?.string().orEmpty())
                val snapped = json.optJSONArray("snappedPoints") ?: return@use null
                if (snapped.length() == 0) return@use null
                val loc = snapped.getJSONObject(0).getJSONObject("location")
                val lat = loc.getDouble("latitude")
                val lng = loc.getDouble("longitude")
                if (ViaKaabValidation.isValidCoordinate(lat, lng)) LatLng(lat, lng) else null
            }
        }.getOrNull()
    }

    suspend fun checkStreetViewAvailability(
        latLng: LatLng,
        label: String
    ): Result<StreetViewPreviewData> = withContext(Dispatchers.IO) {
        if (!ViaKaabValidation.isValidLatLng(latLng)) {
            return@withContext Result.failure(IllegalArgumentException("Coordenadas inválidas para Street View."))
        }
        val apiKey = configuredApiKey()
            ?: return@withContext Result.failure(IllegalStateException("Configura MAPS_API_KEY para consultar Street View."))

        runCatching {
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val metaUrl = "https://maps.googleapis.com/maps/api/streetview/metadata" +
                "?location=${latLng.latitude},${latLng.longitude}&radius=120&source=outdoor&key=$encodedKey"
            val request = Request.Builder().url(metaUrl).build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val status = json.optString("status")
                if (status != "OK") {
                    error("No hay cobertura de Google Street View disponible en este punto.")
                }
                val panoLoc = json.optJSONObject("location")
                val finalLat = panoLoc?.optDouble("lat") ?: latLng.latitude
                val finalLng = panoLoc?.optDouble("lng") ?: latLng.longitude
                val copyright = json.optString("copyright").takeIf { it.isNotBlank() }
                val imageUrl = "https://maps.googleapis.com/maps/api/streetview" +
                    "?size=720x360&location=$finalLat,$finalLng&fov=90&pitch=4&source=outdoor&key=$encodedKey"
                StreetViewPreviewData(
                    lat = finalLat,
                    lng = finalLng,
                    locationLabel = label,
                    imageUrl = imageUrl,
                    isAvailable = true,
                    copyright = copyright
                )
            }
        }
    }

    suspend fun fetchStreetRoute(origin: LatLng, destination: LatLng): Result<StreetNavigationRoute> {
        return fetchStreetRouteOptions(origin, destination).map { it.first() }
    }

    suspend fun fetchStreetRouteOptions(
        origin: LatLng,
        destination: LatLng
    ): Result<List<StreetNavigationRoute>> = withContext(Dispatchers.IO) {
        if (!ViaKaabValidation.isValidLatLng(origin) || !ViaKaabValidation.isValidLatLng(destination)) {
            return@withContext Result.failure(IllegalArgumentException("Coordenadas inválidas para calcular ruta."))
        }
        configuredApiKey()?.let { apiKey ->
            val googleRoutes = fetchGoogleDirectionsRoutes(origin, destination, apiKey)
            if (googleRoutes.isNotEmpty()) {
                return@withContext Result.success(googleRoutes)
            }
        }
        fetchOsrmRoute(origin, destination)?.let {
            return@withContext Result.success(listOf(it))
        }

        Result.failure(
            IllegalStateException("No fue posible calcular la ruta vial en este momento. Verifica tu conexión e inténtalo de nuevo.")
        )
    }

    private fun fetchGoogleDirectionsRoutes(
        origin: LatLng,
        destination: LatLng,
        apiKey: String
    ): List<StreetNavigationRoute> {
        return runCatching {
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val url = "https://maps.googleapis.com/maps/api/directions/json" +
                "?origin=${origin.latitude},${origin.longitude}" +
                "&destination=${destination.latitude},${destination.longitude}" +
                "&mode=driving&alternatives=true&departure_time=now&traffic_model=best_guess" +
                "&language=es&region=mx&key=$encodedKey"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                if (json.optString("status") != "OK") return emptyList()
                val routes = json.optJSONArray("routes") ?: return emptyList()
                buildList {
                    for (rIdx in 0 until routes.length().coerceAtMost(3)) {
                        val firstRoute = routes.getJSONObject(rIdx)
                        val summary = firstRoute.optString("summary", "").trim()
                        val copyrights = firstRoute.optString("copyrights", "").trim()
                        val encodedOverview = firstRoute
                            .optJSONObject("overview_polyline")
                            ?.optString("points")
                            .orEmpty()
                        val legs = firstRoute.optJSONArray("legs") ?: continue
                        if (legs.length() == 0) continue
                        val firstLeg = legs.getJSONObject(0)
                        val totalDistanceMeters = firstLeg.optJSONObject("distance")?.optInt("value") ?: 0
                        val totalDurationSeconds = firstLeg.optJSONObject("duration")?.optInt("value") ?: 0
                        val trafficDurationSeconds = firstLeg.optJSONObject("duration_in_traffic")
                            ?.optInt("value")
                            ?.takeIf { it > 0 }
                        val stepsJson = firstLeg.optJSONArray("steps")
                        val steps = mutableListOf<NavigationStep>()
                        val detailedPoints = mutableListOf<LatLng>()

                        if (stepsJson != null) {
                            for (i in 0 until stepsJson.length()) {
                                val s = stepsJson.getJSONObject(i)
                                val rawHtml = s.optString("html_instructions", "Continúa por la vía")
                                val cleanInstruction = rawHtml
                                    .replace(Regex("<[^>]*>"), " ")
                                    .replace("&nbsp;", " ")
                                    .replace(Regex("\\s+"), " ")
                                    .trim()
                                val distM = s.optJSONObject("distance")?.optInt("value") ?: 0
                                val durS = s.optJSONObject("duration")?.optInt("value") ?: 0
                                val maneuver = s.optString("maneuver", "straight")
                                val endLoc = s.optJSONObject("end_location")
                                val endLat = endLoc?.optDouble("lat") ?: destination.latitude
                                val endLng = endLoc?.optDouble("lng") ?: destination.longitude
                                val stepPoly = s.optJSONObject("polyline")?.optString("points").orEmpty()
                                if (stepPoly.isNotBlank()) {
                                    detailedPoints.addAll(decodePolyline(stepPoly))
                                }
                                steps.add(
                                    NavigationStep(
                                        instruction = cleanInstruction,
                                        streetName = cleanInstruction,
                                        distanceMeters = distM,
                                        durationSeconds = durS,
                                        maneuver = maneuver,
                                        endLat = endLat,
                                        endLng = endLng
                                    )
                                )
                            }
                        }

                        val polyline = if (detailedPoints.size >= 2) {
                            detailedPoints
                        } else {
                            decodePolyline(encodedOverview)
                        }
                        if (polyline.size >= 2) {
                            add(
                                StreetNavigationRoute(
                                    points = polyline,
                                    steps = steps,
                                    totalDistanceMeters = totalDistanceMeters.coerceAtLeast(100),
                                    totalDurationSeconds = totalDurationSeconds.coerceAtLeast(60),
                                    sourceLabel = if (trafficDurationSeconds != null) {
                                        "Google Maps · Tráfico real"
                                    } else {
                                        "Google Maps"
                                    },
                                    summary = summary,
                                    durationInTrafficSeconds = trafficDurationSeconds,
                                    copyrights = copyrights
                                )
                            )
                        }
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchOsrmRoute(origin: LatLng, destination: LatLng): StreetNavigationRoute? {
        return runCatching {
            val url = "https://router.project-osrm.org/route/v1/driving/" +
                "${origin.longitude},${origin.latitude};${destination.longitude},${destination.latitude}" +
                "?overview=full&geometries=polyline&steps=true"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "ViaKaabAndroid/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                if (json.optString("code") != "Ok") return null
                val routes = json.optJSONArray("routes") ?: return null
                if (routes.length() == 0) return null
                val route = routes.getJSONObject(0)
                val encoded = route.optString("geometry")
                val points = decodePolyline(encoded)
                if (points.size < 2) return null
                val totalDistanceMeters = route.optDouble("distance", 0.0).roundToInt().coerceAtLeast(100)
                val totalDurationSeconds = route.optDouble("duration", 0.0).roundToInt().coerceAtLeast(60)

                val steps = mutableListOf<NavigationStep>()
                val legs = route.optJSONArray("legs")
                if (legs != null && legs.length() > 0) {
                    val stepsArr = legs.getJSONObject(0).optJSONArray("steps")
                    if (stepsArr != null) {
                        for (i in 0 until stepsArr.length()) {
                            val st = stepsArr.getJSONObject(i)
                            val streetName = st.optString("name", "").trim()
                            val distM = st.optDouble("distance", 0.0).roundToInt()
                            val durS = st.optDouble("duration", 0.0).roundToInt()
                            val maneuverObj = st.optJSONObject("maneuver")
                            val type = maneuverObj?.optString("type", "") ?: ""
                            val modifier = maneuverObj?.optString("modifier", "") ?: ""
                            val locArr = maneuverObj?.optJSONArray("location")
                            val endLng = locArr?.optDouble(0) ?: destination.longitude
                            val endLat = locArr?.optDouble(1) ?: destination.latitude
                            val instruction = formatOsrmSpanishInstruction(type, modifier, streetName)
                            val normalizedManeuver = normalizeOsrmManeuver(type, modifier)
                            steps.add(
                                NavigationStep(
                                    instruction = instruction,
                                    streetName = streetName.ifBlank { "Calle local" },
                                    distanceMeters = distM,
                                    durationSeconds = durS,
                                    maneuver = normalizedManeuver,
                                    endLat = endLat,
                                    endLng = endLng
                                )
                            )
                        }
                    }
                }

                StreetNavigationRoute(
                    points = points,
                    steps = steps,
                    totalDistanceMeters = totalDistanceMeters,
                    totalDurationSeconds = totalDurationSeconds,
                    sourceLabel = "Calles FCP"
                )
            }
        }.getOrNull()
    }

    private fun normalizeOsrmManeuver(type: String, modifier: String): String {
        return when {
            type == "arrive" -> "arrive"
            type == "roundabout" || type == "rotary" -> "roundabout-right"
            "uturn" in modifier -> "uturn-left"
            "sharp left" in modifier || "left" == modifier -> "turn-left"
            "slight left" in modifier -> "turn-slight-left"
            "sharp right" in modifier || "right" == modifier -> "turn-right"
            "slight right" in modifier -> "turn-slight-right"
            else -> "straight"
        }
    }

    private fun formatOsrmSpanishInstruction(
        type: String,
        modifier: String,
        streetName: String
    ): String {
        val onto = if (streetName.isNotBlank()) " por $streetName" else ""
        return when (type) {
            "depart" -> if (streetName.isNotBlank()) "Toma $streetName" else "Inicia el recorrido"
            "arrive" -> "Has llegado al punto indicado"
            "roundabout", "rotary" -> "Toma la glorieta$onto"
            "new name", "continue" -> "Continúa$onto"
            else -> when (modifier) {
                "left" -> "Gira a la izquierda$onto"
                "slight left" -> "Mantente a la izquierda$onto"
                "sharp left" -> "Gira cerrado a la izquierda$onto"
                "right" -> "Gira a la derecha$onto"
                "slight right" -> "Mantente a la derecha$onto"
                "sharp right" -> "Gira cerrado a la derecha$onto"
                "uturn" -> "Da vuelta en U$onto"
                else -> "Continúa recto$onto"
            }
        }
    }

    private fun decodePolyline(encoded: String): List<LatLng> {
        if (encoded.isBlank()) return emptyList()
        val poly = mutableListOf<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0
        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20 && index < len)
            val dLat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lat += dLat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20 && index < len)
            val dLng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lng += dLng

            poly.add(LatLng(lat / 1E5, lng / 1E5))
        }
        return poly
    }
}
