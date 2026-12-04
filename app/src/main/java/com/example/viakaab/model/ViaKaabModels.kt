package com.example.viakaab.model

import com.google.android.gms.maps.model.LatLng
import kotlinx.serialization.Serializable

enum class UserRole(val key: String, val displayName: String) {
    PASSENGER("passenger", "Pasajero"),
    DRIVER("driver", "Conductor"),
    DELIVERY("delivery", "Repartidor"),
    BOTH("both", "Conductor y Repartidor");

    val isDriverRole: Boolean
        get() = this == DRIVER || this == DELIVERY || this == BOTH

    companion object {
        fun fromKey(key: String?): UserRole =
            entries.firstOrNull { it.key == key } ?: PASSENGER
    }
}

@Serializable
enum class ServiceMode(
    val label: String,
    val subtitle: String = "",
    val etaMultiplier: Double = 1.0
) {
    STANDARD("Estándar", "Auto", 1.0),
    COMFORT("Confort", "Auto A/C", 1.0),
    ECONOMY_MOTOTAXI("Económico", "Mototaxi", 1.15),
    FLASH_MOTO("Flash", "Moto rápida", 0.72),
    INTERCITY("Ciudad a Ciudad", "Regional", 1.0),
    DELIVERY("Entregas", "Paquetería", 0.9);

    companion object {
        val passengerRideModes: List<ServiceMode>
            get() = listOf(STANDARD, COMFORT, ECONOMY_MOTOTAXI, FLASH_MOTO)
    }
}

@Serializable
data class StudentProfileState(
    val isStudentVerified: Boolean = false,
    val schoolName: String = "",
    val discountPercent: Int = 20
)

enum class PaymentMethodType(val title: String) {
    CASH("Efectivo (Pago directo)"),
    CARD("Tarjeta de Crédito / Débito"),
    SPEI("Transferencia Bancaria SPEI"),
    CODI("CoDi® (Cobro Digital QR)")
}

@Serializable
data class CodiProfile(
    val phoneNumber: String = "",
    val bankName: String = ""
)

enum class DriverTripStage {
    OFFER_AVAILABLE,
    HEADING_TO_PICKUP,
    TRIP_IN_PROGRESS
}

enum class DriverRequestCategory(val label: String) {
    PASSENGER_RIDE("Viaje Pasajero"),
    FOOD_ORDER("Comida / Cafetería / Fonda"),
    PHARMACY_ORDER("Farmacia"),
    SUPERMARKET_ORDER("Súper / Despensa"),
    PARCEL_DELIVERY("Envío de Paquete")
}

enum class DriverFeedFilter(val label: String) {
    ALL("Todos"),
    PASSENGERS("Pasajeros"),
    DELIVERY_EATS("Comida y Envíos")
}

enum class LiveTripPhase(val label: String) {
    SEARCHING("Buscando conductor cercano..."),
    DRIVER_ARRIVING("Conductor en camino hacia ti"),
    IN_PROGRESS("Viaje en curso en tiempo real"),
    COMPLETED("Viaje finalizado")
}

data class NavigationStep(
    val instruction: String,
    val streetName: String,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val maneuver: String,
    val endLat: Double,
    val endLng: Double
)

data class StreetNavigationRoute(
    val points: List<LatLng>,
    val steps: List<NavigationStep>,
    val totalDistanceMeters: Int,
    val totalDurationSeconds: Int,
    val sourceLabel: String = "Google Maps",
    val summary: String = "",
    val durationInTrafficSeconds: Int? = null,
    val copyrights: String = ""
) {
    val effectiveDurationSeconds: Int
        get() = durationInTrafficSeconds ?: totalDurationSeconds
}

enum class GoogleMapLayerMode(val label: String) {
    DARK_NOCTURNE("Oscuro"),
    STANDARD("Estándar"),
    SATELLITE("Satélite"),
    HYBRID("Híbrido"),
    TERRAIN("Relieve");

