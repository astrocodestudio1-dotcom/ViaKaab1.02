package com.example.viakaab.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viakaab.data.CarrilloLandmark
import com.example.viakaab.data.VerifiedLocation
import com.example.viakaab.model.GoogleMapLayerMode
import com.example.viakaab.model.GoogleNearbyPlace
import com.example.viakaab.model.GooglePlacePrediction
import com.example.viakaab.model.LiveTripPhase
import com.example.viakaab.model.LocalCommerce
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.viewmodel.PassengerMapUiState
import kotlin.math.roundToInt

@Composable
fun PassengerMapBottomSheet(
    uiState: PassengerMapUiState,
    commerces: List<LocalCommerce>,
    quickLandmarks: List<CarrilloLandmark>,
    verifiedOrigins: List<VerifiedLocation>,
    onlineUnitsCount: Int,
    hasLocationPermission: Boolean,
    isMinimized: Boolean,
    maxSheetHeight: Dp,
    mapLayerMode: GoogleMapLayerMode,
    isTrafficEnabled: Boolean,
    onCycleMapLayer: () -> Unit,
    onToggleTraffic: () -> Unit,
    onOpenStreetView: () -> Unit,
    onCenterLocation: () -> Unit,
    onToggleMinimize: (Boolean) -> Unit,
    onEnterPip: () -> Unit,
    onOpenLiveTripPanel: () -> Unit,
    onMinimizeLiveTripPanel: () -> Unit,
    onCloseLiveTrip: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onOpenSos: () -> Unit,
    onSelectServiceMode: (ServiceMode) -> Unit,
    onSelectVerifiedOrigin: (VerifiedLocation) -> Unit,
    onUpdatePickup: (String) -> Unit,
    onSelectPickupPrediction: (GooglePlacePrediction) -> Unit,
    onUseRealTimeGps: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onUpdateDestination: (String) -> Unit,
    onSelectDestinationPrediction: (GooglePlacePrediction) -> Unit,
    onSelectLandmark: (CarrilloLandmark) -> Unit,
    onSelectCommerce: (LocalCommerce) -> Unit,
    onSearchNearby: (String, String) -> Unit,
    onSelectNearbyPlace: (GoogleNearbyPlace) -> Unit,
    onUpdateSeats: (String) -> Unit,
    onUpdatePackageDetails: (String) -> Unit,
    onUpdateRecipient: (String) -> Unit,
    onRetryRoute: () -> Unit,
    onSelectAlternativeRoute: (Int) -> Unit,
    onToggleStudentDiscount: () -> Unit,
    onAdjustFareOffer: (Int) -> Unit,
    onUpdateFareOffer: (String) -> Unit,
    onOpenDestinationStreetView: () -> Unit,
    onRequestTrip: () -> Unit,
    suggestFare: (Double, ServiceMode) -> Int,
    estimateEta: (Double, Int?, ServiceMode) -> Int,
    onHeightMeasured: (Dp) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val colorScheme = MaterialTheme.colorScheme
    val liveTrip = uiState.activeLiveTrip
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size ->
                onHeightMeasured(with(density) { size.height.toDp() })
            }
    ) {
        // Map controls strip above the bottom sheet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isMinimized && liveTrip != null && !uiState.isLiveTripPanelExpanded) {
                Button(
                    onClick = onOpenLiveTripPanel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandEmerald,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .height(48.dp)
                        .testTag("reopen_live_trip_button")
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ver viaje",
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
                onCycleMapLayer = onCycleMapLayer,
                onToggleTraffic = onToggleTraffic,
                onOpenStreetView = onOpenStreetView,
                onCenterLocation = onCenterLocation
            )
        }

        AnimatedContent(
            targetState = isMinimized,
            label = "passenger_sheet_state"
        ) { minimized ->
            if (minimized) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = colorScheme.surface,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            dragOffsetY = 0f
                            onToggleMinimize(false)
                        }
                        .testTag("passenger_floating_bubble")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(colorScheme.outlineVariant)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (liveTrip != null) passengerServiceModeIcon(liveTrip.mode) else Icons.Default.Search,
                                    contentDescription = null,
                                    tint = BrandEmerald,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        liveTrip != null -> "${liveTrip.driverName} · ${liveTrip.etaMinutes} min"
                                        uiState.destinationText.isNotBlank() -> uiState.destinationText
                                        else -> "¿A dónde vas?"
                                    },
                                    color = colorScheme.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subLabel = liveTrip?.phase?.label
                                    ?: uiState.pickupText.takeIf { it.isNotBlank() }
                                    ?: uiState.selectedMode.label
                                Text(
                                    text = subLabel,
                                    color = colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    dragOffsetY = 0f
                                    onToggleMinimize(false)
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Expandir panel de viaje",
                                    tint = colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = colorScheme.surface,
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(0, dragOffsetY.roundToInt()) }
                        .testTag("passenger_floating_window")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxSheetHeight)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        // Drag handle & compact header
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (dragOffsetY > 70f) onToggleMinimize(true)
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = { dragOffsetY = 0f }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(0f, 120f)
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.outlineVariant)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (liveTrip != null) {
                                        "Viaje activo · ${liveTrip.mode.label}"
                                    } else {
                                        uiState.selectedMode.label
                                    },
                                    color = colorScheme.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                val unitsBadge = when {
                                    liveTrip?.phase == LiveTripPhase.SEARCHING -> "Buscando..."
                                    onlineUnitsCount == 1 -> "1 en línea"
                                    else -> "$onlineUnitsCount en línea"
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colorScheme.surfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (onlineUnitsCount > 0) BrandEmerald else colorScheme.onSurfaceVariant)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = unitsBadge,
                                            color = colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onEnterPip,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("passenger_pip_mode_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureInPictureAlt,
                                        contentDescription = "Modo pantalla flotante",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onToggleMinimize(true) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("passenger_minimize_floating_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Minimizar panel de viaje",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        if (liveTrip != null && uiState.isLiveTripPanelExpanded) {
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                LiveTripTrackingCard(
                                    liveTrip = liveTrip,
                                    gpsStatusLabel = uiState.lastGpsUpdatedLabel,
                                    currentLat = uiState.userLatLng?.latitude,
                                    currentLng = uiState.userLatLng?.longitude,
                                    onShareWhatsApp = onShareWhatsApp,
                                    onOpenSos = onOpenSos,
                                    onMinimize = onMinimizeLiveTripPanel,
                                    onCloseTrip = onCloseLiveTrip
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                OriginDestinationInputBlock(
                                    uiState = uiState,
                                    hasLocationPermission = hasLocationPermission,
                                    verifiedOrigins = verifiedOrigins,
                                    onSelectVerifiedOrigin = onSelectVerifiedOrigin,
                                    onUpdatePickup = onUpdatePickup,
                                    onSelectPickupPrediction = onSelectPickupPrediction,
                                    onUseRealTimeGps = onUseRealTimeGps,
                                    onRequestLocationPermission = onRequestLocationPermission,
                                    onUpdateDestination = onUpdateDestination,
                                    onSelectDestinationPrediction = onSelectDestinationPrediction,
                                    onOpenDestinationStreetView = onOpenDestinationStreetView
                                )

                                PassengerQuickPlacesStrip(
                                    quickLandmarks = quickLandmarks,
                                    commerces = commerces,
                                    selectedDestinationText = uiState.destinationText,
                                    selectedNearbyCategory = uiState.selectedNearbyCategory,
                                    nearbyPlaces = uiState.nearbyPlaces,
                                    onSelectLandmark = onSelectLandmark,
                                    onSelectCommerce = onSelectCommerce,
                                    onSearchNearby = onSearchNearby,
                                    onSelectNearbyPlace = onSelectNearbyPlace
                                )

                                // Vehicle / Service carousel
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(top = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val baseTrafficSeconds = uiState.selectedRoute?.effectiveDurationSeconds
                                    val distKm = uiState.estimatedDistanceKm
                                    if (uiState.selectedMode == ServiceMode.INTERCITY || uiState.selectedMode == ServiceMode.DELIVERY) {
                                        val activeSpecial = uiState.selectedMode
                                        val specialPrice = distKm?.let { suggestFare(it, activeSpecial) }
                                        val specialEta = distKm?.let { estimateEta(it, baseTrafficSeconds, activeSpecial) }
                                        ServiceModeCarouselCard(
                                            icon = passengerServiceModeIcon(activeSpecial),
                                            title = activeSpecial.label,
                                            subtitle = activeSpecial.subtitle,
                                            priceEtaLabel = if (specialPrice != null && specialEta != null) "$$specialPrice · ${specialEta}m" else null,
                                            selected = true,
                                            testTag = if (activeSpecial == ServiceMode.INTERCITY) "mode_intercity_chip" else "mode_delivery_chip",
                                            onClick = { onSelectServiceMode(activeSpecial) }
                                        )
                                    }
                                    ServiceMode.passengerRideModes.forEach { rideMode ->
                                        val modePrice = distKm?.let { suggestFare(it, rideMode) }
                                        val modeEta = distKm?.let { estimateEta(it, baseTrafficSeconds, rideMode) }
                                        val testTag = when (rideMode) {
                                            ServiceMode.STANDARD -> "mode_standard_chip"
                                            ServiceMode.COMFORT -> "mode_comfort_chip"
                                            ServiceMode.ECONOMY_MOTOTAXI -> "mode_economy_chip"
                                            ServiceMode.FLASH_MOTO -> "mode_flash_chip"
                                            else -> "mode_${rideMode.name.lowercase()}_chip"
                                        }
                                        ServiceModeCarouselCard(
                                            icon = passengerServiceModeIcon(rideMode),
                                            title = rideMode.label,
                                            subtitle = rideMode.subtitle,
                                            priceEtaLabel = if (modePrice != null && modeEta != null) "$$modePrice · ${modeEta}m" else null,
                                            selected = uiState.selectedMode == rideMode,
                                            testTag = testTag,
                                            onClick = { onSelectServiceMode(rideMode) }
                                        )
                                    }
                                }

                                if (uiState.selectedMode == ServiceMode.INTERCITY) {
                                    OutlinedTextField(
                                        value = uiState.seatsText,
                                        onValueChange = onUpdateSeats,
                                        label = { Text("Pasajeros / asientos (ej. 2)", fontSize = 12.sp, maxLines = 1) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = ViaKaabMapFieldColors(),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    )
                                }

                                if (uiState.selectedMode == ServiceMode.DELIVERY) {
                                    OutlinedTextField(
                                        value = uiState.packageDetailsText,
                                        onValueChange = onUpdatePackageDetails,
                                        label = { Text("¿Qué envías? (ej. Documentos, Comida)", fontSize = 12.sp, maxLines = 1) },
                                        singleLine = true,
                                        colors = ViaKaabMapFieldColors(),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    )
                                    OutlinedTextField(
                                        value = uiState.recipientText,
                                        onValueChange = onUpdateRecipient,
                                        label = { Text("Nombre y teléfono de quien recibe", fontSize = 12.sp, maxLines = 1) },
                                        singleLine = true,
                                        colors = ViaKaabMapFieldColors(),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    )
                                }

                                FareOfferSection(
                                    uiState = uiState,
                                    onRetryRoute = onRetryRoute,
                                    onSelectAlternativeRoute = onSelectAlternativeRoute,
                                    onToggleStudentDiscount = onToggleStudentDiscount,
                                    onAdjustFareOffer = onAdjustFareOffer,
                                    onUpdateFareOffer = onUpdateFareOffer
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            val baseButtonLabel = when (uiState.selectedMode) {
                                ServiceMode.STANDARD -> "Solicitar Estándar"
                                ServiceMode.COMFORT -> "Solicitar Confort"
                                ServiceMode.ECONOMY_MOTOTAXI -> "Solicitar Mototaxi"
                                ServiceMode.FLASH_MOTO -> "Solicitar Moto Flash"
                                ServiceMode.DELIVERY -> "Solicitar Envío"
                                ServiceMode.INTERCITY -> "Solicitar Interurbano"
                            }
                            val farePreviewSuffix = uiState.fareOfferText.trim().toIntOrNull()
                                ?.takeIf { it > 0 }
                                ?.let { " · $$it MXN" }
                                .orEmpty()

                            Button(
                                onClick = onRequestTrip,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandEmerald,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("request_trip_button")
                            ) {
                                AnimatedContent(
                                    targetState = "$baseButtonLabel$farePreviewSuffix",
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
