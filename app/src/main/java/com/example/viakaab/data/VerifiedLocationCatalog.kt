package com.example.viakaab.data

import com.example.viakaab.util.ViaKaabValidation
import com.google.android.gms.maps.model.LatLng

enum class VerifiedLocationCategory {
    LOCAL_LANDMARK,
    NEIGHBORHOOD,
    REGIONAL_CITY
}

data class VerifiedLocation(
    val id: String,
    val name: String,
    val shortLabel: String,
    val zone: String,
    val category: VerifiedLocationCategory,
    val lat: Double,
    val lng: Double,
    val aliases: List<String> = emptyList(),
    val isVerified: Boolean = true
) {
    init {
        require(ViaKaabValidation.isValidCoordinate(lat, lng)) {
            "Coordenada inválida para ubicación verificada '$id': ($lat, $lng)"
        }
    }

    val latLng: LatLng
        get() = LatLng(lat, lng)
}

object VerifiedLocationCatalog {

    val felipeCarrilloPuertoLocations: List<VerifiedLocation> = listOf(
        VerifiedLocation(
            id = "fcp_centro",
            name = "Parque Principal / Centro",
            shortLabel = "Centro",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5775,
            lng = -88.0453,
            aliases = listOf("centro", "parque principal", "zocalo", "zócalo", "kiosco")
        ),
        VerifiedLocation(
            id = "fcp_tecnm",
            name = "TecNM Campus Felipe Carrillo Puerto",
            shortLabel = "TecNM",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5850,
            lng = -88.0410,
            aliases = listOf("tecnm", "tecnologico", "tecnológico", "itfcp")
        ),
        VerifiedLocation(
            id = "fcp_hospital",
            name = "Hospital General Felipe Carrillo Puerto",
            shortLabel = "Hospital",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5720,
            lng = -88.0490,
            aliases = listOf("hospital", "hospital general", "clinica", "clínica")
        ),
        VerifiedLocation(
            id = "fcp_mercado",
            name = "Mercado Municipal Benito Juárez",
            shortLabel = "Mercado",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5760,
            lng = -88.0430,
            aliases = listOf("mercado", "mercado municipal", "benito juarez", "benito juárez")
        ),
        VerifiedLocation(
            id = "fcp_ado",
            name = "Terminal ADO Felipe Carrillo Puerto",
            shortLabel = "Terminal ADO",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5790,
            lng = -88.0440,
            aliases = listOf("ado", "terminal", "terminal ado", "autobuses")
        ),
        VerifiedLocation(
            id = "fcp_cbtis",
            name = "CBTis 72 / Zona Educativa",
            shortLabel = "CBTis 72",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5810,
            lng = -88.0480,
            aliases = listOf("cbtis", "cbtis 72", "prepa", "preparatoria")
        ),
        VerifiedLocation(
            id = "fcp_zapata",
            name = "Col. Emiliano Zapata",
            shortLabel = "Col. Zapata",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.NEIGHBORHOOD,
            lat = 19.5830,
            lng = -88.0380,
            aliases = listOf("zapata", "emiliano zapata")
        ),
        VerifiedLocation(
            id = "fcp_cecilio_chi",
            name = "Col. Cecilio Chi",
            shortLabel = "Cecilio Chi",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.NEIGHBORHOOD,
            lat = 19.5745,
            lng = -88.0470,
            aliases = listOf("cecilio chi", "cecilio")
        ),
        VerifiedLocation(
            id = "fcp_martinez_ross",
            name = "Col. Jesús Martínez Ross",
            shortLabel = "Martínez Ross",
            zone = "Felipe Carrillo Puerto, Q. Roo",
            category = VerifiedLocationCategory.NEIGHBORHOOD,
            lat = 19.5812,
            lng = -88.0415,
            aliases = listOf("martinez ross", "martínez ross", "jesus martinez ross")
        ),
        VerifiedLocation(
            id = "fcp_chedraui",
            name = "Chedraui Felipe Carrillo Puerto",
            shortLabel = "Chedraui",
            zone = "Carr. Mérida - Chetumal, FCP",
            category = VerifiedLocationCategory.LOCAL_LANDMARK,
            lat = 19.5825,
            lng = -88.0418,
            aliases = listOf("chedraui")
        )
    )

