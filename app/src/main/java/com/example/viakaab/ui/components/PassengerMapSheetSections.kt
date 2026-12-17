package com.example.viakaab.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AirlineSeatReclineExtra
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viakaab.data.CarrilloLandmark
import com.example.viakaab.data.VerifiedLocation
import com.example.viakaab.model.GoogleNearbyPlace
import com.example.viakaab.model.GooglePlacePrediction
import com.example.viakaab.model.LocalCommerce
import com.example.viakaab.model.LocationState
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.ui.theme.BrandAmber
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandGold
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.util.ViaKaabValidation
import com.example.viakaab.viewmodel.PassengerMapUiState

@Composable
internal fun ViaKaabMapFieldColors(focusedAccent: Color = BrandEmerald) =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedBorderColor = focusedAccent,
        unfocusedBorderColor = Color.Transparent,
        focusedLabelColor = focusedAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = focusedAccent
    )

internal fun passengerServiceModeIcon(mode: ServiceMode): ImageVector = when (mode) {
    ServiceMode.STANDARD -> Icons.Default.DirectionsCar
    ServiceMode.COMFORT -> Icons.Default.AirlineSeatReclineExtra
    ServiceMode.ECONOMY_MOTOTAXI -> Icons.Default.ElectricRickshaw
    ServiceMode.FLASH_MOTO -> Icons.Default.Bolt
    ServiceMode.INTERCITY -> Icons.Default.Route
    ServiceMode.DELIVERY -> Icons.Default.TwoWheeler
}