    fun next(): GoogleMapLayerMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

data class GooglePlacePrediction(
    val placeId: String,
    val primaryText: String,
    val secondaryText: String,
    val isVerifiedCatalog: Boolean = false,
    val catalogLocationId: String? = null
)

data class GoogleNearbyPlace(
    val placeId: String,
    val name: String,
    val vicinity: String,
    val lat: Double,
    val lng: Double,
    val rating: Double? = null,
    val isOpenNow: Boolean? = null,
    val categoryLabel: String = ""
) {
    val latLng: LatLng
        get() = LatLng(lat, lng)
}

data class StreetViewPreviewData(
    val lat: Double,
    val lng: Double,
    val locationLabel: String,
    val imageUrl: String,
    val isAvailable: Boolean,
    val copyright: String? = null
)

data class ActiveLiveTrip(
    val id: String,
    val origin: String,
    val destination: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val destLat: Double,
    val destLng: Double,
    val fareMxn: Int,
    val mode: ServiceMode,
    val driverName: String = "Por asignar",
    val vehicleSummary: String = "Unidad ViaKaab",
    val phase: LiveTripPhase = LiveTripPhase.SEARCHING,
    val driverLat: Double = pickupLat,
    val driverLng: Double = pickupLng,
    val etaMinutes: Int = 4,
    val pickupCode: String = "",
    val deliveryCode: String = ""
)

enum class MapVehicleType {
    CAR,
    MOTO
}

data class OnlineMapUnit(
    val id: String,
    val label: String,
    val vehicleType: MapVehicleType,
    val role: UserRole,
    val lat: Double,
    val lng: Double,
    val headingDegrees: Float = 0f,
    val isPrimary: Boolean = false
)

data class UserSession(
    val isLoggedIn: Boolean = false,
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val profileImageUri: String = "",
    val role: UserRole = UserRole.PASSENGER,
    val accessToken: String = "",
    val savedEmail: String = "",
    val savedPassword: String = ""
) {
    val effectiveDisplayName: String
        get() {
            if (name.isNotBlank()) return name
            if (email.contains("@")) {
                val prefix = email.substringBefore("@")
                return prefix.replaceFirstChar { it.uppercase() }
            }
            return "Usuario ViaKaab"
        }

    val initials: String
        get() {
            val display = effectiveDisplayName.trim()
            return if (display.length >= 2) display.take(2).uppercase() else "VK"
        }
}

@Serializable
data class TripRecord(
    val id: String,
    val origin: String,
    val destination: String,
    val fareMxn: String,
    val mode: ServiceMode,
    val timestampLabel: String,
    val statusLabel: String
)

@Serializable
data class ScheduledRide(
    val id: String,
    val destination: String,
    val dateLabel: String,
    val timeLabel: String,
    val mode: ServiceMode,
    val notes: String = ""
)

@Serializable
data class VehicleInfo(
    val brand: String = "",
    val model: String = "",
    val year: String = "",
    val plate: String = "",
    val vehicleType: String = "",
    val syncedWithServer: Boolean = false
) {
    val isRegistered: Boolean
        get() = brand.isNotBlank() && model.isNotBlank() && plate.isNotBlank()
}

@Serializable
data class SavedCardInfo(
    val alias: String = "",
    val last4: String = "",
    val brandLabel: String = "Tarjeta"
)

data class InboxMessage(
    val id: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean = true
)

data class DriverRideRequest(
    val id: String,
    val origin: String,
    val destination: String,
    val fareMxn: Int,
    val passengerName: String,
    val distanceKm: String,
    val startLat: Double,
    val startLng: Double,
    val endLat: Double,
    val endLng: Double,
    val serviceTypeLabel: String = "Viaje Estándar",
    val requestCategory: DriverRequestCategory = DriverRequestCategory.PASSENGER_RIDE,
    val orderDetails: String = "",
    val passengerRatingLabel: String = "★ 4.9",
    val pickupCode: String = "",
    val deliveryCode: String = ""
) {
    val isDeliveryOrCommerce: Boolean
        get() = requestCategory != DriverRequestCategory.PASSENGER_RIDE
}

@Serializable
data class DocumentVerificationState(
    val ineStatus: String = "Pendiente de revisión",
    val ineUploaded: Boolean = false,
    val licenseStatus: String = "Pendiente de revisión",
    val licenseUploaded: Boolean = false,
    val insuranceStatus: String = "No adjuntado",
    val insuranceUploaded: Boolean = false,
    val faceVerified: Boolean = false,
    val ineScanned: Boolean = false
) {
    val completedStepsCount: Int
        get() = listOf(ineUploaded, licenseUploaded, faceVerified, ineScanned).count { it }
}

@Serializable
data class PassengerRatingState(
    val totalStars: Int = 0,
    val ratingCount: Int = 0,
    val lastRaterRole: String = "",
    val lastComment: String = ""
) {
    val average: Double
        get() = if (ratingCount <= 0) 0.0 else totalStars.toDouble() / ratingCount

    val displayLabel: String
        get() = if (ratingCount <= 0) {
            "0"
        } else {
            String.format(java.util.Locale.US, "%.1f", average)
        }
}

sealed interface LocationState {
    data class LiveGps(
        val latLng: LatLng,
        val accuracyMeters: Float,
        val label: String,
        val updatedLabel: String
    ) : LocationState

    data class SelectedReference(
        val locationId: String?,
        val latLng: LatLng,
        val label: String,
        val zone: String = "Felipe Carrillo Puerto, Q. Roo"
    ) : LocationState

    data class Unavailable(
        val reason: String,
        val permissionDenied: Boolean = false
    ) : LocationState
}

data class DestinationSelection(
    val id: String? = null,
    val label: String,
    val zone: String = "",
    val latLng: LatLng,
    val isVerifiedCatalog: Boolean = false
)

sealed interface RouteState {
    data object Idle : RouteState
    data object Loading : RouteState
    data class Ready(val route: StreetNavigationRoute) : RouteState
    data class Error(val message: String) : RouteState
}

enum class MainTab {
    HOME,
    SERVICES,
    ACTIVITY,
    ACCOUNT
}

enum class MapSheetState {
    EXPANDED,
    MINIMIZED
}

enum class StatusBannerTone {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class StatusBanner(
    val message: String,
    val tone: StatusBannerTone = StatusBannerTone.INFO
)

sealed interface ViaKaabModal {
    data object RoleSwitcher : ViaKaabModal
    data object Inbox : ViaKaabModal
    data object Incentives : ViaKaabModal
    data object ScheduleRide : ViaKaabModal
    data object LogoutConfirm : ViaKaabModal
    data object Sos : ViaKaabModal
    data object ConfirmTrip : ViaKaabModal
    data object StudentDiscount : ViaKaabModal
    data class AcceptRequest(val requestId: String) : ViaKaabModal
    data class CounterOffer(val requestId: String) : ViaKaabModal
    data class PickupCode(val requestId: String) : ViaKaabModal
    data class DeliveryCode(val requestId: String) : ViaKaabModal
    data class PassengerRating(val target: DriverRideRequest) : ViaKaabModal
}
