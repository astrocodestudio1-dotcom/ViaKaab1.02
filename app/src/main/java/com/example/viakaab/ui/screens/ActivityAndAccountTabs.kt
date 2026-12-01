package com.example.viakaab.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AirlineSeatReclineExtra
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.viakaab.ui.components.RoleSwitcherDialog
import com.example.viakaab.model.InboxMessage
import com.example.viakaab.model.PassengerRatingState
import com.example.viakaab.model.ScheduledRide
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.model.StudentProfileState
import com.example.viakaab.model.TripRecord
import com.example.viakaab.model.UserRole
import com.example.viakaab.model.UserSession
import com.example.viakaab.model.ViaKaabModal
import com.example.viakaab.ui.theme.BrandAmber
import com.example.viakaab.ui.theme.BrandBlue
import com.example.viakaab.ui.theme.BrandEmerald
import com.example.viakaab.ui.theme.BrandGold
import com.example.viakaab.ui.theme.BrandRed
import com.example.viakaab.ui.theme.BrandSky
import com.example.viakaab.ui.theme.BrandSkyTint
import com.example.viakaab.ui.theme.PureWhite
import com.example.viakaab.ui.theme.Slate300
import com.example.viakaab.ui.theme.Slate400
import com.example.viakaab.ui.theme.Slate700
import com.example.viakaab.ui.theme.Slate800
import com.example.viakaab.ui.theme.Slate900
import com.example.viakaab.ui.theme.Slate950
import com.example.viakaab.util.ViaKaabValidation

