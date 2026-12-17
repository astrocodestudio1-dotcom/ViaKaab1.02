package com.example.viakaab.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Shader
import android.os.Bundle
import android.util.LruCache
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.viakaab.BuildConfig
import com.example.viakaab.data.CarrilloLandmark
import com.example.viakaab.data.VerifiedLocationCatalog
import com.example.viakaab.model.GoogleMapLayerMode
import com.example.viakaab.model.GoogleNearbyPlace
import com.example.viakaab.model.LocalCommerce
import com.example.viakaab.model.MapVehicleType
import com.example.viakaab.model.OnlineMapUnit
import com.example.viakaab.ui.theme.BrandAmber
import com.example.viakaab.ui.theme.BrandBlue
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandRed
import com.example.viakaab.ui.theme.BrandSkyTint
import com.example.viakaab.util.ViaKaabValidation
import com.example.viakaab.ui.theme.PureBlack
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.ui.theme.Slate200
import com.example.viakaab.ui.theme.Slate300
import com.example.viakaab.ui.theme.Slate400
import com.example.viakaab.ui.theme.Slate500
import com.example.viakaab.ui.theme.Slate600
import com.example.viakaab.ui.theme.Slate700
import com.example.viakaab.ui.theme.Slate800
import com.example.viakaab.ui.theme.Slate900
import com.example.viakaab.ui.theme.Slate950
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.maps.model.RoundCap
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.tan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

private const val UBER_DARK_MAP_STYLE_JSON = """
[
  {"elementType":"geometry","stylers":[{"color":"#0f172a"}]},
  {"elementType":"labels.icon","stylers":[{"visibility":"off"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#64748b"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#0f172a"}]},
  {"featureType":"administrative","elementType":"geometry","stylers":[{"color":"#1e293b"}]},
  {"featureType":"poi","elementType":"geometry","stylers":[{"color":"#131c31"}]},
  {"featureType":"poi.park","elementType":"geometry","stylers":[{"color":"#0d2622"}]},
  {"featureType":"road","elementType":"geometry.fill","stylers":[{"color":"#1e293b"}]},
  {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#0b1120"}]},
  {"featureType":"road.arterial","elementType":"geometry.fill","stylers":[{"color":"#283548"}]},
  {"featureType":"road.highway","elementType":"geometry.fill","stylers":[{"color":"#334155"}]},
  {"featureType":"road.highway","elementType":"geometry.stroke","stylers":[{"color":"#1e293b"}]},
  {"featureType":"road.local","elementType":"labels.text.fill","stylers":[{"color":"#475569"}]},
  {"featureType":"transit","elementType":"geometry","stylers":[{"color":"#1e293b"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#07101f"}]}
]
"""

fun hasConfiguredGoogleMapsKey(context: Context? = null): Boolean {
    fun isValidKey(raw: String?): Boolean {
        val key = raw?.trim()?.trim('"')?.trim().orEmpty()
        return key.isNotEmpty() &&
            !key.startsWith("YOUR_", ignoreCase = true) &&
            !key.equals("null", ignoreCase = true)
    }
    if (isValidKey(BuildConfig.MAPS_API_KEY)) return true
    if (context != null) {
        val manifestKey = runCatching {
            val appInfo = context.packageManager.getApplicationInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_META_DATA
            )
            appInfo.metaData?.getString("com.google.android.geo.API_KEY")
        }.getOrNull()
        if (isValidKey(manifestKey)) return true
    }
    return false
}

@Composable
fun rememberMapViewWithLifecycle(): MapView {
    val context = LocalContext.current
    val mapView = remember(context) {
        runCatching {
            MapsInitializer.initialize(context.applicationContext, MapsInitializer.Renderer.LATEST) {}
        }
        MapView(context)
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(lifecycle, mapView) {
        var created = false
        var started = false
        var resumed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> if (!created) {
                    runCatching { mapView.onCreate(Bundle()) }
                    created = true
                }
                Lifecycle.Event.ON_START -> if (!started) {
                    if (!created) {
                        runCatching { mapView.onCreate(Bundle()) }
                        created = true
                    }
                    runCatching { mapView.onStart() }
                    started = true
                }
                Lifecycle.Event.ON_RESUME -> if (!resumed) {
                    if (!created) {
                        runCatching { mapView.onCreate(Bundle()) }
                        created = true
                    }
                    if (!started) {
                        runCatching { mapView.onStart() }
                        started = true
                    }
                    runCatching { mapView.onResume() }
                    resumed = true
                }
                Lifecycle.Event.ON_PAUSE -> if (resumed) {
                    runCatching { mapView.onPause() }
                    resumed = false
                }
                Lifecycle.Event.ON_STOP -> if (started) {
                    if (resumed) {
                        runCatching { mapView.onPause() }
                        resumed = false
                    }
                    runCatching { mapView.onStop() }
                    started = false
                }
                Lifecycle.Event.ON_DESTROY -> if (created) {
                    if (resumed) {
                        runCatching { mapView.onPause() }
                        resumed = false
                    }
                    if (started) {
                        runCatching { mapView.onStop() }
                        started = false
                    }
                    runCatching { mapView.onDestroy() }
                    created = false
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            if (resumed) {
                runCatching { mapView.onPause() }
                resumed = false
            }
            if (started) {
                runCatching { mapView.onStop() }
                started = false
            }
            if (created) {
                runCatching { mapView.onDestroy() }
                created = false
            }
        }
    }
    return mapView
}

private data class UnitTelemetryTween(
    val unit: OnlineMapUnit,
    val startLat: Double,
    val startLng: Double,
    val startHeading: Float,
    val targetLat: Double,
    val targetLng: Double,
    val targetHeading: Float,
    val startedAtNanos: Long
) {
    fun sample(nowNanos: Long, durationNanos: Long = 950_000_000L): Pair<LatLng, Float> {
        val t = if (durationNanos <= 0L) 1f else {
            ((nowNanos - startedAtNanos).toFloat() / durationNanos.toFloat()).coerceIn(0f, 1f)
        }
        val eased = easeInOutRoute(t)
        val lat = startLat + (targetLat - startLat) * eased
        val lng = startLng + (targetLng - startLng) * eased
        val heading = lerpBearingDegrees(startHeading, targetHeading, eased)
        return LatLng(lat, lng) to heading
    }
}

private fun interpolateLatLng(from: LatLng, to: LatLng, t: Float): LatLng {
    val clamped = t.coerceIn(0f, 1f).toDouble()
    return LatLng(
        from.latitude + (to.latitude - from.latitude) * clamped,
        from.longitude + (to.longitude - from.longitude) * clamped
    )
}

private fun computeBearingDegrees(from: LatLng, to: LatLng): Float {
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)
    val dLng = Math.toRadians(to.longitude - from.longitude)
    val y = sin(dLng) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}

private fun lerpBearingDegrees(fromDeg: Float, toDeg: Float, t: Float): Float {
    val delta = ((((toDeg - fromDeg) % 360f) + 540f) % 360f) - 180f
    return ((fromDeg + delta * t.coerceIn(0f, 1f)) + 360f) % 360f
}

