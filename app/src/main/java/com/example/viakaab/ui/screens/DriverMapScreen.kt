package com.example.viakaab.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RoundaboutRight
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Straight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.TurnSlightLeft
import androidx.compose.material.icons.filled.TurnSlightRight
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.UTurnLeft
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlin.math.hypot
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viakaab.data.VerifiedLocationCatalog
import com.example.viakaab.model.DriverFeedFilter
import com.example.viakaab.model.DriverRequestCategory
import com.example.viakaab.model.DriverRideRequest
import com.example.viakaab.model.DriverTripStage
import com.example.viakaab.model.LocationState
import com.example.viakaab.model.MapSheetState
import com.example.viakaab.model.UserRole
import com.example.viakaab.model.ViaKaabModal
import com.example.viakaab.ui.components.GoogleMapControlsStrip
import com.example.viakaab.ui.components.GoogleStreetViewPreviewDialog
import com.example.viakaab.ui.components.RoleSwitcherDialog
import com.example.viakaab.ui.components.SafetyAndSosDialog
import com.example.viakaab.ui.components.ViaKaabInteractiveMap
import com.example.viakaab.ui.components.openGoogleMapsNavigation
import com.example.viakaab.ui.components.openGoogleStreetView
import com.example.viakaab.util.ValidationResult
import com.example.viakaab.util.ViaKaabValidation
import com.example.viakaab.ui.theme.BrandBlue
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandRed
import com.example.viakaab.ui.theme.BrandSky
import com.example.viakaab.ui.theme.BrandSkyTint
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.ui.theme.Slate300
import com.example.viakaab.ui.theme.Slate400
import com.example.viakaab.ui.theme.Slate700
import com.example.viakaab.ui.theme.Slate800
import com.example.viakaab.ui.theme.Slate900
import com.example.viakaab.viewmodel.MapViewModel
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource

