package com.example.viakaab.util

import com.example.viakaab.model.ServiceMode
import com.google.android.gms.maps.model.LatLng
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

sealed class ValidationResult<out T> {
    data class Valid<T>(val value: T) : ValidationResult<T>()
    data class Invalid(val errorMessage: String) : ValidationResult<Nothing>()
}

object ViaKaabValidation {

    const val MIN_FARE_MXN = 25
    const val MIN_ECONOMY_FARE_MXN = 15
    const val MIN_FLASH_FARE_MXN = 18
    const val STUDENT_DISCOUNT_PERCENT = 20
    const val MAX_FARE_MXN = 15_000
    const val MIN_ROUTE_SEPARATION_METERS = 30.0

    fun minFareMxnFor(mode: ServiceMode, isStudentDiscount: Boolean = false): Int {
        val baseMin = when (mode) {
            ServiceMode.ECONOMY_MOTOTAXI -> MIN_ECONOMY_FARE_MXN
            ServiceMode.FLASH_MOTO -> MIN_FLASH_FARE_MXN
            ServiceMode.STANDARD -> 25
            ServiceMode.COMFORT -> 35
            ServiceMode.DELIVERY -> 25
            ServiceMode.INTERCITY -> 60
        }
        return if (isStudentDiscount && mode != ServiceMode.DELIVERY) {
            applyStudentDiscount(baseMin, STUDENT_DISCOUNT_PERCENT, minFareMxn = MIN_ECONOMY_FARE_MXN)
        } else {
            baseMin
        }
    }

    fun applyStudentDiscount(
        amountMxn: Int,
        discountPercent: Int = STUDENT_DISCOUNT_PERCENT,
        minFareMxn: Int = MIN_ECONOMY_FARE_MXN
    ): Int {
        val factor = ((100 - discountPercent).coerceIn(10, 95)) / 100.0
        return (amountMxn * factor).roundToInt().coerceAtLeast(minFareMxn)
    }

    fun isValidCoordinate(lat: Double, lng: Double): Boolean {
        return lat.isFinite() &&
            lng.isFinite() &&
            lat in -90.0..90.0 &&
            lng in -180.0..180.0 &&
            !(lat == 0.0 && lng == 0.0)
    }

    fun isValidLatLng(latLng: LatLng?): Boolean =
        latLng != null && isValidCoordinate(latLng.latitude, latLng.longitude)

    fun haversineMeters(a: LatLng, b: LatLng): Double {
        if (!isValidLatLng(a) || !isValidLatLng(b)) return Double.MAX_VALUE
        val r = 6_371_000.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLng = Math.toRadians(b.longitude - a.longitude)
        val sinLat = sin(dLat / 2.0)
        val sinLng = sin(dLng / 2.0)
        val h = sinLat * sinLat +
            cos(Math.toRadians(a.latitude)) * cos(Math.toRadians(b.latitude)) *
            sinLng * sinLng
        return 2.0 * r * atan2(sqrt(h), sqrt((1.0 - h).coerceAtLeast(0.0)))
    }

    fun validateFareOffer(
        rawFare: String,
        minFareMxn: Int = MIN_FARE_MXN,
        maxFareMxn: Int = MAX_FARE_MXN
    ): ValidationResult<Int> {
        val cleaned = rawFare.trim()
        if (cleaned.isEmpty()) {
            return ValidationResult.Invalid("Ingresa una oferta de tarifa en pesos mexicanos ($ MXN).")
        }
        val parsed = cleaned.toIntOrNull()
            ?: return ValidationResult.Invalid("La tarifa debe ser un número entero positivo.")
        if (parsed <= 0) {
            return ValidationResult.Invalid("La tarifa debe ser mayor a $0 MXN.")
        }
        if (parsed < minFareMxn) {
            return ValidationResult.Invalid("La tarifa mínima local en ViaKaab es de $$minFareMxn MXN.")
        }
        if (parsed > maxFareMxn) {
            return ValidationResult.Invalid("El monto máximo permitido por solicitud es de $$maxFareMxn MXN.")
        }
        return ValidationResult.Valid(parsed)
    }

    fun validateOriginAndDestination(
        originLatLng: LatLng?,
        originLabel: String,
        destinationLatLng: LatLng?,
        destinationLabel: String
    ): String? {
        if (originLabel.isBlank()) {
            return "Indica o selecciona un punto de recogida válido."
        }
        if (!isValidLatLng(originLatLng)) {
            return "Activa el GPS o selecciona un origen verificado del catálogo para continuar."
        }
        if (destinationLabel.isBlank()) {
            return "Indica o selecciona un destino válido."
        }
        if (!isValidLatLng(destinationLatLng)) {
            return "Selecciona un destino verificado en el buscador o toca un punto en el mapa."
        }
        val safeOrigin = originLatLng!!
        val safeDest = destinationLatLng!!
        if (haversineMeters(safeOrigin, safeDest) < MIN_ROUTE_SEPARATION_METERS) {
            return "El origen y el destino no pueden ser el mismo punto."
        }
        return null
    }

    fun formatCurrencyMxn(amount: Int): String = "$$amount MXN"

    fun formatDistanceKm(distanceKm: Double): String {
        val safe = distanceKm.coerceAtLeast(0.0)
        return if (safe < 1.0) {
            "${(safe * 1000.0).roundToInt().coerceAtLeast(50)} m"
        } else {
            String.format(Locale.US, "%.1f km", safe)
        }
    }

    fun formatEtaMinutes(minutes: Int): String {
        val safe = minutes.coerceAtLeast(1)
        return if (safe >= 60) {
            val h = safe / 60
            val m = safe % 60
            if (m == 0) "${h}h" else "${h}h ${m}m"
        } else {
            "$safe min"
        }
    }

    fun formatAccuracyMeters(accuracyMeters: Float): String {
        val rounded = accuracyMeters.roundToInt().coerceAtLeast(1)
        return "±$rounded m"
    }
}