@Composable
fun ActivityTabContent(
    trips: List<TripRecord>,
    scheduledRides: List<ScheduledRide>,
    onRepeatTrip: (ServiceMode) -> Unit,
    onCancelScheduled: (String) -> Unit,
    onRequestTrip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .background(Brush.verticalGradient(colors = listOf(Slate950, Slate900)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            val useStackedHeader = maxWidth < 330.dp || fontScale > 1.15f
            if (useStackedHeader) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Actividad",
                        color = PureWhite,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Slate800,
                        border = BorderStroke(1.dp, Slate700)
                    ) {
                        Text(
                            text = "${trips.size} viajes · ${scheduledRides.size} reservas",
                            color = BrandSkyTint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Actividad",
                        color = PureWhite,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Slate800,
                        border = BorderStroke(1.dp, Slate700)
                    ) {
                        Text(
                            text = "${trips.size} viajes · ${scheduledRides.size} reservas",
                            color = BrandSkyTint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (scheduledRides.isNotEmpty()) {
            Text(
                text = "Reservas programadas",
                color = BrandSkyTint,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            scheduledRides.forEach { ride ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandBlue.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ride.destination,
                                color = PureWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ride.dateLabel} · ${ride.timeLabel} · ${ride.mode.label}",
                                color = Slate400,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { onCancelScheduled(ride.id) }) {
                            Text("Cancelar", color = BrandRed)
                        }
                    }
                }
            }
        }

        Text(
            text = "Viajes recientes",
            color = PureWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        if (trips.isEmpty()) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Slate800),
                border = BorderStroke(1.dp, Slate700),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(BrandEmerald.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = BrandEmerald,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Aún no tienes viajes recientes",
                        color = PureWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cuando pidas un viaje o envío en Felipe Carrillo Puerto aparecerá aquí.",
                        color = Slate400,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onRequestTrip,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald, contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Solicitar mi primer viaje", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            trips.forEach { trip ->
                val modeIcon = when (trip.mode) {
                    ServiceMode.DELIVERY -> Icons.Default.LocalShipping
                    ServiceMode.INTERCITY -> Icons.Default.Route
                    ServiceMode.COMFORT -> Icons.Default.AirlineSeatReclineExtra
                    ServiceMode.ECONOMY_MOTOTAXI -> Icons.Default.ElectricRickshaw
                    ServiceMode.FLASH_MOTO -> Icons.Default.TwoWheeler
                    ServiceMode.STANDARD -> Icons.Default.DirectionsCar
                }
                val accent = when (trip.mode) {
                    ServiceMode.DELIVERY -> BrandBlue
                    ServiceMode.INTERCITY -> BrandSky
                    ServiceMode.COMFORT -> BrandSkyTint
                    ServiceMode.ECONOMY_MOTOTAXI -> BrandAmber
                    ServiceMode.FLASH_MOTO -> BrandGold
                    ServiceMode.STANDARD -> BrandEmerald
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate800),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable { onRepeatTrip(trip.mode) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = modeIcon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${trip.origin} ➔ ${trip.destination}",
                                color = PureWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandEmerald.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = trip.fareMxn,
                                    color = BrandEmerald,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${trip.timestampLabel} · ${trip.statusLabel}",
                                color = Slate400,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = null,
                                    tint = BrandSkyTint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Repetir",
                                    color = BrandSkyTint,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountTabContent(
    session: UserSession,
    passengerRating: PassengerRatingState,
    walletBalanceMxn: Int,
    studentProfile: StudentProfileState,
    inboxMessages: List<InboxMessage>,
    activeModal: ViaKaabModal?,
    onOpenModal: (ViaKaabModal) -> Unit,
    onDismissModal: () -> Unit,
    onMarkInboxRead: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenPaymentMethods: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenDriverProfile: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    val unreadCount = inboxMessages.count { it.isUnread }

    DisposableEffect(Unit) {
        onDispose {
            onDismissModal()
        }
    }

    if (activeModal is ViaKaabModal.LogoutConfirm) {
        AlertDialog(
            onDismissRequest = onDismissModal,
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de que deseas salir?") },
            confirmButton = {
                TextButton(onClick = {
                    onDismissModal()
                    onLogout()
                }) {
                    Text("Sí, salir", color = BrandRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissModal) {
                    Text("Cancelar", color = Slate400)
                }
            }
        )
    }

    if (activeModal is ViaKaabModal.Inbox) {
        AlertDialog(
            onDismissRequest = onDismissModal,
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = {
                Text(
                    text = "Buzón de Mensajes",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (inboxMessages.isEmpty()) {
                        Text(
                            text = "No tienes mensajes en tu buzón por el momento.",
                            color = Slate400,
                            fontSize = 13.sp
                        )
                    } else {
                        inboxMessages.forEach { msg ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Slate800),
                                border = BorderStroke(1.dp, Slate700),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = msg.title,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = msg.timeLabel,
                                            color = BrandSkyTint,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(msg.body, color = Slate300, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissModal) {
                    Text("Cerrar", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (activeModal is ViaKaabModal.Incentives) {
        AlertDialog(
            onDismissRequest = onDismissModal,
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
            containerColor = Slate900,
            titleContentColor = PureWhite,
            textContentColor = Slate300,
            title = { Text("Incentivos ViaKaab", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• 0% comisión en tus primeros 5 viajes locales en Felipe Carrillo Puerto.")
                    Text("• Prioridad en traslados interurbanos hacia Tulum y Chetumal.")
                    Text("• Invita a un conductor verificado y acumula bonos locales.")
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissModal) {
                    Text("Entendido", color = BrandEmerald, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (activeModal is ViaKaabModal.RoleSwitcher) {
        RoleSwitcherDialog(
            currentRole = session.role,
            onSelectRole = { selectedRole ->
                onDismissModal()
                onSwitchRole(selectedRole)
            },
            onDismiss = onDismissModal
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .background(Brush.verticalGradient(colors = listOf(Slate950, Slate900)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Profile Hero Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Slate800),
            border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable {
                    onDismissModal()
                    onOpenProfile()
                }
                .testTag("account_profile_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Slate700)
                        .border(2.dp, BrandEmerald, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (session.profileImageUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(session.profileImageUri),
                            contentDescription = "Foto de perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = session.initials,
                            color = PureWhite,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.effectiveDisplayName,
                        color = PureWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    val ratingText = if (passengerRating.ratingCount > 0) {
                        "${passengerRating.displayLabel} (${passengerRating.ratingCount})"
                    } else {
                        "0"
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Slate900
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = session.role.displayName,
                                color = BrandSkyTint,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(" · ", color = Slate400, fontSize = 12.sp)
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Calificación",
                                tint = BrandEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = ratingText,
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = "Ver perfil",
                    tint = Slate400,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AccountTileCard(
                icon = Icons.Default.SupportAgent,
                accentColor = BrandSky,
                label = "Ayuda",
                modifier = Modifier.weight(1f),
                testTag = "account_help_card",
                onClick = onOpenSupport
            )
            AccountTileCard(
                icon = Icons.Default.AccountBalanceWallet,
                accentColor = BrandEmerald,
                label = if (walletBalanceMxn > 0) "Billetera · $${walletBalanceMxn}" else "Billetera",
                modifier = Modifier.weight(1f),
                testTag = "account_wallet_card",
                onClick = onOpenPaymentMethods
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AccountTileCard(
                icon = Icons.Default.VerifiedUser,
                accentColor = BrandBlue,
                label = "Seguridad",
                modifier = Modifier.weight(1f),
                testTag = "account_safety_card",
                onClick = onOpenTerms
            )
            AccountTileCard(
                icon = Icons.Default.MarkEmailUnread,
                accentColor = BrandSkyTint,
                label = "Buzón",
                badgeCount = unreadCount,
                modifier = Modifier.weight(1f),
                testTag = "account_inbox_card",
                onClick = {
                    onMarkInboxRead()
                    onOpenModal(ViaKaabModal.Inbox)
                }
            )
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate800),
            border = BorderStroke(
                1.dp,
                if (studentProfile.isStudentVerified) BrandEmerald.copy(alpha = 0.65f) else BrandGold.copy(alpha = 0.35f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .clickable { onOpenModal(ViaKaabModal.StudentDiscount) }
                .testTag("account_student_discount_card")
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (studentProfile.isStudentVerified) BrandEmerald.copy(alpha = 0.18f)
                            else BrandGold.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Beneficio Estudiantes",
                        tint = if (studentProfile.isStudentVerified) BrandEmerald else BrandGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Tarifa Estudiantes",
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (studentProfile.isStudentVerified) BrandEmerald else BrandGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (studentProfile.isStudentVerified) "-20% ACTIVO" else "-20% OFF",
                                color = if (studentProfile.isStudentVerified) PureWhite else BrandGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (studentProfile.isStudentVerified) {
                            val campus = studentProfile.schoolName.ifBlank { "Credencial estudiantil" }
                            "Descuento activo · $campus"
                        } else {
                            "Activa tu 20% de descuento en Estándar, Confort, Mototaxi y Flash"
                        },
                        color = Slate300,
                        fontSize = 12.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate800),
            border = BorderStroke(1.dp, Slate700),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .clickable { onOpenModal(ViaKaabModal.Incentives) }
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandEmerald.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = null,
                        tint = BrandEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tienes varios incentivos",
                        color = PureWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Toca para ver beneficios activos en tu zona",
                        color = Slate400,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate800),
            border = BorderStroke(1.dp, Slate700),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .clickable { onOpenModal(ViaKaabModal.RoleSwitcher) }
                .testTag("account_switch_role_card")
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandBlue.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = BrandBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cambiar rol (${session.role.displayName})",
                        color = PureWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Alterna entre Pasajero, Conductor o Repartidor",
                        color = Slate400,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (session.role.isDriverRole) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSky),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .clickable(onClick = onOpenDriverProfile)
                    .testTag("account_driver_panel_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Panel de Conductor / Repartidor",
                            color = PureWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gestiona tu vehículo, placas, licencia e INE",
                            color = BrandSkyTint,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Text(
            text = "Cerrar sesión",
            color = BrandRed,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenModal(ViaKaabModal.LogoutConfirm) }
                .padding(vertical = 14.dp)
                .testTag("account_logout_button")
        )
    }
}

@Composable
private fun AccountTileCard(
    icon: ImageVector,
    accentColor: Color,
    label: String,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate800),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = modifier
            .height(78.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val compactWidth = maxWidth < 176.dp
            val iconBoxSize = if (compactWidth) 32.dp else 38.dp
            val labelFontSize = if (compactWidth) 13.sp else 14.5.sp
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (compactWidth) 8.dp else 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgedBox(
                    badge = {
                        if (badgeCount > 0) {
                            Badge(containerColor = BrandEmerald, contentColor = PureWhite) {
                                Text(badgeCount.toString(), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(iconBoxSize)
                            .clip(RoundedCornerShape(11.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = accentColor,
                            modifier = Modifier.size(if (compactWidth) 18.dp else 20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(if (compactWidth) 8.dp else 10.dp))
                Text(
                    text = label,
                    color = PureWhite,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
