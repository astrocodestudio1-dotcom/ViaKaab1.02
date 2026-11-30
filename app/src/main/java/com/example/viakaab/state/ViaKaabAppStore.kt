package com.example.viakaab.state

import com.example.viakaab.data.SessionRepository
import com.example.viakaab.model.DestinationSelection
import com.example.viakaab.model.DriverRideRequest
import com.example.viakaab.model.InboxMessage
import com.example.viakaab.model.LocationState
import com.example.viakaab.model.MainTab
import com.example.viakaab.model.MapSheetState
import com.example.viakaab.model.RouteState
import com.example.viakaab.model.ServiceMode
import com.example.viakaab.model.StatusBanner
import com.example.viakaab.model.StatusBannerTone
import com.example.viakaab.model.TripRecord
import com.example.viakaab.model.UserRole
import com.example.viakaab.model.UserSession
import com.example.viakaab.model.ViaKaabModal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ViaKaabGlobalState(
    val activeRole: UserRole = UserRole.PASSENGER,
    val isOnline: Boolean = true,
    val activeTab: MainTab = MainTab.HOME,
    val activeSheet: MapSheetState = MapSheetState.EXPANDED,
    val selectedService: ServiceMode = ServiceMode.STANDARD,
    val userLocation: LocationState = LocationState.Unavailable("Esperando señal GPS"),
    val destinationLocation: DestinationSelection? = null,
    val routeData: RouteState = RouteState.Idle,
    val fareOffer: String = "",
    val userProfile: UserSession = UserSession(),
    val walletBalance: Int = 0,
    val trips: List<TripRecord> = emptyList(),
    val activeRequests: List<DriverRideRequest> = emptyList(),
    val notifications: List<InboxMessage> = emptyList(),
    val activeModal: ViaKaabModal? = null,
    val statusBanner: StatusBanner? = null
)

class ViaKaabAppStore(
    private val sessionRepository: SessionRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(
        ViaKaabGlobalState(
            activeRole = sessionRepository.session.value.role,
            userProfile = sessionRepository.session.value,
            walletBalance = sessionRepository.walletBalanceMxn.value,
            trips = sessionRepository.trips.value,
            notifications = sessionRepository.inboxMessages.value
        )
    )
    val state: StateFlow<ViaKaabGlobalState> = _state.asStateFlow()

    init {
        scope.launch {
            combine(
                sessionRepository.session,
                sessionRepository.walletBalanceMxn,
                sessionRepository.trips,
                sessionRepository.inboxMessages
            ) { session, wallet, trips, inbox ->
                SessionSnapshot(session, wallet, trips, inbox)
            }.collect { snap ->
                _state.update { current ->
                    val roleChanged = current.activeRole != snap.session.role
                    current.copy(
                        activeRole = snap.session.role,
                        userProfile = snap.session,
                        walletBalance = snap.wallet,
                        trips = snap.trips,
                        notifications = snap.inbox,
                        activeModal = if (roleChanged) null else current.activeModal,
                        activeSheet = if (roleChanged) MapSheetState.EXPANDED else current.activeSheet
                    )
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _state.update {
            it.copy(
                activeTab = tab,
                activeModal = null
            )
        }
    }

    fun setSheetState(sheetState: MapSheetState) {
        _state.update { it.copy(activeSheet = sheetState) }
    }

    fun toggleSheetState() {
        _state.update {
            val next = if (it.activeSheet == MapSheetState.EXPANDED) {
                MapSheetState.MINIMIZED
            } else {
                MapSheetState.EXPANDED
            }
            it.copy(activeSheet = next)
        }
    }

    fun openModal(modal: ViaKaabModal) {
        _state.update { it.copy(activeModal = modal) }
    }

    fun dismissModal() {
        _state.update { it.copy(activeModal = null) }
    }

    fun showBanner(message: String, tone: StatusBannerTone = StatusBannerTone.INFO) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        _state.update { it.copy(statusBanner = StatusBanner(clean, tone)) }
    }

    fun dismissBanner() {
        _state.update { it.copy(statusBanner = null) }
    }

    fun resetOverlaysForNavigation() {
        _state.update {
            it.copy(
                activeModal = null,
                statusBanner = null,
                activeSheet = MapSheetState.EXPANDED
            )
        }
    }

    fun switchRole(role: UserRole) {
        sessionRepository.selectRole(role)
        _state.update {
            it.copy(
                activeRole = role,
                activeTab = MainTab.HOME,
                activeSheet = MapSheetState.EXPANDED,
                activeModal = null,
                statusBanner = StatusBanner(
                    message = "Perfil operativo cambiado a ${role.displayName}",
                    tone = StatusBannerTone.SUCCESS
                )
            )
        }
    }

    fun logout() {
        _state.update {
            ViaKaabGlobalState(
                activeRole = UserRole.PASSENGER,
                activeTab = MainTab.HOME,
                activeSheet = MapSheetState.EXPANDED,
                activeModal = null,
                statusBanner = null
            )
        }
        sessionRepository.logout()
    }

    fun syncLocationState(locationState: LocationState) {
        _state.update { it.copy(userLocation = locationState) }
    }

    fun syncPassengerOrderState(
        selectedService: ServiceMode,
        destination: DestinationSelection?,
        routeState: RouteState,
        fareOffer: String
    ) {
        _state.update {
            it.copy(
                selectedService = selectedService,
                destinationLocation = destination,
                routeData = routeState,
                fareOffer = fareOffer
            )
        }
    }

    fun syncDriverOperationalState(
        isOnline: Boolean,
        activeRequests: List<DriverRideRequest>,
        routeState: RouteState
    ) {
        _state.update {
            it.copy(
                isOnline = isOnline,
                activeRequests = activeRequests,
                routeData = routeState
            )
        }
    }

    private data class SessionSnapshot(
        val session: UserSession,
        val wallet: Int,
        val trips: List<TripRecord>,
        val inbox: List<InboxMessage>
    )
}
