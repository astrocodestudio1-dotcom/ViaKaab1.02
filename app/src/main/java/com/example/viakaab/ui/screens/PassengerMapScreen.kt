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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viakaab.data.CarrilloCommerceCatalog
import com.example.viakaab.model.ActiveLiveTrip
import com.example.viakaab.model.LiveTripPhase
import com.example.viakaab.model.LocationState
import com.example.viakaab.model.MapSheetState
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.model.ViaKaabModal
import com.example.viakaab.ui.components.GoogleStreetViewPreviewDialog
import com.example.viakaab.ui.components.PassengerMapBottomSheet
import com.example.viakaab.ui.components.PassengerMapTopBar
import com.example.viakaab.ui.components.SafetyAndSosDialog
import com.example.viakaab.ui.components.ViaKaabInteractiveMap
import com.example.viakaab.ui.components.openGoogleStreetView
import com.example.viakaab.ui.components.shareRouteViaWhatsApp
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandGold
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
import com.google.android.gms.tasks.CancellationTokenSource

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
    val lifecycleOwner = LocalLifecycleOwner.current
    val colorScheme = MaterialTheme.colorScheme

    val uiState by mapViewModel.passengerState.collectAsStateWithLifecycle()
    val globalState by mapViewModel.appStore.state.collectAsStateWithLifecycle()
    val selectedPayment by mapViewModel.selectedPayment.collectAsStateWithLifecycle()
    val onlineUnits by mapViewModel.onlineUnits.collectAsStateWithLifecycle()
    val mapLayerMode by mapViewModel.mapLayerMode.collectAsStateWithLifecycle()
    val isTrafficEnabled by mapViewModel.isTrafficEnabled.collectAsStateWithLifecycle()
    val supportPhone by mapViewModel.supportPhone.collectAsStateWithLifecycle()
    val trustedContactPhone by mapViewModel.trustedContactPhone.collectAsStateWithLifecycle()
    val commerces by CarrilloCommerceCatalog.commercesFlow.collectAsStateWithLifecycle()

    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }

    fun checkLocationPermission(): Boolean {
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

    var hasLocationPermission by remember { mutableStateOf(checkLocationPermission()) }
    val showConfirmDialog = globalState.activeModal == ViaKaabModal.ConfirmTrip
    val showSosDialog = globalState.activeModal == ViaKaabModal.Sos
    val isFloatingMinimized = globalState.activeSheet == MapSheetState.MINIMIZED
    var recenterTrigger by remember { mutableIntStateOf(0) }
    var measuredTopBarDp by remember { mutableStateOf(88.dp) }
    var measuredBottomOverlayDp by remember { mutableStateOf(380.dp) }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    LaunchedEffect(initialMode, initialAssistanceNote, initialDestinationQuery) {
        mapViewModel.appStore.dismissModal()
        mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
        mapViewModel.applyEntryContext(initialMode, initialAssistanceNote, initialDestinationQuery)
    }

    BackHandler(enabled = showConfirmDialog || showSosDialog || isFloatingMinimized) {
        when {
            showConfirmDialog || showSosDialog -> mapViewModel.appStore.dismissModal()
            isFloatingMinimized -> mapViewModel.appStore.setSheetState(MapSheetState.EXPANDED)
        }
    }

    fun applyResolvedLocation(lat: Double, lng: Double, accuracy: Float?) {
        if (!ViaKaabValidation.isValidCoordinate(lat, lng)) return
        mapViewModel.onUserLocationResolved(
            lat = lat,
            lng = lng,
            accuracyMeters = accuracy
        )
        googleMapRef?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), 16f)
        )
    }

    fun requestFreshCurrentLocation() {
        val tokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
            .addOnSuccessListener { fresh ->
                if (fresh != null && ViaKaabValidation.isValidCoordinate(fresh.latitude, fresh.longitude)) {
                    applyResolvedLocation(
                        lat = fresh.latitude,
                        lng = fresh.longitude,
                        accuracy = if (fresh.hasAccuracy()) fresh.accuracy else null
                    )
                } else {
                    mapViewModel.onUserLocationUnavailable(permissionDenied = false)
                }
            }
            .addOnFailureListener {
                mapViewModel.onUserLocationUnavailable(permissionDenied = false)
            }
    }

    fun fetchLocation() {
        val grantedNow = checkLocationPermission()
        hasLocationPermission = grantedNow
        if (!grantedNow) {
            mapViewModel.onUserLocationUnavailable(permissionDenied = true)
            return
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val providerEnabled = locationManager == null ||
            runCatching {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }.getOrDefault(true)
        if (!providerEnabled) {
            mapViewModel.onUserLocationUnavailable(permissionDenied = false)
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null && ViaKaabValidation.isValidCoordinate(location.latitude, location.longitude)) {
                    applyResolvedLocation(
                        lat = location.latitude,
                        lng = location.longitude,
                        accuracy = if (location.hasAccuracy()) location.accuracy else null
                    )
                } else {
                    requestFreshCurrentLocation()
                }
            }
            .addOnFailureListener {
                requestFreshCurrentLocation()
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
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = (results[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (results[Manifest.permission.ACCESS_COARSE_LOCATION] == true) ||
            checkLocationPermission()
        hasLocationPermission = granted
        if (granted) {
            runCatching { googleMapRef?.isMyLocationEnabled = true }
            fetchLocation()
        } else {
            mapViewModel.onUserLocationUnavailable(permissionDenied = true)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowGranted = checkLocationPermission()
                hasLocationPermission = nowGranted
                if (nowGranted) {
                    runCatching { googleMapRef?.isMyLocationEnabled = true }
                    fetchLocation()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestLocationPermissionsAction: () -> Unit = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            requestLocationPermissionsAction()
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
            containerColor = colorScheme.surface,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurfaceVariant,
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = BrandEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.pickupText.ifBlank { "Origen GPS verificado" },
                                    color = colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.destinationText,
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    uiState.estimatedDistanceKm?.let { dist ->
                        Text(
                            text = "Distancia calculada: ${ViaKaabValidation.formatDistanceKm(dist)}",
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (uiState.assistanceNote.isNotBlank()) {
                        Text("Nota: ${uiState.assistanceNote}", color = colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                    if (uiState.selectedMode == ServiceMode.INTERCITY) {
                        val seats = uiState.seatsText.ifBlank { "1" }
                        Text("Pasajeros/Asientos: $seats", color = colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    } else if (uiState.selectedMode == ServiceMode.DELIVERY) {
                        if (uiState.packageDetailsText.isNotBlank()) {
                            Text("Paquete: ${uiState.packageDetailsText}", color = colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        if (uiState.recipientText.isNotBlank()) {
                            Text("Recibe: ${uiState.recipientText}", color = colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Tu oferta de tarifa", color = colorScheme.onSurface, fontSize = 13.sp)
                                Text(
                                    text = "Pago: ${selectedPayment.title}",
                                    color = colorScheme.onSurfaceVariant,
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
                            Text(
                                text = "$${uiState.fareOfferText} MXN",
                                color = BrandEmerald,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                        }
                    }
                    Text(
                        text = "¿Deseas publicar esta oferta y seguir el viaje en tiempo real?",
                        color = colorScheme.onSurfaceVariant,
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
                    Text("Cancelar", color = colorScheme.onSurfaceVariant)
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
        val maxSheetHeight = (maxHeight - measuredTopBarDp - 8.dp).coerceIn(260.dp, 520.dp)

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
            routeColor = BrandEmerald,
            routePolylinePoints = uiState.streetRoutePoints,
            hasLocationPermission = hasLocationPermission,
            landmarks = mapViewModel.quickLandmarks,
            onLandmarkSelected = mapViewModel::selectQuickLandmark,
            commerces = commerces,
            onCommerceSelected = mapViewModel::selectCommerceOnMap,
            onlineUnits = onlineUnits,
            driverLatLng = activeDriverLatLng,
            driverLabel = liveTrip?.driverName ?: "Unidad ViaKaab",
            isSearchingDrivers = liveTrip?.phase == LiveTripPhase.SEARCHING,
            isRouteCalculating = uiState.isCalculatingRoute,
            routeErrorMessage = uiState.routeErrorMessage,
            onRetryRoute = mapViewModel::retryPassengerRoute,
            etaMinutes = liveTrip?.etaMinutes,
            topOverlayReserveDp = measuredTopBarDp,
            bottomOverlayReserveDp = measuredBottomOverlayDp,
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

        PassengerMapTopBar(
            onBack = {
                mapViewModel.appStore.resetOverlaysForNavigation()
                onBack()
            },
            onOpenMenu = {
                mapViewModel.appStore.resetOverlaysForNavigation()
                onOpenProfileMenu()
            },
            onShareWhatsApp = {
                shareRouteViaWhatsApp(
                    context = context,
                    trustedPhone = trustedContactPhone,
                    message = mapViewModel.buildWhatsAppShareMessage()
                )
            },
            onOpenSos = { mapViewModel.appStore.openModal(ViaKaabModal.Sos) },
            onHeightMeasured = { measuredTopBarDp = it },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        val centerPassengerLocationAction: () -> Unit = {
            recenterTrigger++
            if (hasLocationPermission) {
                mapViewModel.resetPickupToRealTimeGps()
                fetchLocation()
            } else {
                requestLocationPermissionsAction()
            }
        }

        val streetViewTargetLatLng = liveTrip?.let { LatLng(it.destLat, it.destLng) }
            ?: uiState.destinationLatLng
            ?: uiState.effectivePickupLatLng
        val streetViewTargetLabel = liveTrip?.destination
            ?: uiState.destinationText.ifBlank { uiState.pickupText.ifBlank { "Felipe Carrillo Puerto" } }

        PassengerMapBottomSheet(
            uiState = uiState,
            commerces = commerces,
            quickLandmarks = mapViewModel.quickLandmarks,
            verifiedOrigins = mapViewModel.verifiedOriginCatalog,
            onlineUnitsCount = onlineUnits.size,
            hasLocationPermission = hasLocationPermission,
            isMinimized = isFloatingMinimized,
            maxSheetHeight = maxSheetHeight,
            mapLayerMode = mapLayerMode,
            isTrafficEnabled = isTrafficEnabled,
            onCycleMapLayer = mapViewModel::cycleMapLayerMode,
            onToggleTraffic = mapViewModel::toggleTrafficLayer,
            onOpenStreetView = {
                mapViewModel.openStreetViewPreview(streetViewTargetLatLng, streetViewTargetLabel)
            },
            onCenterLocation = centerPassengerLocationAction,
            onToggleMinimize = { minimize ->
                mapViewModel.appStore.setSheetState(
                    if (minimize) MapSheetState.MINIMIZED else MapSheetState.EXPANDED
                )
            },
            onEnterPip = {
                if (!onEnterFloatingPip()) {
                    mapViewModel.appStore.setSheetState(MapSheetState.MINIMIZED)
                }
            },
            onOpenLiveTripPanel = { mapViewModel.setLiveTripPanelExpanded(true) },
            onMinimizeLiveTripPanel = { mapViewModel.setLiveTripPanelExpanded(false) },
            onCloseLiveTrip = mapViewModel::closeLiveTrip,
            onShareWhatsApp = {
                shareRouteViaWhatsApp(
                    context = context,
                    trustedPhone = trustedContactPhone,
                    message = mapViewModel.buildWhatsAppShareMessage()
                )
            },
            onOpenSos = { mapViewModel.appStore.openModal(ViaKaabModal.Sos) },
            onSelectServiceMode = mapViewModel::setServiceMode,
            onSelectVerifiedOrigin = mapViewModel::selectVerifiedOrigin,
            onUpdatePickup = mapViewModel::updatePickup,
            onSelectPickupPrediction = mapViewModel::selectPickupPrediction,
            onUseRealTimeGps = {
                if (hasLocationPermission) {
                    mapViewModel.resetPickupToRealTimeGps()
                    fetchLocation()
                } else {
                    requestLocationPermissionsAction()
                }
            },
            onRequestLocationPermission = requestLocationPermissionsAction,
            onUpdateDestination = mapViewModel::updateDestination,
            onSelectDestinationPrediction = mapViewModel::selectDestinationPrediction,
            onSelectLandmark = mapViewModel::selectQuickLandmark,
            onSelectCommerce = mapViewModel::selectCommerceOnMap,
            onSearchNearby = mapViewModel::searchNearbyGooglePlaces,
            onSelectNearbyPlace = mapViewModel::selectNearbyGooglePlace,
            onUpdateSeats = mapViewModel::updateSeats,
            onUpdatePackageDetails = mapViewModel::updatePackageDetails,
            onUpdateRecipient = mapViewModel::updateRecipient,
            onRetryRoute = mapViewModel::retryPassengerRoute,
            onSelectAlternativeRoute = mapViewModel::selectAlternativePassengerRoute,
            onToggleStudentDiscount = mapViewModel::toggleStudentDiscount,
            onAdjustFareOffer = mapViewModel::adjustFareOffer,
            onUpdateFareOffer = mapViewModel::updateFareOffer,
            onOpenDestinationStreetView = {
                uiState.destinationLatLng?.let { target ->
                    mapViewModel.openStreetViewPreview(target, uiState.destinationText.ifBlank { "Destino" })
                }
            },
            onRequestTrip = {
                val validationError = ViaKaabValidation.validateOriginAndDestination(
                    originLatLng = uiState.effectivePickupLatLng,
                    originLabel = uiState.pickupText.ifBlank { if (uiState.hasGpsFix) "GPS en vivo" else "" },
                    destinationLatLng = uiState.destinationLatLng,
                    destinationLabel = uiState.destinationText
                )
                if (validationError != null) {
                    Toast.makeText(context, validationError, Toast.LENGTH_SHORT).show()
                    return@PassengerMapBottomSheet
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
            suggestFare = { dist, mode -> mapViewModel.suggestFareFor(dist, mode) },
            estimateEta = { dist, sec, mode -> mapViewModel.estimateEtaFor(dist, sec, mode) },
            onHeightMeasured = { measuredBottomOverlayDp = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun PassengerPipFloatingView(
    liveTrip: ActiveLiveTrip?,
    selectedMode: ServiceMode,
    destinationText: String,
    fareOfferText: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.surface,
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
                        color = colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = liveTrip.destination,
                        color = colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = destinationText.ifBlank { "Selecciona destino en mapa" },
                        color = colorScheme.onSurface,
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
                color = colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
