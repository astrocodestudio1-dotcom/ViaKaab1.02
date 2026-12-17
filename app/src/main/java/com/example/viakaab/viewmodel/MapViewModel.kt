package com.example.viakaab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viakaab.data.CarrilloLandmark
import com.example.viakaab.data.GoogleMapsRepository
import com.example.viakaab.data.SessionRepository
import com.example.viakaab.data.VerifiedLocation
import com.example.viakaab.data.VerifiedLocationCatalog
import com.example.viakaab.model.ActiveLiveTrip
import com.example.viakaab.model.CartItem
import com.example.viakaab.model.DestinationSelection
import com.example.viakaab.model.DriverFeedFilter
import com.example.viakaab.model.DriverRequestCategory
import com.example.viakaab.model.DriverRideRequest
import com.example.viakaab.model.DriverTripStage
import com.example.viakaab.model.EatsCategory
import com.example.viakaab.model.GoogleMapLayerMode
import com.example.viakaab.model.GoogleNearbyPlace
import com.example.viakaab.model.GooglePlacePrediction
import com.example.viakaab.model.LiveTripPhase
import com.example.viakaab.model.LocalCommerce
import com.example.viakaab.model.LocationState
import com.example.viakaab.model.MapVehicleType
import com.example.viakaab.model.OnlineMapUnit
import com.example.viakaab.model.RouteState
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.model.StreetNavigationRoute
import com.example.viakaab.model.StreetViewPreviewData
import com.example.viakaab.model.UserRole
import com.example.viakaab.state.ViaKaabAppStore
import com.example.viakaab.util.ValidationResult
import com.example.viakaab.util.ViaKaabValidation
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class PassengerMapUiState(
    val selectedMode: ServiceMode = ServiceMode.STANDARD,
    val isStudentDiscountActive: Boolean = false,
    val studentSchoolName: String = "",
    val pickupText: String = "",
    val isUsingRealTimeLocation: Boolean = true,
    val hasGpsFix: Boolean = false,
    val gpsAccuracyMeters: Float? = null,
    val lastGpsUpdatedLabel: String = "Esperando señal GPS",
    val locationState: LocationState = LocationState.Unavailable("Esperando señal GPS..."),
    val destinationText: String = "",
    val seatsText: String = "",
    val packageDetailsText: String = "",
    val recipientText: String = "",
    val fareOfferText: String = "",
    val assistanceNote: String = "",
    val userLatLng: LatLng? = null,
    val customPickupLatLng: LatLng? = null,
    val destinationLatLng: LatLng? = null,
    val destinationMarkerTitle: String = "",
    val estimatedDistanceKm: Double? = null,
    val suggestedFareMxn: Int? = null,
    val streetRoutePoints: List<LatLng> = emptyList(),
    val routeOptions: List<StreetNavigationRoute> = emptyList(),
    val selectedRouteIndex: Int = 0,
    val routeState: RouteState = RouteState.Idle,
    val isCalculatingRoute: Boolean = false,
    val routeErrorMessage: String? = null,
    val originValidationError: String? = null,
    val pickupPredictions: List<GooglePlacePrediction> = emptyList(),
    val destinationPredictions: List<GooglePlacePrediction> = emptyList(),
    val pickupSearchNotice: String? = null,
    val addressSearchNotice: String? = null,
    val nearbyPlaces: List<GoogleNearbyPlace> = emptyList(),
    val selectedNearbyCategory: String = "",
    val isLoadingNearbyPlaces: Boolean = false,
    val streetViewDialogOpen: Boolean = false,
    val isLoadingStreetView: Boolean = false,
    val streetViewPreview: StreetViewPreviewData? = null,
    val streetViewError: String? = null,
    val activeLiveTrip: ActiveLiveTrip? = null,
    val isLiveTripPanelExpanded: Boolean = false,
    val toastMessage: String? = null
) {
    val effectivePickupLatLng: LatLng?
        get() = if (!isUsingRealTimeLocation) customPickupLatLng else userLatLng

    val hasValidOrigin: Boolean
        get() = ViaKaabValidation.isValidLatLng(effectivePickupLatLng)

    val selectedRoute: StreetNavigationRoute?
        get() = routeOptions.getOrNull(selectedRouteIndex)
}

data class DriverMapUiState(
    val isOnline: Boolean = true,
    val tripStage: DriverTripStage = DriverTripStage.OFFER_AVAILABLE,
    val requestQueue: List<DriverRideRequest> = emptyList(),
    val selectedFeedFilter: DriverFeedFilter = DriverFeedFilter.ALL,
    val selectedRequestId: String = "",
    val currentRequestIndex: Int = 0,
    val completedTripsToday: Int = 0,
    val earningsTodayMxn: Int = 0,
    val driverLatLng: LatLng? = null,
    val driverAccuracyMeters: Float? = null,
    val driverHeadingDegrees: Float = 0f,
    val hasDriverGpsFix: Boolean = false,
    val driverLocationState: LocationState = LocationState.Unavailable("Esperando GPS del conductor..."),
    val feedLastUpdatedLabel: String = "En vivo",
    val autoCycleSecondsLeft: Int = 12,
    val autoCycleTotalSeconds: Int = 12,
    val isAutoRefreshPaused: Boolean = false,
    val activeStreetRoute: StreetNavigationRoute? = null,
    val driverRouteState: RouteState = RouteState.Idle,
    val driverRouteErrorMessage: String? = null,
    val displayedRoutePoints: List<LatLng> = emptyList(),
    val previewRoutePoints: List<LatLng> = emptyList(),
    val currentStepIndex: Int = 0,
    val nextInstructionText: String = "",
    val nextTurnDistanceLabel: String = "",
    val nextTurnManeuver: String = "straight",
    val remainingRouteDistanceLabel: String = "",
    val remainingRouteEtaMinutes: Int = 0,
    val isRecalculatingRoute: Boolean = false,
    val routeSourceLabel: String = "",
    val lastRouteFetchDest: LatLng? = null,
    val lastRouteFetchTimeMs: Long = 0L,
    val pickupCodeVerified: Boolean = false,
    val deliveryCodeVerified: Boolean = false,
    val pendingPassengerRatingTarget: DriverRideRequest? = null,
    val toastMessage: String? = null
) {
    fun visibleRequestsFor(role: UserRole): List<DriverRideRequest> {
        if (requestQueue.isEmpty()) return emptyList()
        val roleFiltered = when (role) {
            UserRole.DRIVER -> requestQueue.filter { !it.isDeliveryOrCommerce }
            UserRole.DELIVERY -> requestQueue.filter { it.isDeliveryOrCommerce }
            UserRole.BOTH -> when (selectedFeedFilter) {
                DriverFeedFilter.ALL -> requestQueue
                DriverFeedFilter.PASSENGERS -> requestQueue.filter { !it.isDeliveryOrCommerce }
                DriverFeedFilter.DELIVERY_EATS -> requestQueue.filter { it.isDeliveryOrCommerce }
            }
            UserRole.PASSENGER -> requestQueue
        }
        return roleFiltered.ifEmpty { requestQueue }
    }

    fun activeRequestFor(role: UserRole): DriverRideRequest? {
        val visible = visibleRequestsFor(role)
        if (visible.isEmpty()) return null
        if (selectedRequestId.isNotBlank()) {
            visible.firstOrNull { it.id == selectedRequestId }?.let { return it }
        }
        val safeIdx = currentRequestIndex.coerceAtLeast(0) % visible.size
        return visible.getOrNull(safeIdx) ?: visible.firstOrNull()
    }

    val activeRequest: DriverRideRequest?
        get() = activeRequestFor(UserRole.BOTH)
}

