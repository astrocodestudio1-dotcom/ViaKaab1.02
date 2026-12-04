package com.example.viakaab.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AirlineSeatReclineExtra
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viakaab.model.ActiveLiveTrip
import com.example.viakaab.model.LiveTripPhase
import com.example.viakaab.model.LocationState
import com.example.viakaab.model.MapSheetState
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.model.ViaKaabModal
import com.example.viakaab.ui.components.GoogleMapControlsStrip
import com.example.viakaab.ui.components.GoogleStreetViewPreviewDialog
import com.example.viakaab.ui.components.LiveTripTrackingCard
import com.example.viakaab.ui.components.SafetyAndSosDialog
import com.example.viakaab.ui.components.ViaKaabInteractiveMap
import com.example.viakaab.ui.components.openGoogleStreetView
import com.example.viakaab.ui.components.shareRouteViaWhatsApp
import com.example.viakaab.ui.theme.BrandAmber
import com.example.viakaab.ui.theme.BrandBlue
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandGold
import com.example.viakaab.ui.theme.BrandRed
import com.example.viakaab.ui.theme.BrandSkyTint
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.ui.theme.Slate300
import com.example.viakaab.ui.theme.Slate400
import com.example.viakaab.ui.theme.Slate700
import com.example.viakaab.ui.theme.Slate800
import com.example.viakaab.ui.theme.Slate900
import com.example.viakaab.ui.theme.Slate950
import com.example.viakaab.util.ValidationResult
import com.example.viakaab.util.ViaKaabValidation
import com.example.viakaab.viewmodel.MapViewModel
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import kotlin.math.hypot
import kotlin.math.roundToInt