@Composable
internal fun OriginDestinationInputBlock(
    uiState: PassengerMapUiState,
    hasLocationPermission: Boolean,
    verifiedOrigins: List<VerifiedLocation>,
    onSelectVerifiedOrigin: (VerifiedLocation) -> Unit,
    onUpdatePickup: (String) -> Unit,
    onSelectPickupPrediction: (GooglePlacePrediction) -> Unit,
    onUseRealTimeGps: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onUpdateDestination: (String) -> Unit,
    onSelectDestinationPrediction: (GooglePlacePrediction) -> Unit,
    onOpenDestinationStreetView: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    // Compact live location telemetry bar
    val locState = uiState.locationState
    val locColor = when (locState) {
        is LocationState.LiveGps -> BrandEmerald
        is LocationState.SelectedReference -> colorScheme.primary
        is LocationState.Unavailable -> BrandAmber
    }
    val locLabel = when (locState) {
        is LocationState.LiveGps -> locState.updatedLabel
        is LocationState.SelectedReference -> "Origen: ${locState.label}"
        is LocationState.Unavailable -> locState.reason
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Sensors,
            contentDescription = null,
            tint = locColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = locLabel,
            color = colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!uiState.isUsingRealTimeLocation) {
            Text(
                text = "Usar GPS",
                color = BrandEmerald,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onUseRealTimeGps)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        } else if (locState is LocationState.Unavailable) {
            Text(
                text = if (locState.permissionDenied) "Activar GPS" else "Reintentar GPS",
                color = BrandEmerald,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable {
                        if (hasLocationPermission) onUseRealTimeGps()
                        else onRequestLocationPermission()
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }

    if (!uiState.hasValidOrigin && verifiedOrigins.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            verifiedOrigins.take(5).forEach { verifiedLoc ->
                FilterChip(
                    selected = false,
                    onClick = { onSelectVerifiedOrigin(verifiedLoc) },
                    label = {
                        Text(
                            text = verifiedLoc.shortLabel,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = colorScheme.surfaceContainerHigh,
                        labelColor = colorScheme.onSurface
                    )
                )
            }
        }
    }

    if (uiState.assistanceNote.isNotBlank()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = BrandEmerald,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = uiState.assistanceNote,
                    color = colorScheme.onSurface,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    // Route connector + dual origin/destination fields
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 18.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(BrandEmerald)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .padding(vertical = 4.dp)
                    .background(colorScheme.outlineVariant)
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colorScheme.onSurface)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val pickupHint = when (uiState.selectedMode) {
                ServiceMode.DELIVERY -> "Punto de recolección"
                ServiceMode.INTERCITY -> "Origen del viaje"
                else -> "Tu ubicación de recogida"
            }
            val destHint = when (uiState.selectedMode) {
                ServiceMode.DELIVERY -> "¿A dónde llevamos el envío?"
                ServiceMode.INTERCITY -> "Ciudad de destino (ej. Tulum)"
                else -> "¿A dónde vas? (escribe o toca el mapa)"
            }

            OutlinedTextField(
                value = uiState.pickupText,
                onValueChange = onUpdatePickup,
                placeholder = {
                    Text(
                        text = pickupHint,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (hasLocationPermission) onUseRealTimeGps()
                            else onRequestLocationPermission()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = "Ubicación actual en tiempo real",
                            tint = if (uiState.isUsingRealTimeLocation) BrandEmerald else colorScheme.onSurfaceVariant
                        )
                    }
                },
                maxLines = 2,
                colors = ViaKaabMapFieldColors(BrandEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pickup_location_input")
            )

            if (!uiState.isUsingRealTimeLocation && uiState.pickupPredictions.isNotEmpty()) {
                PredictionDropdownCard(
                    predictions = uiState.pickupPredictions,
                    onSelect = onSelectPickupPrediction
                )
            } else if (!uiState.isUsingRealTimeLocation && !uiState.pickupSearchNotice.isNullOrBlank()) {
                SearchDiagnosticNote(text = uiState.pickupSearchNotice)
            }

            OutlinedTextField(
                value = uiState.destinationText,
                onValueChange = onUpdateDestination,
                placeholder = {
                    Text(
                        text = destHint,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.destinationLatLng != null) {
                            IconButton(onClick = onOpenDestinationStreetView) {
                                Icon(
                                    imageVector = Icons.Default.Streetview,
                                    contentDescription = "Ver Street View del destino",
                                    tint = BrandEmerald
                                )
                            }
                        }
                        if (uiState.destinationText.isNotBlank()) {
                            IconButton(onClick = { onUpdateDestination("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Limpiar destino",
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                maxLines = 2,
                colors = ViaKaabMapFieldColors(BrandEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("destination_location_input")
            )

            if (uiState.destinationPredictions.isNotEmpty()) {
                PredictionDropdownCard(
                    predictions = uiState.destinationPredictions,
                    onSelect = onSelectDestinationPrediction
                )
            } else if (!uiState.addressSearchNotice.isNullOrBlank()) {
                SearchDiagnosticNote(text = uiState.addressSearchNotice)
            }
        }
    }
}

@Composable
private fun PredictionDropdownCard(
    predictions: List<GooglePlacePrediction>,
    onSelect: (GooglePlacePrediction) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            predictions.forEachIndexed { idx, pred ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(pred) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (pred.isVerifiedCatalog) Icons.Default.Verified else Icons.Default.Place,
                        contentDescription = null,
                        tint = if (pred.isVerifiedCatalog) BrandEmerald else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pred.primaryText,
                            color = colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (pred.secondaryText.isNotBlank()) {
                            Text(
                                text = pred.secondaryText,
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (idx < predictions.lastIndex) {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun SearchDiagnosticNote(text: String) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            color = BrandAmber,
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
internal fun PassengerQuickPlacesStrip(
    quickLandmarks: List<CarrilloLandmark>,
    commerces: List<LocalCommerce>,
    selectedDestinationText: String,
    selectedNearbyCategory: String,
    nearbyPlaces: List<GoogleNearbyPlace>,
    onSelectLandmark: (CarrilloLandmark) -> Unit,
    onSelectCommerce: (LocalCommerce) -> Unit,
    onSearchNearby: (String, String) -> Unit,
    onSelectNearbyPlace: (GoogleNearbyPlace) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        quickLandmarks.forEach { landmark ->
            val selected = selectedDestinationText == landmark.query
            FilterChip(
                selected = selected,
                onClick = { onSelectLandmark(landmark) },
                label = {
                    Text(
                        text = landmark.label,
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colorScheme.surfaceContainerHigh,
                    labelColor = colorScheme.onSurfaceVariant,
                    selectedContainerColor = BrandEmerald,
                    selectedLabelColor = PureWhite
                )
            )
        }
        commerces.forEach { store ->
            val selected = selectedDestinationText == store.name
            FilterChip(
                selected = selected,
                onClick = { onSelectCommerce(store) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                },
                label = {
                    Text(
                        text = store.name,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colorScheme.surfaceContainerHigh,
                    labelColor = colorScheme.onSurface,
                    iconColor = BrandEmerald,
                    selectedContainerColor = BrandEmerald,
                    selectedLabelColor = PureWhite,
                    selectedLeadingIconColor = PureWhite
                )
            )
        }
    }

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
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        nearbyCategories.forEach { (placeType, label, iconVec) ->
            val isSelected = selectedNearbyCategory == label
            FilterChip(
                selected = isSelected,
                onClick = { onSearchNearby(placeType, label) },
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
                    containerColor = colorScheme.surfaceContainerHigh,
                    labelColor = colorScheme.onSurfaceVariant,
                    iconColor = colorScheme.onSurfaceVariant,
                    selectedContainerColor = BrandEmerald.copy(alpha = 0.16f),
                    selectedLabelColor = colorScheme.onSurface,
                    selectedLeadingIconColor = BrandEmerald
                )
            )
        }
    }

    if (nearbyPlaces.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            nearbyPlaces.forEach { place ->
                Surface(
                    onClick = { onSelectNearbyPlace(place) },
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = BrandEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = place.name,
                            color = colorScheme.onSurface,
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
                                tint = BrandGold,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "$r",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ServiceModeCarouselCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    priceEtaLabel: String?,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (selected) BrandEmerald.copy(alpha = 0.14f) else colorScheme.surfaceContainerHigh,
        animationSpec = tween(180),
        label = "service_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) BrandEmerald else colorScheme.outlineVariant,
        animationSpec = tween(180),
        label = "service_card_border"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .widthIn(min = 112.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) BrandEmerald else colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) PureWhite else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    color = colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = priceEtaLabel ?: subtitle,
                    color = if (priceEtaLabel != null) BrandEmerald else colorScheme.onSurfaceVariant,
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
internal fun FareOfferSection(
    uiState: PassengerMapUiState,
    onRetryRoute: () -> Unit,
    onSelectAlternativeRoute: (Int) -> Unit,
    onToggleStudentDiscount: () -> Unit,
    onAdjustFareOffer: (Int) -> Unit,
    onUpdateFareOffer: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    if (!uiState.originValidationError.isNullOrBlank()) {
        Text(
            text = uiState.originValidationError,
            color = BrandAmber,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }

    if (uiState.isCalculatingRoute) {
        Text(
            text = "Calculando ruta...",
            color = BrandEmerald,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 8.dp)
        )
    } else if (!uiState.routeErrorMessage.isNullOrBlank()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.routeErrorMessage,
                color = colorScheme.error,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (uiState.destinationLatLng != null && uiState.effectivePickupLatLng != null) {
                TextButton(onClick = onRetryRoute) {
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
                " · ~$mins min"
            }.orEmpty()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ViaKaabValidation.formatDistanceKm(dist)}$etaTrafficLabel · Sugerido $$suggested MXN",
                    color = colorScheme.onSurfaceVariant,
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
                        .clickable { onUpdateFareOffer(suggested.toString()) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            if (uiState.routeOptions.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.routeOptions.forEachIndexed { idx, opt ->
                        val mins = (opt.effectiveDurationSeconds / 60).coerceAtLeast(1)
                        val via = opt.summary.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                        FilterChip(
                            selected = idx == uiState.selectedRouteIndex,
                            onClick = { onSelectAlternativeRoute(idx) },
                            label = {
                                Text(
                                    text = "Ruta ${idx + 1} · ${mins}m$via",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colorScheme.surfaceContainerHigh,
                                labelColor = colorScheme.onSurfaceVariant,
                                selectedContainerColor = BrandEmerald,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (uiState.selectedMode != ServiceMode.DELIVERY) {
            FilterChip(
                selected = uiState.isStudentDiscountActive,
                onClick = onToggleStudentDiscount,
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
                    containerColor = colorScheme.surfaceContainerHigh,
                    labelColor = colorScheme.onSurface,
                    iconColor = BrandGold,
                    selectedContainerColor = BrandEmerald,
                    selectedLabelColor = PureWhite,
                    selectedLeadingIconColor = PureWhite
                ),
                modifier = Modifier.testTag("student_discount_toggle_chip")
            )
        }
        listOf(-5 to "-$5", 5 to "+$5", 10 to "+$10").forEach { (delta, label) ->
            Surface(
                onClick = { onAdjustFareOffer(delta) },
                shape = RoundedCornerShape(50),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant)
            ) {
                Text(
                    text = label,
                    color = if (delta > 0) BrandEmerald else colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }

    val fareLabel = when (uiState.selectedMode) {
        ServiceMode.STANDARD -> "Tu oferta en $ MXN (ej. $25)"
        ServiceMode.COMFORT -> "Tu oferta Confort en $ MXN (ej. $35)"
        ServiceMode.ECONOMY_MOTOTAXI -> "Tu oferta Mototaxi en $ MXN (ej. $15)"
        ServiceMode.FLASH_MOTO -> "Tu oferta Moto Flash en $ MXN (ej. $18)"
        ServiceMode.DELIVERY -> "Tu oferta de envío en $ MXN (ej. $30)"
        ServiceMode.INTERCITY -> "Tu oferta Interurbana en $ MXN (ej. $120)"
    }

    OutlinedTextField(
        value = uiState.fareOfferText,
        onValueChange = onUpdateFareOffer,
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
                tint = BrandEmerald,
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = ViaKaabMapFieldColors(BrandEmerald),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fare_offer_input")
    )
}