class MapViewModel(
    private val sessionRepository: SessionRepository,
    private val mapsRepository: GoogleMapsRepository,
    val appStore: ViaKaabAppStore = ViaKaabAppStore(sessionRepository)
) : ViewModel() {

    val session = sessionRepository.session
    val selectedPayment = sessionRepository.selectedPayment
    val supportPhone = sessionRepository.supportPhone
    val trustedContactPhone = sessionRepository.trustedContactPhone
    val walletBalanceMxn = sessionRepository.walletBalanceMxn
    val quickLandmarks: List<CarrilloLandmark> = mapsRepository.quickLandmarks
    val verifiedOriginCatalog: List<VerifiedLocation> = mapsRepository.verifiedOriginCatalog

    private val _passengerState = MutableStateFlow(PassengerMapUiState())
    val passengerState: StateFlow<PassengerMapUiState> = _passengerState.asStateFlow()

    private val _driverState = MutableStateFlow(DriverMapUiState())
    val driverState: StateFlow<DriverMapUiState> = _driverState.asStateFlow()

    private val _onlineUnits = MutableStateFlow<List<OnlineMapUnit>>(emptyList())
    val onlineUnits: StateFlow<List<OnlineMapUnit>> = _onlineUnits.asStateFlow()

    private val _mapLayerMode = MutableStateFlow(GoogleMapLayerMode.DARK_NOCTURNE)
    val mapLayerMode: StateFlow<GoogleMapLayerMode> = _mapLayerMode.asStateFlow()

    private val _isTrafficEnabled = MutableStateFlow(false)
    val isTrafficEnabled: StateFlow<Boolean> = _isTrafficEnabled.asStateFlow()

    private var geocodeJob: Job? = null
    private var pickupGeocodeJob: Job? = null
    private var driverRouteJob: Job? = null
    private var passengerRouteJob: Job? = null
    private var nearbyPlacesJob: Job? = null
    private var streetViewJob: Job? = null
    private var lastRoleSeen: UserRole? = null
    private var lastPassengerRouteOrigin: LatLng? = null
    private var lastDistanceMatrixTimeMs: Long = 0L

    init {
        viewModelScope.launch {
            sessionRepository.session.collect { currentSession ->
                val prevRole = lastRoleSeen
                lastRoleSeen = currentSession.role
                if (prevRole != null && prevRole != currentSession.role) {
                    _driverState.update { dState ->
                        if (dState.tripStage == DriverTripStage.OFFER_AVAILABLE) {
                            val firstVisible = dState.visibleRequestsFor(currentSession.role).firstOrNull()
                            dState.copy(
                                selectedRequestId = firstVisible?.id.orEmpty(),
                                currentRequestIndex = 0,
                                previewRoutePoints = emptyList(),
                                autoCycleSecondsLeft = dState.autoCycleTotalSeconds
                            )
                        } else {
                            dState
                        }
                    }
                }
                refreshOnlineUnits()
                refreshDriverPreviewRoute()
            }
        }
        viewModelScope.launch {
            sessionRepository.vehicleInfo.collect {
                refreshOnlineUnits()
            }
        }
        viewModelScope.launch {
            sessionRepository.studentProfile.collect { student ->
                _passengerState.update { state ->
                    val updatedSuggested = state.estimatedDistanceKm?.let {
                        mapsRepository.suggestFareMxn(it, state.selectedMode, student.isStudentVerified)
                    }
                    val autoUpdateOffer = state.fareOfferText.isBlank() ||
                        state.fareOfferText == state.suggestedFareMxn?.toString()
                    state.copy(
                        isStudentDiscountActive = student.isStudentVerified,
                        studentSchoolName = student.schoolName,
                        suggestedFareMxn = updatedSuggested,
                        fareOfferText = if (autoUpdateOffer && updatedSuggested != null) {
                            updatedSuggested.toString()
                        } else {
                            state.fareOfferText
                        }
                    )
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                tickDriverAutoFeed()
            }
        }
        refreshDriverPreviewRoute()
    }

    fun suggestFareFor(distanceKm: Double, mode: ServiceMode, isStudentDiscount: Boolean = _passengerState.value.isStudentDiscountActive): Int =
        mapsRepository.suggestFareMxn(distanceKm, mode, isStudentDiscount)

    fun estimateEtaFor(distanceKm: Double, baseTrafficSeconds: Int?, mode: ServiceMode): Int =
        mapsRepository.estimateEtaMinutes(distanceKm, baseTrafficSeconds, mode)

    fun applyEntryContext(
        mode: ServiceMode,
        assistanceNote: String = "",
        initialDestinationQuery: String = ""
    ) {
        val studentActive = sessionRepository.studentProfile.value.isStudentVerified
        val school = sessionRepository.studentProfile.value.schoolName
        _passengerState.update { state ->
            val updatedSuggested = state.estimatedDistanceKm?.let {
                mapsRepository.suggestFareMxn(it, mode, studentActive)
            }
            val autoUpdateOffer = state.fareOfferText.isBlank() ||
                state.fareOfferText == state.suggestedFareMxn?.toString()
            state.copy(
                selectedMode = mode,
                isStudentDiscountActive = studentActive,
                studentSchoolName = school,
                assistanceNote = if (assistanceNote.isNotBlank() || state.activeLiveTrip == null) {
                    assistanceNote
                } else {
                    state.assistanceNote
                },
                suggestedFareMxn = updatedSuggested,
                fareOfferText = if (autoUpdateOffer && updatedSuggested != null) {
                    updatedSuggested.toString()
                } else {
                    state.fareOfferText
                }
            )
        }
        if (initialDestinationQuery.isNotBlank()) {
            val match = quickLandmarks.firstOrNull {
                it.label.equals(initialDestinationQuery, ignoreCase = true) ||
                    it.query.contains(initialDestinationQuery, ignoreCase = true)
            }
            if (match != null) {
                selectQuickLandmark(match)
            } else {
                updateDestination(initialDestinationQuery)
            }
        }
    }

    fun cycleMapLayerMode() {
        _mapLayerMode.update { it.next() }
    }

    fun toggleTrafficLayer() {
        _isTrafficEnabled.update { !it }
    }

    fun toggleStudentDiscount() {
        val current = sessionRepository.studentProfile.value
        val nextEnabled = !current.isStudentVerified
        sessionRepository.updateStudentDiscount(nextEnabled, current.schoolName)
        _passengerState.update { state ->
            state.copy(
                toastMessage = if (nextEnabled) {
                    "Descuento Estudiantil -20% aplicado a tu viaje"
                } else {
                    "Descuento Estudiantil desactivado"
                }
            )
        }
    }

    fun adjustFareOffer(deltaMxn: Int) {
        _passengerState.update { state ->
            val minFare = ViaKaabValidation.minFareMxnFor(state.selectedMode, state.isStudentDiscountActive)
            val base = state.fareOfferText.trim().toIntOrNull()
                ?: state.suggestedFareMxn
                ?: minFare
            val updated = (base + deltaMxn).coerceIn(minFare, ViaKaabValidation.MAX_FARE_MXN)
            state.copy(fareOfferText = updated.toString())
        }
    }

    fun setServiceMode(mode: ServiceMode) {
        val message = when (mode) {
            ServiceMode.STANDARD -> "Estándar (Auto) seleccionado"
            ServiceMode.COMFORT -> "Confort (Auto A/C) seleccionado"
            ServiceMode.ECONOMY_MOTOTAXI -> "Económico (Mototaxi) seleccionado"
            ServiceMode.FLASH_MOTO -> "Flash (Moto rápida) seleccionado"
            ServiceMode.DELIVERY -> "Modo: Entrega y Reparto de Paquetes seleccionado"
            ServiceMode.INTERCITY -> "Modo: Viaje Ciudad a Ciudad seleccionado"
        }
        _passengerState.update { state ->
            val newSuggested = state.estimatedDistanceKm?.let {
                mapsRepository.suggestFareMxn(it, mode, state.isStudentDiscountActive)
            }
            val shouldReplaceOffer = state.fareOfferText.isBlank() ||
                state.fareOfferText == state.suggestedFareMxn?.toString()
            state.copy(
                selectedMode = mode,
                suggestedFareMxn = newSuggested,
                fareOfferText = if (shouldReplaceOffer && newSuggested != null) {
                    newSuggested.toString()
                } else {
                    state.fareOfferText
                },
                toastMessage = message
            )
        }
    }

    fun selectVerifiedOrigin(location: VerifiedLocation) {
        pickupGeocodeJob?.cancel()
        var destToRoute: LatLng? = null
        _passengerState.update { state ->
            val dest = state.destinationLatLng
            destToRoute = dest
            val distKm = dest?.let { mapsRepository.calculateDistanceKm(location.latLng, it) }
            val suggested = distKm?.let { mapsRepository.suggestFareMxn(it, state.selectedMode, state.isStudentDiscountActive) }
            state.copy(
                isUsingRealTimeLocation = false,
                customPickupLatLng = location.latLng,
                pickupText = "Referencia: ${location.name}",
                locationState = LocationState.SelectedReference(
                    locationId = location.id,
                    latLng = location.latLng,
                    label = location.name,
                    zone = location.zone
                ),
                originValidationError = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                fareOfferText = if (state.fareOfferText.isBlank() && suggested != null) {
                    suggested.toString()
                } else {
                    state.fareOfferText
                },
                streetRoutePoints = emptyList(),
                routeState = if (dest != null) RouteState.Loading else RouteState.Idle,
                isCalculatingRoute = dest != null,
                routeErrorMessage = null
            )
        }
        syncStorePassengerState()
        destToRoute?.let { refreshPassengerStreetRoute(location.latLng, it) }
    }

    fun updatePickup(value: String) {
        pickupGeocodeJob?.cancel()
        val trimmed = value.trim()
        _passengerState.update {
            it.copy(
                pickupText = value,
                isUsingRealTimeLocation = false,
                customPickupLatLng = null,
                locationState = LocationState.Unavailable(
                    if (trimmed.isEmpty()) "Indica un punto de recogida o activa el GPS"
                    else "Buscando dirección de recogida..."
                ),
                originValidationError = null,
                pickupSearchNotice = null,
                pickupPredictions = if (trimmed.length < 2) emptyList() else it.pickupPredictions,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeState = RouteState.Idle,
                isCalculatingRoute = false,
                routeErrorMessage = null
            )
        }
        if (trimmed.length >= 2) {
            pickupGeocodeJob = viewModelScope.launch {
                delay(320)
                val searchRes = mapsRepository.searchPlacesAutocompleteWithStatus(
                    query = trimmed,
                    biasLatLng = _passengerState.value.userLatLng
                )
                val predictions = searchRes.predictions
                _passengerState.update { state ->
                    if (state.isUsingRealTimeLocation || state.pickupText.trim() != trimmed) state
                    else state.copy(
                        pickupPredictions = predictions,
                        pickupSearchNotice = searchRes.diagnosticMessage
                    )
                }
                if (trimmed.length >= 3) {
                    val geocodeRes = mapsRepository.geocodeAddress(trimmed)
                    geocodeRes.onSuccess { result ->
                        val resolvedPickup = LatLng(result.lat, result.lng)
                        var destToRoute: LatLng? = null
                        _passengerState.update { state ->
                            if (state.isUsingRealTimeLocation || state.pickupText.trim() != trimmed) {
                                return@update state
                            }
                            val dest = state.destinationLatLng
                            destToRoute = dest
                            val distKm = dest?.let { mapsRepository.calculateDistanceKm(resolvedPickup, it) }
                            val suggested = distKm?.let { mapsRepository.suggestFareMxn(it, state.selectedMode, state.isStudentDiscountActive) }
                            state.copy(
                                customPickupLatLng = resolvedPickup,
                                locationState = LocationState.SelectedReference(
                                    locationId = result.locationId,
                                    latLng = resolvedPickup,
                                    label = result.formattedAddress
                                ),
                                originValidationError = null,
                                estimatedDistanceKm = distKm ?: state.estimatedDistanceKm,
                                suggestedFareMxn = suggested ?: state.suggestedFareMxn
                            )
                        }
                        syncStorePassengerState()
                        destToRoute?.let { refreshPassengerStreetRoute(resolvedPickup, it) }
                    }.onFailure { err ->
                        _passengerState.update { state ->
                            if (state.isUsingRealTimeLocation || state.pickupText.trim() != trimmed) state
                            else state.copy(
                                customPickupLatLng = null,
                                originValidationError = if (predictions.isEmpty()) {
                                    err.message ?: "No se pudo ubicar el punto de recogida."
                                } else {
                                    null
                                },
                                locationState = LocationState.Unavailable("Selecciona una sugerencia de recogida")
                            )
                        }
                        syncStorePassengerState()
                    }
                }
            }
        } else {
            syncStorePassengerState()
        }
    }

    fun selectPickupPrediction(prediction: GooglePlacePrediction) {
        pickupGeocodeJob?.cancel()
        pickupGeocodeJob = viewModelScope.launch {
            mapsRepository.fetchPlaceDetails(prediction.placeId).onSuccess { result ->
                val resolved = LatLng(result.lat, result.lng)
                var destToRoute: LatLng? = null
                _passengerState.update { state ->
                    val dest = state.destinationLatLng
                    destToRoute = dest
                    val distKm = dest?.let { mapsRepository.calculateDistanceKm(resolved, it) }
                    val suggested = distKm?.let { mapsRepository.suggestFareMxn(it, state.selectedMode, state.isStudentDiscountActive) }
                    state.copy(
                        isUsingRealTimeLocation = false,
                        customPickupLatLng = resolved,
                        pickupText = result.formattedAddress,
                        pickupPredictions = emptyList(),
                        locationState = LocationState.SelectedReference(
                            locationId = result.locationId,
                            latLng = resolved,
                            label = result.formattedAddress
                        ),
                        originValidationError = null,
                        estimatedDistanceKm = distKm ?: state.estimatedDistanceKm,
                        suggestedFareMxn = suggested ?: state.suggestedFareMxn
                    )
                }
                syncStorePassengerState()
                destToRoute?.let { refreshPassengerStreetRoute(resolved, it) }
            }.onFailure { err ->
                _passengerState.update {
                    it.copy(
                        pickupPredictions = emptyList(),
                        originValidationError = err.message ?: "No se pudo obtener la ubicación seleccionada."
                    )
                }
            }
        }
    }

    fun resetPickupToRealTimeGps() {
        pickupGeocodeJob?.cancel()
        val current = _passengerState.value.userLatLng
        if (current == null || !ViaKaabValidation.isValidLatLng(current)) {
            _passengerState.update { state ->
                state.copy(
                    isUsingRealTimeLocation = true,
                    customPickupLatLng = null,
                    pickupText = "",
                    locationState = LocationState.Unavailable("Esperando señal GPS en vivo..."),
                    originValidationError = null,
                    streetRoutePoints = emptyList(),
                    routeState = RouteState.Idle,
                    toastMessage = "Buscando tu ubicación GPS en vivo. También puedes elegir un punto verificado."
                )
            }
            syncStorePassengerState()
            return
        }

        val accuracy = _passengerState.value.gpsAccuracyMeters ?: 12f
        val updatedLabel = _passengerState.value.lastGpsUpdatedLabel
        var destToRoute: LatLng? = null
        _passengerState.update { state ->
            val dest = state.destinationLatLng
            destToRoute = dest
            val distKm = dest?.let { mapsRepository.calculateDistanceKm(current, it) }
            val suggested = distKm?.let { mapsRepository.suggestFareMxn(it, state.selectedMode, state.isStudentDiscountActive) }
            state.copy(
                isUsingRealTimeLocation = true,
                customPickupLatLng = null,
                pickupText = state.pickupText.ifBlank { "GPS en vivo" },
                locationState = LocationState.LiveGps(
                    latLng = current,
                    accuracyMeters = accuracy,
                    label = state.pickupText.ifBlank { "GPS en vivo" },
                    updatedLabel = updatedLabel
                ),
                originValidationError = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                streetRoutePoints = emptyList(),
                routeErrorMessage = null,
                toastMessage = "Recogida vinculada a tu ubicación GPS en tiempo real"
            )
        }
        syncStorePassengerState()
        destToRoute?.let { refreshPassengerStreetRoute(current, it) }
        viewModelScope.launch {
            val address = mapsRepository.reverseGeocode(current.latitude, current.longitude)
            _passengerState.update { state ->
                if (state.isUsingRealTimeLocation) {
                    val label = "En vivo: $address"
                    state.copy(
                        pickupText = label,
                        locationState = LocationState.LiveGps(
                            latLng = current,
                            accuracyMeters = state.gpsAccuracyMeters ?: 12f,
                            label = address,
                            updatedLabel = state.lastGpsUpdatedLabel
                        )
                    )
                } else {
                    state
                }
            }
            syncStorePassengerState()
        }
    }

    fun updateDestination(value: String) {
        geocodeJob?.cancel()
        passengerRouteJob?.cancel()
        val trimmed = value.trim()
        _passengerState.update {
            it.copy(
                destinationText = value,
                destinationLatLng = null,
                destinationMarkerTitle = "",
                destinationPredictions = if (trimmed.length < 2) emptyList() else it.destinationPredictions,
                addressSearchNotice = null,
                estimatedDistanceKm = null,
                suggestedFareMxn = null,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeState = RouteState.Idle,
                isCalculatingRoute = false,
                routeErrorMessage = null
            )
        }
        if (trimmed.length >= 2) {
            geocodeJob = viewModelScope.launch {
                delay(300)
                val searchRes = mapsRepository.searchPlacesAutocompleteWithStatus(
                    query = trimmed,
                    biasLatLng = _passengerState.value.effectivePickupLatLng
                )
                val predictions = searchRes.predictions
                _passengerState.update { state ->
                    if (state.destinationText.trim() != trimmed) state
                    else state.copy(
                        destinationPredictions = predictions,
                        addressSearchNotice = searchRes.diagnosticMessage
                    )
                }

                if (trimmed.length >= 3) {
                    val geocodeRes = mapsRepository.geocodeAddress(trimmed)
                    geocodeRes.onSuccess { result ->
                        val destLatLng = LatLng(result.lat, result.lng)
                        var originForRoute: LatLng? = null
                        _passengerState.update { state ->
                            if (state.destinationText.trim() != trimmed) return@update state
                            val origin = state.effectivePickupLatLng
                            originForRoute = origin
                            val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, destLatLng) }
                            val suggested = distKm?.let {
                                mapsRepository.suggestFareMxn(
                                    it,
                                    state.selectedMode,
                                    state.isStudentDiscountActive
                                )
                            }
                            state.copy(
                                destinationLatLng = destLatLng,
                                destinationMarkerTitle = "Destino: ${result.formattedAddress}",
                                estimatedDistanceKm = distKm,
                                suggestedFareMxn = suggested,
                                fareOfferText = if (state.fareOfferText.isBlank() && suggested != null) {
                                    suggested.toString()
                                } else {
                                    state.fareOfferText
                                },
                                routeErrorMessage = null
                            )
                        }
                        syncStorePassengerState()
                        val safeOrigin = originForRoute
                        if (safeOrigin != null && ViaKaabValidation.isValidLatLng(safeOrigin) &&
                            _passengerState.value.destinationText.trim() == trimmed
                        ) {
                            refreshPassengerStreetRoute(safeOrigin, destLatLng)
                        }
                    }.onFailure { err ->
                        _passengerState.update { state ->
                            if (state.destinationText.trim() != trimmed) state
                            else state.copy(
                                destinationLatLng = null,
                                destinationMarkerTitle = "",
                                estimatedDistanceKm = null,
                                suggestedFareMxn = null,
                                streetRoutePoints = emptyList(),
                                routeOptions = emptyList(),
                                selectedRouteIndex = 0,
                                routeState = RouteState.Error(err.message ?: "Destino no encontrado."),
                                isCalculatingRoute = false,
                                routeErrorMessage = if (predictions.isEmpty()) {
                                    err.message ?: "No se encontró el destino. Elige una sugerencia o toca el mapa."
                                } else {
                                    null
                                }
                            )
                        }
                        syncStorePassengerState()
                    }
                } else {
                    syncStorePassengerState()
                }
            }
        } else {
            syncStorePassengerState()
        }
    }

    fun selectDestinationPrediction(prediction: GooglePlacePrediction) {
        geocodeJob?.cancel()
        geocodeJob = viewModelScope.launch {
            mapsRepository.fetchPlaceDetails(prediction.placeId).onSuccess { result ->
                val destLatLng = LatLng(result.lat, result.lng)
                val origin = _passengerState.value.effectivePickupLatLng
                val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, destLatLng) }
                val suggested = distKm?.let {
                    mapsRepository.suggestFareMxn(
                        it,
                        _passengerState.value.selectedMode,
                        _passengerState.value.isStudentDiscountActive
                    )
                }
                _passengerState.update {
                    it.copy(
                        destinationText = result.formattedAddress,
                        destinationLatLng = destLatLng,
                        destinationMarkerTitle = "Destino: ${result.formattedAddress}",
                        destinationPredictions = emptyList(),
                        addressSearchNotice = null,
                        estimatedDistanceKm = distKm,
                        suggestedFareMxn = suggested,
                        fareOfferText = suggested?.toString() ?: it.fareOfferText,
                        streetRoutePoints = emptyList(),
                        routeOptions = emptyList(),
                        selectedRouteIndex = 0,
                        routeErrorMessage = null
                    )
                }
                syncStorePassengerState()
                if (origin != null && ViaKaabValidation.isValidLatLng(origin)) {
                    refreshPassengerStreetRoute(origin, destLatLng)
                }
            }.onFailure { err ->
                _passengerState.update {
                    it.copy(
                        destinationPredictions = emptyList(),
                        routeErrorMessage = err.message ?: "No se pudo consultar Google Places."
                    )
                }
            }
        }
    }

    fun searchNearbyGooglePlaces(placeType: String, categoryLabel: String) {
        if (_passengerState.value.selectedNearbyCategory == categoryLabel &&
            _passengerState.value.nearbyPlaces.isNotEmpty()
        ) {
            clearNearbyGooglePlaces()
            return
        }
        val center = _passengerState.value.effectivePickupLatLng ?: VerifiedLocationCatalog.mapCenterFcp.latLng
        nearbyPlacesJob?.cancel()
        _passengerState.update {
            it.copy(
                selectedNearbyCategory = categoryLabel,
                isLoadingNearbyPlaces = true,
                nearbyPlaces = emptyList()
            )
        }
        nearbyPlacesJob = viewModelScope.launch {
            mapsRepository.searchNearbyPlaces(center, placeType, categoryLabel)
                .onSuccess { places ->
                    _passengerState.update {
                        it.copy(
                            nearbyPlaces = places,
                            isLoadingNearbyPlaces = false,
                            toastMessage = if (places.isEmpty()) {
                                "Sin resultados cercanos de $categoryLabel"
                            } else {
                                "${places.size} lugares de $categoryLabel encontrados en Google Maps"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _passengerState.update {
                        it.copy(
                            isLoadingNearbyPlaces = false,
                            nearbyPlaces = emptyList(),
                            toastMessage = err.message ?: "No se pudieron consultar lugares cercanos."
                        )
                    }
                }
        }
    }

    fun clearNearbyGooglePlaces() {
        nearbyPlacesJob?.cancel()
        _passengerState.update {
            it.copy(
                selectedNearbyCategory = "",
                nearbyPlaces = emptyList(),
                isLoadingNearbyPlaces = false
            )
        }
    }

    fun selectNearbyGooglePlace(place: GoogleNearbyPlace) {
        geocodeJob?.cancel()
        val origin = _passengerState.value.effectivePickupLatLng
        val destLatLng = place.latLng
        val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, destLatLng) }
        val suggested = distKm?.let {
            mapsRepository.suggestFareMxn(
                it,
                _passengerState.value.selectedMode,
                _passengerState.value.isStudentDiscountActive
            )
        }
        _passengerState.update {
            it.copy(
                destinationText = place.name,
                destinationLatLng = destLatLng,
                destinationMarkerTitle = "Destino: ${place.name}",
                destinationPredictions = emptyList(),
                addressSearchNotice = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                fareOfferText = suggested?.toString() ?: it.fareOfferText,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeErrorMessage = null
            )
        }
        syncStorePassengerState()
        if (origin != null && ViaKaabValidation.isValidLatLng(origin)) {
            refreshPassengerStreetRoute(origin, destLatLng)
        }
    }

    fun selectCommerceOnMap(commerce: LocalCommerce) {
        geocodeJob?.cancel()
        val origin = _passengerState.value.effectivePickupLatLng
        val destLatLng = LatLng(commerce.lat, commerce.lng)
        if (!ViaKaabValidation.isValidLatLng(destLatLng)) return
        val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, destLatLng) }
        val suggested = distKm?.let {
            mapsRepository.suggestFareMxn(
                it,
                _passengerState.value.selectedMode,
                _passengerState.value.isStudentDiscountActive
            )
        }
        _passengerState.update {
            it.copy(
                destinationText = commerce.name,
                destinationLatLng = destLatLng,
                destinationMarkerTitle = "Comercio: ${commerce.name}",
                destinationPredictions = emptyList(),
                addressSearchNotice = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                fareOfferText = suggested?.toString() ?: it.fareOfferText,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeErrorMessage = null,
                toastMessage = "Comercio seleccionado: ${commerce.name}"
            )
        }
        syncStorePassengerState()
        if (origin != null && ViaKaabValidation.isValidLatLng(origin)) {
            refreshPassengerStreetRoute(origin, destLatLng)
        }
    }

    fun onNativeGooglePoiTapped(latLng: LatLng, poiName: String) {
        if (!ViaKaabValidation.isValidLatLng(latLng) || poiName.isBlank()) return
        geocodeJob?.cancel()
        val origin = _passengerState.value.effectivePickupLatLng
        val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, latLng) }
        val suggested = distKm?.let {
            mapsRepository.suggestFareMxn(
                it,
                _passengerState.value.selectedMode,
                _passengerState.value.isStudentDiscountActive
            )
        }
        _passengerState.update {
            it.copy(
                destinationText = poiName,
                destinationLatLng = latLng,
                destinationMarkerTitle = "Destino: $poiName",
                destinationPredictions = emptyList(),
                addressSearchNotice = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                fareOfferText = suggested?.toString() ?: it.fareOfferText,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeErrorMessage = null,
                toastMessage = "Lugar de Google Maps seleccionado: $poiName"
            )
        }
        syncStorePassengerState()
        if (origin != null && ViaKaabValidation.isValidLatLng(origin)) {
            refreshPassengerStreetRoute(origin, latLng)
        }
    }

    fun selectAlternativePassengerRoute(index: Int) {
        val state = _passengerState.value
        val selected = state.routeOptions.getOrNull(index) ?: return
        val origin = state.effectivePickupLatLng ?: return
        val dest = state.destinationLatLng ?: return
        val anchored = anchorRouteEndpoints(selected.points, origin, dest)
        val exactDistKm = (selected.totalDistanceMeters / 1000.0).coerceAtLeast(0.1)
        val updatedSuggested = mapsRepository.suggestFareMxn(exactDistKm, state.selectedMode, state.isStudentDiscountActive)
        _passengerState.update {
            it.copy(
                selectedRouteIndex = index,
                streetRoutePoints = anchored,
                estimatedDistanceKm = exactDistKm,
                suggestedFareMxn = updatedSuggested,
                routeState = RouteState.Ready(selected.copy(points = anchored))
            )
        }
        syncStorePassengerState()
    }

    fun openStreetViewPreview(latLng: LatLng?, label: String) {
        val target = latLng?.takeIf { ViaKaabValidation.isValidLatLng(it) }
            ?: VerifiedLocationCatalog.mapCenterFcp.latLng
        streetViewJob?.cancel()
        _passengerState.update {
            it.copy(
                streetViewDialogOpen = true,
                isLoadingStreetView = true,
                streetViewPreview = null,
                streetViewError = null
            )
        }
        streetViewJob = viewModelScope.launch {
            mapsRepository.checkStreetViewAvailability(target, label)
                .onSuccess { preview ->
                    _passengerState.update {
                        it.copy(
                            isLoadingStreetView = false,
                            streetViewPreview = preview,
                            streetViewError = null
                        )
                    }
                }
                .onFailure { err ->
                    _passengerState.update {
                        it.copy(
                            isLoadingStreetView = false,
                            streetViewPreview = null,
                            streetViewError = err.message ?: "Street View no disponible en esta ubicación."
                        )
                    }
                }
        }
    }

    fun dismissStreetViewPreview() {
        streetViewJob?.cancel()
        _passengerState.update {
            it.copy(
                streetViewDialogOpen = false,
                isLoadingStreetView = false,
                streetViewPreview = null,
                streetViewError = null
            )
        }
    }

    fun selectQuickLandmark(landmark: CarrilloLandmark) {
        geocodeJob?.cancel()
        val origin = _passengerState.value.effectivePickupLatLng
        val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, landmark.latLng) }
        val suggested = distKm?.let {
            mapsRepository.suggestFareMxn(
                it,
                _passengerState.value.selectedMode,
                _passengerState.value.isStudentDiscountActive
            )
        }
        _passengerState.update {
            it.copy(
                destinationText = landmark.query,
                destinationLatLng = landmark.latLng,
                destinationMarkerTitle = "Destino: ${landmark.label}",
                destinationPredictions = emptyList(),
                addressSearchNotice = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                fareOfferText = suggested?.toString() ?: it.fareOfferText,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeErrorMessage = null
            )
        }
        syncStorePassengerState()
        if (origin != null && ViaKaabValidation.isValidLatLng(origin)) {
            refreshPassengerStreetRoute(origin, landmark.latLng)
        } else {
            _passengerState.update {
                it.copy(
                    originValidationError = "Activa tu GPS o elige un origen verificado para calcular la ruta."
                )
            }
        }
    }

    fun updateSeats(value: String) {
        _passengerState.update { it.copy(seatsText = value) }
    }

    fun updatePackageDetails(value: String) {
        _passengerState.update { it.copy(packageDetailsText = value) }
    }

    fun updateRecipient(value: String) {
        _passengerState.update { it.copy(recipientText = value) }
    }

    fun updateFareOffer(value: String) {
        val sanitized = value.filter { it.isDigit() }.take(5)
        _passengerState.update { it.copy(fareOfferText = sanitized) }
    }

    fun retryPassengerRoute() {
        val state = _passengerState.value
        val origin = state.effectivePickupLatLng
        val dest = state.destinationLatLng
        if (origin != null && dest != null) {
            refreshPassengerStreetRoute(origin, dest)
        }
    }

    fun onUserLocationUnavailable(permissionDenied: Boolean = false) {
        val reason = if (permissionDenied) {
            "Permiso de ubicación denegado"
        } else {
            "GPS sin señal en este momento"
        }
        _passengerState.update { state ->
            val updatedLocationState = if (!state.isUsingRealTimeLocation && state.customPickupLatLng != null) {
                state.locationState
            } else {
                LocationState.Unavailable(reason = reason, permissionDenied = permissionDenied)
            }
            state.copy(
                hasGpsFix = false,
                gpsAccuracyMeters = null,
                lastGpsUpdatedLabel = reason,
                locationState = updatedLocationState
            )
        }
        syncStorePassengerState()
    }

    fun onUserLocationResolved(lat: Double, lng: Double, accuracyMeters: Float? = null) {
        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) return
        val latLng = LatLng(lat, lng)
        val safeAccuracy = (accuracyMeters ?: 12f).coerceAtLeast(1f)
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-MX")).format(Date())
        val updatedTimeLabel = "GPS en vivo · $timeNow (${ViaKaabValidation.formatAccuracyMeters(safeAccuracy)})"
        var destToRefresh: LatLng? = null
        _passengerState.update { state ->
            val origin = if (!state.isUsingRealTimeLocation && state.customPickupLatLng != null) {
                state.customPickupLatLng
            } else {
                latLng
            }
            val dist = state.destinationLatLng?.let { mapsRepository.calculateDistanceKm(origin, it) }
            if (state.isUsingRealTimeLocation && state.destinationLatLng != null) {
                val prevOrigin = lastPassengerRouteOrigin
                if (prevOrigin == null ||
                    mapsRepository.calculateDistanceMeters(prevOrigin, latLng) > 25.0 ||
                    state.streetRoutePoints.isEmpty()
                ) {
                    destToRefresh = state.destinationLatLng
                }
            }
            val updatedLive = state.activeLiveTrip?.let { trip ->
                val remainingKm = mapsRepository.calculateDistanceKm(
                    latLng,
                    LatLng(trip.destLat, trip.destLng)
                )
                val eta = (remainingKm * 2.5).roundToInt().coerceAtLeast(1)
                when {
                    trip.phase == LiveTripPhase.SEARCHING &&
                        state.isUsingRealTimeLocation &&
                        trip.mode != ServiceMode.DELIVERY ->
                        trip.copy(pickupLat = lat, pickupLng = lng)
                    trip.phase == LiveTripPhase.IN_PROGRESS && trip.mode != ServiceMode.DELIVERY ->
                        trip.copy(driverLat = lat, driverLng = lng, etaMinutes = eta)
                    else -> trip
                }
            }
            val nextLocationState = if (state.isUsingRealTimeLocation) {
                LocationState.LiveGps(
                    latLng = latLng,
                    accuracyMeters = safeAccuracy,
                    label = state.pickupText.removePrefix("En vivo: ").ifBlank { "Ubicación GPS" },
                    updatedLabel = updatedTimeLabel
                )
            } else {
                state.locationState
            }
            state.copy(
                userLatLng = latLng,
                hasGpsFix = true,
                gpsAccuracyMeters = safeAccuracy,
                lastGpsUpdatedLabel = updatedTimeLabel,
                locationState = nextLocationState,
                originValidationError = if (state.isUsingRealTimeLocation) null else state.originValidationError,
                estimatedDistanceKm = dist,
                suggestedFareMxn = dist?.let { mapsRepository.suggestFareMxn(it, state.selectedMode, state.isStudentDiscountActive) },
                fareOfferText = if (state.fareOfferText.isBlank() && dist != null) {
                    mapsRepository.suggestFareMxn(dist, state.selectedMode, state.isStudentDiscountActive).toString()
                } else {
                    state.fareOfferText
                },
                activeLiveTrip = updatedLive
            )
        }
        syncStorePassengerState()
        destToRefresh?.let { dest ->
            refreshPassengerStreetRoute(latLng, dest)
        }
        refreshOnlineUnits()
        if (_passengerState.value.isUsingRealTimeLocation) {
            viewModelScope.launch {
                val address = mapsRepository.reverseGeocode(lat, lng)
                _passengerState.update { state ->
                    if (state.isUsingRealTimeLocation) {
                        state.copy(
                            pickupText = "En vivo: $address",
                            locationState = LocationState.LiveGps(
                                latLng = latLng,
                                accuracyMeters = state.gpsAccuracyMeters ?: safeAccuracy,
                                label = address,
                                updatedLabel = state.lastGpsUpdatedLabel
                            )
                        )
                    } else {
                        state
                    }
                }
                syncStorePassengerState()
            }
        }
    }

    fun onDriverLocationUnavailable(permissionDenied: Boolean = false) {
        val reason = if (permissionDenied) {
            "Permiso de ubicación requerido para operar"
        } else {
            "Esperando señal GPS del conductor..."
        }
        _driverState.update {
            it.copy(
                hasDriverGpsFix = false,
                driverAccuracyMeters = null,
                driverLocationState = LocationState.Unavailable(reason, permissionDenied)
            )
        }
        syncStoreDriverState()
    }

    fun onDriverLocationResolved(
        lat: Double,
        lng: Double,
        gpsBearing: Float? = null,
        accuracyMeters: Float? = null
    ) {
        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) return
        val newLatLng = LatLng(lat, lng)
        val safeAccuracy = (accuracyMeters ?: 12f).coerceAtLeast(1f)
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-MX")).format(Date())
        val driverLocState = LocationState.LiveGps(
            latLng = newLatLng,
            accuracyMeters = safeAccuracy,
            label = "Unidad en servicio",
            updatedLabel = "GPS · $timeNow (${ViaKaabValidation.formatAccuracyMeters(safeAccuracy)})"
        )
        var shouldRecalculate = false
        var recalcTarget: LatLng? = null

        _driverState.update { dState ->
            val prev = dState.driverLatLng
            val computedBearing = when {
                gpsBearing != null && gpsBearing >= 0f -> gpsBearing
                prev != null && mapsRepository.calculateDistanceKm(prev, newLatLng) > 0.002 ->
                    computeGeoBearing(prev, newLatLng)
                else -> dState.driverHeadingDegrees
            }

            val role = sessionRepository.session.value.role
            val activeReq = dState.activeRequestFor(role)
            val updatedQueue = recomputeQueueDistances(dState.requestQueue, newLatLng)

            if (activeReq != null && (dState.tripStage == DriverTripStage.HEADING_TO_PICKUP ||
                dState.tripStage == DriverTripStage.TRIP_IN_PROGRESS)
            ) {
                val target = if (dState.tripStage == DriverTripStage.HEADING_TO_PICKUP) {
                    LatLng(activeReq.startLat, activeReq.startLng)
                } else {
                    LatLng(activeReq.endLat, activeReq.endLng)
                }
                recalcTarget = target
                val route = dState.activeStreetRoute
                val nowMs = System.currentTimeMillis()

                if (route == null || route.points.isEmpty()) {
                    shouldRecalculate = true
                    dState.copy(
                        driverLatLng = newLatLng,
                        driverAccuracyMeters = safeAccuracy,
                        driverHeadingDegrees = computedBearing,
                        hasDriverGpsFix = true,
                        driverLocationState = driverLocState,
                        requestQueue = updatedQueue
                    )
                } else {
                    val offRouteMeters = mapsRepository.distancePointToRouteMeters(newLatLng, route.points)
                    if (offRouteMeters > 35.0 && (nowMs - dState.lastRouteFetchTimeMs) >= 4500L) {
                        shouldRecalculate = true
                        dState.copy(
                            driverLatLng = newLatLng,
                            driverAccuracyMeters = safeAccuracy,
                            driverHeadingDegrees = computedBearing,
                            hasDriverGpsFix = true,
                            driverLocationState = driverLocState,
                            requestQueue = updatedQueue,
                            isRecalculatingRoute = true,
                            toastMessage = "Cambio de calle detectado · Recalculando ruta"
                        )
                    } else {
                        val progressed = updateRouteProgressForDriver(dState, route, newLatLng, target)
                        progressed.copy(
                            driverLatLng = newLatLng,
                            driverAccuracyMeters = safeAccuracy,
                            driverHeadingDegrees = computedBearing,
                            hasDriverGpsFix = true,
                            driverLocationState = driverLocState,
                            requestQueue = updatedQueue
                        )
                    }
                }
            } else {
                dState.copy(
                    driverLatLng = newLatLng,
                    driverAccuracyMeters = safeAccuracy,
                    driverHeadingDegrees = computedBearing,
                    hasDriverGpsFix = true,
                    driverLocationState = driverLocState,
                    requestQueue = updatedQueue
                )
            }
        }
        syncStoreDriverState()

        if (shouldRecalculate && recalcTarget != null) {
            fetchDriverStreetRoute(origin = newLatLng, destination = recalcTarget!!, isRecalculation = true)
        }

        val nowMs = System.currentTimeMillis()
        if (nowMs - lastDistanceMatrixTimeMs > 25_000L && _driverState.value.tripStage == DriverTripStage.OFFER_AVAILABLE) {
            lastDistanceMatrixTimeMs = nowMs
            refreshQueueWithGoogleDistanceMatrix(newLatLng)
        }

        _passengerState.update { pState ->
            val trip = pState.activeLiveTrip
            if (trip != null && (trip.phase == LiveTripPhase.DRIVER_ARRIVING || trip.phase == LiveTripPhase.IN_PROGRESS)) {
                val remainingTarget = if (trip.phase == LiveTripPhase.DRIVER_ARRIVING) {
                    LatLng(trip.pickupLat, trip.pickupLng)
                } else {
                    LatLng(trip.destLat, trip.destLng)
                }
                val km = mapsRepository.calculateDistanceKm(newLatLng, remainingTarget)
                val eta = (km * 2.5).roundToInt().coerceAtLeast(1)
                pState.copy(
                    activeLiveTrip = trip.copy(
                        driverLat = lat,
                        driverLng = lng,
                        etaMinutes = eta
                    )
                )
            } else {
                pState
            }
        }
        refreshOnlineUnits()
    }

    private fun refreshQueueWithGoogleDistanceMatrix(driverPos: LatLng) {
        val currentQueue = _driverState.value.requestQueue
        if (currentQueue.isEmpty()) return
        viewModelScope.launch {
            val pickupTargets = currentQueue.map { LatLng(it.startLat, it.startLng) }
            val matrix = mapsRepository.fetchDrivingEtaMatrix(driverPos, pickupTargets)
            if (matrix.isNotEmpty()) {
                _driverState.update { dState ->
                    val updated = dState.requestQueue.mapIndexed { idx, req ->
                        val entry = matrix[idx] ?: return@mapIndexed req
                        val pickupKm = entry.first / 1000.0
                        val pickupMin = (entry.second / 60.0).roundToInt().coerceAtLeast(1)
                        val tripKm = mapsRepository.calculateDistanceKm(
                            LatLng(req.startLat, req.startLng),
                            LatLng(req.endLat, req.endLng)
                        )
                        req.copy(
                            distanceKm = "${ViaKaabValidation.formatDistanceKm(pickupKm)} (~$pickupMin min) · ${ViaKaabValidation.formatDistanceKm(tripKm)}"
                        )
                    }
                    dState.copy(requestQueue = updated)
                }
                syncStoreDriverState()
            }
        }
    }

    private fun computeGeoBearing(from: LatLng, to: LatLng): Float {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val dLng = Math.toRadians(to.longitude - from.longitude)
        val y = sin(dLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
        return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
    }

    private fun refreshOnlineUnits() {
        val currentSession = sessionRepository.session.value
        val vehicle = sessionRepository.vehicleInfo.value
        val dState = _driverState.value
        val pState = _passengerState.value

        val units = mutableListOf<OnlineMapUnit>()

        // Only emit the local operator unit if their active role is Driver/Delivery/Both AND they are Online AND have a real GPS fix
        val activeDriverPos = dState.driverLatLng ?: if (pState.hasGpsFix) pState.userLatLng else null
        if (currentSession.role.isDriverRole && dState.isOnline && activeDriverPos != null) {
            val isMoto = currentSession.role == UserRole.DELIVERY ||
                vehicle.vehicleType.contains("moto", ignoreCase = true) ||
                vehicle.vehicleType.contains("bici", ignoreCase = true)
            units.add(
                OnlineMapUnit(
                    id = "self_online_unit",
                    label = currentSession.effectiveDisplayName,
                    vehicleType = if (isMoto) MapVehicleType.MOTO else MapVehicleType.CAR,
                    role = currentSession.role,
                    lat = activeDriverPos.latitude,
                    lng = activeDriverPos.longitude,
                    headingDegrees = dState.driverHeadingDegrees,
                    isPrimary = true
                )
            )
        }

        // Only emit assigned active trip unit when a real driver has accepted the trip
        val liveTrip = pState.activeLiveTrip
        if (liveTrip != null &&
            (liveTrip.phase == LiveTripPhase.DRIVER_ARRIVING || liveTrip.phase == LiveTripPhase.IN_PROGRESS) &&
            units.none { it.isPrimary }
        ) {
            val isDeliveryTrip = liveTrip.mode == ServiceMode.DELIVERY
            units.add(
                OnlineMapUnit(
                    id = "assigned_${liveTrip.id}",
                    label = liveTrip.driverName,
                    vehicleType = if (isDeliveryTrip) MapVehicleType.MOTO else MapVehicleType.CAR,
                    role = if (isDeliveryTrip) UserRole.DELIVERY else UserRole.DRIVER,
                    lat = liveTrip.driverLat,
                    lng = liveTrip.driverLng,
                    headingDegrees = dState.driverHeadingDegrees,
                    isPrimary = true
                )
            )
        }

        _onlineUnits.value = units
    }

    fun onMapTapped(latLng: LatLng) {
        if (!ViaKaabValidation.isValidLatLng(latLng)) return
        geocodeJob?.cancel()
        val origin = _passengerState.value.effectivePickupLatLng
        val distKm = origin?.let { mapsRepository.calculateDistanceKm(it, latLng) }
        val suggested = distKm?.let {
            mapsRepository.suggestFareMxn(
                it,
                _passengerState.value.selectedMode,
                _passengerState.value.isStudentDiscountActive
            )
        }
        _passengerState.update {
            it.copy(
                destinationLatLng = latLng,
                destinationMarkerTitle = "Punto seleccionado en mapa",
                destinationPredictions = emptyList(),
                addressSearchNotice = null,
                estimatedDistanceKm = distKm,
                suggestedFareMxn = suggested,
                fareOfferText = if (it.fareOfferText.isBlank() && suggested != null) suggested.toString() else it.fareOfferText,
                streetRoutePoints = emptyList(),
                routeOptions = emptyList(),
                selectedRouteIndex = 0,
                routeErrorMessage = null
            )
        }
        syncStorePassengerState()
        if (origin != null && ViaKaabValidation.isValidLatLng(origin)) {
            refreshPassengerStreetRoute(origin, latLng)
        }
        geocodeJob = viewModelScope.launch {
            val address = mapsRepository.reverseGeocode(latLng.latitude, latLng.longitude)
            _passengerState.update { state ->
                if (state.destinationLatLng == latLng) {
                    state.copy(
                        destinationText = address,
                        destinationMarkerTitle = "Destino: $address"
                    )
                } else {
                    state
                }
            }
            syncStorePassengerState()
        }
    }

    private fun generateFourDigitPin(): String =
        Random.nextInt(1000, 10000).toString()

    fun publishTripOffer() {
        val state = _passengerState.value
        val originLatLng = state.effectivePickupLatLng
        val destLatLng = state.destinationLatLng
        val validationError = ViaKaabValidation.validateOriginAndDestination(
            originLatLng = originLatLng,
            originLabel = state.pickupText.ifBlank { if (state.hasGpsFix) "GPS en vivo" else "" },
            destinationLatLng = destLatLng,
            destinationLabel = state.destinationText
        )
        if (validationError != null) {
            _passengerState.update { it.copy(toastMessage = validationError) }
            return
        }
        val minFare = ViaKaabValidation.minFareMxnFor(state.selectedMode, state.isStudentDiscountActive)
        val fareCheck = ViaKaabValidation.validateFareOffer(state.fareOfferText, minFareMxn = minFare)
        val parsedFare = when (fareCheck) {
            is ValidationResult.Valid -> fareCheck.value
            is ValidationResult.Invalid -> {
                _passengerState.update { it.copy(toastMessage = fareCheck.errorMessage) }
                return
            }
        }
        val safeOrigin = originLatLng!!
        val safeDest = destLatLng!!
        val originName = state.pickupText.ifBlank { "Ubicación GPS verificada" }

        sessionRepository.addTripRequest(
            origin = originName,
            destination = state.destinationText,
            fareMxn = parsedFare.toString(),
            mode = state.selectedMode
        )

        val passengerName = sessionRepository.session.value.effectiveDisplayName
        val distKmValue = state.estimatedDistanceKm
            ?: mapsRepository.calculateDistanceKm(safeOrigin, safeDest)
        val distLabel = "${"%.1f".format(distKmValue)} km"
        val tripId = "req_${System.currentTimeMillis()}"
        val isDelivery = state.selectedMode == ServiceMode.DELIVERY
        val pickupPin = if (isDelivery) generateFourDigitPin() else ""
        val deliveryPin = if (isDelivery) generateFourDigitPin() else ""

        val reqCategory = if (isDelivery) {
            DriverRequestCategory.PARCEL_DELIVERY
        } else {
            DriverRequestCategory.PASSENGER_RIDE
        }
        val studentNote = if (state.isStudentDiscountActive && !isDelivery) {
            val campus = state.studentSchoolName.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
            "Descuento Estudiante -20%$campus"
        } else {
            ""
        }
        val combinedNote = listOf(studentNote, state.assistanceNote).filter { it.isNotBlank() }.joinToString(" · ")
        val serviceLabel = if (state.selectedMode.subtitle.isNotBlank() && !isDelivery) {
            "${state.selectedMode.label} (${state.selectedMode.subtitle})"
        } else {
            state.selectedMode.label
        }
        val newDriverRequest = DriverRideRequest(
            id = tripId,
            origin = originName,
            destination = state.destinationText,
            fareMxn = parsedFare,
            passengerName = passengerName,
            distanceKm = distLabel,
            startLat = safeOrigin.latitude,
            startLng = safeOrigin.longitude,
            endLat = safeDest.latitude,
            endLng = safeDest.longitude,
            serviceTypeLabel = serviceLabel,
            requestCategory = reqCategory,
            orderDetails = if (isDelivery) {
                state.packageDetailsText.ifBlank { "Envío solicitado desde mapa" }
            } else {
                combinedNote
            },
            passengerRatingLabel = "★ ${sessionRepository.passengerRating.value.displayLabel}",
            pickupCode = pickupPin,
            deliveryCode = deliveryPin
        )

        val liveTrip = ActiveLiveTrip(
            id = tripId,
            origin = originName,
            destination = state.destinationText,
            pickupLat = safeOrigin.latitude,
            pickupLng = safeOrigin.longitude,
            destLat = safeDest.latitude,
            destLng = safeDest.longitude,
            fareMxn = parsedFare,
            mode = state.selectedMode,
            driverName = "Buscando conductor",
            vehicleSummary = "Unidades en Felipe Carrillo Puerto",
            phase = LiveTripPhase.SEARCHING,
            driverLat = safeOrigin.latitude,
            driverLng = safeOrigin.longitude,
            etaMinutes = (distKmValue * 2.5).roundToInt().coerceAtLeast(2),
            pickupCode = pickupPin,
            deliveryCode = deliveryPin
        )

        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-MX")).format(Date())
        _driverState.update { dState ->
            dState.copy(
                requestQueue = listOf(newDriverRequest) + dState.requestQueue,
                selectedRequestId = newDriverRequest.id,
                currentRequestIndex = 0,
                tripStage = DriverTripStage.OFFER_AVAILABLE,
                pickupCodeVerified = false,
                deliveryCodeVerified = false,
                activeStreetRoute = null,
                displayedRoutePoints = emptyList(),
                autoCycleSecondsLeft = dState.autoCycleTotalSeconds,
                feedLastUpdatedLabel = "Nueva solicitud · $timeNow"
            )
        }
        refreshDriverPreviewRoute()

        _passengerState.update {
            it.copy(
                activeLiveTrip = liveTrip,
                isLiveTripPanelExpanded = true,
                toastMessage = "¡Oferta publicada! Sigue tu viaje en tiempo real."
            )
        }
        refreshPassengerStreetRoute(safeOrigin, safeDest)
    }

    fun publishStoreDeliveryOrder(
        commerce: LocalCommerce,
        cartItems: List<CartItem>,
        deliveryAddress: String,
        orderNotes: String
    ) {
        if (cartItems.isEmpty()) return
        val itemsSubtotal = cartItems.sumOf { it.lineTotalMxn }
        val totalMxn = itemsSubtotal + commerce.deliveryFeeMxn
        val itemsSummary = cartItems.joinToString(", ") { "${it.quantity}x ${it.product.name}" }
        val cleanDest = deliveryAddress.trim()
        if (cleanDest.isEmpty()) {
            _passengerState.update {
                it.copy(toastMessage = "Ingresa una dirección exacta de entrega")
            }
            return
        }
        val storeOrigin = "${commerce.name} (${commerce.neighborhood})"
        val noteSuffix = orderNotes.trim().takeIf { it.isNotEmpty() }?.let { " · Nota: $it" }.orEmpty()

        val pSnapshot = _passengerState.value
        val currentGpsLabel = pSnapshot.pickupText.removePrefix("En vivo: ").trim()
        val isUsingLiveGpsAddress = pSnapshot.hasGpsFix &&
            pSnapshot.userLatLng != null &&
            cleanDest.equals(currentGpsLabel, ignoreCase = true)

        val catalogMatch = VerifiedLocationCatalog.findBestMatch(cleanDest)
        val immediateDestLatLng = when {
            isUsingLiveGpsAddress -> pSnapshot.userLatLng
            catalogMatch != null -> catalogMatch.latLng
            else -> null
        }

        if (immediateDestLatLng != null) {
            finalizeStoreDeliveryOrder(
                commerce = commerce,
                itemsSummary = itemsSummary,
                totalMxn = totalMxn,
                cleanDest = cleanDest,
                storeOrigin = storeOrigin,
                noteSuffix = noteSuffix,
                destLatLng = immediateDestLatLng
            )
        } else {
            viewModelScope.launch {
                val geocodeRes = mapsRepository.geocodeAddress(cleanDest)
                geocodeRes.onSuccess { geocoded ->
                    val resolved = LatLng(geocoded.lat, geocoded.lng)
                    finalizeStoreDeliveryOrder(
                        commerce = commerce,
                        itemsSummary = itemsSummary,
                        totalMxn = totalMxn,
                        cleanDest = geocoded.formattedAddress,
                        storeOrigin = storeOrigin,
                        noteSuffix = noteSuffix,
                        destLatLng = resolved
                    )
                }.onFailure { err ->
                    _passengerState.update {
                        it.copy(
                            toastMessage = err.message
                                ?: "No pudimos ubicar la dirección de entrega. Selecciona un punto conocido en Felipe Carrillo Puerto."
                        )
                    }
                }
            }
        }
    }

    private fun finalizeStoreDeliveryOrder(
        commerce: LocalCommerce,
        itemsSummary: String,
        totalMxn: Int,
        cleanDest: String,
        storeOrigin: String,
        noteSuffix: String,
        destLatLng: LatLng
    ) {
        sessionRepository.addTripRequest(
            origin = storeOrigin,
            destination = "$cleanDest · $itemsSummary",
            fareMxn = "$totalMxn",
            mode = ServiceMode.DELIVERY
        )

        val storeLatLng = LatLng(commerce.lat, commerce.lng)
        val distKmValue = mapsRepository.calculateDistanceKm(storeLatLng, destLatLng)
            .coerceAtLeast(0.4)
        val distLabel = "${"%.1f".format(distKmValue)} km"
        val tripId = "eats_${System.currentTimeMillis()}"
        val passengerName = sessionRepository.session.value.effectiveDisplayName

        val reqCat = when (commerce.category) {
            EatsCategory.FARMACIA -> DriverRequestCategory.PHARMACY_ORDER
            EatsCategory.SUPER -> DriverRequestCategory.SUPERMARKET_ORDER
            else -> DriverRequestCategory.FOOD_ORDER
        }
        val pickupPin = generateFourDigitPin()
        val deliveryPin = generateFourDigitPin()

        val driverRequest = DriverRideRequest(
            id = tripId,
            origin = storeOrigin,
            destination = cleanDest,
            fareMxn = commerce.deliveryFeeMxn,
            passengerName = passengerName,
            distanceKm = distLabel,
            startLat = commerce.lat,
            startLng = commerce.lng,
            endLat = destLatLng.latitude,
            endLng = destLatLng.longitude,
            serviceTypeLabel = "${commerce.category.label} · ViaKaab Eats",
            requestCategory = reqCat,
            orderDetails = "$itemsSummary$noteSuffix",
            passengerRatingLabel = "★ ${sessionRepository.passengerRating.value.displayLabel}",
            pickupCode = pickupPin,
            deliveryCode = deliveryPin
        )

        val liveTrip = ActiveLiveTrip(
            id = tripId,
            origin = storeOrigin,
            destination = cleanDest,
            pickupLat = commerce.lat,
            pickupLng = commerce.lng,
            destLat = destLatLng.latitude,
            destLng = destLatLng.longitude,
            fareMxn = totalMxn,
            mode = ServiceMode.DELIVERY,
            driverName = "Buscando repartidor",
            vehicleSummary = "Moto / Unidad ViaKaab Eats · $itemsSummary",
            phase = LiveTripPhase.SEARCHING,
            driverLat = commerce.lat,
            driverLng = commerce.lng,
            etaMinutes = (distKmValue * 3.0).roundToInt().coerceIn(8, 30),
            pickupCode = pickupPin,
            deliveryCode = deliveryPin
        )

        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-MX")).format(Date())
        _driverState.update { dState ->
            dState.copy(
                requestQueue = listOf(driverRequest) + dState.requestQueue,
                selectedRequestId = driverRequest.id,
                currentRequestIndex = 0,
                tripStage = DriverTripStage.OFFER_AVAILABLE,
                pickupCodeVerified = false,
                deliveryCodeVerified = false,
                activeStreetRoute = null,
                displayedRoutePoints = emptyList(),
                autoCycleSecondsLeft = dState.autoCycleTotalSeconds,
                feedLastUpdatedLabel = "Nuevo pedido · $timeNow"
            )
        }
        refreshDriverPreviewRoute()

        _passengerState.update {
            it.copy(
                selectedMode = ServiceMode.DELIVERY,
                isUsingRealTimeLocation = false,
                customPickupLatLng = storeLatLng,
                pickupText = storeOrigin,
                locationState = LocationState.SelectedReference(
                    locationId = null,
                    latLng = storeLatLng,
                    label = storeOrigin
                ),
                destinationText = cleanDest,
                destinationLatLng = destLatLng,
                destinationMarkerTitle = "Entrega: $cleanDest",
                estimatedDistanceKm = distKmValue,
                packageDetailsText = "$itemsSummary$noteSuffix",
                fareOfferText = totalMxn.toString(),
                assistanceNote = "Pedido ${commerce.name}: $itemsSummary",
                activeLiveTrip = liveTrip,
                isLiveTripPanelExpanded = true,
                toastMessage = "¡Pedido enviado a ${commerce.name}! Tu código de entrega es $deliveryPin"
            )
        }
        syncStorePassengerState()
        refreshPassengerStreetRoute(storeLatLng, destLatLng)
    }

    fun setLiveTripPanelExpanded(expanded: Boolean) {
        _passengerState.update { it.copy(isLiveTripPanelExpanded = expanded) }
    }

    fun closeLiveTrip() {
        val liveGps = _passengerState.value.userLatLng
        val hasFix = _passengerState.value.hasGpsFix && liveGps != null
        _passengerState.update {
            it.copy(
                activeLiveTrip = null,
                isLiveTripPanelExpanded = false,
                isUsingRealTimeLocation = true,
                customPickupLatLng = null,
                pickupText = if (hasFix) it.pickupText else "",
                locationState = if (hasFix && liveGps != null) {
                    LocationState.LiveGps(
                        latLng = liveGps,
                        accuracyMeters = it.gpsAccuracyMeters ?: 12f,
                        label = "GPS en vivo",
                        updatedLabel = it.lastGpsUpdatedLabel
                    )
                } else {
                    LocationState.Unavailable("Esperando señal GPS...")
                },
                destinationText = "",
                fareOfferText = "",
                packageDetailsText = "",
                recipientText = "",
                seatsText = "",
                assistanceNote = "",
                destinationLatLng = null,
                destinationMarkerTitle = "",
                estimatedDistanceKm = null,
                suggestedFareMxn = null,
                streetRoutePoints = emptyList(),
                routeState = RouteState.Idle,
                routeErrorMessage = null,
                toastMessage = "Seguimiento finalizado. Listo para un nuevo viaje."
            )
        }
        syncStorePassengerState()
        refreshOnlineUnits()
    }

    fun saveSupportPhone(phone: String) {
        sessionRepository.saveSupportPhone(phone)
        _passengerState.update {
            it.copy(toastMessage = "Teléfono de soporte ViaKaab guardado: ${phone.trim()}")
        }
    }

    fun saveTrustedContactPhone(phone: String) {
        sessionRepository.saveTrustedContactPhone(phone)
        _passengerState.update {
            it.copy(toastMessage = "Contacto de confianza guardado")
        }
    }

    fun buildWhatsAppShareMessage(): String {
        val state = _passengerState.value
        val userName = sessionRepository.session.value.effectiveDisplayName
        val pos = state.userLatLng ?: state.effectivePickupLatLng
        val mapsLink = if (pos != null && ViaKaabValidation.isValidLatLng(pos)) {
            "https://maps.google.com/?q=${"%.6f".format(pos.latitude)},${"%.6f".format(pos.longitude)}"
        } else {
            "Ubicación GPS pendiente de fijación"
        }
        val live = state.activeLiveTrip
        return buildString {
            append("🛡️ *ViaKaab · Ubicación y Recorrido en Tiempo Real*\n")
            append("Pasajero: $userName\n")
            if (live != null) {
                append("Estado: ${live.phase.label}\n")
                append("Origen: ${live.origin}\n")
                append("Destino: ${live.destination}\n")
                append("Tarifa: $${live.fareMxn} MXN (${live.mode.label})\n")
            } else {
                append("Origen: ${state.pickupText.ifBlank { "Sin definir" }}\n")
                if (state.destinationText.isNotBlank()) {
                    append("Destino: ${state.destinationText}\n")
                }
                if (state.fareOfferText.isNotBlank()) {
                    append("Tarifa ofertada: $${state.fareOfferText} MXN\n")
                }
            }
            append("📍 Ubicación actual en vivo:\n$mapsLink")
        }
    }

    fun clearPassengerToast() {
        _passengerState.update { it.copy(toastMessage = null) }
    }

    fun toggleDriverOnline(isOnline: Boolean) {
        val msg = if (isOnline) {
            "Estás en línea recibiendo solicitudes cerca de ti"
        } else {
            "Modo fuera de servicio"
        }
        _driverState.update { it.copy(isOnline = isOnline, toastMessage = msg) }
        refreshOnlineUnits()
    }

    fun setDriverAutoRefreshPaused(paused: Boolean) {
        _driverState.update { it.copy(isAutoRefreshPaused = paused) }
    }

    fun refreshDriverFeedNow() {
        val role = sessionRepository.session.value.role
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-MX")).format(Date())
        _driverState.update { state ->
            val visible = state.visibleRequestsFor(role)
            if (visible.isEmpty()) {
                return@update state.copy(
                    selectedRequestId = "",
                    currentRequestIndex = 0,
                    previewRoutePoints = emptyList(),
                    driverRouteErrorMessage = null,
                    autoCycleSecondsLeft = state.autoCycleTotalSeconds,
                    feedLastUpdatedLabel = "Actualizado · $timeNow"
                )
            }
            val activeId = state.activeRequestFor(role)?.id
            val currentIdx = visible.indexOfFirst { it.id == activeId }
                .coerceAtLeast(0)
            val nextIdx = (currentIdx + 1) % visible.size
            val nextReq = visible[nextIdx]
            state.copy(
                requestQueue = recomputeQueueDistances(state.requestQueue, state.driverLatLng),
                selectedRequestId = nextReq.id,
                currentRequestIndex = nextIdx,
                autoCycleSecondsLeft = state.autoCycleTotalSeconds,
                feedLastUpdatedLabel = "Actualizado · $timeNow"
            )
        }
        refreshDriverPreviewRoute()
    }

    private fun tickDriverAutoFeed() {
        val role = sessionRepository.session.value.role
        val current = _driverState.value
        val hasOpenModal = appStore.state.value.activeModal != null
        val visible = current.visibleRequestsFor(role)
        if (!role.isDriverRole ||
            !current.isOnline ||
            current.tripStage != DriverTripStage.OFFER_AVAILABLE ||
            current.isAutoRefreshPaused ||
            hasOpenModal ||
            visible.size <= 1
        ) {
            return
        }
        val nextSec = current.autoCycleSecondsLeft - 1
        if (nextSec > 0) {
            _driverState.update { it.copy(autoCycleSecondsLeft = nextSec) }
        } else {
            refreshDriverFeedNow()
        }
    }

    private fun recomputeQueueDistances(
        queue: List<DriverRideRequest>,
        driverPos: LatLng?
    ): List<DriverRideRequest> {
        return queue.map { req ->
            val tripKm = mapsRepository.calculateDistanceKm(
                LatLng(req.startLat, req.startLng),
                LatLng(req.endLat, req.endLng)
            )
            val label = if (driverPos != null) {
                val pickupKm = mapsRepository.calculateDistanceKm(
                    driverPos,
                    LatLng(req.startLat, req.startLng)
                )
                if (pickupKm <= 50.0) {
                    "${"%.1f".format(pickupKm)} km de ti · ${"%.1f".format(tripKm)} km"
                } else {
                    "${"%.1f".format(tripKm)} km"
                }
            } else {
                "${"%.1f".format(tripKm)} km"
            }
            req.copy(distanceKm = label)
        }
    }

    fun setDriverFeedFilter(filter: DriverFeedFilter) {
        _driverState.update {
            it.copy(
                selectedFeedFilter = filter,
                selectedRequestId = "",
                currentRequestIndex = 0,
                autoCycleSecondsLeft = it.autoCycleTotalSeconds
            )
        }
        refreshDriverPreviewRoute()
    }

    fun selectDriverRequest(requestId: String) {
        _driverState.update {
            it.copy(
                selectedRequestId = requestId,
                tripStage = DriverTripStage.OFFER_AVAILABLE,
                pickupCodeVerified = false,
                deliveryCodeVerified = false,
                autoCycleSecondsLeft = it.autoCycleTotalSeconds
            )
        }
        refreshDriverPreviewRoute()
    }

    fun sendCounterOffer(amount: String) {
        val parsed = amount.toIntOrNull() ?: return
        val role = sessionRepository.session.value.role
        _driverState.update { state ->
            val targetId = state.activeRequestFor(role)?.id ?: return@update state
            val updatedQueue = state.requestQueue.map { req ->
                if (req.id == targetId) req.copy(fareMxn = parsed) else req
            }
            state.copy(
                requestQueue = updatedQueue,
                toastMessage = "Contraoferta de $$parsed MXN enviada al cliente"
            )
        }
    }

    fun skipDriverRequest() {
        val role = sessionRepository.session.value.role
        _driverState.update { state ->
            val visible = state.visibleRequestsFor(role)
            if (visible.isEmpty()) {
                return@update state.copy(
                    selectedRequestId = "",
                    currentRequestIndex = 0,
                    previewRoutePoints = emptyList()
                )
            }
            val activeId = state.activeRequestFor(role)?.id
            val currentIdx = visible.indexOfFirst { it.id == activeId }
                .coerceAtLeast(0)
            val nextIdx = (currentIdx + 1) % visible.size
            val nextReq = visible[nextIdx]
            state.copy(
                selectedRequestId = nextReq.id,
                currentRequestIndex = nextIdx,
                tripStage = DriverTripStage.OFFER_AVAILABLE,
                pickupCodeVerified = false,
                deliveryCodeVerified = false,
                toastMessage = "Mostrando siguiente solicitud disponible"
            )
        }
        refreshDriverPreviewRoute()
    }

    fun startDriverRoute() {
        val role = sessionRepository.session.value.role
        val req = _driverState.value.activeRequestFor(role) ?: return
        val driverDisplay = sessionRepository.session.value.effectiveDisplayName
        val vehicle = sessionRepository.vehicleInfo.value
        val vehicleLabel = if (vehicle.isRegistered) {
            "${vehicle.brand} ${vehicle.model} · ${vehicle.plate}"
        } else {
            "Unidad ViaKaab verificada"
        }
        val pickupPos = LatLng(req.startLat, req.startLng)
        val currentDriverPos = _driverState.value.driverLatLng
        val routeOrigin = if (currentDriverPos != null &&
            mapsRepository.calculateDistanceMeters(currentDriverPos, pickupPos) > 25.0
        ) {
            currentDriverPos
        } else {
            // If driver GPS isn't locked or is already on top of pickup, show route from pickup or nearby GPS
            currentDriverPos ?: pickupPos
        }
        val routeTarget = pickupPos

        _driverState.update {
            it.copy(
                selectedRequestId = req.id,
                tripStage = DriverTripStage.HEADING_TO_PICKUP,
                pickupCodeVerified = false,
                deliveryCodeVerified = false,
                activeStreetRoute = null,
                displayedRoutePoints = emptyList(),
                nextInstructionText = if (req.isDeliveryOrCommerce) {
                    "Dirígete a ${req.origin}"
                } else {
                    "Dirígete al punto de recogida del pasajero"
                },
                nextTurnDistanceLabel = "...",
                nextTurnManeuver = "straight",
                isRecalculatingRoute = true,
                toastMessage = if (req.isDeliveryOrCommerce) {
                    "En camino a recoger pedido en ${req.origin}"
                } else {
                    "Ruta iniciada hacia el pasajero"
                }
            )
        }
        _passengerState.update { pState ->
            val currentLive = pState.activeLiveTrip
            if (currentLive != null && currentLive.id == req.id) {
                pState.copy(
                    activeLiveTrip = currentLive.copy(
                        phase = LiveTripPhase.DRIVER_ARRIVING,
                        driverName = driverDisplay,
                        vehicleSummary = vehicleLabel,
                        driverLat = _driverState.value.driverLatLng?.latitude ?: req.startLat,
                        driverLng = _driverState.value.driverLatLng?.longitude ?: req.startLng,
                        etaMinutes = 3
                    )
                )
            } else {
                pState
            }
        }
        refreshOnlineUnits()
        fetchDriverStreetRoute(origin = routeOrigin, destination = routeTarget, isRecalculation = false)
        // Also fetch store/pickup -> destination preview route so repartidor/driver always sees delivery target path
        fetchDriverPreviewRoute(LatLng(req.startLat, req.startLng), LatLng(req.endLat, req.endLng))
    }

    fun forceRecalculateDriverRoute() {
        val role = sessionRepository.session.value.role
        val state = _driverState.value
        val req = state.activeRequestFor(role) ?: return
        val target = when (state.tripStage) {
            DriverTripStage.HEADING_TO_PICKUP -> LatLng(req.startLat, req.startLng)
            DriverTripStage.TRIP_IN_PROGRESS -> LatLng(req.endLat, req.endLng)
            DriverTripStage.OFFER_AVAILABLE -> LatLng(req.endLat, req.endLng)
        }
        val origin = state.driverLatLng ?: LatLng(req.startLat, req.startLng)
        _driverState.update { it.copy(isRecalculatingRoute = true) }
        fetchDriverStreetRoute(origin = origin, destination = target, isRecalculation = true)
    }

    fun verifyPickupCodeAndStartDelivery(enteredCode: String): Boolean {
        val role = sessionRepository.session.value.role
        val currentReq = _driverState.value.activeRequestFor(role) ?: return false
        val expected = currentReq.pickupCode.trim()
        if (expected.isNotEmpty() && enteredCode.trim() != expected) {
            return false
        }
        _driverState.update {
            it.copy(
                pickupCodeVerified = true,
                tripStage = DriverTripStage.TRIP_IN_PROGRESS,
                activeStreetRoute = null,
                displayedRoutePoints = emptyList(),
                isRecalculatingRoute = true,
                nextInstructionText = "Ruta hacia entrega: ${currentReq.destination}",
                toastMessage = "Código de comercio verificado · Ruta hacia entrega"
            )
        }
        _passengerState.update { pState ->
            val live = pState.activeLiveTrip
            if (live != null && live.id == currentReq.id) {
                pState.copy(activeLiveTrip = live.copy(phase = LiveTripPhase.IN_PROGRESS))
            } else {
                pState
            }
        }
        val origin = _driverState.value.driverLatLng ?: LatLng(currentReq.startLat, currentReq.startLng)
        val destination = LatLng(currentReq.endLat, currentReq.endLng)
        fetchDriverStreetRoute(origin = origin, destination = destination, isRecalculation = false)
        refreshOnlineUnits()
        return true
    }

    fun verifyDeliveryCodeAndComplete(enteredCode: String): Boolean {
        val role = sessionRepository.session.value.role
        val currentReq = _driverState.value.activeRequestFor(role) ?: return false
        val expected = currentReq.deliveryCode.trim()
        if (expected.isNotEmpty() && enteredCode.trim() != expected) {
            return false
        }
        completeActiveDriverService(currentReq, role)
        return true
    }

    fun advanceDriverTripStage() {
        val role = sessionRepository.session.value.role
        val state = _driverState.value
        val currentReq = state.activeRequestFor(role) ?: return
        when (state.tripStage) {
            DriverTripStage.OFFER_AVAILABLE -> startDriverRoute()
            DriverTripStage.HEADING_TO_PICKUP -> {
                _passengerState.update { pState ->
                    val live = pState.activeLiveTrip
                    if (live != null && live.id == currentReq.id) {
                        pState.copy(activeLiveTrip = live.copy(phase = LiveTripPhase.IN_PROGRESS))
                    } else {
                        pState
                    }
                }
                _driverState.update {
                    it.copy(
                        tripStage = DriverTripStage.TRIP_IN_PROGRESS,
                        activeStreetRoute = null,
                        displayedRoutePoints = emptyList(),
                        isRecalculatingRoute = true,
                        nextInstructionText = "Calculando ruta hacia ${currentReq.destination}...",
                        toastMessage = "¡Pasajero a bordo! Navegando al destino"
                    )
                }
                val origin = _driverState.value.driverLatLng ?: LatLng(currentReq.startLat, currentReq.startLng)
                val dest = LatLng(currentReq.endLat, currentReq.endLng)
                fetchDriverStreetRoute(origin = origin, destination = dest, isRecalculation = false)
                refreshOnlineUnits()
            }
            DriverTripStage.TRIP_IN_PROGRESS -> {
                completeActiveDriverService(currentReq, role)
            }
        }
    }

    private fun completeActiveDriverService(currentReq: DriverRideRequest, role: UserRole) {
        val fare = currentReq.fareMxn
        sessionRepository.creditWallet(fare)
        sessionRepository.addTripRequest(
            origin = currentReq.origin,
            destination = currentReq.destination,
            fareMxn = "$fare",
            mode = if (currentReq.isDeliveryOrCommerce) ServiceMode.DELIVERY else ServiceMode.STANDARD
        )
        _passengerState.update { pState ->
            val live = pState.activeLiveTrip
            if (live != null && live.id == currentReq.id) {
                pState.copy(
                    activeLiveTrip = live.copy(
                        phase = LiveTripPhase.COMPLETED,
                        etaMinutes = 0
                    )
                )
            } else {
                pState
            }
        }
        _driverState.update { state ->
            val remainingQueue = state.requestQueue.filterNot { it.id == currentReq.id }
            val tempState = state.copy(requestQueue = remainingQueue)
            val nextReq = tempState.visibleRequestsFor(role).firstOrNull()
            state.copy(
                requestQueue = remainingQueue,
                tripStage = DriverTripStage.OFFER_AVAILABLE,
                selectedRequestId = nextReq?.id.orEmpty(),
                currentRequestIndex = 0,
                completedTripsToday = state.completedTripsToday + 1,
                earningsTodayMxn = state.earningsTodayMxn + fare,
                activeStreetRoute = null,
                driverRouteState = RouteState.Idle,
                driverRouteErrorMessage = null,
                displayedRoutePoints = emptyList(),
                previewRoutePoints = emptyList(),
                nextInstructionText = "",
                nextTurnDistanceLabel = "",
                remainingRouteDistanceLabel = "",
                remainingRouteEtaMinutes = 0,
                isRecalculatingRoute = false,
                pickupCodeVerified = false,
                deliveryCodeVerified = false,
                pendingPassengerRatingTarget = currentReq,
                toastMessage = "¡Servicio finalizado! +$$fare MXN abonados a tu billetera"
            )
        }
        refreshDriverPreviewRoute()
        refreshOnlineUnits()
        syncStoreDriverState()
    }

    private fun refreshDriverPreviewRoute() {
        val role = sessionRepository.session.value.role
        val req = _driverState.value.activeRequestFor(role)
        if (req == null) {
            _driverState.update {
                it.copy(
                    previewRoutePoints = emptyList(),
                    driverRouteErrorMessage = null
                )
            }
            return
        }
        fetchDriverPreviewRoute(LatLng(req.startLat, req.startLng), LatLng(req.endLat, req.endLng))
    }

    private fun anchorRouteEndpoints(
        points: List<LatLng>,
        origin: LatLng,
        destination: LatLng
    ): List<LatLng> {
        if (points.size < 2) return emptyList()
        val anchored = points.toMutableList()
        if (mapsRepository.calculateDistanceMeters(anchored.first(), origin) > 6.0) {
            anchored.add(0, origin)
        }
        if (mapsRepository.calculateDistanceMeters(anchored.last(), destination) > 6.0) {
            anchored.add(destination)
        }
        return anchored
    }

    private fun fetchDriverPreviewRoute(origin: LatLng, destination: LatLng) {
        viewModelScope.launch {
            val routeRes = mapsRepository.fetchStreetRoute(origin, destination)
            routeRes.onSuccess { route ->
                val anchored = anchorRouteEndpoints(route.points, origin, destination)
                _driverState.update { it.copy(previewRoutePoints = anchored, driverRouteErrorMessage = null) }
            }.onFailure { err ->
                _driverState.update {
                    it.copy(
                        previewRoutePoints = emptyList(),
                        driverRouteErrorMessage = err.message
                    )
                }
            }
        }
    }

    private fun refreshPassengerStreetRoute(origin: LatLng, destination: LatLng) {
        lastPassengerRouteOrigin = origin
        passengerRouteJob?.cancel()
        _passengerState.update {
            it.copy(
                routeState = RouteState.Loading,
                isCalculatingRoute = true,
                routeErrorMessage = null
            )
        }
        syncStorePassengerState()
        passengerRouteJob = viewModelScope.launch {
            val routesRes = mapsRepository.fetchStreetRouteOptions(origin, destination)
            routesRes.onSuccess { options ->
                val primary = options.first()
                val anchored = anchorRouteEndpoints(primary.points, origin, destination)
                val exactDistKm = (primary.totalDistanceMeters / 1000.0).coerceAtLeast(0.1)
                _passengerState.update { state ->
                    val updatedSuggested = mapsRepository.suggestFareMxn(
                        exactDistKm,
                        state.selectedMode,
                        state.isStudentDiscountActive
                    )
                    state.copy(
                        streetRoutePoints = anchored,
                        routeOptions = options,
                        selectedRouteIndex = 0,
                        estimatedDistanceKm = exactDistKm,
                        suggestedFareMxn = updatedSuggested,
                        fareOfferText = state.fareOfferText.ifBlank { updatedSuggested.toString() },
                        routeState = RouteState.Ready(primary.copy(points = anchored)),
                        isCalculatingRoute = false,
                        routeErrorMessage = null
                    )
                }
                syncStorePassengerState()
            }.onFailure { err ->
                val msg = err.message ?: "No se pudo calcular la ruta vial."
                _passengerState.update {
                    it.copy(
                        streetRoutePoints = emptyList(),
                        routeOptions = emptyList(),
                        selectedRouteIndex = 0,
                        routeState = RouteState.Error(msg),
                        isCalculatingRoute = false,
                        routeErrorMessage = msg
                    )
                }
                syncStorePassengerState()
            }
        }
    }

    private fun fetchDriverStreetRoute(
        origin: LatLng,
        destination: LatLng,
        isRecalculation: Boolean
    ) {
        driverRouteJob?.cancel()
        _driverState.update {
            it.copy(
                driverRouteState = RouteState.Loading,
                driverRouteErrorMessage = null,
                isRecalculatingRoute = true
            )
        }
        syncStoreDriverState()
        driverRouteJob = viewModelScope.launch {
            val routeRes = mapsRepository.fetchStreetRoute(origin, destination)
            routeRes.onSuccess { rawRoute ->
                val anchored = anchorRouteEndpoints(rawRoute.points, origin, destination)
                val route = rawRoute.copy(points = anchored)
                val nowMs = System.currentTimeMillis()
                _driverState.update { state ->
                    val updated = updateRouteProgressForDriver(state, route, origin, destination)
                    updated.copy(
                        activeStreetRoute = route,
                        driverRouteState = RouteState.Ready(route),
                        driverRouteErrorMessage = null,
                        displayedRoutePoints = anchored,
                        routeSourceLabel = route.sourceLabel,
                        lastRouteFetchDest = destination,
                        lastRouteFetchTimeMs = nowMs,
                        isRecalculatingRoute = false,
                        toastMessage = if (isRecalculation) {
                            "Ruta actualizada por ${route.steps.firstOrNull()?.streetName ?: "calle actual"}"
                        } else {
                            state.toastMessage
                        }
                    )
                }
                syncStoreDriverState()
            }.onFailure { err ->
                val msg = err.message ?: "Error al trazar ruta vial"
                _driverState.update {
                    it.copy(
                        driverRouteState = RouteState.Error(msg),
                        driverRouteErrorMessage = msg,
                        displayedRoutePoints = emptyList(),
                        isRecalculatingRoute = false
                    )
                }
                syncStoreDriverState()
            }
        }
    }

    private fun syncStorePassengerState() {
        val state = _passengerState.value
        appStore.syncLocationState(state.locationState)
        val destSelection = state.destinationLatLng?.let { latLng ->
            DestinationSelection(
                label = state.destinationText.ifBlank { state.destinationMarkerTitle },
                latLng = latLng,
                isVerifiedCatalog = VerifiedLocationCatalog.findBestMatch(state.destinationText) != null
            )
        }
        appStore.syncPassengerOrderState(
            selectedService = state.selectedMode,
            destination = destSelection,
            routeState = state.routeState,
            fareOffer = state.fareOfferText
        )
    }

    private fun syncStoreDriverState() {
        val dState = _driverState.value
        appStore.syncDriverOperationalState(
            isOnline = dState.isOnline,
            activeRequests = dState.requestQueue,
            routeState = dState.driverRouteState
        )
    }

    private fun updateRouteProgressForDriver(
        state: DriverMapUiState,
        route: StreetNavigationRoute,
        driverPos: LatLng,
        finalDestination: LatLng
    ): DriverMapUiState {
        val steps = route.steps
        var stepIdx = state.currentStepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
        while (stepIdx < steps.lastIndex) {
            val stepEnd = LatLng(steps[stepIdx].endLat, steps[stepIdx].endLng)
            if (mapsRepository.calculateDistanceMeters(driverPos, stepEnd) <= 28.0) {
                stepIdx++
            } else {
                break
            }
        }
        val activeStep = steps.getOrNull(stepIdx)
        val turnDistMeters = if (activeStep != null) {
            mapsRepository.calculateDistanceMeters(
                driverPos,
                LatLng(activeStep.endLat, activeStep.endLng)
            ).roundToInt().coerceAtLeast(10)
        } else {
            mapsRepository.calculateDistanceMeters(driverPos, finalDestination).roundToInt()
        }
        val remainingTotalMeters = mapsRepository.calculateDistanceMeters(driverPos, finalDestination)
            .roundToInt()
            .coerceAtLeast(30)
        val remainingEtaMin = ((remainingTotalMeters / 1000.0) * 2.6).roundToInt().coerceAtLeast(1)

        val turnLabel = if (turnDistMeters >= 1000) {
            "${"%.1f".format(turnDistMeters / 1000.0)} km"
        } else {
            "$turnDistMeters m"
        }
        val remLabel = if (remainingTotalMeters >= 1000) {
            "${"%.1f".format(remainingTotalMeters / 1000.0)} km"
        } else {
            "$remainingTotalMeters m"
        }

        // Trim already-driven polyline prefix so active route line dynamically leads ahead of driver
        val trimmedPoints = if (route.points.size >= 2) {
            var closestIdx = 0
            var minDist = Double.MAX_VALUE
            route.points.forEachIndexed { idx, pt ->
                val d = mapsRepository.calculateDistanceMeters(driverPos, pt)
                if (d < minDist) {
                    minDist = d
                    closestIdx = idx
                }
            }
            val tail = route.points.drop(closestIdx)
            if (tail.size >= 2) listOf(driverPos) + tail.drop(1) else listOf(driverPos, finalDestination)
        } else {
            listOf(driverPos, finalDestination)
        }

        return state.copy(
            currentStepIndex = stepIdx,
            displayedRoutePoints = trimmedPoints,
            nextInstructionText = activeStep?.instruction ?: "Continúa hacia tu destino",
            nextTurnDistanceLabel = "En $turnLabel",
            nextTurnManeuver = activeStep?.maneuver ?: "straight",
            remainingRouteDistanceLabel = remLabel,
            remainingRouteEtaMinutes = remainingEtaMin
        )
    }

    fun submitPassengerRating(stars: Int, comment: String) {
        val role = sessionRepository.session.value.role
        val raterLabel = when (role) {
            com.example.viakaab.model.UserRole.DELIVERY -> "Repartidor"
            com.example.viakaab.model.UserRole.BOTH -> "Conductor / Repartidor"
            else -> "Conductor"
        }
        sessionRepository.addPassengerRating(stars, raterLabel, comment)
        _driverState.update {
            it.copy(
                pendingPassengerRatingTarget = null,
                toastMessage = "Calificación de ★ $stars enviada al pasajero"
            )
        }
    }

    fun dismissPassengerRating() {
        _driverState.update { it.copy(pendingPassengerRatingTarget = null) }
    }

    fun clearDriverToast() {
        _driverState.update { it.copy(toastMessage = null) }
    }
}