private fun easeInOutRoute(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

private fun createUberPickupDescriptor(context: Context): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val sizePx = (48 * density).roundToInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandEmerald.copy(alpha = 0.26f).toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.46f, haloPaint)

    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureBlack.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.28f, outerPaint)

    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.21f, ringPaint)

    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandEmerald.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.11f, corePaint)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun createUberDestinationDescriptor(context: Context): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val w = (38 * density).roundToInt()
    val h = (48 * density).roundToInt()
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val cx = w / 2f
    val headSize = w * 0.70f
    val left = (w - headSize) / 2f
    val top = 2f * density

    val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureBlack.toArgb()
        strokeWidth = 3.2f * density
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawLine(cx, top + headSize - 2f, cx, h - 4f * density, stemPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandRed.toArgb()
    }
    canvas.drawCircle(cx, h - 3.5f * density, 3.5f * density, dotPaint)

    val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureBlack.toArgb()
    }
    canvas.drawRoundRect(
        RectF(left, top, left + headSize, top + headSize),
        6f * density,
        6f * density,
        headPaint
    )

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandSkyTint.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * density
    }
    canvas.drawRoundRect(
        RectF(left, top, left + headSize, top + headSize),
        6f * density,
        6f * density,
        borderPaint
    )

    val innerSize = headSize * 0.34f
    val innerLeft = (w - innerSize) / 2f
    val innerTop = top + (headSize - innerSize) / 2f
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
    }
    canvas.drawRect(
        RectF(innerLeft, innerTop, innerLeft + innerSize, innerTop + innerSize),
        innerPaint
    )

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun createNearbyPlaceDescriptor(context: Context): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val sizePx = (34 * density).roundToInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandAmber.copy(alpha = 0.28f).toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.45f, haloPaint)

    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.30f, outerPaint)

    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandAmber.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.22f, corePaint)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun createCommerceDescriptor(context: Context): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val sizePx = (38 * density).roundToInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureBlack.copy(alpha = 0.35f).toArgb()
    }
    canvas.drawCircle(cx, cy + 1.5f * density, sizePx * 0.38f, shadowPaint)

    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.36f, outerPaint)

    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandEmerald.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.28f, corePaint)

    val innerDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
    }
    val boxSize = sizePx * 0.22f
    canvas.drawRoundRect(
        RectF(cx - boxSize / 2f, cy - boxSize / 2f, cx + boxSize / 2f, cy + boxSize / 2f),
        2.5f * density,
        2.5f * density,
        innerDot
    )

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun createLandmarkDescriptor(context: Context): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val sizePx = (24 * density).roundToInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.34f, outerPaint)

    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Slate700.toArgb()
    }
    canvas.drawCircle(cx, cy, sizePx * 0.24f, corePaint)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun createUberVehicleDescriptor(
    context: Context,
    isPrimary: Boolean = true
): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val w = ((if (isPrimary) 40 else 34) * density).roundToInt()
    val h = ((if (isPrimary) 64 else 54) * density).roundToInt()
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            w / 2f,
            h * 0.16f,
            w / 2f,
            0f,
            Color(0xFFFEF08A).copy(alpha = if (isPrimary) 0.38f else 0.22f).toArgb(),
            Color.Transparent.toArgb(),
            Shader.TileMode.CLAMP
        )
    }
    val beamPath = AndroidPath().apply {
        moveTo(w * 0.30f, h * 0.16f)
        lineTo(w * 0.12f, 0f)
        lineTo(w * 0.88f, 0f)
        lineTo(w * 0.70f, h * 0.16f)
        close()
    }
    canvas.drawPath(beamPath, beamPaint)

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureBlack.copy(alpha = 0.45f).toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.15f, h * 0.16f, w * 0.89f, h * 0.96f),
        11f * density,
        11f * density,
        shadowPaint
    )

    val mirrorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isPrimary) PureWhite.toArgb() else Slate300.toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.09f, h * 0.35f, w * 0.23f, h * 0.42f),
        2.5f * density,
        2.5f * density,
        mirrorPaint
    )
    canvas.drawRoundRect(
        RectF(w * 0.77f, h * 0.35f, w * 0.91f, h * 0.42f),
        2.5f * density,
        2.5f * density,
        mirrorPaint
    )

    val bodyPath = AndroidPath().apply {
        moveTo(w * 0.27f, h * 0.15f)
        quadTo(w * 0.50f, h * 0.11f, w * 0.73f, h * 0.15f)
        quadTo(w * 0.82f, h * 0.25f, w * 0.82f, h * 0.52f)
        lineTo(w * 0.80f, h * 0.85f)
        quadTo(w * 0.76f, h * 0.93f, w * 0.50f, h * 0.93f)
        quadTo(w * 0.24f, h * 0.93f, w * 0.20f, h * 0.85f)
        lineTo(w * 0.18f, h * 0.52f)
        quadTo(w * 0.18f, h * 0.25f, w * 0.27f, h * 0.15f)
        close()
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            w * 0.18f,
            h * 0.15f,
            w * 0.82f,
            h * 0.92f,
            if (isPrimary) PureWhite.toArgb() else Color(0xFFF8FAFC).toArgb(),
            Color(0xFFCBD5E1).toArgb(),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawPath(bodyPath, bodyPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isPrimary) BrandEmerald.toArgb() else Slate700.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = if (isPrimary) 2.2f * density else 1.4f * density
    }
    canvas.drawPath(bodyPath, borderPaint)

    val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color(0xFF0F172A).toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.25f, h * 0.31f, w * 0.75f, h * 0.78f),
        6f * density,
        6f * density,
        glassPaint
    )

    val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.copy(alpha = 0.14f).toArgb()
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawLine(w * 0.30f, h * 0.36f, w * 0.58f, h * 0.42f, sheenPaint)

    val roofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isPrimary) PureWhite.toArgb() else Color(0xFFF1F5F9).toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.30f, h * 0.45f, w * 0.70f, h * 0.67f),
        4f * density,
        4f * density,
        roofPaint
    )

    if (isPrimary) {
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BrandEmerald.toArgb()
        }
        canvas.drawRoundRect(
            RectF(w * 0.37f, h * 0.52f, w * 0.63f, h * 0.60f),
            2.5f * density,
            2.5f * density,
            badgePaint
        )
    }

    val headlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color(0xFFFEF08A).toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.26f, h * 0.15f, w * 0.38f, h * 0.19f),
        2f * density,
        2f * density,
        headlightPaint
    )
    canvas.drawRoundRect(
        RectF(w * 0.62f, h * 0.15f, w * 0.74f, h * 0.19f),
        2f * density,
        2f * density,
        headlightPaint
    )

    val taillightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BrandRed.toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.25f, h * 0.87f, w * 0.38f, h * 0.91f),
        1.8f * density,
        1.8f * density,
        taillightPaint
    )
    canvas.drawRoundRect(
        RectF(w * 0.62f, h * 0.87f, w * 0.75f, h * 0.91f),
        1.8f * density,
        1.8f * density,
        taillightPaint
    )

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun createDidiMotoDescriptor(context: Context): BitmapDescriptor {
    val density = context.resources.displayMetrics.density
    val w = (30 * density).roundToInt()
    val h = (50 * density).roundToInt()
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            w / 2f,
            h * 0.18f,
            w / 2f,
            0f,
            Color(0xFFBAE6FD).copy(alpha = 0.32f).toArgb(),
            Color.Transparent.toArgb(),
            Shader.TileMode.CLAMP
        )
    }
    val beamPath = AndroidPath().apply {
        moveTo(w * 0.40f, h * 0.18f)
        lineTo(w * 0.18f, 0f)
        lineTo(w * 0.82f, 0f)
        lineTo(w * 0.60f, h * 0.18f)
        close()
    }
    canvas.drawPath(beamPath, beamPaint)

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureBlack.copy(alpha = 0.42f).toArgb()
    }
    canvas.drawRoundRect(
        RectF(w * 0.24f, h * 0.20f, w * 0.82f, h * 0.92f),
        8f * density,
        8f * density,
        shadowPaint
    )

    val tirePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Slate900.toArgb() }
    canvas.drawRoundRect(RectF(w * 0.42f, h * 0.14f, w * 0.58f, h * 0.30f), 3f * density, 3f * density, tirePaint)
    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Slate300.toArgb()
        strokeWidth = 2.6f * density
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawLine(w * 0.22f, h * 0.30f, w * 0.78f, h * 0.30f, barPaint)

    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BrandBlue.toArgb() }
    canvas.drawRoundRect(RectF(w * 0.34f, h * 0.26f, w * 0.66f, h * 0.82f), 5f * density, 5f * density, framePaint)

    val helmetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PureWhite.toArgb() }
    canvas.drawCircle(w * 0.50f, h * 0.44f, w * 0.18f, helmetPaint)
    val visorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Slate900.toArgb() }
    canvas.drawRoundRect(RectF(w * 0.36f, h * 0.30f, w * 0.64f, h * 0.38f), 2f * density, 2f * density, visorPaint)

    val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BrandEmerald.toArgb() }
    canvas.drawRoundRect(RectF(w * 0.27f, h * 0.57f, w * 0.73f, h * 0.86f), 4f * density, 4f * density, boxPaint)
    val boxBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PureWhite.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 1.4f * density
    }
    canvas.drawRoundRect(RectF(w * 0.27f, h * 0.57f, w * 0.73f, h * 0.86f), 4f * density, 4f * density, boxBorder)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