    val regionalLocations: List<VerifiedLocation> = listOf(
        VerifiedLocation(
            id = "reg_tulum",
            name = "Tulum, Quintana Roo",
            shortLabel = "Tulum",
            zone = "Corredor Norte · Quintana Roo",
            category = VerifiedLocationCategory.REGIONAL_CITY,
            lat = 20.2114,
            lng = -87.4654,
            aliases = listOf("tulum")
        ),
        VerifiedLocation(
            id = "reg_playa",
            name = "Playa del Carmen, Quintana Roo",
            shortLabel = "Playa del Carmen",
            zone = "Riviera Maya · Quintana Roo",
            category = VerifiedLocationCategory.REGIONAL_CITY,
            lat = 20.6296,
            lng = -87.0739,
            aliases = listOf("playa", "playa del carmen")
        ),
        VerifiedLocation(
            id = "reg_cancun",
            name = "Cancún, Quintana Roo",
            shortLabel = "Cancún",
            zone = "Zona Norte · Quintana Roo",
            category = VerifiedLocationCategory.REGIONAL_CITY,
            lat = 21.1619,
            lng = -86.8515,
            aliases = listOf("cancun", "cancún")
        ),
        VerifiedLocation(
            id = "reg_chetumal",
            name = "Chetumal, Quintana Roo",
            shortLabel = "Chetumal",
            zone = "Sur · Quintana Roo",
            category = VerifiedLocationCategory.REGIONAL_CITY,
            lat = 18.5141,
            lng = -88.3038,
            aliases = listOf("chetumal")
        )
    )

    val allVerifiedLocations: List<VerifiedLocation> =
        felipeCarrilloPuertoLocations + regionalLocations

    val quickMapDestinations: List<VerifiedLocation> = listOf(
        findById("fcp_centro")!!,
        findById("fcp_tecnm")!!,
        findById("fcp_hospital")!!,
        findById("fcp_mercado")!!,
        findById("fcp_ado")!!,
        findById("reg_tulum")!!,
        findById("reg_chetumal")!!
    )

    val mapCenterFcp: VerifiedLocation
        get() = felipeCarrilloPuertoLocations.first()

    fun findById(id: String): VerifiedLocation? =
        allVerifiedLocations.firstOrNull { it.id == id }

    fun search(query: String, includeRegional: Boolean = true): List<VerifiedLocation> {
        val pool = if (includeRegional) allVerifiedLocations else felipeCarrilloPuertoLocations
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return pool
        return pool.filter { loc ->
            loc.name.lowercase().contains(clean) ||
                loc.shortLabel.lowercase().contains(clean) ||
                loc.zone.lowercase().contains(clean) ||
                loc.aliases.any { it.contains(clean) }
        }
    }

    /**
     * Exact verified match after optional city suffix stripping. Never performs substring
     * hijacking against arbitrary street addresses so real queries aren't overwritten.
     */
    fun findBestMatch(query: String): VerifiedLocation? {
        val rawClean = query.trim().lowercase()
        if (rawClean.isEmpty()) return null
        val strippedCity = rawClean
            .replace(", felipe carrillo puerto", "")
            .replace(", quintana roo", "")
            .replace(", q. roo", "")
            .replace(", q.roo", "")
            .replace(", méxico", "")
            .replace(", mexico", "")
            .trim()
        val candidates = listOf(rawClean, strippedCity).distinct()
        return allVerifiedLocations.firstOrNull { loc ->
            candidates.any { candidate ->
                loc.name.equals(candidate, ignoreCase = true) ||
                    loc.shortLabel.equals(candidate, ignoreCase = true) ||
                    loc.aliases.any { it.equals(candidate, ignoreCase = true) }
            }
        }
    }

    fun nearestTo(lat: Double, lng: Double, maxDistanceMeters: Double = 1200.0): VerifiedLocation? {
        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) return null
        val target = LatLng(lat, lng)
        return felipeCarrilloPuertoLocations
            .map { loc -> loc to ViaKaabValidation.haversineMeters(target, loc.latLng) }
            .filter { (_, meters) -> meters <= maxDistanceMeters }
            .minByOrNull { (_, meters) -> meters }
            ?.first
    }
}