@SuppressLint("MissingPermission")
@Composable
fun PassengerMapScreen(
    mapViewModel: MapViewModel,
    initialMode: ServiceMode = ServiceMode.STANDARD,
    initialAssistanceNote: String = "",
    initialDestinationQuery: String = "",
    isInPipMode: Boolean = false,
    onEnterFloatingPip: () -> Boolean = { false },
    onBack: () -> Unit,
    onOpenProfileMenu: () -> Unit
) {
    val context = LocalContext.current
    val uiState by mapViewModel.passengerState.collectAsStateWithLifecycle()
    val globalState by mapViewModel.appStore.state.collectAsStateWithLifecycle()
    val selectedPayment by mapViewModel.selectedPayment.collectAsStateWithLifecycle()
    val onlineUnits by mapViewModel.onlineUnits.collectAsStateWithLifecycle()
    val mapLayerMode by mapViewModel.mapLayerMode.collectAsStateWithLifecycle()
    val isTrafficEnabled by mapViewModel.isTrafficEnabled.collectAsStateWithLifecycle()
    val supportPhone by mapViewModel.supportPhone.collectAsStateWithLifecycle()
    val trustedContactPhone by mapViewModel.trustedContactPhone.collectAsStateWithLifecycle()
    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val showConfirmDialog = globalState.activeModal == ViaKaabModal.ConfirmTrip
    val showSosDialog = globalState.activeModal == ViaKaabModal.Sos
    val isFloatingMinimized = globalState.activeSheet == MapSheetState.MINIMIZED
    var floatBubbleOffsetX by remember { mutableFloatStateOf(0f) }
    var floatBubbleOffsetY by remember { mutableFloatStateOf(0f) }
    var floatCardOffsetY by remember { mutableFloatStateOf(0f) }
    var recenterTrigger by remember { mutableIntStateOf(0) }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    LaunchedEffect(initialMode, initialAssistanceNote, initialDestinationQuery) {
        mapViewModel.appStore.dismissModal()
        mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
        floatCardOffsetY = 0f
        floatBubbleOffsetX = 0f
        floatBubbleOffsetY = 0f
        mapViewModel.applyEntryContext(initialMode, initialAssistanceNote, initialDestinationQuery)
    }

    BackHandler(enabled = showConfirmDialog || showSosDialog || isFloatingMinimized) {
        when {
            showConfirmDialog || showSosDialog -> mapViewModel.appStore.dismissModal()
            isFloatingMinimized -> mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
        }
    }

    fun fetchLocation() {
        if (!hasLocationPermission) {
            mapViewModel.onUserLocationUnavailable(permissionDenied = true)
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null && ViaKaabValidation.isValidCoordinate(location.latitude, location.longitude)) {
                    mapViewModel.onUserLocationResolved(
                        lat = location.latitude,
                        lng = location.longitude,
                        accuracyMeters = if (location.hasAccuracy()) location.accuracy else null
                    )
                    googleMapRef?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(location.latitude, location.longitude),
                            16f
                        )
                    )
                } else {
                    mapViewModel.onUserLocationUnavailable(permissionDenied = false)
                }
            }
            .addOnFailureListener {
                mapViewModel.onUserLocationUnavailable(permissionDenied = false)
            }
    }

    // Stream real-time GPS updates while PassengerMapScreen is active and permitted
    DisposableEffect(hasLocationPermission) {
        if (!hasLocationPermission) {
            mapViewModel.onUserLocationUnavailable(permissionDenied = true)
            onDispose { }
        } else {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
                .setMinUpdateIntervalMillis(3000L)
                .build()
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    mapViewModel.onUserLocationResolved(
                        lat = loc.latitude,
                        lng = loc.longitude,
                        accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else null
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
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        if (granted) {
            runCatching { googleMapRef?.isMyLocationEnabled = true }
            fetchLocation()
        } else {
            mapViewModel.onUserLocationUnavailable(permissionDenied = true)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            fetchLocation()
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            mapViewModel.clearPassengerToast()
        }
    }

    if (showSosDialog) {
        SafetyAndSosDialog(
            supportPhone = supportPhone,
            trustedContactPhone = trustedContactPhone,
            shareMessage = mapViewModel.buildWhatsAppShareMessage(),
            onSaveSupportPhone = mapViewModel::saveSupportPhone,
            onSaveTrustedContactPhone = mapViewModel::saveTrustedContactPhone,
            onDismiss = { mapViewModel.appStore.dismissModal() }
        )
    }

    if (uiState.streetViewDialogOpen) {
        GoogleStreetViewPreviewDialog(
            isLoading = uiState.isLoadingStreetView,
            previewData = uiState.streetViewPreview,
            errorMessage = uiState.streetViewError,
            onOpenFullStreetView = { lat, lng -> openGoogleStreetView(context, lat, lng) },
            onDismiss = mapViewModel::dismissStreetViewPreview
        )
    }

    if (showConfirmDialog) {
        val title = when (uiState.selectedMode) {
            ServiceMode.STANDARD -> "Confirmar Viaje Estándar"
            ServiceMode.COMFORT -> "Confirmar Viaje Confort (A/C)"
            ServiceMode.ECONOMY_MOTOTAXI -> "Confirmar Mototaxi Económico"
            ServiceMode.FLASH_MOTO -> "Confirmar Moto Flash"
            ServiceMode.DELIVERY -> "Confirmar Envío de Paquete"
            ServiceMode.INTERCITY -> "Confirmar Viaje Interurbano"
        }

        AlertDialog(
            onDismissRequest = { mapViewModel.appStore.dismissModal() },
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Slate800,
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(uiState.pickupText.ifBlank { "Origen verificado" }, color = Slate300, fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Flag, contentDescription = null, tint = BrandRed, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(uiState.destinationText, color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }

                    uiState.estimatedDistanceKm?.let { dist ->
                        Text(
                            text = "Distancia calculada: ${ViaKaabValidation.formatDistanceKm(dist)}",
                            color = BrandSkyTint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (uiState.assistanceNote.isNotBlank()) {
                        Text("Nota: ${uiState.assistanceNote}", color = Slate300, fontSize = 12.sp)
                    }
                    if (uiState.selectedMode == ServiceMode.INTERCITY) {
                        val seats = uiState.seatsText.ifBlank { "1" }
                        Text("Pasajeros/Asientos: $seats", color = Slate300, fontSize = 12.sp)
                    } else if (uiState.selectedMode == ServiceMode.DELIVERY) {
                        if (uiState.packageDetailsText.isNotBlank()) {
                            Text("Paquete: ${uiState.packageDetailsText}", color = Slate300, fontSize = 12.sp)
                        }
                        if (uiState.recipientText.isNotBlank()) {
                            Text("Recibe: ${uiState.recipientText}", color = Slate300, fontSize = 12.sp)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandEmerald.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Tu oferta de tarifa", color = Slate300, fontSize = 13.sp)
                                Text(
                                    text = "Pago: ${selectedPayment.title}",
                                    color = BrandSkyTint,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (uiState.isStudentDiscountActive && uiState.selectedMode != ServiceMode.DELIVERY) {
                                    Text(
                                        text = "Incluye -20% Tarifa Estudiante",
                                        color = BrandGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text("$${uiState.fareOfferText} MXN", color = BrandEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        }
                    }
                    Text(
                        text = "¿Deseas publicar esta oferta y seguir el viaje en tiempo real?",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    mapViewModel.appStore.dismissModal()
                    mapViewModel.publishTripOffer()
                }) {
                    Text("Publicar Oferta", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mapViewModel.appStore.dismissModal() }) {
                    Text("Cancelar", color = Slate400)
                }
            }
        )
    }

    val liveTrip = uiState.activeLiveTrip

    if (isInPipMode) {
        PassengerPipFloatingView(
            liveTrip = liveTrip,
            selectedMode = uiState.selectedMode,
            destinationText = uiState.destinationText,
            fareOfferText = uiState.fareOfferText
        )
        return
    }

    val activeDriverLatLng = liveTrip?.let {
        if (it.phase == LiveTripPhase.DRIVER_ARRIVING || it.phase == LiveTripPhase.IN_PROGRESS) {
            LatLng(it.driverLat, it.driverLng)
        } else {
            null
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        val maxFloatingWindowHeight = (maxHeight - 196.dp).coerceIn(250.dp, 468.dp)

        val altRoutePointsList = remember(uiState.routeOptions, uiState.selectedRouteIndex) {
            uiState.routeOptions.mapIndexedNotNull { idx, route ->
                if (idx == uiState.selectedRouteIndex) null else route.points
            }
        }
        val altRouteIndices = remember(uiState.routeOptions, uiState.selectedRouteIndex) {
            uiState.routeOptions.indices.filter { it != uiState.selectedRouteIndex }
        }

        ViaKaabInteractiveMap(
            pickupLatLng = liveTrip?.let { LatLng(it.pickupLat, it.pickupLng) } ?: uiState.effectivePickupLatLng,
            pickupTitle = when {
                liveTrip != null -> liveTrip.origin.take(26)
                uiState.locationState is LocationState.SelectedReference -> "Origen verificado"
                else -> "Recogida · En vivo"
            },
            pickupSnippet = uiState.lastGpsUpdatedLabel,
            destinationLatLng = liveTrip?.let { LatLng(it.destLat, it.destLng) } ?: uiState.destinationLatLng,
            destinationTitle = liveTrip?.destination
                ?: uiState.destinationMarkerTitle.ifBlank { uiState.destinationText },
            destinationSnippet = "Punto de llegada de viaje / entrega",
            routeColor = BrandBlue,
            routePolylinePoints = uiState.streetRoutePoints,
            hasLocationPermission = hasLocationPermission,
            landmarks = mapViewModel.quickLandmarks,
            onlineUnits = onlineUnits,
            driverLatLng = activeDriverLatLng,
            driverLabel = liveTrip?.driverName ?: "Unidad ViaKaab",
            isSearchingDrivers = liveTrip?.phase == LiveTripPhase.SEARCHING,
            isRouteCalculating = uiState.isCalculatingRoute,
            routeErrorMessage = uiState.routeErrorMessage,
            onRetryRoute = mapViewModel::retryPassengerRoute,
            etaMinutes = liveTrip?.etaMinutes,
            topOverlayReserveDp = 114.dp,
            bottomOverlayReserveDp = when {
                isFloatingMinimized -> 132.dp
                liveTrip != null && uiState.isLiveTripPanelExpanded -> 340.dp
                else -> 430.dp
            },
            showTopStatusPill = false,
            recenterTrigger = recenterTrigger,
            mapLayerMode = mapLayerMode,
            isTrafficEnabled = isTrafficEnabled,
            alternativeRoutes = altRoutePointsList,
            onSelectAlternativeRoute = { filteredIdx ->
                altRouteIndices.getOrNull(filteredIdx)?.let { realIdx ->
                    mapViewModel.selectAlternativePassengerRoute(realIdx)
                }
            },
            nearbyPlaces = uiState.nearbyPlaces,
            onNearbyPlaceSelected = mapViewModel::selectNearbyGooglePlace,
            onNativePoiTap = mapViewModel::onNativeGooglePoiTapped,
            onMapTap = mapViewModel::onMapTapped,
            onGoogleMapReady = { googleMapRef = it },
            modifier = Modifier.fillMaxSize()
        )

        // Top Bar: Back + Menu on left, WhatsApp + SOS on right
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(
                    onClick = {
                        mapViewModel.appStore.resetOverlaysForNavigation()
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Slate900.copy(alpha = 0.90f))
                        .border(1.dp, Slate700, RoundedCornerShape(14.dp))
                        .testTag("passenger_map_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = PureWhite)
                }
                IconButton(
                    onClick = {
                        mapViewModel.appStore.resetOverlaysForNavigation()
                        onOpenProfileMenu()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Slate900.copy(alpha = 0.90f))
                        .border(1.dp, Slate700, RoundedCornerShape(14.dp))
                        .testTag("passenger_map_menu_button")
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Menú", tint = PureWhite)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = {
                        shareRouteViaWhatsApp(
                            context = context,
                            trustedPhone = trustedContactPhone,
                            message = mapViewModel.buildWhatsAppShareMessage()
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrandEmerald.copy(alpha = 0.92f))
                        .testTag("passenger_whatsapp_share_button")
                ) {
                    Icon(
                        Icons.Default.ShareLocation,
                        contentDescription = "Compartir ubicación por WhatsApp",
                        tint = PureWhite
                    )
                }

                Button(
                    onClick = { mapViewModel.appStore.openModal(ViaKaabModal.Sos) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandRed,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("passenger_sos_button")
                ) {
                    Icon(Icons.Default.Emergency, contentDescription = "SOS Policía", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SOS", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                }
            }
        }

        // Floating Window / Draggable Bubble + Floating Controls
        val targetFloatingAccent = when {
            liveTrip != null -> BrandEmerald
            uiState.selectedMode == ServiceMode.COMFORT -> BrandBlue
            uiState.selectedMode == ServiceMode.ECONOMY_MOTOTAXI -> BrandAmber
            uiState.selectedMode == ServiceMode.FLASH_MOTO -> BrandGold
            uiState.selectedMode == ServiceMode.DELIVERY -> BrandBlue
            else -> BrandEmerald
        }
        val floatingAccent by animateColorAsState(
            targetValue = targetFloatingAccent,
            animationSpec = tween(250),
            label = "passenger_floating_accent"
        )
        val livePulseTransition = rememberInfiniteTransition(label = "passenger_live_pulse")
        val liveDotAlpha by livePulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "passenger_live_dot"
        )

        val centerPassengerLocationAction: () -> Unit = {
            recenterTrigger++
            if (hasLocationPermission) {
                mapViewModel.resetPickupToRealTimeGps()
                fetchLocation()
            } else {
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        AnimatedContent(
            targetState = isFloatingMinimized,
            label = "passenger_floating_window_state",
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
                    val streetViewTargetLatLng = liveTrip?.let { LatLng(it.destLat, it.destLng) }
                        ?: uiState.destinationLatLng
                        ?: uiState.effectivePickupLatLng
                    val streetViewTargetLabel = liveTrip?.destination
                        ?: uiState.destinationText.ifBlank { uiState.pickupText.ifBlank { "Felipe Carrillo Puerto" } }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        GoogleMapControlsStrip(
                            mapLayerMode = mapLayerMode,
                            isTrafficEnabled = isTrafficEnabled,
                            onCycleMapLayer = mapViewModel::cycleMapLayerMode,
                            onToggleTraffic = mapViewModel::toggleTrafficLayer,
                            onOpenStreetView = {
                                mapViewModel.openStreetViewPreview(streetViewTargetLatLng, streetViewTargetLabel)
                            },
                            onCenterLocation = centerPassengerLocationAction,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Slate900.copy(alpha = 0.96f),
                            shadowElevation = 16.dp,
                            border = BorderStroke(1.5.dp, floatingAccent.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .widthIn(max = 276.dp)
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
                                                floatBubbleOffsetX = (floatBubbleOffsetX + delta.x).coerceIn(-120f, 12f)
                                                floatBubbleOffsetY = (floatBubbleOffsetY + delta.y).coerceIn(-280f, 0f)
                                            }
                                        }
                                    }
                                }
                                .clickable {
                                    floatBubbleOffsetX = 0f
                                    floatBubbleOffsetY = 0f
                                    floatCardOffsetY = 0f
                                    mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
                                }
                                .testTag("passenger_floating_bubble")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(floatingAccent.copy(alpha = liveDotAlpha))
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Icon(
                                    imageVector = serviceModeIcon(uiState.selectedMode),
                                    contentDescription = null,
                                    tint = floatingAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = when {
                                            liveTrip != null -> "${liveTrip.driverName} · ${liveTrip.etaMinutes} min"
                                            uiState.destinationText.isNotBlank() -> uiState.destinationText
                                            else -> "Solicitar ${uiState.selectedMode.label}"
                                        },
                                        color = PureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = liveTrip?.phase?.label ?: "Toca para abrir ventana",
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
                    val streetViewTargetLatLng = liveTrip?.let { LatLng(it.destLat, it.destLng) }
                        ?: uiState.destinationLatLng
                        ?: uiState.effectivePickupLatLng
                    val streetViewTargetLabel = liveTrip?.destination
                        ?: uiState.destinationText.ifBlank { uiState.pickupText.ifBlank { "Felipe Carrillo Puerto" } }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (liveTrip != null && !uiState.isLiveTripPanelExpanded) {
                            Button(
                                onClick = { mapViewModel.setLiveTripPanelExpanded(true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandBlue,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .height(48.dp)
                                    .testTag("reopen_live_trip_button")
                            ) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ver viaje en tiempo real",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        GoogleMapControlsStrip(
                            mapLayerMode = mapLayerMode,
                            isTrafficEnabled = isTrafficEnabled,
                            onCycleMapLayer = mapViewModel::cycleMapLayerMode,
                            onToggleTraffic = mapViewModel::toggleTrafficLayer,
                            onOpenStreetView = {
                                mapViewModel.openStreetViewPreview(streetViewTargetLatLng, streetViewTargetLabel)
                            },
                            onCenterLocation = centerPassengerLocationAction
                        )
                    }

                    // Elevated Floating Window Card over the map (height-bounded + swipe down to minimize)
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Slate900.copy(alpha = 0.96f),
                        shadowElevation = 18.dp,
                        border = BorderStroke(1.2.dp, floatingAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, floatCardOffsetY.roundToInt()) }
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("passenger_floating_window")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = maxFloatingWindowHeight)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 4.dp)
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
                                    .padding(bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(floatingAccent.copy(alpha = liveDotAlpha))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (liveTrip != null) {
                                        "Viaje activo · ${liveTrip.mode.label}"
                                    } else {
                                        "Ventana flotante · ${uiState.selectedMode.label}"
                                    },
                                    color = floatingAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                val unitsCount = onlineUnits.size
                                val unitsBadgeText = when {
                                    liveTrip?.phase == LiveTripPhase.SEARCHING -> "Buscando..."
                                    unitsCount == 1 -> "1 en línea"
                                    else -> "$unitsCount en línea"
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Slate800,
                                    border = BorderStroke(
                                        1.dp,
                                        if (unitsCount > 0 || liveTrip?.phase == LiveTripPhase.SEARCHING) {
                                            BrandEmerald.copy(alpha = 0.5f)
                                        } else {
                                            Slate700
                                        }
                                    )
                                ) {
                                    Text(
                                        text = unitsBadgeText,
                                        color = if (unitsCount > 0) BrandEmerald else Slate300,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (!onEnterFloatingPip()) {
                                            mapViewModel.appStore.setSheetState(MapSheetState.MINIMIZED)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("passenger_pip_mode_button")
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
                                        .testTag("passenger_minimize_floating_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Minimizar a burbuja flotante",
                                        tint = Slate300,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            if (liveTrip != null && uiState.isLiveTripPanelExpanded) {
                                LiveTripTrackingCard(
                                    liveTrip = liveTrip,
                                    gpsStatusLabel = uiState.lastGpsUpdatedLabel,
                                    currentLat = uiState.userLatLng?.latitude,
                                    currentLng = uiState.userLatLng?.longitude,
                                    onShareWhatsApp = {
                                        shareRouteViaWhatsApp(
                                            context = context,
                                            trustedPhone = trustedContactPhone,
                                            message = mapViewModel.buildWhatsAppShareMessage()
                                        )
                                    },
                                    onOpenSos = { mapViewModel.appStore.openModal(ViaKaabModal.Sos) },
                                    onMinimize = { mapViewModel.setLiveTripPanelExpanded(false) },
                                    onCloseTrip = mapViewModel::closeLiveTrip
                                )
                            } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val baseTrafficSeconds = uiState.selectedRoute?.effectiveDurationSeconds
                        val distKm = uiState.estimatedDistanceKm
                        if (uiState.selectedMode == ServiceMode.INTERCITY || uiState.selectedMode == ServiceMode.DELIVERY) {
                            val activeSpecialMode = uiState.selectedMode
                            val specialPrice = distKm?.let { mapViewModel.suggestFareFor(it, activeSpecialMode) }
                            val specialEta = distKm?.let { mapViewModel.estimateEtaFor(it, baseTrafficSeconds, activeSpecialMode) }
                            ServiceModeCarouselCard(
                                icon = serviceModeIcon(activeSpecialMode),
                                title = activeSpecialMode.label,
                                subtitle = activeSpecialMode.subtitle,
                                priceEtaLabel = if (specialPrice != null && specialEta != null) {
                                    "$$specialPrice · ${specialEta}m"
                                } else null,
                                accentColor = BrandBlue,
                                selected = true,
                                testTag = if (activeSpecialMode == ServiceMode.INTERCITY) "mode_intercity_chip" else "mode_delivery_chip",
                                onClick = { mapViewModel.setServiceMode(activeSpecialMode) }
                            )
                        }
                        ServiceMode.passengerRideModes.forEach { rideMode ->
                            val accent = serviceModeAccentColor(rideMode)
                            val modePrice = distKm?.let { mapViewModel.suggestFareFor(it, rideMode) }
                            val modeEta = distKm?.let { mapViewModel.estimateEtaFor(it, baseTrafficSeconds, rideMode) }
                            val testTag = when (rideMode) {
                                ServiceMode.STANDARD -> "mode_standard_chip"
                                ServiceMode.COMFORT -> "mode_comfort_chip"
                                ServiceMode.ECONOMY_MOTOTAXI -> "mode_economy_chip"
                                ServiceMode.FLASH_MOTO -> "mode_flash_chip"
                                else -> "mode_${rideMode.name.lowercase()}_chip"
                            }
                            ServiceModeCarouselCard(
                                icon = serviceModeIcon(rideMode),
                                title = rideMode.label,
                                subtitle = rideMode.subtitle,
                                priceEtaLabel = if (modePrice != null && modeEta != null) {
                                    "$$modePrice · ${modeEta}m"
                                } else null,
                                accentColor = accent,
                                selected = uiState.selectedMode == rideMode,
                                testTag = testTag,
                                onClick = { mapViewModel.setServiceMode(rideMode) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        mapViewModel.quickLandmarks.forEach { landmark ->
                            FilterChip(
                                selected = uiState.destinationText == landmark.query,
                                onClick = { mapViewModel.selectQuickLandmark(landmark) },
                                label = {
                                    Text(
                                        text = landmark.label,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Slate800,
                                    labelColor = Slate300,
                                    selectedContainerColor = BrandBlue,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }

                    // Google Places Nearby Search categories
                    val nearbyCategories = remember {
                        listOf(
                            Triple("pharmacy", "Farmacias", Icons.Default.LocalPharmacy),
                            Triple("restaurant", "Comida", Icons.Default.Restaurant),
                            Triple("supermarket", "Súper", Icons.Default.ShoppingCart),
                            Triple("atm", "Bancos", Icons.Default.AccountBalance),
                            Triple("gas_station", "Gasolineras", Icons.Default.LocalGasStation)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Google Places:",
                            color = Slate400,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        nearbyCategories.forEach { (placeType, label, iconVec) ->
                            val isSelected = uiState.selectedNearbyCategory == label
                            FilterChip(
                                selected = isSelected,
                                onClick = { mapViewModel.searchNearbyGooglePlaces(placeType, label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = iconVec,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Slate800,
                                    labelColor = Slate300,
                                    iconColor = BrandAmber,
                                    selectedContainerColor = BrandAmber.copy(alpha = 0.25f),
                                    selectedLabelColor = PureWhite,
                                    selectedLeadingIconColor = BrandAmber
                                )
                            )
                        }
                    }

                    if (uiState.nearbyPlaces.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.nearbyPlaces.forEach { place ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Slate800,
                                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.55f)),
                                    modifier = Modifier.clickable { mapViewModel.selectNearbyGooglePlace(place) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = BrandAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = place.name,
                                            color = PureWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 150.dp)
                                        )
                                        place.rating?.let { r ->
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = BrandAmber,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "$r",
                                                color = BrandAmber,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Transparent LocationState indicator
                    val locState = uiState.locationState
                    val locBadgeColor = when (locState) {
                        is LocationState.LiveGps -> BrandEmerald
                        is LocationState.SelectedReference -> BrandBlue
                        is LocationState.Unavailable -> BrandAmber
                    }
                    val locStatusText = when (locState) {
                        is LocationState.LiveGps -> locState.updatedLabel
                        is LocationState.SelectedReference -> "Origen verificado: ${locState.label}"
                        is LocationState.Unavailable -> locState.reason
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = null,
                                tint = locBadgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = locStatusText,
                                color = locBadgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!uiState.isUsingRealTimeLocation) {
                            Text(
                                text = "Usar GPS en vivo",
                                color = BrandBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .clickable {
                                        mapViewModel.resetPickupToRealTimeGps()
                                        fetchLocation()
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        } else if (locState is LocationState.Unavailable) {
                            Text(
                                text = if (locState.permissionDenied) "Activar GPS" else "Reintentar GPS",
                                color = BrandEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .clickable {
                                        if (hasLocationPermission) fetchLocation()
                                        else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // If no GPS fix and no selected origin yet, offer quick verified FCP origin chips
                    if (!uiState.hasValidOrigin) {
                        Text(
                            text = "O elige un punto verificado de recogida en FCP:",
                            color = Slate400,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mapViewModel.verifiedOriginCatalog.take(5).forEach { verifiedLoc ->
                                FilterChip(
                                    selected = false,
                                    onClick = { mapViewModel.selectVerifiedOrigin(verifiedLoc) },
                                    label = {
                                        Text(
                                            text = verifiedLoc.shortLabel,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Slate800,
                                        labelColor = BrandSkyTint
                                    )
                                )
                            }
                        }
                    }

                    if (uiState.assistanceNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandBlue.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = BrandSkyTint,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.assistanceNote,
                                    color = BrandSkyTint,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    val pickupHint = when (uiState.selectedMode) {
                        ServiceMode.DELIVERY -> "Recolección (Ubicación actual en tiempo real)"
                        ServiceMode.INTERCITY -> "Origen (Ubicación actual en tiempo real)"
                        ServiceMode.ECONOMY_MOTOTAXI -> "Recogida Mototaxi (Ubicación en vivo)"
                        ServiceMode.FLASH_MOTO -> "Recogida Flash Moto (Ubicación en vivo)"
                        ServiceMode.STANDARD, ServiceMode.COMFORT -> "Recogida (Ubicación actual en tiempo real)"
                    }
                    val destHint = when (uiState.selectedMode) {
                        ServiceMode.DELIVERY -> "Entrega de Paquete (¿A dónde lo llevan?)"
                        ServiceMode.INTERCITY -> "Ciudad de Destino (ej. Tulum, Chetumal)"
                        ServiceMode.STANDARD,
                        ServiceMode.COMFORT,
                        ServiceMode.ECONOMY_MOTOTAXI,
                        ServiceMode.FLASH_MOTO -> "Destino (o toca en el mapa)"
                    }

                    OutlinedTextField(
                        value = uiState.pickupText,
                        onValueChange = mapViewModel::updatePickup,
                        label = {
                            Text(
                                text = pickupHint,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (hasLocationPermission) {
                                        mapViewModel.resetPickupToRealTimeGps()
                                        fetchLocation()
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GpsFixed,
                                    contentDescription = "Ubicación actual en tiempo real",
                                    tint = if (uiState.isUsingRealTimeLocation) BrandEmerald else Slate400
                                )
                            }
                        },
                        singleLine = true,
                        colors = darkMapFieldColors(BrandEmerald),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("pickup_location_input")
                    )

                    if (!uiState.isUsingRealTimeLocation && uiState.pickupPredictions.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Slate800,
                            border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.pickupPredictions.forEach { pred ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { mapViewModel.selectPickupPrediction(pred) }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (pred.isVerifiedCatalog) Icons.Default.Verified else Icons.Default.Place,
                                            contentDescription = null,
                                            tint = if (pred.isVerifiedCatalog) BrandEmerald else BrandSkyTint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pred.primaryText,
                                                color = PureWhite,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = pred.secondaryText,
                                                color = Slate400,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.destinationText,
                        onValueChange = mapViewModel::updateDestination,
                        label = {
                            Text(
                                text = destHint,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = if (uiState.destinationLatLng != null) {
                            {
                                IconButton(
                                    onClick = {
                                        mapViewModel.openStreetViewPreview(
                                            uiState.destinationLatLng,
                                            uiState.destinationText.ifBlank { "Destino" }
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Streetview,
                                        contentDescription = "Ver Street View del destino",
                                        tint = BrandSkyTint
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        singleLine = true,
                        colors = darkMapFieldColors(BrandRed),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("destination_location_input")
                    )

                    if (uiState.destinationPredictions.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Slate800,
                            border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.destinationPredictions.forEach { pred ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { mapViewModel.selectDestinationPrediction(pred) }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (pred.isVerifiedCatalog) Icons.Default.Verified else Icons.Default.Place,
                                            contentDescription = null,
                                            tint = if (pred.isVerifiedCatalog) BrandEmerald else BrandSkyTint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pred.primaryText,
                                                color = PureWhite,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = pred.secondaryText,
                                                color = Slate400,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.selectedMode == ServiceMode.INTERCITY) {
                        OutlinedTextField(
                            value = uiState.seatsText,
                            onValueChange = mapViewModel::updateSeats,
                            label = {
                                Text(
                                    text = "Número de pasajeros / asientos (ej. 2)",
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = darkMapFieldColors(BrandBlue),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    if (uiState.selectedMode == ServiceMode.DELIVERY) {
                        OutlinedTextField(
                            value = uiState.packageDetailsText,
                            onValueChange = mapViewModel::updatePackageDetails,
                            label = {
                                Text(
                                    text = "¿Qué envías? (ej. Documentos, Comida)",
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            colors = darkMapFieldColors(BrandBlue),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = uiState.recipientText,
                            onValueChange = mapViewModel::updateRecipient,
                            label = {
                                Text(
                                    text = "Nombre y teléfono de quien recibe",
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            colors = darkMapFieldColors(BrandBlue),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    if (!uiState.originValidationError.isNullOrBlank()) {
                        Text(
                            text = uiState.originValidationError!!,
                            color = BrandAmber,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    if (uiState.isCalculatingRoute) {
                        Text(
                            text = "Calculando ruta vial real...",
                            color = BrandBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    } else if (!uiState.routeErrorMessage.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.routeErrorMessage!!,
                                color = BrandRed,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (uiState.destinationLatLng != null && uiState.effectivePickupLatLng != null) {
                                TextButton(onClick = mapViewModel::retryPassengerRoute) {
                                    Text("Reintentar", color = BrandEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        uiState.suggestedFareMxn?.let { suggested ->
                            val dist = uiState.estimatedDistanceKm ?: 0.0
                            val activeRoute = uiState.selectedRoute
                            val etaTrafficLabel = activeRoute?.let { route ->
                                val mins = (route.effectiveDurationSeconds / 60).coerceAtLeast(1)
                                if (route.durationInTrafficSeconds != null) {
                                    " · ~$mins min c/tráfico"
                                } else {
                                    " · ~$mins min"
                                }
                            }.orEmpty()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ViaKaabValidation.formatDistanceKm(dist)}$etaTrafficLabel · Sugerido: $$suggested MXN",
                                    color = BrandSkyTint,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Usar $$suggested",
                                    color = BrandEmerald,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .clickable { mapViewModel.updateFareOffer(suggested.toString()) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                            if (uiState.routeOptions.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    uiState.routeOptions.forEachIndexed { idx, opt ->
                                        val mins = (opt.effectiveDurationSeconds / 60).coerceAtLeast(1)
                                        val via = opt.summary.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                                        FilterChip(
                                            selected = idx == uiState.selectedRouteIndex,
                                            onClick = { mapViewModel.selectAlternativePassengerRoute(idx) },
                                            label = {
                                                Text(
                                                    text = "Ruta ${idx + 1} · ${mins}m$via",
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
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
                        }
                    }

                    val fareLabel = when (uiState.selectedMode) {
                        ServiceMode.STANDARD -> "Tu oferta de tarifa en $ MXN (ej. $25)"
                        ServiceMode.COMFORT -> "Tu oferta Confort A/C en $ MXN (ej. $35)"
                        ServiceMode.ECONOMY_MOTOTAXI -> "Tu oferta Mototaxi en $ MXN (ej. $15)"
                        ServiceMode.FLASH_MOTO -> "Tu oferta Moto Flash en $ MXN (ej. $18)"
                        ServiceMode.DELIVERY -> "Tu oferta de envío en $ MXN (ej. $30)"
                        ServiceMode.INTERCITY -> "Tu oferta Interurbana en $ MXN (ej. $120)"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.selectedMode != ServiceMode.DELIVERY) {
                            FilterChip(
                                selected = uiState.isStudentDiscountActive,
                                onClick = mapViewModel::toggleStudentDiscount,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (uiState.isStudentDiscountActive) "Estudiante -20% ✓" else "Estudiante -20%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Slate800,
                                    labelColor = BrandGold,
                                    iconColor = BrandGold,
                                    selectedContainerColor = BrandGold,
                                    selectedLabelColor = Slate950,
                                    selectedLeadingIconColor = Slate950
                                ),
                                modifier = Modifier.testTag("student_discount_toggle_chip")
                            )
                        }
                        listOf(-5 to "-$5", 5 to "+$5", 10 to "+$10").forEach { (delta, label) ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Slate800,
                                border = BorderStroke(1.dp, Slate700),
                                modifier = Modifier.clickable { mapViewModel.adjustFareOffer(delta) }
                            ) {
                                Text(
                                    text = label,
                                    color = if (delta > 0) BrandEmerald else BrandSkyTint,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.fareOfferText,
                        onValueChange = mapViewModel::updateFareOffer,
                        label = {
                            Text(
                                text = fareLabel,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = floatingAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = darkMapFieldColors(floatingAccent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("fare_offer_input")
                    )

                    val baseButtonLabel = when (uiState.selectedMode) {
                        ServiceMode.STANDARD -> "Solicitar Estándar"
                        ServiceMode.COMFORT -> "Solicitar Confort"
                        ServiceMode.ECONOMY_MOTOTAXI -> "Solicitar Mototaxi"
                        ServiceMode.FLASH_MOTO -> "Solicitar Moto Flash"
                        ServiceMode.DELIVERY -> "Solicitar Envío de Paquete"
                        ServiceMode.INTERCITY -> "Solicitar Viaje Interurbano"
                    }
                    val farePreviewSuffix = uiState.fareOfferText.trim().toIntOrNull()
                        ?.takeIf { it > 0 }
                        ?.let { " · $$it MXN" }
                        .orEmpty()
                    val buttonLabel = "$baseButtonLabel$farePreviewSuffix"

                    Button(
                        onClick = {
                            val validationError = ViaKaabValidation.validateOriginAndDestination(
                                originLatLng = uiState.effectivePickupLatLng,
                                originLabel = uiState.pickupText.ifBlank { if (uiState.hasGpsFix) "GPS en vivo" else "" },
                                destinationLatLng = uiState.destinationLatLng,
                                destinationLabel = uiState.destinationText
                            )
                            if (validationError != null) {
                                Toast.makeText(context, validationError, Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val minFare = ViaKaabValidation.minFareMxnFor(
                                uiState.selectedMode,
                                uiState.isStudentDiscountActive
                            )
                            when (val fareCheck = ViaKaabValidation.validateFareOffer(uiState.fareOfferText, minFareMxn = minFare)) {
                                is ValidationResult.Invalid -> {
                                    Toast.makeText(context, fareCheck.errorMessage, Toast.LENGTH_SHORT).show()
                                }
                                is ValidationResult.Valid -> {
                                    mapViewModel.appStore.openModal(ViaKaabModal.ConfirmTrip)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = floatingAccent,
                            contentColor = if (uiState.selectedMode == ServiceMode.FLASH_MOTO || uiState.selectedMode == ServiceMode.ECONOMY_MOTOTAXI) {
                                Slate950
                            } else {
                                PureWhite
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("request_trip_button")
                    ) {
                        AnimatedContent(
                            targetState = buttonLabel,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "cta_label_anim"
                        ) { labelText ->
                            Text(
                                text = labelText,
                                fontSize = 15.sp,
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

@Composable
private fun PassengerPipFloatingView(
    liveTrip: ActiveLiveTrip?,
    selectedMode: ServiceMode,
    destinationText: String,
    fareOfferText: String
) {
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
                        .background(BrandEmerald)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = liveTrip?.phase?.label ?: "ViaKaab ${selectedMode.label}",
                    color = BrandEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Column {
                if (liveTrip != null) {
                    Text(
                        text = "${liveTrip.driverName} · ${liveTrip.etaMinutes} min",
                        color = BrandSkyTint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = liveTrip.destination,
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = destinationText.ifBlank { "Selecciona destino en mapa" },
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val fareDisplay = liveTrip?.fareMxn?.let { "$$it MXN" }
                ?: fareOfferText.takeIf { it.isNotBlank() }?.let { "$$it MXN" }
                ?: "Felipe Carrillo Puerto"
            Text(
                text = fareDisplay,
                color = Slate300,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

private fun serviceModeIcon(mode: ServiceMode): ImageVector = when (mode) {
    ServiceMode.STANDARD -> Icons.Default.DirectionsCar
    ServiceMode.COMFORT -> Icons.Default.AirlineSeatReclineExtra
    ServiceMode.ECONOMY_MOTOTAXI -> Icons.Default.ElectricRickshaw
    ServiceMode.FLASH_MOTO -> Icons.Default.Bolt
    ServiceMode.INTERCITY -> Icons.Default.Route
    ServiceMode.DELIVERY -> Icons.Default.TwoWheeler
}

private fun serviceModeAccentColor(mode: ServiceMode): Color = when (mode) {
    ServiceMode.STANDARD -> BrandEmerald
    ServiceMode.COMFORT -> BrandBlue
    ServiceMode.ECONOMY_MOTOTAXI -> BrandAmber
    ServiceMode.FLASH_MOTO -> BrandGold
    ServiceMode.INTERCITY -> BrandBlue
    ServiceMode.DELIVERY -> BrandBlue
}

@Composable
private fun ServiceModeCarouselCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    priceEtaLabel: String?,
    accentColor: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.22f) else Slate800,
        animationSpec = tween(200),
        label = "service_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else Slate700,
        animationSpec = tween(200),
        label = "service_card_border"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .widthIn(min = 108.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = if (selected) 0.30f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) PureWhite else accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    color = PureWhite,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = priceEtaLabel ?: subtitle,
                    color = if (priceEtaLabel != null) accentColor else Slate400,
                    fontWeight = if (priceEtaLabel != null) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun darkMapFieldColors(strokeColor: Color) =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Slate800,
        unfocusedContainerColor = Slate800,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedBorderColor = strokeColor,
        unfocusedBorderColor = Slate700,
        focusedLabelColor = Slate300,
        unfocusedLabelColor = Slate400,
        cursorColor = PureWhite
    )