@SuppressLint("MissingPermission")
@Composable
fun ViaKaabInteractiveMap(
    pickupLatLng: LatLng?,
    pickupTitle: String,
    pickupSnippet: String,
    destinationLatLng: LatLng?,
    destinationTitle: String,
    destinationSnippet: String,
    routeColor: Color,
    routePolylinePoints: List<LatLng> = emptyList(),
    hasLocationPermission: Boolean,
    landmarks: List<CarrilloLandmark>,
    onlineUnits: List<OnlineMapUnit> = emptyList(),
    driverLatLng: LatLng? = null,
    driverLabel: String = "Unidad ViaKaab",
    isSearchingDrivers: Boolean = false,
    isRouteCalculating: Boolean = false,
    routeErrorMessage: String? = null,
    onRetryRoute: (() -> Unit)? = null,
    etaMinutes: Int? = null,
    topOverlayReserveDp: Dp = 96.dp,
    bottomOverlayReserveDp: Dp = 260.dp,
    badgeTopPaddingDp: Dp = 18.dp,
    showTopStatusPill: Boolean = true,
    recenterTrigger: Int = 0,
    mapLayerMode: GoogleMapLayerMode = GoogleMapLayerMode.DARK_NOCTURNE,
    isTrafficEnabled: Boolean = true,
    alternativeRoutes: List<List<LatLng>> = emptyList(),
    onSelectAlternativeRoute: ((Int) -> Unit)? = null,
    nearbyPlaces: List<GoogleNearbyPlace> = emptyList(),
    onNearbyPlaceSelected: ((GoogleNearbyPlace) -> Unit)? = null,
    commerces: List<LocalCommerce> = emptyList(),
    onCommerceSelected: ((LocalCommerce) -> Unit)? = null,
    onLandmarkSelected: ((CarrilloLandmark) -> Unit)? = null,
    onNativePoiTap: ((LatLng, String) -> Unit)? = null,
    onMapTap: ((LatLng) -> Unit)? = null,
    onGoogleMapReady: ((GoogleMap) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val useGoogleMaps = remember(context) { hasConfiguredGoogleMapsKey(context) }
    val defaultCameraCenter = remember { VerifiedLocationCatalog.mapCenterFcp.latLng }

    // Combine real online units + assigned driver (only if genuinely active; zero fake cars)
    val effectiveUnits = remember(onlineUnits, driverLatLng, driverLabel) {
        if (driverLatLng != null && onlineUnits.none { it.isPrimary }) {
            onlineUnits + OnlineMapUnit(
                id = "assigned_driver_unit",
                label = driverLabel,
                vehicleType = MapVehicleType.CAR,
                role = com.example.viakaab.model.UserRole.DRIVER,
                lat = driverLatLng.latitude,
                lng = driverLatLng.longitude,
                headingDegrees = 0f,
                isPrimary = true
            )
        } else {
            onlineUnits
        }
    }

    // Smooth Uber/DiDi telemetry tween per real unit ID
    val unitTweens = remember { mutableStateMapOf<String, UnitTelemetryTween>() }
    var lastFrameNanos by remember { mutableStateOf(0L) }
    LaunchedEffect(effectiveUnits) {
        val now = System.nanoTime()
        val activeIds = effectiveUnits.map { it.id }.toSet()
        unitTweens.keys.filterNot { it in activeIds }.forEach { unitTweens.remove(it) }
        effectiveUnits.forEach { unit ->
            val existing = unitTweens[unit.id]
            if (existing == null) {
                unitTweens[unit.id] = UnitTelemetryTween(
                    unit = unit,
                    startLat = unit.lat,
                    startLng = unit.lng,
                    startHeading = unit.headingDegrees,
                    targetLat = unit.lat,
                    targetLng = unit.lng,
                    targetHeading = unit.headingDegrees,
                    startedAtNanos = now
                )
            } else if (
                existing.targetLat != unit.lat ||
                existing.targetLng != unit.lng ||
                existing.targetHeading != unit.headingDegrees
            ) {
                val (curPos, curHeading) = existing.sample(lastFrameNanos.takeIf { it > 0L } ?: now)
                unitTweens[unit.id] = UnitTelemetryTween(
                    unit = unit,
                    startLat = curPos.latitude,
                    startLng = curPos.longitude,
                    startHeading = curHeading,
                    targetLat = unit.lat,
                    targetLng = unit.lng,
                    targetHeading = unit.headingDegrees,
                    startedAtNanos = now
                )
            }
        }
    }

    if (useGoogleMaps) {
        val mapView = rememberMapViewWithLifecycle()
        var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }
        val unitMarkers = remember { mutableStateMapOf<String, Marker>() }
        val nearbyMarkerMap = remember { mutableStateMapOf<Marker, GoogleNearbyPlace>() }
        val commerceMarkerMap = remember { mutableStateMapOf<Marker, LocalCommerce>() }
        val landmarkMarkerMap = remember { mutableStateMapOf<Marker, CarrilloLandmark>() }
        val altRouteMap = remember { mutableStateMapOf<Polyline, Int>() }
        var pickupMarker by remember { mutableStateOf<Marker?>(null) }
        var destinationMarker by remember { mutableStateOf<Marker?>(null) }
        var routeGlowPolyline by remember { mutableStateOf<Polyline?>(null) }
        var routeCorePolyline by remember { mutableStateOf<Polyline?>(null) }
        var sonarCircleOuter by remember { mutableStateOf<Circle?>(null) }
        var sonarCircleInner by remember { mutableStateOf<Circle?>(null) }
        var activeCurvedRoute by remember { mutableStateOf<List<LatLng>>(emptyList()) }
        var cameraPickupAnchor by remember { mutableStateOf<LatLng?>(null) }
        var pickupAnchorVersion by remember { mutableIntStateOf(0) }
        var lastFramedDest by remember { mutableStateOf<LatLng?>(null) }
        var lastFramedRouteCount by remember { mutableIntStateOf(0) }

        LaunchedEffect(googleMapRef, mapLayerMode, isTrafficEnabled, isDarkSurface) {
            val gMap = googleMapRef ?: return@LaunchedEffect
            when (mapLayerMode) {
                GoogleMapLayerMode.DARK_NOCTURNE -> {
                    gMap.mapType = GoogleMap.MAP_TYPE_NORMAL
                    runCatching {
                        if (isDarkSurface) {
                            gMap.setMapStyle(MapStyleOptions(UBER_DARK_MAP_STYLE_JSON))
                        } else {
                            gMap.setMapStyle(null)
                        }
                    }
                }
                GoogleMapLayerMode.STANDARD -> {
                    gMap.mapType = GoogleMap.MAP_TYPE_NORMAL
                    runCatching { gMap.setMapStyle(null) }
                }
                GoogleMapLayerMode.SATELLITE -> {
                    gMap.mapType = GoogleMap.MAP_TYPE_SATELLITE
                    runCatching { gMap.setMapStyle(null) }
                }
                GoogleMapLayerMode.HYBRID -> {
                    gMap.mapType = GoogleMap.MAP_TYPE_HYBRID
                    runCatching { gMap.setMapStyle(null) }
                }
                GoogleMapLayerMode.TERRAIN -> {
                    gMap.mapType = GoogleMap.MAP_TYPE_TERRAIN
                    runCatching { gMap.setMapStyle(null) }
                }
            }
            gMap.isTrafficEnabled = isTrafficEnabled
        }

        LaunchedEffect(pickupLatLng, destinationLatLng, recenterTrigger) {
            val currentPickup = pickupLatLng
            if (currentPickup == null) {
                cameraPickupAnchor = null
                pickupAnchorVersion++
                return@LaunchedEffect
            }
            val anchor = cameraPickupAnchor
            val movedMeters = if (anchor != null) {
                val dLat = currentPickup.latitude - anchor.latitude
                val dLng = (currentPickup.longitude - anchor.longitude) *
                    cos(Math.toRadians((currentPickup.latitude + anchor.latitude) * 0.5))
                111_320.0 * hypot(dLat, dLng)
            } else {
                Double.MAX_VALUE
            }
            if (anchor == null || movedMeters > 90.0 || lastFramedDest != destinationLatLng) {
                cameraPickupAnchor = currentPickup
                pickupAnchorVersion++
            }
        }

        val effectiveUnitsKey = effectiveUnits.map { "${it.id}:${it.vehicleType}:${it.isPrimary}:${it.label}" }

        val nearbyPlacesKey = nearbyPlaces.map { it.placeId }
        val commercesKey = commerces.map { "${it.id}:${it.lat}:${it.lng}" }
        val landmarksKey = landmarks.map { it.id }
        val altRoutesKey = alternativeRoutes.map { it.size }

        LaunchedEffect(googleMapRef, topOverlayReserveDp, bottomOverlayReserveDp) {
            val gMap = googleMapRef ?: return@LaunchedEffect
            val topPadPx = with(density) { topOverlayReserveDp.roundToPx() }
            val bottomPadPx = with(density) { bottomOverlayReserveDp.roundToPx() }
            val sidePadPx = with(density) { 14.dp.roundToPx() }
            gMap.setPadding(sidePadPx, topPadPx, sidePadPx, bottomPadPx)
        }

        LaunchedEffect(
            googleMapRef,
            pickupAnchorVersion,
            destinationLatLng,
            routeColor,
            effectiveUnitsKey,
            nearbyPlacesKey,
            commercesKey,
            landmarksKey,
            altRoutesKey,
            isSearchingDrivers,
            destinationTitle,
            hasLocationPermission,
            recenterTrigger
        ) {
            val gMap = googleMapRef ?: return@LaunchedEffect
            gMap.clear()
            unitMarkers.clear()
            nearbyMarkerMap.clear()
            commerceMarkerMap.clear()
            landmarkMarkerMap.clear()
            altRouteMap.clear()
            pickupMarker = null
            destinationMarker = null
            routeGlowPolyline = null
            routeCorePolyline = null
            sonarCircleOuter = null
            sonarCircleInner = null

            if (hasLocationPermission) {
                runCatching { gMap.isMyLocationEnabled = true }
            }
            val topPadPx = with(density) { topOverlayReserveDp.roundToPx() }
            val bottomPadPx = with(density) { bottomOverlayReserveDp.roundToPx() }
            val sidePadPx = with(density) { 14.dp.roundToPx() }
            gMap.setPadding(sidePadPx, topPadPx, sidePadPx, bottomPadPx)

            if (pickupLatLng != null) {
                // Dual radar sonar circles around confirmed pickup point
                sonarCircleOuter = gMap.addCircle(
                    CircleOptions()
                        .center(pickupLatLng)
                        .radius(90.0)
                        .strokeWidth(3f)
                        .strokeColor(BrandEmerald.copy(alpha = 0.55f).toArgb())
                        .fillColor(BrandEmerald.copy(alpha = 0.14f).toArgb())
                )
                sonarCircleInner = gMap.addCircle(
                    CircleOptions()
                        .center(pickupLatLng)
                        .radius(45.0)
                        .strokeWidth(2.5f)
                        .strokeColor(BrandSkyTint.copy(alpha = 0.45f).toArgb())
                        .fillColor(BrandBlue.copy(alpha = 0.10f).toArgb())
                )

                pickupMarker = gMap.addMarker(
                    MarkerOptions()
                        .position(pickupLatLng)
                        .title(pickupTitle)
                        .snippet(pickupSnippet)
                        .anchor(0.5f, 0.5f)
                        .zIndex(5f)
                        .icon(createUberPickupDescriptor(context))
                )
            }

            // Only render REAL active online drivers/delivery riders
            effectiveUnits.forEach { unit ->
                val descriptor = when (unit.vehicleType) {
                    MapVehicleType.MOTO -> createDidiMotoDescriptor(context)
                    MapVehicleType.CAR -> createUberVehicleDescriptor(context, isPrimary = unit.isPrimary)
                }
                val snippetText = if (unit.vehicleType == MapVehicleType.MOTO) {
                    "Repartidor en línea · ${unit.role.displayName}"
                } else {
                    "Conductor en línea · ${unit.role.displayName}"
                }
                gMap.addMarker(
                    MarkerOptions()
                        .position(LatLng(unit.lat, unit.lng))
                        .title(unit.label)
                        .snippet(snippetText)
                        .anchor(0.5f, 0.5f)
                        .flat(true)
                        .zIndex(if (unit.isPrimary) 6f else 4f)
                        .rotation(unit.headingDegrees)
                        .icon(descriptor)
                )?.let { marker ->
                    unitMarkers[unit.id] = marker
                }
            }

            val validCommerces = commerces.filter { ViaKaabValidation.isValidCoordinate(it.lat, it.lng) }
            if (validCommerces.isNotEmpty()) {
                val storeIcon = createCommerceDescriptor(context)
                validCommerces.forEach { commerce ->
                    gMap.addMarker(
                        MarkerOptions()
                            .position(LatLng(commerce.lat, commerce.lng))
                            .title(commerce.name)
                            .snippet("${commerce.category.label} · ${commerce.neighborhood} · Envío $${commerce.deliveryFeeMxn} MXN")
                            .anchor(0.5f, 0.5f)
                            .zIndex(3.6f)
                            .icon(storeIcon)
                    )?.let { marker ->
                        commerceMarkerMap[marker] = commerce
                    }
                }
            }

            if (nearbyPlaces.isNotEmpty()) {
                val poiIcon = createNearbyPlaceDescriptor(context)
                nearbyPlaces.forEach { place ->
                    val ratingSuffix = place.rating?.let { " · ★ $it" }.orEmpty()
                    gMap.addMarker(
                        MarkerOptions()
                            .position(place.latLng)
                            .title(place.name)
                            .snippet("${place.vicinity}$ratingSuffix")
                            .anchor(0.5f, 0.5f)
                            .zIndex(3.5f)
                            .icon(poiIcon)
                    )?.let { marker ->
                        nearbyMarkerMap[marker] = place
                    }
                }
            }

            if (landmarks.isNotEmpty()) {
                val lmIcon = createLandmarkDescriptor(context)
                landmarks.forEach { landmark ->
                    gMap.addMarker(
                        MarkerOptions()
                            .position(landmark.latLng)
                            .title(landmark.label)
                            .snippet(landmark.zone)
                            .anchor(0.5f, 0.5f)
                            .zIndex(2.2f)
                            .icon(lmIcon)
                    )?.let { marker ->
                        landmarkMarkerMap[marker] = landmark
                    }
                }
            }

            if (destinationLatLng != null) {
                val initialRoutePoints = if (pickupLatLng != null && routePolylinePoints.size >= 2) {
                    ensureRouteEndpointsAnchored(pickupLatLng, destinationLatLng, routePolylinePoints)
                } else {
                    emptyList()
                }
                activeCurvedRoute = initialRoutePoints

                alternativeRoutes.forEachIndexed { altIdx, altPts ->
                    if (altPts.size >= 2) {
                        val anchoredAlt = if (pickupLatLng != null) {
                            ensureRouteEndpointsAnchored(pickupLatLng, destinationLatLng, altPts)
                        } else {
                            altPts
                        }
                        gMap.addPolyline(
                            PolylineOptions()
                                .addAll(anchoredAlt)
                                .color(Slate400.copy(alpha = 0.55f).toArgb())
                                .width(7f)
                                .clickable(true)
                                .jointType(JointType.ROUND)
                                .startCap(RoundCap())
                                .endCap(RoundCap())
                                .zIndex(0.5f)
                        )?.let { poly ->
                            altRouteMap[poly] = altIdx
                        }
                    }
                }

                destinationMarker = gMap.addMarker(
                    MarkerOptions()
                        .position(destinationLatLng)
                        .title(destinationTitle)
                        .snippet(destinationSnippet)
                        .anchor(0.5f, 0.92f)
                        .zIndex(5f)
                        .icon(createUberDestinationDescriptor(context))
                )

                if (initialRoutePoints.size >= 2) {
                    routeGlowPolyline = gMap.addPolyline(
                        PolylineOptions()
                            .addAll(initialRoutePoints)
                            .color(PureBlack.copy(alpha = 0.52f).toArgb())
                            .width(15f)
                            .jointType(JointType.ROUND)
                            .startCap(RoundCap())
                            .endCap(RoundCap())
                            .zIndex(1f)
                    )
                    routeCorePolyline = gMap.addPolyline(
                        PolylineOptions()
                            .addAll(initialRoutePoints)
                            .color(routeColor.toArgb())
                            .width(10f)
                            .jointType(JointType.ROUND)
                            .startCap(RoundCap())
                            .endCap(RoundCap())
                            .zIndex(2f)
                    )
                }

                lastFramedDest = destinationLatLng
                lastFramedRouteCount = routePolylinePoints.size
                runCatching {
                    val builder = LatLngBounds.Builder().include(destinationLatLng)
                    pickupLatLng?.let { builder.include(it) }
                    initialRoutePoints.forEach { builder.include(it) }
                    effectiveUnits.forEach { builder.include(LatLng(it.lat, it.lng)) }
                    val bounds = builder.build()
                    val padPx = with(density) { 56.dp.roundToPx() }
                    runCatching {
                        gMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padPx))
                    }.onFailure {
                        gMap.setOnMapLoadedCallback {
                            runCatching { gMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padPx)) }
                        }
                    }
                }
            } else {
                lastFramedDest = null
                lastFramedRouteCount = 0
                activeCurvedRoute = emptyList()
                val camTarget = effectiveUnits.firstOrNull { it.isPrimary }?.let {
                    LatLng(it.lat, it.lng)
                } ?: pickupLatLng ?: defaultCameraCenter
                val zoomLevel = if (pickupLatLng == null && effectiveUnits.isEmpty()) 14.8f else 15.6f
                val camPos = CameraPosition.Builder()
                    .target(camTarget)
                    .zoom(zoomLevel)
                    .tilt(38f)
                    .build()
                gMap.animateCamera(CameraUpdateFactory.newCameraPosition(camPos))
            }
        }

        // Update pickup pin + sonar circles smoothly in-place without clearing markers or resetting camera
        LaunchedEffect(googleMapRef, pickupLatLng, pickupTitle, pickupSnippet) {
            if (googleMapRef == null || pickupLatLng == null) return@LaunchedEffect
            pickupMarker?.apply {
                position = pickupLatLng
                title = pickupTitle
                snippet = pickupSnippet
            }
            sonarCircleOuter?.center = pickupLatLng
            sonarCircleInner?.center = pickupLatLng
        }

        // Smoothly update street route polylines in-place as real street route arrives
        LaunchedEffect(googleMapRef, routePolylinePoints, pickupLatLng, destinationLatLng) {
            val gMap = googleMapRef ?: return@LaunchedEffect
            if (destinationLatLng == null) return@LaunchedEffect
            val updated = if (pickupLatLng != null && routePolylinePoints.size >= 2) {
                ensureRouteEndpointsAnchored(pickupLatLng, destinationLatLng, routePolylinePoints)
            } else {
                emptyList()
            }
            activeCurvedRoute = updated
            if (updated.size >= 2) {
                if (routeGlowPolyline == null) {
                    routeGlowPolyline = gMap.addPolyline(
                        PolylineOptions()
                            .addAll(updated)
                            .color(PureBlack.copy(alpha = 0.52f).toArgb())
                            .width(15f)
                            .jointType(JointType.ROUND)
                            .startCap(RoundCap())
                            .endCap(RoundCap())
                            .zIndex(1f)
                    )
                } else {
                    routeGlowPolyline?.points = updated
                }
                if (routeCorePolyline == null) {
                    routeCorePolyline = gMap.addPolyline(
                        PolylineOptions()
                            .addAll(updated)
                            .color(routeColor.toArgb())
                            .width(10f)
                            .jointType(JointType.ROUND)
                            .startCap(RoundCap())
                            .endCap(RoundCap())
                            .zIndex(2f)
                    )
                } else {
                    routeCorePolyline?.points = updated
                }
            } else {
                routeGlowPolyline?.remove()
                routeCorePolyline?.remove()
                routeGlowPolyline = null
                routeCorePolyline = null
            }

            if (updated.size >= 2 &&
                (lastFramedDest != destinationLatLng || lastFramedRouteCount < 2)
            ) {
                lastFramedDest = destinationLatLng
                lastFramedRouteCount = routePolylinePoints.size
                runCatching {
                    val builder = LatLngBounds.Builder().include(destinationLatLng)
                    pickupLatLng?.let { builder.include(it) }
                    updated.forEach { builder.include(it) }
                    val padPx = with(density) { 56.dp.roundToPx() }
                    gMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padPx))
                }
            }
        }

        // Frame-synced smooth Uber/DiDi telemetry tweening, radar sonar & route shimmer (~30fps JNI updates)
        LaunchedEffect(googleMapRef, pickupLatLng, destinationLatLng, isSearchingDrivers) {
            if (googleMapRef == null) return@LaunchedEffect
            var startNanos = 0L
            var lastUpdateNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    lastFrameNanos = frameNanos
                    if (startNanos == 0L) startNanos = frameNanos
                    if (frameNanos - lastUpdateNanos >= 33_000_000L) {
                        lastUpdateNanos = frameNanos
                        val elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
                        val nowWallNanos = System.nanoTime()

                        // 1. Glide real online unit markers smoothly to latest GPS fix & bearing
                        unitTweens.forEach { (id, tween) ->
                            val marker = unitMarkers[id] ?: return@forEach
                            val (pos, bearing) = tween.sample(nowWallNanos)
                            marker.position = pos
                            marker.rotation = bearing
                        }

                        // 2. Pulse radar sonar waves around pickup / active search
                        val waveSpeed = if (isSearchingDrivers) 1.55f else 2.4f
                        val outerT = (elapsedSec / waveSpeed) % 1f
                        val innerT = ((elapsedSec / waveSpeed) + 0.5f) % 1f
                        val maxRadiusMeters = if (isSearchingDrivers) 290.0 else 160.0
                        sonarCircleOuter?.apply {
                            radius = 25.0 + outerT * maxRadiusMeters
                            strokeColor = BrandEmerald.copy(alpha = (1f - outerT) * 0.75f).toArgb()
                            fillColor = BrandEmerald.copy(alpha = (1f - outerT) * 0.18f).toArgb()
                        }
                        sonarCircleInner?.apply {
                            radius = 25.0 + innerT * maxRadiusMeters
                            strokeColor = BrandEmerald.copy(alpha = (1f - innerT) * 0.45f).toArgb()
                            fillColor = BrandEmerald.copy(alpha = (1f - innerT) * 0.10f).toArgb()
                        }
                    }
                }
            }
        }

        val latestOnMapTap by rememberUpdatedState(onMapTap)
        val latestOnNativePoiTap by rememberUpdatedState(onNativePoiTap)
        val latestOnNearbyPlaceSelected by rememberUpdatedState(onNearbyPlaceSelected)
        val latestOnCommerceSelected by rememberUpdatedState(onCommerceSelected)
        val latestOnLandmarkSelected by rememberUpdatedState(onLandmarkSelected)
        val latestOnSelectAlternativeRoute by rememberUpdatedState(onSelectAlternativeRoute)

        Box(modifier = modifier.fillMaxSize()) {
            AndroidView(
                factory = {
                    mapView.apply {
                        getMapAsync { gMap ->
                            runCatching {
                                gMap.setMapStyle(MapStyleOptions(UBER_DARK_MAP_STYLE_JSON))
                            }
                            gMap.isBuildingsEnabled = true
                            gMap.isIndoorEnabled = true
                            gMap.isTrafficEnabled = isTrafficEnabled
                            gMap.uiSettings.isMapToolbarEnabled = false
                            gMap.uiSettings.isCompassEnabled = true
                            gMap.uiSettings.isMyLocationButtonEnabled = false
                            gMap.uiSettings.isZoomGesturesEnabled = true
                            gMap.uiSettings.isTiltGesturesEnabled = true
                            gMap.uiSettings.isRotateGesturesEnabled = true
                            googleMapRef = gMap
                            onGoogleMapReady?.invoke(gMap)
                            gMap.moveCamera(
                                CameraUpdateFactory.newCameraPosition(
                                    CameraPosition.Builder()
                                        .target(pickupLatLng ?: defaultCameraCenter)
                                        .zoom(if (pickupLatLng == null) 14.8f else 15.6f)
                                        .tilt(38f)
                                        .build()
                                )
                            )
                            gMap.setOnMapClickListener { latLng ->
                                latestOnMapTap?.invoke(latLng)
                            }
                            gMap.setOnPoiClickListener { poi ->
                                latestOnNativePoiTap?.invoke(poi.latLng, poi.name)
                            }
                            gMap.setOnMarkerClickListener { marker ->
                                val commerce = commerceMarkerMap[marker]
                                val nearby = nearbyMarkerMap[marker]
                                val landmark = landmarkMarkerMap[marker]
                                when {
                                    commerce != null && latestOnCommerceSelected != null -> {
                                        marker.showInfoWindow()
                                        latestOnCommerceSelected?.invoke(commerce)
                                        true
                                    }
                                    nearby != null && latestOnNearbyPlaceSelected != null -> {
                                        marker.showInfoWindow()
                                        latestOnNearbyPlaceSelected?.invoke(nearby)
                                        true
                                    }
                                    landmark != null && latestOnLandmarkSelected != null -> {
                                        marker.showInfoWindow()
                                        latestOnLandmarkSelected?.invoke(landmark)
                                        true
                                    }
                                    else -> false
                                }
                            }
                            gMap.setOnPolylineClickListener { poly ->
                                val altIdx = altRouteMap[poly]
                                if (altIdx != null) {
                                    latestOnSelectAlternativeRoute?.invoke(altIdx)
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            MapTopStatusOverlay(
                showTopStatusPill = showTopStatusPill,
                onlineCount = effectiveUnits.size,
                isSearchingDrivers = isSearchingDrivers,
                hasAssignedDriver = effectiveUnits.any { it.isPrimary } && destinationLatLng != null && etaMinutes != null,
                etaMinutes = etaMinutes,
                driverLabel = driverLabel,
                isRouteCalculating = isRouteCalculating,
                routeErrorMessage = routeErrorMessage,
                onRetryRoute = onRetryRoute,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(top = badgeTopPaddingDp, start = 16.dp, end = 16.dp)
            )
        }
    } else {
        InteractiveCarrilloMapCanvas(
            pickupLatLng = pickupLatLng,
            pickupTitle = pickupTitle,
            destinationLatLng = destinationLatLng,
            destinationTitle = destinationTitle,
            routeColor = routeColor,
            routePolylinePoints = routePolylinePoints,
            landmarks = landmarks,
            commerces = commerces,
            nearbyPlaces = nearbyPlaces,
            onCommerceSelected = onCommerceSelected,
            onNearbyPlaceSelected = onNearbyPlaceSelected,
            onLandmarkSelected = onLandmarkSelected,
            isDarkMapMode = isDarkSurface && mapLayerMode == GoogleMapLayerMode.DARK_NOCTURNE,
            effectiveUnits = effectiveUnits,
            unitTweens = unitTweens,
            driverLabel = driverLabel,
            isSearchingDrivers = isSearchingDrivers,
            isRouteCalculating = isRouteCalculating,
            routeErrorMessage = routeErrorMessage,
            onRetryRoute = onRetryRoute,
            etaMinutes = etaMinutes,
            topOverlayReserveDp = topOverlayReserveDp,
            bottomOverlayReserveDp = bottomOverlayReserveDp,
            badgeTopPaddingDp = badgeTopPaddingDp,
            showTopStatusPill = showTopStatusPill,
            recenterTrigger = recenterTrigger,
            onMapTap = onMapTap,
            modifier = modifier
        )
    }
}

@Composable
private fun MapTopStatusOverlay(
    showTopStatusPill: Boolean,
    onlineCount: Int,
    isSearchingDrivers: Boolean,
    hasAssignedDriver: Boolean,
    etaMinutes: Int?,
    driverLabel: String,
    isRouteCalculating: Boolean,
    routeErrorMessage: String?,
    onRetryRoute: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (showTopStatusPill) {
            UberRouteStatusPill(
                onlineCount = onlineCount,
                isSearchingDrivers = isSearchingDrivers,
                hasAssignedDriver = hasAssignedDriver,
                etaMinutes = etaMinutes,
                driverLabel = driverLabel
            )
        }
        if (isRouteCalculating) {
            if (showTopStatusPill) {
                Spacer(modifier = Modifier.size(6.dp))
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PureBlack.copy(alpha = 0.88f))
                    .border(1.dp, BrandBlue.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    color = BrandBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "Calculando ruta...",
                    color = PureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        } else if (!routeErrorMessage.isNullOrBlank()) {
            if (showTopStatusPill) {
                Spacer(modifier = Modifier.size(6.dp))
            }
            Row(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PureBlack.copy(alpha = 0.92f))
                    .border(1.dp, BrandRed.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .let { base ->
                        if (onRetryRoute != null) base.clickable { onRetryRoute() } else base
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = BrandRed,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = routeErrorMessage,
                    color = PureWhite,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (onRetryRoute != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reintentar ruta",
                        tint = BrandEmerald,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UberRouteStatusPill(
    onlineCount: Int,
    isSearchingDrivers: Boolean,
    hasAssignedDriver: Boolean,
    etaMinutes: Int?,
    driverLabel: String,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "status_pill_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "status_dot_alpha"
    )

    val dotColor = when {
        isSearchingDrivers || onlineCount > 0 -> BrandEmerald
        else -> Slate400
    }
    val text = when {
        isSearchingDrivers -> "Buscando unidades en línea..."
        hasAssignedDriver -> "$driverLabel · ~${etaMinutes ?: 3} min"
        onlineCount == 1 -> "1 unidad en línea"
        onlineCount > 1 -> "$onlineCount unidades en línea"
        else -> "0 unidades en línea"
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PureBlack.copy(alpha = 0.88f))
            .border(
                width = 1.dp,
                color = if (isSearchingDrivers || onlineCount > 0) {
                    BrandEmerald.copy(alpha = 0.65f)
                } else {
                    Slate700
                },
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = if (isSearchingDrivers || onlineCount > 0) dotAlpha else 0.85f))
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = text,
            color = if (onlineCount > 0 || isSearchingDrivers || hasAssignedDriver) PureWhite else Slate300,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class CachedMapTile(
    val bitmap: ImageBitmap,
    val isLightOsm: Boolean
)

private object MapTileRepository {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private val memoryCache = LruCache<String, CachedMapTile>(96)
    private val inFlightKeys = ConcurrentHashMap.newKeySet<String>()
    private val recentFailureAtMs = ConcurrentHashMap<String, Long>()

    // Luminance-based Google Maps Night palette (#1D252D land, #252F34 parks, crisp #CDD3DB street labels — zero purple blobs)
    val osmDarkColorFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                -0.25f, -0.49f, -0.10f, 0f, 230f,
                -0.26f, -0.45f, -0.12f, 0f, 236f,
                -0.24f, -0.50f, -0.09f, 0f, 244f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    fun getCached(key: String): CachedMapTile? = memoryCache.get(key)

    suspend fun fetchTile(context: Context, zoom: Int, x: Int, y: Int): Boolean {
        val key = "${zoom}_${x}_${y}"
        if (memoryCache.get(key) != null) return false
        val lastFail = recentFailureAtMs[key] ?: 0L
        if (System.currentTimeMillis() - lastFail < 15_000L) return false
        if (!inFlightKeys.add(key)) return false

        return try {
            withContext(Dispatchers.IO) {
                val diskDir = File(context.cacheDir, "viakaab_tiles_v2")
                if (!diskDir.exists()) diskDir.mkdirs()
                val osmFile = File(diskDir, "${key}_osm.png")

                if (osmFile.exists() && osmFile.length() > 120L) {
                    BitmapFactory.decodeFile(osmFile.absolutePath)?.let { bmp ->
                        memoryCache.put(key, CachedMapTile(bmp.asImageBitmap(), isLightOsm = true))
                        return@withContext true
                    }
                }

                val osmUrl = "https://tile.openstreetmap.org/$zoom/$x/$y.png"
                val osmBytes = downloadBytes(osmUrl)
                if (osmBytes != null) {
                    val bmp = BitmapFactory.decodeByteArray(osmBytes, 0, osmBytes.size)
                    if (bmp != null) {
                        runCatching { osmFile.writeBytes(osmBytes) }
                        memoryCache.put(key, CachedMapTile(bmp.asImageBitmap(), isLightOsm = true))
                        return@withContext true
                    }
                }

                recentFailureAtMs[key] = System.currentTimeMillis()
                false
            }
        } finally {
            inFlightKeys.remove(key)
        }
    }

    private fun downloadBytes(url: String): ByteArray? {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "ViaKaabAndroid/1.0 (Felipe Carrillo Puerto)")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    response.body?.bytes()?.takeIf { it.size > 120 }
                } else {
                    null
                }
            }
        }.getOrNull()
    }
}

private fun lngToWorldTileX(lng: Double, zoom: Double): Double {
    val n = 2.0.pow(zoom)
    return ((lng + 180.0) / 360.0) * n
}

private fun latToWorldTileY(lat: Double, zoom: Double): Double {
    val clampedLat = lat.coerceIn(-85.05112878, 85.05112878)
    val latRad = Math.toRadians(clampedLat)
    val n = 2.0.pow(zoom)
    return (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n
}

private fun worldTileToLatLng(tileX: Double, tileY: Double, zoom: Double): LatLng {
    val n = 2.0.pow(zoom)
    val lng = tileX / n * 360.0 - 180.0
    val latRad = atan(sinh(PI * (1.0 - 2.0 * tileY / n)))
    return LatLng(Math.toDegrees(latRad), lng)
}

@Composable
private fun InteractiveCarrilloMapCanvas(
    pickupLatLng: LatLng?,
    pickupTitle: String,
    destinationLatLng: LatLng?,
    destinationTitle: String,
    routeColor: Color,
    routePolylinePoints: List<LatLng> = emptyList(),
    landmarks: List<CarrilloLandmark>,
    commerces: List<LocalCommerce> = emptyList(),
    nearbyPlaces: List<GoogleNearbyPlace> = emptyList(),
    onCommerceSelected: ((LocalCommerce) -> Unit)? = null,
    onNearbyPlaceSelected: ((GoogleNearbyPlace) -> Unit)? = null,
    onLandmarkSelected: ((CarrilloLandmark) -> Unit)? = null,
    isDarkMapMode: Boolean = true,
    effectiveUnits: List<OnlineMapUnit>,
    unitTweens: Map<String, UnitTelemetryTween>,
    driverLabel: String,
    isSearchingDrivers: Boolean,
    isRouteCalculating: Boolean,
    routeErrorMessage: String?,
    onRetryRoute: (() -> Unit)?,
    etaMinutes: Int?,
    topOverlayReserveDp: Dp,
    bottomOverlayReserveDp: Dp,
    badgeTopPaddingDp: Dp,
    showTopStatusPill: Boolean,
    recenterTrigger: Int,
    onMapTap: ((LatLng) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val defaultCenter = remember { VerifiedLocationCatalog.mapCenterFcp.latLng }
    val anchorLatLng = pickupLatLng ?: destinationLatLng ?: effectiveUnits.firstOrNull()?.let { LatLng(it.lat, it.lng) } ?: defaultCenter
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var nowWallNanos by remember { mutableStateOf(System.nanoTime()) }
    LaunchedEffect(Unit) {
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                elapsedSeconds = (frameNanos - startNanos) / 1_000_000_000f
                nowWallNanos = System.nanoTime()
            }
        }
    }

    val sonarWave1 = (elapsedSeconds / if (isSearchingDrivers) 1.55f else 2.2f) % 1f
    val sonarWave2 = ((elapsedSeconds / if (isSearchingDrivers) 1.55f else 2.2f) + 0.5f) % 1f
    val routeShimmerT = (elapsedSeconds / 2.2f) % 1.25f

    // Interactive pan/zoom deltas that auto-reset only on explicit recenter or destination change
    var panLatDelta by remember { mutableDoubleStateOf(0.0) }
    var panLngDelta by remember { mutableDoubleStateOf(0.0) }
    var zoomDelta by remember { mutableDoubleStateOf(0.0) }
    LaunchedEffect(destinationLatLng, recenterTrigger) {
        panLatDelta = 0.0
        panLngDelta = 0.0
        zoomDelta = 0.0
    }

    // Compute geographic framing bounds from active origin, destination, real street route & units
    var rawMinLat = min(anchorLatLng.latitude, destinationLatLng?.latitude ?: anchorLatLng.latitude)
    var rawMaxLat = max(anchorLatLng.latitude, destinationLatLng?.latitude ?: anchorLatLng.latitude)
    var rawMinLng = min(anchorLatLng.longitude, destinationLatLng?.longitude ?: anchorLatLng.longitude)
    var rawMaxLng = max(anchorLatLng.longitude, destinationLatLng?.longitude ?: anchorLatLng.longitude)

    if (destinationLatLng != null && routePolylinePoints.size >= 2) {
        routePolylinePoints.forEach { pt ->
            rawMinLat = min(rawMinLat, pt.latitude)
            rawMaxLat = max(rawMaxLat, pt.latitude)
            rawMinLng = min(rawMinLng, pt.longitude)
            rawMaxLng = max(rawMaxLng, pt.longitude)
        }
    }

    effectiveUnits.forEach { unit ->
        rawMinLat = min(rawMinLat, unit.lat)
        rawMaxLat = max(rawMaxLat, unit.lat)
        rawMinLng = min(rawMinLng, unit.lng)
        rawMaxLng = max(rawMaxLng, unit.lng)
    }

    val baseCenterLat = (rawMinLat + rawMaxLat) * 0.5 + panLatDelta
    val baseCenterLng = (rawMinLng + rawMaxLng) * 0.5 + panLngDelta

    val labelSizes = remember { mutableStateMapOf<String, IntSize>() }
    var tileRevision by remember { mutableIntStateOf(0) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val totalHeightPx = with(density) { maxHeight.toPx() }
        val topReservePx = with(density) { topOverlayReserveDp.toPx() }
        val bottomReservePx = with(density) { bottomOverlayReserveDp.toPx() }
        val mapAreaHeightPx = (totalHeightPx - topReservePx - bottomReservePx).coerceAtLeast(180f)
        val tileBaseSizePx = with(density) { 256.dp.toPx() }

        // Select optimal Web Mercator zoom so pickup + destination + active units fit comfortably
        val fitZoom = remember(
            rawMinLat,
            rawMaxLat,
            rawMinLng,
            rawMaxLng,
            destinationLatLng,
            totalWidthPx,
            mapAreaHeightPx,
            tileBaseSizePx
        ) {
            if (destinationLatLng == null && effectiveUnits.isEmpty()) {
                15.6
            } else {
                var chosen = 12.5
                var candidate = 16.0
                while (candidate >= 12.0) {
                    val spanX = (lngToWorldTileX(rawMaxLng, candidate) - lngToWorldTileX(rawMinLng, candidate)) * tileBaseSizePx
                    val spanY = (latToWorldTileY(rawMinLat, candidate) - latToWorldTileY(rawMaxLat, candidate)) * tileBaseSizePx
                    if (spanX <= totalWidthPx * 0.66 && spanY <= mapAreaHeightPx * 0.62) {
                        chosen = candidate
                        break
                    }
                    candidate -= 0.25
                }
                chosen.coerceIn(12.2, 16.0)
            }
        }

        val activeZoom = (fitZoom + zoomDelta).coerceIn(11.5, 17.5)
        val tileZoom = activeZoom.roundToInt().coerceIn(11, 17)
        val tileDisplayPx = (tileBaseSizePx * 2.0.pow(activeZoom - tileZoom)).toFloat()
        val maxTileIndex = (1 shl tileZoom) - 1

        val viewportCenterX = totalWidthPx * 0.5f
        val viewportCenterY = topReservePx + mapAreaHeightPx * 0.5f

        val centerTileX = lngToWorldTileX(baseCenterLng, tileZoom.toDouble())
        val centerTileY = latToWorldTileY(baseCenterLat, tileZoom.toDouble())

        fun toOffset(latLng: LatLng): Offset {
            val tx = lngToWorldTileX(latLng.longitude, tileZoom.toDouble())
            val ty = latToWorldTileY(latLng.latitude, tileZoom.toDouble())
            return Offset(
                x = viewportCenterX + ((tx - centerTileX) * tileDisplayPx).toFloat(),
                y = viewportCenterY + ((ty - centerTileY) * tileDisplayPx).toFloat()
            )
        }

        fun toLatLng(offset: Offset): LatLng {
            val tx = centerTileX + (offset.x - viewportCenterX) / tileDisplayPx
            val ty = centerTileY + (offset.y - viewportCenterY) / tileDisplayPx
            return worldTileToLatLng(tx, ty, tileZoom.toDouble())
        }

        val minTileX = floor(centerTileX - viewportCenterX / tileDisplayPx).toInt().coerceIn(0, maxTileIndex)
        val maxTileX = floor(centerTileX + (totalWidthPx - viewportCenterX) / tileDisplayPx).toInt().coerceIn(0, maxTileIndex)
        val minTileY = floor(centerTileY - viewportCenterY / tileDisplayPx).toInt().coerceIn(0, maxTileIndex)
        val maxTileY = floor(centerTileY + (totalHeightPx - viewportCenterY) / tileDisplayPx).toInt().coerceIn(0, maxTileIndex)

        // Pre-fetch visible CARTO Dark / OSM tiles in parallel without blocking rendering
        LaunchedEffect(tileZoom, minTileX, maxTileX, minTileY, maxTileY) {
            var anyLoaded = false
            for (tx in minTileX..maxTileX) {
                for (ty in minTileY..maxTileY) {
                    if (MapTileRepository.fetchTile(context, tileZoom, tx, ty)) {
                        anyLoaded = true
                        tileRevision++
                    }
                }
            }
            if (anyLoaded) {
                tileRevision++
            }
        }

        val gestureModifier = Modifier
            .pointerInput(tileZoom, tileDisplayPx, baseCenterLat, baseCenterLng) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom != 1f) {
                        val deltaZ = ln(zoom.toDouble()) / ln(2.0)
                        zoomDelta = (zoomDelta + deltaZ).coerceIn(-3.5, 2.5)
                    }
                    if (pan != Offset.Zero) {
                        val before = worldTileToLatLng(centerTileX, centerTileY, tileZoom.toDouble())
                        val after = worldTileToLatLng(
                            centerTileX - pan.x / tileDisplayPx,
                            centerTileY - pan.y / tileDisplayPx,
                            tileZoom.toDouble()
                        )
                        panLatDelta = (panLatDelta + (after.latitude - before.latitude)).coerceIn(-0.18, 0.18)
                        panLngDelta = (panLngDelta + (after.longitude - before.longitude)).coerceIn(-0.18, 0.18)
                    }
                }
            }
            .let { base ->
                if (onMapTap != null) {
                    base.pointerInput(tileZoom, tileDisplayPx, baseCenterLat, baseCenterLng) {
                        detectTapGestures { tapOffset ->
                            val tappedLandmark = landmarks.firstOrNull { landmark ->
                                val landmarkOffset = toOffset(landmark.latLng)
                                (landmarkOffset - tapOffset).getDistance() <= 52f
                            }
                            onMapTap(tappedLandmark?.latLng ?: toLatLng(tapOffset))
                        }
                    }
                } else {
                    base
                }
            }

        // Trigger redraw when cached tiles update
        val revisionSnapshot = tileRevision

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(gestureModifier)
        ) {
            @Suppress("UNUSED_EXPRESSION")
            revisionSnapshot

            // Subtle obsidian or clean light base canvas
            drawRect(color = if (isDarkMapMode) Color(0xFF0A1220) else Color(0xFFEFF3F8))

            // Draw real Web Mercator street map tiles
            var drewAtLeastOneTile = false
            for (tx in minTileX..maxTileX) {
                for (ty in minTileY..maxTileY) {
                    val key = "${tileZoom}_${tx}_${ty}"
                    val cached = MapTileRepository.getCached(key)
                    val dstLeft = (viewportCenterX + (tx - centerTileX) * tileDisplayPx).roundToInt()
                    val dstTop = (viewportCenterY + (ty - centerTileY) * tileDisplayPx).roundToInt()
                    val dstRight = (viewportCenterX + (tx + 1 - centerTileX) * tileDisplayPx).roundToInt()
                    val dstBottom = (viewportCenterY + (ty + 1 - centerTileY) * tileDisplayPx).roundToInt()
                    val dstW = (dstRight - dstLeft + 1).coerceAtLeast(1)
                    val dstH = (dstBottom - dstTop + 1).coerceAtLeast(1)

                    if (cached != null) {
                        drewAtLeastOneTile = true
                        drawImage(
                            image = cached.bitmap,
                            dstOffset = IntOffset(dstLeft, dstTop),
                            dstSize = IntSize(dstW, dstH),
                            colorFilter = if (isDarkMapMode && cached.isLightOsm) {
                                MapTileRepository.osmDarkColorFilter
                            } else {
                                null
                            }
                        )
                    } else {
                        drawRect(
                            color = if (isDarkMapMode) Slate900.copy(alpha = 0.55f) else Slate200.copy(alpha = 0.7f),
                            topLeft = Offset(dstLeft.toFloat(), dstTop.toFloat()),
                            size = Size(dstW.toFloat(), dstH.toFloat())
                        )
                    }
                }
            }

            if (!drewAtLeastOneTile) {
                val gridColor = if (isDarkMapMode) Slate800.copy(alpha = 0.5f) else Slate300.copy(alpha = 0.5f)
                val step = 72f
                var gx = 0f
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1.2f)
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.2f)
                    gy += step
                }
            }

            val originPos = pickupLatLng?.let { toOffset(it) }

            // Draw clean single-color street polyline with dark contrast casing
            if (destinationLatLng != null) {
                val destPos = toOffset(destinationLatLng)
                val casingStrokePx = 7.5.dp.toPx()
                val coreStrokePx = 4.6.dp.toPx()
                if (originPos != null && routePolylinePoints.size >= 2) {
                    val rawOffsets = routePolylinePoints.map { toOffset(it) }
                    val streetOffsets = buildList {
                        if ((rawOffsets.first() - originPos).getDistance() > 3f) {
                            add(originPos)
                        }
                        addAll(rawOffsets)
                        if ((rawOffsets.last() - destPos).getDistance() > 3f) {
                            add(destPos)
                        }
                    }
                    val streetPath = Path().apply {
                        moveTo(streetOffsets.first().x, streetOffsets.first().y)
                        for (i in 1 until streetOffsets.size) {
                            lineTo(streetOffsets[i].x, streetOffsets[i].y)
                        }
                    }
                    drawPath(
                        path = streetPath,
                        color = PureBlack.copy(alpha = 0.48f),
                        style = Stroke(width = casingStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = streetPath,
                        color = routeColor,
                        style = Stroke(width = coreStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                // Destination Square Pin (density-scaled)
                val headSizePx = 19.dp.toPx()
                val stemHeightPx = 14.dp.toPx()
                val pinTopY = destPos.y - stemHeightPx - headSizePx
                val pinRadiusPx = 4.5.dp.toPx()
                val innerSquarePx = 6.5.dp.toPx()
                drawCircle(
                    color = BrandRed.copy(alpha = 0.30f),
                    radius = 10.dp.toPx(),
                    center = destPos
                )
                drawLine(
                    color = PureBlack,
                    start = destPos,
                    end = Offset(destPos.x, destPos.y - stemHeightPx),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = BrandRed,
                    radius = 3.2.dp.toPx(),
                    center = destPos
                )
                drawRoundRect(
                    color = PureBlack,
                    topLeft = Offset(destPos.x - headSizePx / 2f, pinTopY),
                    size = Size(headSizePx, headSizePx),
                    cornerRadius = CornerRadius(pinRadiusPx, pinRadiusPx)
                )
                drawRoundRect(
                    color = BrandSkyTint,
                    topLeft = Offset(destPos.x - headSizePx / 2f, pinTopY),
                    size = Size(headSizePx, headSizePx),
                    cornerRadius = CornerRadius(pinRadiusPx, pinRadiusPx),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawRect(
                    color = PureWhite,
                    topLeft = Offset(destPos.x - innerSquarePx / 2f, pinTopY + (headSizePx - innerSquarePx) / 2f),
                    size = Size(innerSquarePx, innerSquarePx)
                )
            }

            if (originPos != null) {
                // Dual Radar Sonar Waves around confirmed Pickup Puck
                val baseSonarPx = 10.dp.toPx()
                val maxSonarPx = if (isSearchingDrivers) 72.dp.toPx() else 38.dp.toPx()
                drawCircle(
                    color = BrandEmerald.copy(alpha = (1f - sonarWave1) * 0.22f),
                    radius = baseSonarPx + sonarWave1 * maxSonarPx,
                    center = originPos
                )
                drawCircle(
                    color = BrandEmerald.copy(alpha = (1f - sonarWave1) * 0.55f),
                    radius = baseSonarPx + sonarWave1 * maxSonarPx,
                    center = originPos,
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = BrandSkyTint.copy(alpha = (1f - sonarWave2) * 0.42f),
                    radius = baseSonarPx + sonarWave2 * maxSonarPx,
                    center = originPos,
                    style = Stroke(width = 1.3.dp.toPx())
                )

                // Live GPS / Verified Pickup Puck
                drawCircle(color = PureBlack, radius = 9.5.dp.toPx(), center = originPos)
                drawCircle(color = PureWhite, radius = 7.2.dp.toPx(), center = originPos)
                drawCircle(color = BrandEmerald, radius = 4.dp.toPx(), center = originPos)
            }

            // Render ONLY REAL online drivers / delivery riders with smooth telemetry interpolation
            effectiveUnits.forEach { unit ->
                val tween = unitTweens[unit.id]
                val (posLatLng, bearing) = tween?.sample(nowWallNanos)
                    ?: (LatLng(unit.lat, unit.lng) to unit.headingDegrees)
                val unitPos = toOffset(posLatLng)

                if (unit.isPrimary) {
                    drawCircle(
                        color = BrandEmerald.copy(alpha = 0.24f + 0.14f * (1f - sonarWave1)),
                        radius = 24.dp.toPx() + 6.dp.toPx() * sonarWave1,
                        center = unitPos
                    )
                }
                if (unit.vehicleType == MapVehicleType.MOTO) {
                    drawDidiDeliveryMoto(
                        center = unitPos,
                        bearingDegrees = bearing,
                        scale = density.density
                    )
                } else {
                    drawUberTopDownCar(
                        center = unitPos,
                        bearingDegrees = bearing,
                        isPrimary = unit.isPrimary,
                        scale = density.density
                    )
                }
            }
        }

        val edgeMarginPx = with(density) { 12.dp.toPx() }
        val minSafeYPx = topReservePx + with(density) { 6.dp.toPx() }
        val maxSafeBottomPx = (totalHeightPx - bottomReservePx - with(density) { 6.dp.toPx() }).coerceAtLeast(minSafeYPx + 40f)

        fun clampLabelOffset(
            desiredX: Float,
            desiredY: Float,
            sizeKey: String,
            fallbackWidthDp: Dp = 148.dp,
            fallbackHeightDp: Dp = 28.dp
        ): IntOffset {
            val measured = labelSizes[sizeKey]
            val w = if (measured != null && measured.width > 0) measured.width.toFloat() else with(density) { fallbackWidthDp.toPx() }
            val h = if (measured != null && measured.height > 0) measured.height.toFloat() else with(density) { fallbackHeightDp.toPx() }
            val maxX = (totalWidthPx - w - edgeMarginPx).coerceAtLeast(edgeMarginPx)
            val maxY = (maxSafeBottomPx - h).coerceAtLeast(minSafeYPx)
            return IntOffset(
                x = desiredX.coerceIn(edgeMarginPx, maxX).roundToInt(),
                y = desiredY.coerceIn(minSafeYPx, maxY).roundToInt()
            )
        }

        val originPos = pickupLatLng?.let { toOffset(it) }
        val destPos = destinationLatLng?.let { toOffset(it) }
        val unitOffsets = effectiveUnits.map { unit ->
            val tween = unitTweens[unit.id]
            val (posLatLng, _) = tween?.sample(nowWallNanos) ?: (LatLng(unit.lat, unit.lng) to unit.headingDegrees)
            unit to toOffset(posLatLng)
        }

        // Filter landmarks to avoid piling onto pickup, destination, active units, or other landmarks
        val landmarkClearancePx = with(density) { 78.dp.toPx() }
        val siblingClearancePx = with(density) { 58.dp.toPx() }
        val visibleLandmarks = mutableListOf<Pair<CarrilloLandmark, Offset>>()
        landmarks.forEach { landmark ->
            val pos = toOffset(landmark.latLng)
            val insideSafeViewport = pos.x in edgeMarginPx..(totalWidthPx - edgeMarginPx) &&
                pos.y in minSafeYPx..maxSafeBottomPx
            val clearOfOrigin = originPos == null || (pos - originPos).getDistance() > landmarkClearancePx
            val clearOfDest = destPos == null || (pos - destPos).getDistance() > landmarkClearancePx
            val clearOfUnits = unitOffsets.all { (_, uPos) -> (pos - uPos).getDistance() > landmarkClearancePx }
            val clearOfSiblings = visibleLandmarks.all { (_, sPos) -> (pos - sPos).getDistance() > siblingClearancePx }
            if (insideSafeViewport && clearOfOrigin && clearOfDest && clearOfUnits && clearOfSiblings) {
                visibleLandmarks.add(landmark to pos)
            }
        }

        // Clickable Landmark chips (collision-filtered and clamped within viewport)
        visibleLandmarks.forEach { (landmark, pos) ->
            val key = "landmark_${landmark.label}"
            val clamped = clampLabelOffset(
                desiredX = pos.x - 36f,
                desiredY = pos.y - 14f,
                sizeKey = key,
                fallbackWidthDp = 96.dp,
                fallbackHeightDp = 24.dp
            )
            Row(
                modifier = Modifier
                    .onSizeChanged { labelSizes[key] = it }
                    .offset { clamped }
                    .clip(RoundedCornerShape(10.dp))
                    .background(Slate900.copy(alpha = 0.86f))
                    .border(0.8.dp, Slate700.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .clickable {
                        when {
                            onLandmarkSelected != null -> onLandmarkSelected(landmark)
                            onMapTap != null -> onMapTap(landmark.latLng)
                        }
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Slate300)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = landmark.label,
                    color = Slate300,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }

        // Real Supabase Commerces pins in fallback canvas
        commerces.filter { ViaKaabValidation.isValidCoordinate(it.lat, it.lng) }.forEach { commerce ->
            val pos = toOffset(LatLng(commerce.lat, commerce.lng))
            if (pos.x in edgeMarginPx..(totalWidthPx - edgeMarginPx) &&
                pos.y in minSafeYPx..maxSafeBottomPx
            ) {
                val key = "commerce_${commerce.id}"
                val clamped = clampLabelOffset(
                    desiredX = pos.x - 42f,
                    desiredY = pos.y - 14f,
                    sizeKey = key,
                    fallbackWidthDp = 112.dp,
                    fallbackHeightDp = 26.dp
                )
                Row(
                    modifier = Modifier
                        .onSizeChanged { labelSizes[key] = it }
                        .offset { clamped }
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate900.copy(alpha = 0.92f))
                        .border(1.dp, BrandEmerald.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        .clickable {
                            when {
                                onCommerceSelected != null -> onCommerceSelected(commerce)
                                onMapTap != null -> onMapTap(LatLng(commerce.lat, commerce.lng))
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = commerce.name,
                        tint = BrandEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = commerce.name,
                        color = PureWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 110.dp)
                    )
                }
            }
        }

        // Nearby Google Places pins in fallback canvas
        nearbyPlaces.forEach { place ->
            val pos = toOffset(place.latLng)
            if (pos.x in edgeMarginPx..(totalWidthPx - edgeMarginPx) &&
                pos.y in minSafeYPx..maxSafeBottomPx
            ) {
                val key = "nearby_${place.placeId}"
                val clamped = clampLabelOffset(
                    desiredX = pos.x - 40f,
                    desiredY = pos.y - 14f,
                    sizeKey = key,
                    fallbackWidthDp = 108.dp,
                    fallbackHeightDp = 24.dp
                )
                Row(
                    modifier = Modifier
                        .onSizeChanged { labelSizes[key] = it }
                        .offset { clamped }
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate900.copy(alpha = 0.9f))
                        .border(1.dp, BrandAmber.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .clickable { onNearbyPlaceSelected?.invoke(place) }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(BrandAmber)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = place.name,
                        color = PureWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 100.dp)
                    )
                }
            }
        }

        // Pickup Label (clamped cleanly inside screen bounds without overlapping puck)
        if (originPos != null) {
            val placePickupBelow = destPos == null || originPos.y >= destPos.y
            val pickupSize = labelSizes["pickup_label"]
            val pickupHalfW = (pickupSize?.width ?: with(density) { 120.dp.roundToPx() }) / 2f
            val pickupH = (pickupSize?.height ?: with(density) { 26.dp.roundToPx() }).toFloat()
            val puckGapPx = with(density) { 13.dp.toPx() }
            val pickupDesiredY = if (placePickupBelow) {
                originPos.y + puckGapPx
            } else {
                originPos.y - puckGapPx - pickupH
            }
            Row(
                modifier = Modifier
                    .onSizeChanged { labelSizes["pickup_label"] = it }
                    .offset {
                        clampLabelOffset(
                            desiredX = originPos.x - pickupHalfW,
                            desiredY = pickupDesiredY,
                            sizeKey = "pickup_label"
                        )
                    }
                    .widthIn(max = 175.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PureBlack.copy(alpha = 0.90f))
                    .border(1.dp, BrandEmerald.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(BrandEmerald)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = pickupTitle,
                    color = PureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Destination Label (clamped cleanly above or below square pin without hiding it)
        if (destPos != null) {
            val destSize = labelSizes["dest_label"]
            val destHalfW = (destSize?.width ?: with(density) { 130.dp.roundToPx() }) / 2f
            val destH = (destSize?.height ?: with(density) { 26.dp.roundToPx() }).toFloat()
            val pinTotalHeightPx = with(density) { 35.dp.toPx() }
            val pinClearancePx = with(density) { 6.dp.toPx() }
            val destDesiredY = if (originPos == null || originPos.y >= destPos.y) {
                destPos.y - pinTotalHeightPx - destH - pinClearancePx
            } else {
                destPos.y + with(density) { 10.dp.toPx() }
            }
            Row(
                modifier = Modifier
                    .onSizeChanged { labelSizes["dest_label"] = it }
                    .offset {
                        clampLabelOffset(
                            desiredX = destPos.x - destHalfW,
                            desiredY = destDesiredY,
                            sizeKey = "dest_label"
                        )
                    }
                    .widthIn(max = 175.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PureBlack.copy(alpha = 0.92f))
                    .border(1.dp, BrandRed.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = BrandRed,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = destinationTitle.removePrefix("Destino: ").removePrefix("Entrega/Destino: "),
                    color = BrandSkyTint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Floating labels ONLY for real online drivers / delivery riders (positioned cleanly above vehicle)
        unitOffsets.forEach { (unit, unitPos) ->
            val key = "unit_${unit.id}"
            val unitSize = labelSizes[key]
            val unitHalfW = (unitSize?.width ?: with(density) { 115.dp.roundToPx() }) / 2f
            val unitLabelH = (unitSize?.height ?: with(density) { 26.dp.roundToPx() }).toFloat()
            val vehicleHalfClearancePx = with(density) {
                if (unit.vehicleType == MapVehicleType.MOTO) 22.dp.toPx() else 28.dp.toPx()
            }
            Row(
                modifier = Modifier
                    .onSizeChanged { labelSizes[key] = it }
                    .offset {
                        clampLabelOffset(
                            desiredX = unitPos.x - unitHalfW,
                            desiredY = unitPos.y - vehicleHalfClearancePx - unitLabelH,
                            sizeKey = key,
                            fallbackWidthDp = 135.dp
                        )
                    }
                    .widthIn(max = 160.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureBlack.copy(alpha = 0.92f))
                    .border(1.5.dp, BrandEmerald, RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (unit.vehicleType == MapVehicleType.MOTO) {
                        Icons.Default.TwoWheeler
                    } else {
                        Icons.Default.DirectionsCar
                    },
                    contentDescription = unit.label,
                    tint = BrandEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (unit.isPrimary && etaMinutes != null && etaMinutes > 0 && destinationLatLng != null) {
                        "${unit.label} · ${etaMinutes}m"
                    } else {
                        unit.label
                    },
                    color = PureWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        MapTopStatusOverlay(
            showTopStatusPill = showTopStatusPill,
            onlineCount = effectiveUnits.size,
            isSearchingDrivers = isSearchingDrivers,
            hasAssignedDriver = effectiveUnits.any { it.isPrimary } && destinationLatLng != null && etaMinutes != null,
            etaMinutes = etaMinutes,
            driverLabel = driverLabel,
            isRouteCalculating = isRouteCalculating,
            routeErrorMessage = routeErrorMessage,
            onRetryRoute = onRetryRoute,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = badgeTopPaddingDp, start = 16.dp, end = 16.dp)
        )

        // Discreet map attribution cleanly above bottom overlay
        Text(
            text = "© OpenStreetMap",
            color = Slate400.copy(alpha = 0.72f),
            fontSize = 9.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = bottomOverlayReserveDp + 6.dp)
        )
    }
}

private fun DrawScope.drawUberTopDownCar(
    center: Offset,
    bearingDegrees: Float,
    isPrimary: Boolean,
    scale: Float = 2.5f
) {
    val carW = (if (isPrimary) 24f else 19f) * scale
    val carH = (if (isPrimary) 44f else 35f) * scale
    val halfW = carW / 2f
    val halfH = carH / 2f

    drawRoundRect(
        color = PureBlack.copy(alpha = 0.48f),
        topLeft = Offset(center.x - halfW * 1.06f + 1.5f * scale, center.y - halfH * 0.92f + 2f * scale),
        size = Size(carW * 1.06f, carH * 0.98f),
        cornerRadius = CornerRadius(halfW * 0.8f, halfW * 0.8f)
    )

    rotate(degrees = bearingDegrees, pivot = center) {
        val beamPath = Path().apply {
            moveTo(center.x - halfW * 0.56f, center.y - halfH * 0.84f)
            lineTo(center.x - halfW * 1.55f, center.y - halfH * 1.95f)
            lineTo(center.x + halfW * 1.55f, center.y - halfH * 1.95f)
            lineTo(center.x + halfW * 0.56f, center.y - halfH * 0.84f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFEF08A).copy(alpha = if (isPrimary) 0.25f else 0.14f)
                ),
                startY = center.y - halfH * 1.95f,
                endY = center.y - halfH * 0.84f
            )
        )

        val mirrorColor = if (isPrimary) PureWhite else Slate300
        drawRoundRect(
            color = mirrorColor,
            topLeft = Offset(center.x - halfW * 1.26f, center.y - halfH * 0.34f),
            size = Size(halfW * 0.34f, carH * 0.10f),
            cornerRadius = CornerRadius(1.5f * scale, 1.5f * scale)
        )
        drawRoundRect(
            color = mirrorColor,
            topLeft = Offset(center.x + halfW * 0.92f, center.y - halfH * 0.34f),
            size = Size(halfW * 0.34f, carH * 0.10f),
            cornerRadius = CornerRadius(1.5f * scale, 1.5f * scale)
        )

        val bodyPath = Path().apply {
            moveTo(center.x - halfW * 0.72f, center.y - halfH * 0.96f)
            quadraticTo(center.x, center.y - halfH * 1.07f, center.x + halfW * 0.72f, center.y - halfH * 0.96f)
            quadraticTo(center.x + halfW, center.y - halfH * 0.65f, center.x + halfW, center.y)
            lineTo(center.x + halfW * 0.96f, center.y + halfH * 0.74f)
            quadraticTo(center.x + halfW * 0.88f, center.y + halfH, center.x, center.y + halfH)
            quadraticTo(center.x - halfW * 0.88f, center.y + halfH, center.x - halfW * 0.96f, center.y + halfH * 0.74f)
            lineTo(center.x - halfW, center.y)
            quadraticTo(center.x - halfW, center.y - halfH * 0.65f, center.x - halfW * 0.72f, center.y - halfH * 0.96f)
            close()
        }
        drawPath(
            path = bodyPath,
            brush = Brush.linearGradient(
                colors = if (isPrimary) {
                    listOf(PureWhite, Color(0xFFCBD5E1))
                } else {
                    listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))
                },
                start = Offset(center.x - halfW, center.y - halfH),
                end = Offset(center.x + halfW, center.y + halfH)
            )
        )
        drawPath(
            path = bodyPath,
            color = if (isPrimary) BrandEmerald else Slate600,
            style = Stroke(width = (if (isPrimary) 1.8f else 1.1f) * scale)
        )

        drawRoundRect(
            color = Slate900,
            topLeft = Offset(center.x - halfW * 0.74f, center.y - halfH * 0.44f),
            size = Size(carW * 0.74f, carH * 0.56f),
            cornerRadius = CornerRadius(3.2f * scale, 3.2f * scale)
        )

        drawLine(
            color = PureWhite.copy(alpha = 0.22f),
            start = Offset(center.x - halfW * 0.52f, center.y - halfH * 0.34f),
            end = Offset(center.x + halfW * 0.18f, center.y - halfH * 0.24f),
            strokeWidth = 1.4f * scale,
            cap = StrokeCap.Round
        )

        drawRoundRect(
            color = if (isPrimary) PureWhite else Color(0xFFF1F5F9),
            topLeft = Offset(center.x - halfW * 0.56f, center.y - halfH * 0.14f),
            size = Size(carW * 0.56f, carH * 0.28f),
            cornerRadius = CornerRadius(2.4f * scale, 2.4f * scale)
        )

        drawLine(
            color = Slate500.copy(alpha = 0.28f),
            start = Offset(center.x - halfW * 0.42f, center.y - halfH * 0.82f),
            end = Offset(center.x - halfW * 0.54f, center.y - halfH * 0.48f),
            strokeWidth = 0.9f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Slate500.copy(alpha = 0.28f),
            start = Offset(center.x + halfW * 0.42f, center.y - halfH * 0.82f),
            end = Offset(center.x + halfW * 0.54f, center.y - halfH * 0.48f),
            strokeWidth = 0.9f * scale,
            cap = StrokeCap.Round
        )

        if (isPrimary) {
            drawRoundRect(
                color = BrandEmerald,
                topLeft = Offset(center.x - halfW * 0.34f, center.y - halfH * 0.05f),
                size = Size(carW * 0.34f, carH * 0.11f),
                cornerRadius = CornerRadius(1.5f * scale, 1.5f * scale)
            )
        }

        drawRoundRect(
            color = Color(0xFFFEF08A),
            topLeft = Offset(center.x - halfW * 0.72f, center.y - halfH * 0.94f),
            size = Size(carW * 0.22f, carH * 0.06f),
            cornerRadius = CornerRadius(1.2f * scale, 1.2f * scale)
        )
        drawRoundRect(
            color = Color(0xFFFEF08A),
            topLeft = Offset(center.x + halfW * 0.28f, center.y - halfH * 0.94f),
            size = Size(carW * 0.22f, carH * 0.06f),
            cornerRadius = CornerRadius(1.2f * scale, 1.2f * scale)
        )

        drawRoundRect(
            color = BrandRed,
            topLeft = Offset(center.x - halfW * 0.70f, center.y + halfH * 0.86f),
            size = Size(carW * 0.24f, carH * 0.055f),
            cornerRadius = CornerRadius(1.2f * scale, 1.2f * scale)
        )
        drawRoundRect(
            color = BrandRed,
            topLeft = Offset(center.x + halfW * 0.22f, center.y + halfH * 0.86f),
            size = Size(carW * 0.24f, carH * 0.055f),
            cornerRadius = CornerRadius(1.2f * scale, 1.2f * scale)
        )
    }
}

private fun DrawScope.drawDidiDeliveryMoto(
    center: Offset,
    bearingDegrees: Float,
    scale: Float = 2.5f
) {
    val motoW = 16f * scale
    val motoH = 32f * scale
    val halfW = motoW / 2f
    val halfH = motoH / 2f

    drawRoundRect(
        color = PureBlack.copy(alpha = 0.42f),
        topLeft = Offset(center.x - halfW + 1f * scale, center.y - halfH + 1.5f * scale),
        size = Size(motoW, motoH),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )

    rotate(degrees = bearingDegrees, pivot = center) {
        val beamPath = Path().apply {
            moveTo(center.x - halfW * 0.4f, center.y - halfH * 0.85f)
            lineTo(center.x - halfW * 1.4f, center.y - halfH * 1.75f)
            lineTo(center.x + halfW * 1.4f, center.y - halfH * 1.75f)
            lineTo(center.x + halfW * 0.4f, center.y - halfH * 0.85f)
            close()
        }
        drawPath(
            path = beamPath,
            color = BrandSkyTint.copy(alpha = 0.20f)
        )

        drawRoundRect(
            color = Slate900,
            topLeft = Offset(center.x - 1.8f * scale, center.y - halfH),
            size = Size(3.6f * scale, 7f * scale),
            cornerRadius = CornerRadius(1.5f * scale, 1.5f * scale)
        )
        drawLine(
            color = Slate300,
            start = Offset(center.x - halfW * 1.15f, center.y - halfH * 0.55f),
            end = Offset(center.x + halfW * 1.15f, center.y - halfH * 0.55f),
            strokeWidth = 2f * scale,
            cap = StrokeCap.Round
        )

        drawRoundRect(
            color = BrandBlue,
            topLeft = Offset(center.x - halfW * 0.65f, center.y - halfH * 0.60f),
            size = Size(motoW * 0.65f, motoH * 0.72f),
            cornerRadius = CornerRadius(3f * scale, 3f * scale)
        )

        drawCircle(
            color = PureWhite,
            radius = 3.8f * scale,
            center = Offset(center.x, center.y - halfH * 0.16f)
        )

        drawRoundRect(
            color = BrandEmerald,
            topLeft = Offset(center.x - halfW * 0.88f, center.y + halfH * 0.14f),
            size = Size(motoW * 0.88f, motoH * 0.38f),
            cornerRadius = CornerRadius(2.5f * scale, 2.5f * scale)
        )
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(center.x - halfW * 0.88f, center.y + halfH * 0.14f),
            size = Size(motoW * 0.88f, motoH * 0.38f),
            cornerRadius = CornerRadius(2.5f * scale, 2.5f * scale),
            style = Stroke(width = 1f * scale)
        )
    }
}

private fun ensureRouteEndpointsAnchored(
    origin: LatLng,
    destination: LatLng,
    points: List<LatLng>
): List<LatLng> {
    if (points.isEmpty()) return listOf(origin, destination)
    fun approxMeters(a: LatLng, b: LatLng): Double {
        val dLat = a.latitude - b.latitude
        val dLng = (a.longitude - b.longitude) * cos(Math.toRadians((a.latitude + b.latitude) * 0.5))
        return 111_320.0 * hypot(dLat, dLng)
    }
    val anchored = points.toMutableList()
    if (approxMeters(anchored.first(), origin) > 6.0) {
        anchored.add(0, origin)
    }
    if (approxMeters(anchored.last(), destination) > 6.0) {
        anchored.add(destination)
    }
    return anchored
}
