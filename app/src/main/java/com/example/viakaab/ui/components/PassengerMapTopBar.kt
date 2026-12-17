package com.example.viakaab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandRed

@Composable
fun PassengerMapTopBar(
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onOpenSos: () -> Unit,
    onHeightMeasured: (Dp) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val subtleStroke = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size ->
                onHeightMeasured(with(density) { size.height.toDp() })
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = surfaceColor,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, subtleStroke),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("passenger_map_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar",
                        tint = onSurfaceColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenMenu,
                shape = CircleShape,
                color = surfaceColor,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, subtleStroke),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("passenger_map_menu_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menú",
                        tint = onSurfaceColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                onClick = onShareWhatsApp,
                shape = CircleShape,
                color = surfaceColor,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, subtleStroke),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("passenger_whatsapp_share_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ShareLocation,
                        contentDescription = "Compartir ubicación por WhatsApp",
                        tint = BrandEmerald,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenSos,
                shape = CircleShape,
                color = surfaceColor,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, BrandRed.copy(alpha = 0.35f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("passenger_sos_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "SOS Seguridad",
                        tint = BrandRed,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}