@SuppressLint("MissingPermission")
@Composable
fun DriverMapScreen(
    mapViewModel: MapViewModel,
    isInPipMode: Boolean = false,
    onEnterFloatingPip: () -> Boolean = { false },
    onOpenDriverProfile: () -> Unit,
    onSwitchRole: (UserRole) -> Unit = {}
) {
    val context = LocalContext.current
    val session by mapViewModel.session.collectAsStateWithLifecycle()
    val globalState by mapViewModel.appStore.state.collectAsStateWithLifecycle()
    val walletBalanceMxn by mapViewModel.walletBalanceMxn.collectAsStateWithLifecycle()
    val driverState by mapViewModel.driverState.collectAsStateWithLifecycle()
    val passengerUiState by mapViewModel.passengerState.collectAsStateWithLifecycle()
    val mapLayerMode by mapViewModel.mapLayerMode.collectAsStateWithLifecycle()
    val isTrafficEnabled by mapViewModel.isTrafficEnabled.collectAsStateWithLifecycle()
    val onlineUnits by mapViewModel.onlineUnits.collectAsStateWithLifecycle()
    val supportPhone by mapViewModel.supportPhone.collectAsStateWithLifecycle()
    val trustedContactPhone by mapViewModel.trustedContactPhone.collectAsStateWithLifecycle()
    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    fun checkDriverLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    var hasLocationPermission by remember {
        mutableStateOf(checkDriverLocationPermission())
    }

    fun applyDriverLocation(lat: Double, lng: Double, bearing: Float?, accuracy: Float?) {
        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) return
        mapViewModel.onDriverLocationResolved(
            lat = lat,
            lng = lng,
            gpsBearing = bearing,
            accuracyMeters = accuracy
        )
        googleMapRef?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), 15.6f)
        )
    }

    fun requestFreshDriverLocation() {
        val tokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
            .addOnSuccessListener { fresh ->
                if (fresh != null && ViaKaabValidation.isValidCoordinate(fresh.latitude, fresh.longitude)) {
                    applyDriverLocation(
                        lat = fresh.latitude,
                        lng = fresh.longitude,
                        bearing = if (fresh.hasBearing()) fresh.bearing else null,
                        accuracy = if (fresh.hasAccuracy()) fresh.accuracy else null
                    )
                } else {
                    mapViewModel.onDriverLocationUnavailable(permissionDenied = false)
                }
            }
            .addOnFailureListener {
                mapViewModel.onDriverLocationUnavailable(permissionDenied = false)
            }
    }

    fun fetchDriverLocation() {
        val grantedNow = checkDriverLocationPermission()
        hasLocationPermission = grantedNow
        if (!grantedNow) {
            mapViewModel.onDriverLocationUnavailable(permissionDenied = true)
            return
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val providerEnabled = locationManager == null ||
            runCatching {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }.getOrDefault(true)
        if (!providerEnabled) {
            mapViewModel.onDriverLocationUnavailable(permissionDenied = false)
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null && ViaKaabValidation.isValidCoordinate(location.latitude, location.longitude)) {
                    applyDriverLocation(
                        lat = location.latitude,
                        lng = location.longitude,
                        bearing = if (location.hasBearing()) location.bearing else null,
                        accuracy = if (location.hasAccuracy()) location.accuracy else null
                    )
                } else {
                    requestFreshDriverLocation()
                }
            }
            .addOnFailureListener {
                requestFreshDriverLocation()
            }
    }

    DisposableEffect(hasLocationPermission) {
        if (!hasLocationPermission) {
            onDispose { }
        } else {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4000L)
                .setMinUpdateIntervalMillis(2500L)
                .build()
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    val bearing = if (loc.hasBearing()) loc.bearing else null
                    val accuracy = if (loc.hasAccuracy()) loc.accuracy else null
                    mapViewModel.onDriverLocationResolved(
                        lat = loc.latitude,
                        lng = loc.longitude,
                        gpsBearing = bearing,
                        accuracyMeters = accuracy
                    )
                }
            }
            runCatching {
                fusedLocationClient.requestLocationUpdates(
                    request,
                    callback,
                    Looper.getMainLooper()
                )
            }
            onDispose {
                runCatching { fusedLocationClient.removeLocationUpdates(callback) }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = (results[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (results[Manifest.permission.ACCESS_COARSE_LOCATION] == true) ||
            checkDriverLocationPermission()
        hasLocationPermission = granted
        if (granted) {
            runCatching { googleMapRef?.isMyLocationEnabled = true }
            fetchDriverLocation()
        } else {
            mapViewModel.onDriverLocationUnavailable(permissionDenied = true)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowGranted = checkDriverLocationPermission()
                hasLocationPermission = nowGranted
                if (nowGranted) {
                    runCatching { googleMapRef?.isMyLocationEnabled = true }
                    fetchDriverLocation()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var verificationCodeInput by rememberSaveable { mutableStateOf("") }
    var verificationCodeError by rememberSaveable { mutableStateOf<String?>(null) }
    var revealTestCodeHint by rememberSaveable { mutableStateOf(false) }
    var counterAmount by rememberSaveable { mutableStateOf("") }
    var counterOfferError by rememberSaveable { mutableStateOf<String?>(null) }
    var floatBubbleOffsetX by remember { mutableFloatStateOf(0f) }
    var floatBubbleOffsetY by remember { mutableFloatStateOf(0f) }
    var floatCardOffsetY by remember { mutableFloatStateOf(0f) }
    var recenterTrigger by remember { mutableIntStateOf(0) }

    val activeModal = globalState.activeModal
    val isFloatingMinimized = globalState.activeSheet == MapSheetState.MINIMIZED
    val ratingTarget = driverState.pendingPassengerRatingTarget

    LaunchedEffect(activeModal, ratingTarget) {
        mapViewModel.setDriverAutoRefreshPaused(activeModal != null || ratingTarget != null)
    }

    DisposableEffect(Unit) {
        onDispose {
            mapViewModel.setDriverAutoRefreshPaused(false)
            mapViewModel.appStore.dismissModal()
        }
    }

    BackHandler(enabled = activeModal != null || ratingTarget != null || isFloatingMinimized) {
        when {
            ratingTarget != null -> mapViewModel.dismissPassengerRating()
            activeModal != null -> mapViewModel.appStore.dismissModal()
            isFloatingMinimized -> {
                floatBubbleOffsetX = 0f
                floatBubbleOffsetY = 0f
                mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            mapViewModel.onDriverLocationUnavailable(permissionDenied = false)
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            fetchDriverLocation()
        }
    }

    LaunchedEffect(driverState.toastMessage) {
        driverState.toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            mapViewModel.clearDriverToast()
        }
    }

    val visibleRequests = driverState.visibleRequestsFor(session.role)
    val req: DriverRideRequest? = driverState.activeRequestFor(session.role)

    if (isInPipMode) {
        DriverPipFloatingView(
            isOnline = driverState.isOnline,
            role = session.role,
            request = req,
            tripStage = driverState.tripStage,
            secondsLeft = driverState.autoCycleSecondsLeft
        )
        return
    }

    val headerText = when (session.role) {
        UserRole.DELIVERY -> "Pedidos de comida, farmacia, súper y envíos"
        UserRole.BOTH -> "Pasajeros, comida y envíos en Carrillo Puerto"
        else -> "Pasajeros solicitando viaje cerca de ti"
    }

    if (activeModal is ViaKaabModal.RoleSwitcher) {
        RoleSwitcherDialog(
            currentRole = session.role,
            onSelectRole = { role ->
                mapViewModel.appStore.dismissModal()
                onSwitchRole(role)
            },
            onDismiss = mapViewModel.appStore::dismissModal
        )
    }

    if (activeModal is ViaKaabModal.AcceptRequest && req != null) {
        AlertDialog(
            onDismissRequest = mapViewModel.appStore::dismissModal,
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = {
                Text(
                    text = if (req.isDeliveryOrCommerce) "¡Pedido Aceptado!" else "¡Viaje Aceptado!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val extra = req.orderDetails.takeIf { it.isNotBlank() }?.let { "\n\nDetalle: $it" }.orEmpty()
                Text(
                    "Has aceptado: ${req.origin} ➔ ${req.destination} por $${req.fareMxn} MXN.$extra\n\n" +
                        if (req.isDeliveryOrCommerce) {
                            "Dirígete al comercio o punto de recolección."
                        } else {
                            "Dirígete al punto de salida del pasajero."
                        }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mapViewModel.appStore.dismissModal()
                    mapViewModel.startDriverRoute()
                }) {
                    Text("Iniciar Ruta", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = mapViewModel.appStore::dismissModal) {
                    Text("Cancelar", color = Slate400)
                }
            }
        )
    }

    if (ratingTarget != null) {
        var selectedStars by rememberSaveable(ratingTarget.id) { mutableIntStateOf(5) }
        var ratingComment by rememberSaveable(ratingTarget.id) { mutableStateOf("") }
        val raterTitle = when {
            ratingTarget.isDeliveryOrCommerce || session.role == UserRole.DELIVERY ->
                "Calificar al cliente (Repartidor)"
            else -> "Calificar al pasajero"
        }
        AlertDialog(
            onDismissRequest = mapViewModel::dismissPassengerRating,
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = { Text(raterTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${ratingTarget.passengerName} · ${ratingTarget.origin} ➔ ${ratingTarget.destination}",
                        color = Slate300,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        (1..5).forEach { star ->
                            IconButton(
                                onClick = { selectedStars = star },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("rate_passenger_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (star <= selectedStars) {
                                        Icons.Default.Star
                                    } else {
                                        Icons.Default.StarBorder
                                    },
                                    contentDescription = "$star estrellas",
                                    tint = if (star <= selectedStars) BrandEmerald else Slate400,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ratingComment,
                        onValueChange = { ratingComment = it },
                        label = { Text("Comentario opcional (ej. Muy puntual)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Slate800,
                            unfocusedContainerColor = Slate800,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = BrandEmerald,
                            unfocusedBorderColor = Slate700,
                            focusedLabelColor = BrandEmerald,
                            unfocusedLabelColor = Slate400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { mapViewModel.submitPassengerRating(selectedStars, ratingComment) },
                    modifier = Modifier.testTag("submit_passenger_rating_button")
                ) {
                    Text("Enviar ★ $selectedStars", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = mapViewModel::dismissPassengerRating) {
                    Text("Omitir", color = Slate400)
                }
            }
        )
    }

    if (activeModal is ViaKaabModal.Sos) {
        val currentPoint = driverState.driverLatLng
            ?: req?.let { LatLng(it.startLat, it.startLng) }
            ?: VerifiedLocationCatalog.mapCenterFcp.latLng
        val routeDetails = if (req != null) {
            "Ruta: ${req.origin} ➔ ${req.destination}\nTarifa: $${req.fareMxn} MXN\n"
        } else {
            "Estado: En servicio · Sin viaje asignado\n"
        }
        val reqSummary = "🛡️ *ViaKaab ${session.role.displayName} · Seguridad en vivo*\n" +
            "Operador: ${session.effectiveDisplayName}\n" +
            routeDetails +
            "📍 Punto actual: https://maps.google.com/?q=${"%.6f".format(currentPoint.latitude)},${"%.6f".format(currentPoint.longitude)}"
        SafetyAndSosDialog(
            supportPhone = supportPhone,
            trustedContactPhone = trustedContactPhone,
            shareMessage = reqSummary,
            onSaveSupportPhone = mapViewModel::saveSupportPhone,
            onSaveTrustedContactPhone = mapViewModel::saveTrustedContactPhone,
            onDismiss = mapViewModel.appStore::dismissModal
        )
    }

    if (activeModal is ViaKaabModal.CounterOffer) {
        AlertDialog(
            onDismissRequest = {
                counterOfferError = null
                mapViewModel.appStore.dismissModal()
            },
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = { Text("Contraofertar Tarifa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ingresa tu contraoferta en $ MXN (mín. $25 MXN):", color = Slate300)
                    OutlinedTextField(
                        value = counterAmount,
                        onValueChange = { input ->
                            counterAmount = input.filter { it.isDigit() }.take(5)
                            counterOfferError = null
                        },
                        label = { Text("Monto oferta (ej. 50)") },
                        singleLine = true,
                        isError = counterOfferError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Slate800,
                            unfocusedContainerColor = Slate800,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = BrandEmerald,
                            unfocusedBorderColor = Slate700,
                            focusedLabelColor = BrandEmerald,
                            unfocusedLabelColor = Slate400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (counterOfferError != null) {
                        Text(
                            text = counterOfferError.orEmpty(),
                            color = BrandRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when (val fareResult = ViaKaabValidation.validateFareOffer(counterAmount)) {
                        is ValidationResult.Valid -> {
                            mapViewModel.sendCounterOffer(fareResult.value.toString())
                            counterAmount = ""
                            counterOfferError = null
                            mapViewModel.appStore.dismissModal()
                        }
                        is ValidationResult.Invalid -> {
                            counterOfferError = fareResult.errorMessage
                        }
                    }
                }) {
                    Text("Enviar Oferta", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    counterOfferError = null
                    mapViewModel.appStore.dismissModal()
                }) {
                    Text("Cancelar", color = Slate400)
                }
            }
        )
    }

    if (activeModal is ViaKaabModal.PickupCode && req != null) {
        AlertDialog(
            onDismissRequest = mapViewModel.appStore::dismissModal,
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = BrandBlue,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = { Text("Código de recolección en comercio", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Solicita el código de 4 dígitos al personal de ${req.origin} para confirmar que estás recogiendo el pedido correcto.",
                        color = Slate300,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = verificationCodeInput,
                        onValueChange = { input ->
                            verificationCodeInput = input.filter { it.isDigit() }.take(4)
                            verificationCodeError = null
                        },
                        label = { Text("Código de 4 dígitos del comercio") },
                        singleLine = true,
                        isError = verificationCodeError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Slate800,
                            unfocusedContainerColor = Slate800,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate700,
                            focusedLabelColor = BrandSkyTint,
                            unfocusedLabelColor = Slate400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pickup_code_input")
                    )
                    if (verificationCodeError != null) {
                        Text(
                            text = verificationCodeError.orEmpty(),
                            color = BrandRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (req.pickupCode.isNotBlank()) {
                        Text(
                            text = if (revealTestCodeHint) {
                                "Código del comercio (prueba): ${req.pickupCode}"
                            } else {
                                "Ver código del comercio (prueba)"
                            },
                            color = BrandSkyTint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { revealTestCodeHint = !revealTestCodeHint }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (mapViewModel.verifyPickupCodeAndStartDelivery(verificationCodeInput)) {
                            mapViewModel.appStore.dismissModal()
                            verificationCodeInput = ""
                            verificationCodeError = null
                            revealTestCodeHint = false
                        } else {
                            verificationCodeError = "Código incorrecto. Verifica los 4 dígitos con el comercio."
                        }
                    },
                    modifier = Modifier.testTag("confirm_pickup_code_button")
                ) {
                    Text("Verificar y Salir", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = mapViewModel.appStore::dismissModal) {
                    Text("Cancelar", color = Slate400)
                }
            }
        )
    }

    if (activeModal is ViaKaabModal.DeliveryCode && req != null) {
        AlertDialog(
            onDismissRequest = mapViewModel.appStore::dismissModal,
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            icon = {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = BrandEmerald,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = { Text("Código de entrega del cliente", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pide a ${req.passengerName} su código de verificación de 4 dígitos antes de entregar el pedido.",
                        color = Slate300,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = verificationCodeInput,
                        onValueChange = { input ->
                            verificationCodeInput = input.filter { it.isDigit() }.take(4)
                            verificationCodeError = null
                        },
                        label = { Text("Código de 4 dígitos del cliente") },
                        singleLine = true,
                        isError = verificationCodeError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Slate800,
                            unfocusedContainerColor = Slate800,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = BrandEmerald,
                            unfocusedBorderColor = Slate700,
                            focusedLabelColor = BrandEmerald,
                            unfocusedLabelColor = Slate400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delivery_code_input")
                    )
                    if (verificationCodeError != null) {
                        Text(
                            text = verificationCodeError.orEmpty(),
                            color = BrandRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (req.deliveryCode.isNotBlank()) {
                        Text(
                            text = if (revealTestCodeHint) {
                                "Código del cliente (prueba): ${req.deliveryCode}"
                            } else {
                                "Ver código del cliente (prueba)"
                            },
                            color = BrandSkyTint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { revealTestCodeHint = !revealTestCodeHint }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (mapViewModel.verifyDeliveryCodeAndComplete(verificationCodeInput)) {
                            mapViewModel.appStore.dismissModal()
                            verificationCodeInput = ""
                            verificationCodeError = null
                            revealTestCodeHint = false
                        } else {
                            verificationCodeError = "Código incorrecto. Solicita el PIN correcto al cliente."
                        }
                    },
                    modifier = Modifier.testTag("confirm_delivery_code_button")
                ) {
                    Text("Confirmar Entrega", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = mapViewModel.appStore::dismissModal) {
                    Text("Cancelar", color = Slate400)
                }
            }
        )
    }

    if (passengerUiState.streetViewDialogOpen) {
        GoogleStreetViewPreviewDialog(
            isLoading = passengerUiState.isLoadingStreetView,
            previewData = passengerUiState.streetViewPreview,
            errorMessage = passengerUiState.streetViewError,
            onOpenFullStreetView = { lat, lng -> openGoogleStreetView(context, lat, lng) },
            onDismiss = mapViewModel::dismissStreetViewPreview
        )
    }

    val activeRoutePolyline = if (req == null) {
        emptyList()
    } else {
        when (driverState.tripStage) {
            DriverTripStage.OFFER_AVAILABLE -> driverState.previewRoutePoints
            DriverTripStage.HEADING_TO_PICKUP,
            DriverTripStage.TRIP_IN_PROGRESS ->
                driverState.displayedRoutePoints.ifEmpty { driverState.previewRoutePoints }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val availableHeight = maxHeight
        val maxFloatingCardHeight = if (driverState.tripStage != DriverTripStage.OFFER_AVAILABLE) {
            (availableHeight - 300.dp).coerceIn(210.dp, 360.dp)
        } else {
            (availableHeight - 236.dp).coerceIn(220.dp, 408.dp)
        }

        ViaKaabInteractiveMap(
            pickupLatLng = req?.let { LatLng(it.startLat, it.startLng) },
            pickupTitle = if (req != null) {
                if (req.isDeliveryOrCommerce) "Recoger: ${req.origin.take(18)}" else req.origin.take(22)
            } else {
                ""
            },
            pickupSnippet = req?.let { "${it.passengerName} ($${it.fareMxn} MXN)" } ?: "",
            destinationLatLng = req?.let { LatLng(it.endLat, it.endLng) },
            destinationTitle = if (req != null) {
                if (req.isDeliveryOrCommerce) "Entregar: ${req.destination.take(18)}" else req.destination.take(22)
            } else {
                ""
            },
            destinationSnippet = req?.serviceTypeLabel.orEmpty(),
            routeColor = if (req?.isDeliveryOrCommerce == true) BrandBlue else BrandEmerald,
            routePolylinePoints = activeRoutePolyline,
            hasLocationPermission = hasLocationPermission,
            landmarks = mapViewModel.quickLandmarks,
            onlineUnits = onlineUnits,
            driverLatLng = driverState.driverLatLng,
            driverLabel = session.effectiveDisplayName,
            isSearchingDrivers = false,
            isRouteCalculating = driverState.isRecalculatingRoute,
            routeErrorMessage = driverState.driverRouteErrorMessage,
            onRetryRoute = mapViewModel::forceRecalculateDriverRoute,
            etaMinutes = if (req != null && driverState.tripStage != DriverTripStage.OFFER_AVAILABLE) {
                driverState.remainingRouteEtaMinutes.takeIf { it > 0 } ?: 4
            } else {
                null
            },
            topOverlayReserveDp = if (req != null && driverState.tripStage != DriverTripStage.OFFER_AVAILABLE) 232.dp else 156.dp,
            bottomOverlayReserveDp = if (isFloatingMinimized) 156.dp else 356.dp,
            badgeTopPaddingDp = if (req != null && driverState.tripStage != DriverTripStage.OFFER_AVAILABLE) 208.dp else 138.dp,
            showTopStatusPill = false,
            mapLayerMode = mapLayerMode,
            isTrafficEnabled = isTrafficEnabled,
            recenterTrigger = recenterTrigger,
            onGoogleMapReady = { googleMapRef = it },
            modifier = Modifier.fillMaxSize()
        )

        // Top Bar: Menu, Earnings, Online Switch + Non-overlapping Role & Online Units Row
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        mapViewModel.appStore.dismissModal()
                        onOpenDriverProfile()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Slate900.copy(alpha = 0.92f))
                        .testTag("driver_menu_button")
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Menú Conductor", tint = PureWhite)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Slate900.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = ViaKaabValidation.formatCurrencyMxn(walletBalanceMxn),
                        color = BrandEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${driverState.completedTripsToday} completados hoy",
                        color = Slate400,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate900.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (driverState.isOnline) "En línea" else "Offline",
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = driverState.isOnline,
                        onCheckedChange = mapViewModel::toggleDriverOnline,
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = BrandEmerald),
                        modifier = Modifier.testTag("driver_online_switch")
                    )
                }
            }

            // Secondary status row: Active role switcher on left + Online units badge on right (zero overlap)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Slate900.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable { mapViewModel.appStore.openModal(ViaKaabModal.RoleSwitcher) }
                        .testTag("driver_role_switcher_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (session.role) {
                                UserRole.DELIVERY -> Icons.Default.TwoWheeler
                                else -> Icons.Default.DirectionsCar
                            },
                            contentDescription = null,
                            tint = BrandEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Perfil: ${session.role.displayName}",
                            color = PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Cambiar perfil",
                            tint = BrandSkyTint,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                val unitsCount = onlineUnits.size
                val unitsText = when (unitsCount) {
                    1 -> "1 unidad en línea"
                    else -> "$unitsCount unidades en línea"
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Slate900.copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.dp,
                        if (unitsCount > 0) BrandEmerald.copy(alpha = 0.55f) else Slate700
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (unitsCount > 0) BrandEmerald else Slate400)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = unitsText,
                            color = if (unitsCount > 0) PureWhite else Slate300,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            if (driverState.tripStage != DriverTripStage.OFFER_AVAILABLE && req != null) {
                val stageTargetLatLng = if (driverState.tripStage == DriverTripStage.TRIP_IN_PROGRESS) {
                    LatLng(req.endLat, req.endLng)
                } else {
                    LatLng(req.startLat, req.startLng)
                }
                val stageTargetLabel = if (driverState.tripStage == DriverTripStage.TRIP_IN_PROGRESS) {
                    req.destination
                } else {
                    req.origin
                }
                DriverTurnByTurnBanner(
                    tripStage = driverState.tripStage,
                    isDelivery = req.isDeliveryOrCommerce,
                    nextTurnDistanceLabel = driverState.nextTurnDistanceLabel,
                    nextInstructionText = driverState.nextInstructionText,
                    nextTurnManeuver = driverState.nextTurnManeuver,
                    remainingDistanceLabel = driverState.remainingRouteDistanceLabel.ifBlank { req.distanceKm },
                    remainingEtaMinutes = driverState.remainingRouteEtaMinutes.coerceAtLeast(1),
                    routeSourceLabel = driverState.routeSourceLabel,
                    isRecalculating = driverState.isRecalculatingRoute,
                    onRecalculate = mapViewModel::forceRecalculateDriverRoute,
                    onOpenExternalMaps = {
                        openGoogleMapsNavigation(
                            context = context,
                            destLat = stageTargetLatLng.latitude,
                            destLng = stageTargetLatLng.longitude,
                            label = stageTargetLabel
                        )
                    }
                )
            }
        }

        // Floating Window / Draggable Bubble + SOS & MyLocation FAB
        val activeAccent = req?.let { categoryAccent(it.requestCategory) } ?: BrandEmerald
        val livePulseTransition = rememberInfiniteTransition(label = "driver_live_pulse")
        val liveDotAlpha by livePulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "driver_live_dot"
        )

        val centerOnDriverAction: () -> Unit = {
            recenterTrigger++
            if (hasLocationPermission) {
                fetchDriverLocation()
                val target = driverState.driverLatLng
                if (target != null && googleMapRef != null) {
                    googleMapRef?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(target, 15.6f)
                    )
                } else if (target == null) {
                    Toast.makeText(
                        context,
                        "Centrando mapa en tiempo real...",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        val streetViewTargetLatLng = when {
            req != null && driverState.tripStage == DriverTripStage.TRIP_IN_PROGRESS ->
                LatLng(req.endLat, req.endLng)
            req != null ->
                LatLng(req.startLat, req.startLng)
            driverState.driverLatLng != null ->
                driverState.driverLatLng!!
            else ->
                VerifiedLocationCatalog.mapCenterFcp.latLng
        }
        val streetViewTargetLabel = when {
            req != null && driverState.tripStage == DriverTripStage.TRIP_IN_PROGRESS ->
                req.destination
            req != null ->
                req.origin
            driverState.driverLatLng != null ->
                "Tu ubicación actual"
            else ->
                VerifiedLocationCatalog.mapCenterFcp.name
        }

        AnimatedContent(
            targetState = isFloatingMinimized,
            label = "driver_floating_window_state",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) { minimized ->
            if (minimized) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Google Maps controls neatly above right-aligned bubble (never obscured)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        GoogleMapControlsStrip(
                            mapLayerMode = mapLayerMode,
                            isTrafficEnabled = isTrafficEnabled,
                            onCycleMapLayer = mapViewModel::cycleMapLayerMode,
                            onToggleTraffic = mapViewModel::toggleTrafficLayer,
                            onOpenStreetView = {
                                mapViewModel.openStreetViewPreview(streetViewTargetLatLng, streetViewTargetLabel)
                            },
                            onCenterLocation = centerOnDriverAction,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { mapViewModel.appStore.openModal(ViaKaabModal.Sos) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandRed,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("driver_sos_button")
                        ) {
                            Icon(Icons.Default.Emergency, contentDescription = "SOS Policía", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SOS", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Slate900.copy(alpha = 0.96f),
                            shadowElevation = 16.dp,
                            border = BorderStroke(1.5.dp, activeAccent.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .widthIn(max = 246.dp)
                                .offset {
                                    IntOffset(
                                        x = floatBubbleOffsetX.roundToInt(),
                                        y = floatBubbleOffsetY.roundToInt()
                                    )
                                }
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        var dragging = false
                                        var totalDx = 0f
                                        var totalDy = 0f
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            if (!change.pressed) break
                                            val delta = change.positionChange()
                                            totalDx += delta.x
                                            totalDy += delta.y
                                            if (!dragging && hypot(totalDx, totalDy) > viewConfiguration.touchSlop) {
                                                dragging = true
                                            }
                                            if (dragging) {
                                                change.consume()
                                                floatBubbleOffsetX = (floatBubbleOffsetX + delta.x).coerceIn(-110f, 12f)
                                                floatBubbleOffsetY = (floatBubbleOffsetY + delta.y).coerceIn(-280f, 0f)
                                            }
                                        }
                                    }
                                }
                                .clickable {
                                    floatBubbleOffsetX = 0f
                                    floatBubbleOffsetY = 0f
                                    mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
                                }
                                .testTag("driver_floating_bubble")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            (if (driverState.isOnline) BrandEmerald else Slate400)
                                                .copy(alpha = if (driverState.isOnline) liveDotAlpha else 0.8f)
                                        )
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Icon(
                                    imageVector = req?.let { categoryIcon(it.requestCategory) } ?: Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = activeAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = when {
                                            !driverState.isOnline -> "Fuera de servicio"
                                            req != null -> "$${req.fareMxn} · ${req.origin}"
                                            else -> "Sin solicitudes por ahora"
                                        },
                                        color = PureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when {
                                            !driverState.isOnline -> "Toca para abrir"
                                            req != null -> "${visibleRequests.size} activas · ${driverState.autoCycleSecondsLeft}s"
                                            else -> "En línea · Esperando solicitudes"
                                        },
                                        color = BrandSkyTint,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.OpenInFull,
                                    contentDescription = "Expandir ventana flotante",
                                    tint = BrandEmerald,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { mapViewModel.appStore.openModal(ViaKaabModal.Sos) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandRed,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("driver_sos_button")
                        ) {
                            Icon(Icons.Default.Emergency, contentDescription = "SOS Policía", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SOS", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }

                        GoogleMapControlsStrip(
                            mapLayerMode = mapLayerMode,
                            isTrafficEnabled = isTrafficEnabled,
                            onCycleMapLayer = mapViewModel::cycleMapLayerMode,
                            onToggleTraffic = mapViewModel::toggleTrafficLayer,
                            onOpenStreetView = {
                                mapViewModel.openStreetViewPreview(streetViewTargetLatLng, streetViewTargetLabel)
                            },
                            onCenterLocation = centerOnDriverAction
                        )
                    }

                    // Elevated floating window card over the map (height-bounded so SOS never hits top bar)
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Slate900.copy(alpha = 0.96f),
                        shadowElevation = 18.dp,
                        border = BorderStroke(
                            1.2.dp,
                            if (driverState.isOnline) activeAccent.copy(alpha = 0.55f) else Slate700
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, floatCardOffsetY.roundToInt()) }
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("driver_floating_window")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = maxFloatingCardHeight)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 6.dp)
                                    .width(38.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Slate700)
                            )
                            // Drag handle (swipe down to minimize, bounded >= 0 so top bar is never overlapped)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragEnd = {
                                                if (floatCardOffsetY > 70f) {
                                                    floatBubbleOffsetX = 0f
                                                    floatBubbleOffsetY = 0f
                                                    mapViewModel.appStore.setSheetState(MapSheetState.MINIMIZED)
                                                }
                                                floatCardOffsetY = 0f
                                            },
                                            onDragCancel = {
                                                floatCardOffsetY = 0f
                                            }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            floatCardOffsetY = (floatCardOffsetY + dragAmount.y).coerceIn(0f, 120f)
                                        }
                                    }
                                    .padding(bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            (if (driverState.isOnline) BrandEmerald else Slate400)
                                                .copy(alpha = if (driverState.isOnline) liveDotAlpha else 0.7f)
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (driverState.isOnline) {
                                        driverState.feedLastUpdatedLabel
                                    } else {
                                        "Ventana flotante · Offline"
                                    },
                                    color = if (driverState.isOnline) BrandEmerald else Slate400,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (driverState.isOnline && driverState.tripStage == DriverTripStage.OFFER_AVAILABLE) {
                                    if (visibleRequests.size > 1) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Slate800
                                        ) {
                                            Text(
                                                text = "Auto ${driverState.autoCycleSecondsLeft}s",
                                                color = BrandSkyTint,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = mapViewModel::refreshDriverFeedNow,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("driver_refresh_feed_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Actualizar solicitudes ahora",
                                            tint = BrandSkyTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (!onEnterFloatingPip()) {
                                            mapViewModel.appStore.setSheetState(MapSheetState.MINIMIZED)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("driver_pip_mode_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureInPictureAlt,
                                        contentDescription = "Pantalla flotante PiP",
                                        tint = Slate300,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        floatBubbleOffsetX = 0f
                                        floatBubbleOffsetY = 0f
                                        mapViewModel.appStore.setSheetState(MapSheetState.MINIMIZED)
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("driver_minimize_floating_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Minimizar a burbuja flotante",
                                        tint = Slate300,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            if (driverState.isOnline && driverState.tripStage == DriverTripStage.OFFER_AVAILABLE && visibleRequests.size > 1) {
                                val cycleRatio = (driverState.autoCycleSecondsLeft.toFloat() /
                                    driverState.autoCycleTotalSeconds.coerceAtLeast(1).toFloat())
                                    .coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { cycleRatio },
                                    color = activeAccent,
                                    trackColor = Slate800,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Text(
                                text = if (!driverState.isOnline) "Modo fuera de servicio" else headerText,
                                color = PureWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            if (!driverState.isOnline) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Slate800),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Activa el interruptor 'En línea' arriba para recibir viajes de pasajeros y pedidos de comida, farmacia o súper.",
                                            color = Slate400,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            } else {
                                if (session.role == UserRole.BOTH && driverState.tripStage == DriverTripStage.OFFER_AVAILABLE) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DriverFeedFilter.entries.forEach { filter ->
                                            val selected = driverState.selectedFeedFilter == filter
                                            FilterChip(
                                                selected = selected,
                                                onClick = { mapViewModel.setDriverFeedFilter(filter) },
                                                label = { Text(filter.label, fontSize = 12.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = Slate800,
                                                    labelColor = Slate300,
                                                    selectedContainerColor = BrandEmerald,
                                                    selectedLabelColor = PureWhite
                                                )
                                            )
                                        }
                                    }
                                }

                                if (req == null) {
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = Slate800),
                                        border = BorderStroke(1.dp, Slate700),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("driver_empty_requests_card")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(BrandEmerald.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.NotificationsNone,
                                                    contentDescription = null,
                                                    tint = BrandEmerald,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "Sin solicitudes por ahora",
                                                color = PureWhite,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Mantente en línea. En cuanto un pasajero o comercio de Felipe Carrillo Puerto publique un viaje o pedido, aparecerá aquí.",
                                                color = Slate400,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            OutlinedButton(
                                                onClick = mapViewModel::refreshDriverFeedNow,
                                                border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.55f)),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("driver_empty_refresh_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = null,
                                                    tint = BrandEmerald,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Actualizar cola",
                                                    color = BrandEmerald,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    if (driverState.tripStage == DriverTripStage.OFFER_AVAILABLE && visibleRequests.size > 1) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState())
                                                .padding(bottom = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            visibleRequests.forEach { candidate ->
                                                val isCurrent = candidate.id == req.id
                                                val accent = categoryAccent(candidate.requestCategory)
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (isCurrent) accent.copy(alpha = 0.22f) else Slate800,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isCurrent) accent else Slate700
                                                    ),
                                                    modifier = Modifier
                                                        .clickable { mapViewModel.selectDriverRequest(candidate.id) }
                                                        .testTag("driver_queue_item_${candidate.id}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = categoryIcon(candidate.requestCategory),
                                                            contentDescription = null,
                                                            tint = accent,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Column {
                                                            Text(
                                                                text = candidate.origin.take(18),
                                                                color = PureWhite,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "$${candidate.fareMxn} MXN · ${candidate.distanceKm}",
                                                                color = accent,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = Slate800),
                                        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 10.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = activeAccent.copy(alpha = 0.18f),
                                                    modifier = Modifier.weight(1f, fill = false)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = categoryIcon(req.requestCategory),
                                                            contentDescription = null,
                                                            tint = activeAccent,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(5.dp))
                                                        Text(
                                                            text = req.requestCategory.label,
                                                            color = activeAccent,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.weight(1f))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = BrandEmerald.copy(alpha = 0.16f),
                                                    border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.45f))
                                                ) {
                                                    Text(
                                                        text = "$${req.fareMxn} MXN",
                                                        color = BrandEmerald,
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }

                                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 6.dp)
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(BrandEmerald)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = req.origin,
                                                        color = PureWhite,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Flag,
                                                        contentDescription = null,
                                                        tint = BrandRed,
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = req.destination,
                                                        color = BrandSkyTint,
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "${req.passengerName} (${req.passengerRatingLabel}) · ${req.distanceKm} · ${req.serviceTypeLabel}",
                                                color = Slate300,
                                                fontSize = 12.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            if (req.orderDetails.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Slate900.copy(alpha = 0.85f),
                                                    border = BorderStroke(1.dp, Slate700.copy(alpha = 0.7f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Pedido: ${req.orderDetails}",
                                                        color = PureWhite.copy(alpha = 0.9f),
                                                        fontSize = 12.sp,
                                                        maxLines = 3,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            when (driverState.tripStage) {
                                                DriverTripStage.OFFER_AVAILABLE -> {
                                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Button(
                                                            onClick = {
                                                                mapViewModel.appStore.openModal(
                                                                    ViaKaabModal.AcceptRequest(req.id)
                                                                )
                                                            },
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = BrandEmerald,
                                                                contentColor = PureWhite
                                                            ),
                                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                                            shape = RoundedCornerShape(12.dp),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(48.dp)
                                                                .testTag("driver_accept_trip_button")
                                                        ) {
                                                            Text(
                                                                text = if (req.isDeliveryOrCommerce) {
                                                                    "Aceptar pedido · $${req.fareMxn} MXN"
                                                                } else {
                                                                    "Aceptar viaje · $${req.fareMxn} MXN"
                                                                },
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 14.sp,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }

                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            OutlinedButton(
                                                                onClick = {
                                                                    counterOfferError = null
                                                                    mapViewModel.appStore.openModal(
                                                                        ViaKaabModal.CounterOffer(req.id)
                                                                    )
                                                                },
                                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                                shape = RoundedCornerShape(12.dp),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                                    .testTag("driver_counter_offer_button")
                                                            ) {
                                                                Text(
                                                                    text = "Ofertar",
                                                                    color = PureWhite,
                                                                    fontSize = 13.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    maxLines = 1,
                                                                    softWrap = false,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }

                                                            OutlinedButton(
                                                                onClick = mapViewModel::skipDriverRequest,
                                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                                shape = RoundedCornerShape(12.dp),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Omitir",
                                                                    color = Slate300,
                                                                    fontSize = 13.sp,
                                                                    fontWeight = FontWeight.Medium,
                                                                    maxLines = 1,
                                                                    softWrap = false,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                DriverTripStage.HEADING_TO_PICKUP -> {
                                                    Button(
                                                        onClick = {
                                                            if (req.isDeliveryOrCommerce) {
                                                                verificationCodeInput = ""
                                                                verificationCodeError = null
                                                                revealTestCodeHint = false
                                                                mapViewModel.appStore.openModal(
                                                                    ViaKaabModal.PickupCode(req.id)
                                                                )
                                                            } else {
                                                                mapViewModel.advanceDriverTripStage()
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = BrandBlue,
                                                            contentColor = PureWhite
                                                        ),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag(
                                                                if (req.isDeliveryOrCommerce) {
                                                                    "driver_open_pickup_code_button"
                                                                } else {
                                                                    "driver_start_trip_button"
                                                                }
                                                            )
                                                    ) {
                                                        if (req.isDeliveryOrCommerce) {
                                                            Icon(
                                                                imageVector = Icons.Default.Lock,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(17.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                        }
                                                        Text(
                                                            text = if (req.isDeliveryOrCommerce) {
                                                                "Recoger Pedido · Ingresar Código"
                                                            } else {
                                                                "Pasajero a Bordo · Iniciar Viaje"
                                                            },
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                DriverTripStage.TRIP_IN_PROGRESS -> {
                                                    Button(
                                                        onClick = {
                                                            if (req.isDeliveryOrCommerce) {
                                                                verificationCodeInput = ""
                                                                verificationCodeError = null
                                                                revealTestCodeHint = false
                                                                mapViewModel.appStore.openModal(
                                                                    ViaKaabModal.DeliveryCode(req.id)
                                                                )
                                                            } else {
                                                                mapViewModel.advanceDriverTripStage()
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = BrandEmerald,
                                                            contentColor = PureWhite
                                                        ),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag(
                                                                if (req.isDeliveryOrCommerce) {
                                                                    "driver_open_delivery_code_button"
                                                                } else {
                                                                    "driver_finish_trip_button"
                                                                }
                                                            )
                                                    ) {
                                                        if (req.isDeliveryOrCommerce) {
                                                            Icon(
                                                                imageVector = Icons.Default.VerifiedUser,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(17.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                        }
                                                        Text(
                                                            text = if (req.isDeliveryOrCommerce) {
                                                                "Entregar Pedido · Pedir Código ($${req.fareMxn} MXN)"
                                                            } else {
                                                                "Finalizar Viaje y Cobrar $${req.fareMxn} MXN"
                                                            },
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverPipFloatingView(
    isOnline: Boolean,
    role: UserRole,
    request: DriverRideRequest?,
    tripStage: DriverTripStage,
    secondsLeft: Int
) {
    val accent = request?.let { categoryAccent(it.requestCategory) } ?: BrandEmerald
    Surface(
        color = Slate900,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) BrandEmerald else Slate400)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOnline) "ViaKaab ${role.displayName}" else "Offline",
                    color = BrandEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (isOnline && request != null && tripStage == DriverTripStage.OFFER_AVAILABLE) {
                    Text(
                        text = "${secondsLeft}s",
                        color = BrandSkyTint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (request == null) {
                Column {
                    Text(
                        text = "Sin solicitudes por ahora",
                        color = PureWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isOnline) {
                            "En línea · Esperando viajes o pedidos"
                        } else {
                            "Activa 'En línea' para recibir solicitudes"
                        },
                        color = Slate300,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Felipe Carrillo Puerto",
                    color = BrandEmerald,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Column {
                    Text(
                        text = "$${request.fareMxn} MXN · ${request.requestCategory.label}",
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${request.origin} ➔ ${request.destination}",
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = when (tripStage) {
                        DriverTripStage.OFFER_AVAILABLE -> "${request.passengerName} · ${request.distanceKm}"
                        DriverTripStage.HEADING_TO_PICKUP -> "En camino al punto de recogida"
                        DriverTripStage.TRIP_IN_PROGRESS -> "Servicio en curso"
                    },
                    color = Slate300,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun categoryIcon(category: DriverRequestCategory): ImageVector = when (category) {
    DriverRequestCategory.PASSENGER_RIDE -> Icons.Default.DirectionsCar
    DriverRequestCategory.FOOD_ORDER -> Icons.Default.Restaurant
    DriverRequestCategory.PHARMACY_ORDER -> Icons.Default.LocalPharmacy
    DriverRequestCategory.SUPERMARKET_ORDER -> Icons.Default.ShoppingCart
    DriverRequestCategory.PARCEL_DELIVERY -> Icons.Default.Inventory2
}

private fun categoryAccent(category: DriverRequestCategory): Color = when (category) {
    DriverRequestCategory.PASSENGER_RIDE -> BrandEmerald
    DriverRequestCategory.FOOD_ORDER -> BrandEmerald
    DriverRequestCategory.PHARMACY_ORDER -> BrandBlue
    DriverRequestCategory.SUPERMARKET_ORDER -> BrandSky
    DriverRequestCategory.PARCEL_DELIVERY -> BrandSkyTint
}

@Composable
private fun DriverTurnByTurnBanner(
    tripStage: DriverTripStage,
    isDelivery: Boolean,
    nextTurnDistanceLabel: String,
    nextInstructionText: String,
    nextTurnManeuver: String,
    remainingDistanceLabel: String,
    remainingEtaMinutes: Int,
    routeSourceLabel: String,
    isRecalculating: Boolean,
    onRecalculate: () -> Unit,
    onOpenExternalMaps: () -> Unit
) {
    val accent = if (tripStage == DriverTripStage.TRIP_IN_PROGRESS) BrandEmerald else BrandBlue
    val stageTag = when {
        tripStage == DriverTripStage.HEADING_TO_PICKUP && isDelivery -> "Recolección en comercio"
        tripStage == DriverTripStage.HEADING_TO_PICKUP -> "Hacia punto de recogida"
        isDelivery -> "En ruta hacia entrega"
        else -> "Viaje en curso al destino"
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Slate900.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("driver_turn_navigation_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mapManeuverIcon(nextTurnManeuver),
                    contentDescription = "Indicador de giro",
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = nextTurnDistanceLabel.ifBlank { "En ruta" },
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRecalculating) "· Recalculando calle..." else "· $stageTag",
                        color = if (isRecalculating) BrandSkyTint else Slate400,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = nextInstructionText.ifBlank { "Sigue la ruta trazada en el mapa" },
                    color = PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val sourceSuffix = routeSourceLabel.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                Text(
                    text = "$remainingDistanceLabel · ~$remainingEtaMinutes min$sourceSuffix",
                    color = BrandSkyTint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onOpenExternalMaps,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("driver_open_google_maps_nav_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = "Abrir navegación en Google Maps",
                    tint = BrandEmerald,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(
                onClick = onRecalculate,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("driver_recalculate_route_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Recalcular ruta",
                    tint = BrandSkyTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun mapManeuverIcon(maneuver: String): ImageVector = when {
    "arrive" in maneuver -> Icons.Default.Flag
    "roundabout" in maneuver || "rotary" in maneuver -> Icons.Default.RoundaboutRight
    "uturn" in maneuver -> Icons.Default.UTurnLeft
    "slight-left" in maneuver || "slight_left" in maneuver -> Icons.Default.TurnSlightLeft
    "slight-right" in maneuver || "slight_right" in maneuver -> Icons.Default.TurnSlightRight
    "left" in maneuver -> Icons.Default.TurnLeft
    "right" in maneuver -> Icons.Default.TurnRight
    "straight" in maneuver -> Icons.Default.Straight
    else -> Icons.Default.Navigation
}
