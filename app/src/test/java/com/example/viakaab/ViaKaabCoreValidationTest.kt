package com.example.viakaab

import com.example.viakaab.data.VerifiedLocationCatalog
import com.example.viakaab.data.VerifiedLocationCategory
import com.example.viakaab.model.GoogleMapLayerMode
import com.example.viakaab.model.GoogleNearbyPlace
import com.example.viakaab.model.StreetNavigationRoute
import com.example.viakaab.util.ValidationResult
import com.example.viakaab.util.ViaKaabValidation
import com.google.android.gms.maps.model.LatLng
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ViaKaabCoreValidationTest {

    @Test
    fun `isValidCoordinate rejects zero-zero, NaN, Infinity and out-of-range coordinates`() {
        assertFalse(ViaKaabValidation.isValidCoordinate(0.0, 0.0))
        assertFalse(ViaKaabValidation.isValidCoordinate(Double.NaN, -88.0453))
        assertFalse(ViaKaabValidation.isValidCoordinate(19.5775, Double.POSITIVE_INFINITY))
        assertFalse(ViaKaabValidation.isValidCoordinate(90.0001, -88.0453))
        assertFalse(ViaKaabValidation.isValidCoordinate(-90.0001, -88.0453))
        assertFalse(ViaKaabValidation.isValidCoordinate(19.5775, 180.0001))
        assertFalse(ViaKaabValidation.isValidCoordinate(19.5775, -180.0001))
        assertFalse(ViaKaabValidation.isValidLatLng(null))

        assertTrue(ViaKaabValidation.isValidCoordinate(19.5775, -88.0453))
        assertTrue(ViaKaabValidation.isValidLatLng(LatLng(19.5850, -88.0410)))
    }

    @Test
    fun `validateFareOffer enforces integer MXN bounds`() {
        assertTrue(ViaKaabValidation.validateFareOffer("") is ValidationResult.Invalid)
        assertTrue(ViaKaabValidation.validateFareOffer("   ") is ValidationResult.Invalid)
        assertTrue(ViaKaabValidation.validateFareOffer("abc") is ValidationResult.Invalid)
        assertTrue(ViaKaabValidation.validateFareOffer("0") is ValidationResult.Invalid)
        assertTrue(ViaKaabValidation.validateFareOffer("-30") is ValidationResult.Invalid)
        assertTrue(ViaKaabValidation.validateFareOffer("24") is ValidationResult.Invalid)
        assertTrue(ViaKaabValidation.validateFareOffer("15001") is ValidationResult.Invalid)

        val minValid = ViaKaabValidation.validateFareOffer("25")
        assertTrue(minValid is ValidationResult.Valid)
        assertEquals(25, (minValid as ValidationResult.Valid).value)

        val trimmedValid = ViaKaabValidation.validateFareOffer(" 45 ")
        assertTrue(trimmedValid is ValidationResult.Valid)
        assertEquals(45, (trimmedValid as ValidationResult.Valid).value)
    }

    @Test
    fun `validateOriginAndDestination blocks missing coordinates and identical points`() {
        val centro = LatLng(19.5775, -88.0453)
        val tecnm = LatLng(19.5850, -88.0410)

        assertNotNull(
            ViaKaabValidation.validateOriginAndDestination(
                originLatLng = null,
                originLabel = "Centro",
                destinationLatLng = tecnm,
                destinationLabel = "TecNM"
            )
        )
        assertNotNull(
            ViaKaabValidation.validateOriginAndDestination(
                originLatLng = centro,
                originLabel = "",
                destinationLatLng = tecnm,
                destinationLabel = "TecNM"
            )
        )
        assertNotNull(
            ViaKaabValidation.validateOriginAndDestination(
                originLatLng = centro,
                originLabel = "Centro",
                destinationLatLng = null,
                destinationLabel = "TecNM"
            )
        )
        assertNotNull(
            ViaKaabValidation.validateOriginAndDestination(
                originLatLng = centro,
                originLabel = "Centro",
                destinationLatLng = LatLng(19.57755, -88.04532),
                destinationLabel = "Centro cercano"
            )
        )
        assertNull(
            ViaKaabValidation.validateOriginAndDestination(
                originLatLng = centro,
                originLabel = "Parque Principal / Centro",
                destinationLatLng = tecnm,
                destinationLabel = "TecNM Campus Felipe Carrillo Puerto"
            )
        )
    }

    @Test
    fun `verified catalog entries are valid and never invent unknown places`() {
        assertTrue(VerifiedLocationCatalog.felipeCarrilloPuertoLocations.isNotEmpty())
        assertTrue(VerifiedLocationCatalog.regionalLocations.isNotEmpty())

        VerifiedLocationCatalog.allVerifiedLocations.forEach { location ->
            assertTrue(location.isVerified)
            assertTrue(ViaKaabValidation.isValidCoordinate(location.lat, location.lng))
        }

        val centro = VerifiedLocationCatalog.findBestMatch("Parque Principal")
        assertNotNull(centro)
        assertEquals("fcp_centro", centro?.id)

        val ado = VerifiedLocationCatalog.findBestMatch("Terminal ADO")
        assertNotNull(ado)
        assertEquals("fcp_ado", ado?.id)

        val hospital = VerifiedLocationCatalog.findBestMatch("Hospital General")
        assertNotNull(hospital)
        assertEquals("fcp_hospital", hospital?.id)

        val tecnm = VerifiedLocationCatalog.findBestMatch("TecNM")
        assertNotNull(tecnm)
        assertEquals("fcp_tecnm", tecnm?.id)

        val tulum = VerifiedLocationCatalog.findBestMatch("Tulum")
        assertNotNull(tulum)
        assertEquals(VerifiedLocationCategory.REGIONAL_CITY, tulum?.category)

        val chetumal = VerifiedLocationCatalog.findBestMatch("Chetumal")
        assertNotNull(chetumal)
        assertEquals(VerifiedLocationCategory.REGIONAL_CITY, chetumal?.category)

        assertNull(VerifiedLocationCatalog.findBestMatch("calle inventada xyz 999"))
        assertNull(VerifiedLocationCatalog.findBestMatch(""))
    }

    @Test
    fun `nearestTo and haversineMeters behave accurately around Felipe Carrillo Puerto`() {
        val nearCentro = VerifiedLocationCatalog.nearestTo(19.5776, -88.0452, maxDistanceMeters = 300.0)
        assertEquals("fcp_centro", nearCentro?.id)

        assertNull(VerifiedLocationCatalog.nearestTo(21.1619, -86.8515, maxDistanceMeters = 1200.0))
        assertNull(VerifiedLocationCatalog.nearestTo(0.0, 0.0, maxDistanceMeters = 5000.0))

        val centro = VerifiedLocationCatalog.findById("fcp_centro")!!.latLng
        val tecnm = VerifiedLocationCatalog.findById("fcp_tecnm")!!.latLng
        val distanceMeters = ViaKaabValidation.haversineMeters(centro, tecnm)
        assertTrue("Expected ~950m between Centro and TecNM, got $distanceMeters", distanceMeters in 600.0..1500.0)
    }

    @Test
    fun `formatting helpers return expected Mexican peso, distance, eta, and accuracy strings`() {
        assertEquals("$35 MXN", ViaKaabValidation.formatCurrencyMxn(35))
        assertEquals("500 m", ViaKaabValidation.formatDistanceKm(0.5))
        assertEquals("2.4 km", ViaKaabValidation.formatDistanceKm(2.4))
        assertEquals("8 min", ViaKaabValidation.formatEtaMinutes(8))
        assertEquals("1h 30m", ViaKaabValidation.formatEtaMinutes(90))
        assertEquals("±12 m", ViaKaabValidation.formatAccuracyMeters(11.8f))
    }

    @Test
    fun `google map layer mode cycles cleanly across all map types`() {
        var mode = GoogleMapLayerMode.DARK_NOCTURNE
        val visited = mutableListOf(mode)
        repeat(GoogleMapLayerMode.entries.size) {
            mode = mode.next()
            visited.add(mode)
        }
        assertEquals(GoogleMapLayerMode.DARK_NOCTURNE, visited.last())
        assertEquals(GoogleMapLayerMode.entries.size, visited.dropLast(1).distinct().size)
    }

    @Test
    fun `street navigation route prefers traffic duration when available and nearby place exposes latLng`() {
        val routeWithoutTraffic = StreetNavigationRoute(
            points = emptyList(),
            steps = emptyList(),
            totalDistanceMeters = 1450,
            totalDurationSeconds = 240,
            durationInTrafficSeconds = null
        )
        assertEquals(240, routeWithoutTraffic.effectiveDurationSeconds)

        val routeWithTraffic = routeWithoutTraffic.copy(durationInTrafficSeconds = 330)
        assertEquals(330, routeWithTraffic.effectiveDurationSeconds)

        val place = GoogleNearbyPlace(
            placeId = "place_123",
            name = "Farmacia Centro",
            vicinity = "Av. Benito Juárez, Centro",
            lat = 19.5775,
            lng = -88.0453,
            rating = 4.6,
            categoryLabel = "Farmacias"
        )
        assertEquals(19.5775, place.latLng.latitude, 0.00001)
        assertEquals(-88.0453, place.latLng.longitude, 0.00001)
    }

    @Test
    fun `passengerRideModes and student discount fares match expected tiers`() {
        assertEquals(
            listOf(
                com.example.viakaab.model.ServiceMode.STANDARD,
                com.example.viakaab.model.ServiceMode.COMFORT,
                com.example.viakaab.model.ServiceMode.ECONOMY_MOTOTAXI,
                com.example.viakaab.model.ServiceMode.FLASH_MOTO
            ),
            com.example.viakaab.model.ServiceMode.passengerRideModes
        )
        assertEquals(15, ViaKaabValidation.minFareMxnFor(com.example.viakaab.model.ServiceMode.ECONOMY_MOTOTAXI, false))
        assertEquals(18, ViaKaabValidation.minFareMxnFor(com.example.viakaab.model.ServiceMode.FLASH_MOTO, false))
        assertEquals(25, ViaKaabValidation.minFareMxnFor(com.example.viakaab.model.ServiceMode.STANDARD, false))
        assertEquals(35, ViaKaabValidation.minFareMxnFor(com.example.viakaab.model.ServiceMode.COMFORT, false))
        assertEquals(20, ViaKaabValidation.minFareMxnFor(com.example.viakaab.model.ServiceMode.STANDARD, true))
        assertEquals(28, ViaKaabValidation.minFareMxnFor(com.example.viakaab.model.ServiceMode.COMFORT, true))
        assertEquals(40, ViaKaabValidation.applyStudentDiscount(50))
        assertTrue(com.example.viakaab.model.PaymentMethodType.entries.contains(com.example.viakaab.model.PaymentMethodType.CODI))
    }
}
