package com.example.viakaab.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.viakaab.model.GoogleMapLayerMode
import com.example.viakaab.model.StreetViewPreviewData
import com.example.viakaab.ui.theme.BrandBlue
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandRed
import com.example.viakaab.ui.theme.BrandSkyTint
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.ui.theme.Slate300
import com.example.viakaab.ui.theme.Slate400
import com.example.viakaab.ui.theme.Slate700
import com.example.viakaab.ui.theme.Slate800
import com.example.viakaab.ui.theme.Slate900

fun openGoogleMapsNavigation(
    context: Context,
    destLat: Double,
    destLng: Double,
    label: String = ""
) {
    val navUri = Uri.parse("google.navigation:q=$destLat,$destLng&mode=d")
    val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
        setPackage("com.google.android.apps.maps")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val launched = runCatching {
        context.startActivity(navIntent)
        true
    }.getOrDefault(false)

    if (!launched) {
        val encodedLabel = Uri.encode(label.ifBlank { "$destLat,$destLng" })
        val webUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=$destLat,$destLng&destination_place_id=$encodedLabel&travelmode=driving"
        )
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, webUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }
}

fun openGoogleStreetView(
    context: Context,
    lat: Double,
    lng: Double
) {
    val streetUri = Uri.parse("google.streetview:cbll=$lat,$lng")
    val appIntent = Intent(Intent.ACTION_VIEW, streetUri).apply {
        setPackage("com.google.android.apps.maps")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val launched = runCatching {
        context.startActivity(appIntent)
        true
    }.getOrDefault(false)

    if (!launched) {
        val webUri = Uri.parse(
            "https://www.google.com/maps/@?api=1&map_action=pano&viewpoint=$lat,$lng"
        )
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, webUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }
}

@Composable
fun GoogleMapControlsStrip(
    mapLayerMode: GoogleMapLayerMode,
    isTrafficEnabled: Boolean,
    onCycleMapLayer: () -> Unit,
    onToggleTraffic: () -> Unit,
    onOpenStreetView: (() -> Unit)? = null,
    onCenterLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Slate900.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, Slate700),
            modifier = Modifier
                .height(48.dp)
                .clickable { onCycleMapLayer() }
                .testTag("map_layer_toggle_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = "Cambiar tipo de mapa",
                    tint = BrandSkyTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = mapLayerMode.label,
                    color = PureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        IconButton(
            onClick = onToggleTraffic,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (isTrafficEnabled) BrandEmerald.copy(alpha = 0.22f) else Slate900.copy(alpha = 0.92f)
                )
                .border(
                    width = 1.dp,
                    color = if (isTrafficEnabled) BrandEmerald else Slate700,
                    shape = RoundedCornerShape(14.dp)
                )
                .testTag("map_traffic_toggle_button")
        ) {
            Icon(
                imageVector = Icons.Default.Traffic,
                contentDescription = if (isTrafficEnabled) "Ocultar tráfico en vivo" else "Mostrar tráfico en vivo",
                tint = if (isTrafficEnabled) BrandEmerald else Slate400
            )
        }

        if (onOpenStreetView != null) {
            IconButton(
                onClick = onOpenStreetView,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Slate900.copy(alpha = 0.92f))
                    .border(1.dp, BrandBlue.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .testTag("map_street_view_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Streetview,
                    contentDescription = "Ver Google Street View",
                    tint = BrandSkyTint
                )
            }
        }

        IconButton(
            onClick = onCenterLocation,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Slate900.copy(alpha = 0.92f))
                .border(1.dp, Slate700, RoundedCornerShape(14.dp))
                .testTag("map_my_location_button")
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Centrar en mi ubicación",
                tint = BrandEmerald
            )
        }
    }
}

@Composable
fun GoogleStreetViewPreviewDialog(
    isLoading: Boolean,
    previewData: StreetViewPreviewData?,
    errorMessage: String?,
    onOpenFullStreetView: (Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = PureWhite,
        textContentColor = Slate300,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Streetview,
                        contentDescription = null,
                        tint = BrandSkyTint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Google Street View",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar Street View",
                        tint = Slate400
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Slate800),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = BrandEmerald, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Consultando cobertura de Street View...",
                                    color = Slate300,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    previewData != null && previewData.isAvailable -> {
                        Text(
                            text = previewData.locationLabel,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        AsyncImage(
                            model = previewData.imageUrl,
                            contentDescription = "Vista de calle de ${previewData.locationLabel}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Slate800)
                                .border(1.dp, Slate700, RoundedCornerShape(16.dp))
                        )
                        previewData.copyright?.let { copy ->
                            Text(
                                text = copy,
                                color = Slate400,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Slate800,
                            border = BorderStroke(1.dp, BrandRed.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "No hay vista panorámica disponible para este punto exacto.",
                                color = Slate300,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (previewData != null && previewData.isAvailable) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenFullStreetView(previewData.lat, previewData.lng)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandEmerald,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Abrir 360° en Maps",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = Slate400)
            }
        }
    )
}
