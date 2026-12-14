package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppointmentStatus
import com.example.ui.components.PrototypeModeBanner
import com.example.ui.screens.artist.AgendaScreen
import com.example.ui.screens.artist.AppointmentDetailScreen
import com.example.ui.screens.artist.ClientDetailScreen
import com.example.ui.screens.artist.ClientsListScreen
import com.example.ui.screens.artist.DashboardScreen
import com.example.ui.screens.artist.FinanceScreen
import com.example.ui.screens.artist.PendingRequestsScreen
import com.example.ui.screens.artist.PixSettingsScreen
import com.example.ui.screens.artist.ScheduleSettingsScreen
import com.example.ui.screens.artist.ServicesScreen
import com.example.ui.screens.auth.ArtistLoginScreen
import com.example.ui.screens.auth.ArtistSignupScreen
import com.example.ui.screens.client.BookingConfirmationScreen
import com.example.ui.screens.client.ClientBookingFlowScreen
import com.example.ui.screens.client.PixDepositScreen
import com.example.ui.screens.client.PublicBioPageScreen
import com.example.ui.screens.sales.PlansScreen
import com.example.ui.screens.sales.SalesLandingScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDark
import com.example.ui.theme.DustyRoseSoft
import com.example.ui.theme.EditorialBlack
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.WarmMutedText

object Routes {
    // Sales & Auth (Screens 1, 2, 3, 18)
    const val SALES = "sales"
    const val SIGNUP = "signup"
    const val LOGIN = "login"
    const val PLANS = "plans"

    // Artist Core Tabs (Screens 4, 5, 6, 9, 11)
    const val DASHBOARD = "dashboard"
    const val AGENDA = "agenda"
    const val REQUESTS = "requests"
    const val CLIENTS = "clients"
    const val FINANCE = "finance"

    // Artist Secondary Screens (Screens 7, 8, 10, 12, 13)
    const val APPOINTMENT_DETAIL = "appointment/{appointmentId}"
    const val SERVICES = "services"
    const val CLIENT_DETAIL = "client/{clientId}"
    const val SCHEDULE_SETTINGS = "schedule_settings"
    const val PIX_SETTINGS = "pix_settings"

    // Client Public Bio & Booking Flow (Screens 14, 15, 16, 17)
    const val PUBLIC_BIO = "public_bio"
    const val CLIENT_BOOKING = "client_booking"
    const val CLIENT_PIX = "client_pix"
    const val CLIENT_CONFIRMATION = "client_confirmation/{appointmentId}"

    fun appointmentDetail(id: Long) = "appointment/$id"
    fun clientDetail(id: Long) = "client/$id"
    fun clientConfirmation(id: Long) = "client_confirmation/$id"
}

private data class ArtistBottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun MakeAgendaApp(viewModel: MakeAgendaViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.DASHBOARD

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val clients by viewModel.clients.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val blockedSlots by viewModel.blockedSlots.collectAsStateWithLifecycle()
    val neighborhoodFees by viewModel.neighborhoodFees.collectAsStateWithLifecycle()
    val bookingDraft by viewModel.bookingDraft.collectAsStateWithLifecycle()

    val pendingCount = appointments.count {
        it.status == AppointmentStatus.PENDENTE.dbValue ||
            it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue
    }

    val artistTabs = listOf(
        ArtistBottomTab(Routes.DASHBOARD, "Início", Icons.Rounded.Dashboard),
        ArtistBottomTab(Routes.AGENDA, "Agenda", Icons.Rounded.CalendarMonth),
        ArtistBottomTab(Routes.REQUESTS, "Pedidos", Icons.Rounded.Notifications),
        ArtistBottomTab(Routes.CLIENTS, "Clientes", Icons.Rounded.People),
        ArtistBottomTab(Routes.FINANCE, "Caixa", Icons.Rounded.AccountBalanceWallet)
    )

    val showArtistBottomBar = currentRoute in artistTabs.map { it.route }

    val currentMode = when {
        currentRoute == Routes.PUBLIC_BIO ||
            currentRoute == Routes.CLIENT_BOOKING ||
            currentRoute == Routes.CLIENT_PIX ||
            currentRoute.startsWith("client_confirmation") -> "CLIENT"
        currentRoute == Routes.SALES ||
            currentRoute == Routes.SIGNUP ||
            currentRoute == Routes.LOGIN ||
            currentRoute == Routes.PLANS -> "SALES"
        else -> "ARTIST"
    }

    Scaffold(
        containerColor = OffWhiteBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                PrototypeModeBanner(
                    currentMode = currentMode,
                    onOpenArtist = {
                        navController.navigate(Routes.DASHBOARD) {
                            launchSingleTop = true
                        }
                    },
                    onOpenClientBio = {
                        navController.navigate(Routes.PUBLIC_BIO) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSales = {
                        navController.navigate(Routes.SALES) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showArtistBottomBar) {
                NavigationBar(
                    containerColor = CardSurface,
                    tonalElevation = 2.dp
                ) {
                    artistTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (tab.route == Routes.REQUESTS && pendingCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = DustyRose, contentColor = CardSurface) {
                                                Text("$pendingCount")
                                            }
                                        }
                                    ) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = {
                                Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DustyRoseDark,
                                selectedTextColor = DustyRoseDark,
                                indicatorColor = DustyRoseSoft,
                                unselectedIconColor = WarmMutedText,
                                unselectedTextColor = WarmMutedText
                            ),
                            modifier = Modifier.testTag("bottom_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (!showArtistBottomBar) Modifier.navigationBarsPadding() else Modifier)
        ) {
            // Screen 1: Sales Landing Page
            composable(Routes.SALES) {
                SalesLandingScreen(
                    onStartTrialSignup = { navController.navigate(Routes.SIGNUP) },
                    onLogin = { navController.navigate(Routes.LOGIN) },
                    onOpenPlans = { navController.navigate(Routes.PLANS) },
                    onOpenDemoBioLink = { navController.navigate(Routes.PUBLIC_BIO) }
                )
            }

            // Screen 2: Artist Signup
            composable(Routes.SIGNUP) {
                ArtistSignupScreen(
                    existingProfile = profile,
                    onBack = { navController.popBackStack() },
                    onGoToLogin = { navController.navigate(Routes.LOGIN) },
                    onCompleteSignup = { name, studio, email, city, ig, wa ->
                        viewModel.registerArtist(name, studio, email, city, ig, wa)
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.DASHBOARD) { inclusive = true }
                        }
                    }
                )
            }

            // Screen 3: Artist Login
            composable(Routes.LOGIN) {
                ArtistLoginScreen(
                    defaultEmail = profile?.email ?: "",
                    onBack = { navController.popBackStack() },
                    onGoToSignup = { navController.navigate(Routes.SIGNUP) },
                    onLoginSuccess = { email ->
                        viewModel.loginArtist(email)
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.DASHBOARD) { inclusive = true }
                        }
                    }
                )
            }

            // Screen 4: Artist Dashboard
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    profile = profile,
                    appointments = appointments,
                    onOpenAgenda = { navController.navigate(Routes.AGENDA) },
                    onOpenRequests = { navController.navigate(Routes.REQUESTS) },
                    onOpenAppointmentDetail = { id -> navController.navigate(Routes.appointmentDetail(id)) },
                    onOpenServices = { navController.navigate(Routes.SERVICES) },
                    onOpenScheduleSettings = { navController.navigate(Routes.SCHEDULE_SETTINGS) },
                    onOpenPixSettings = { navController.navigate(Routes.PIX_SETTINGS) },
                    onOpenPlans = { navController.navigate(Routes.PLANS) },
                    onOpenPublicPage = { navController.navigate(Routes.PUBLIC_BIO) },
                    onMarkReminderSent = { viewModel.markReminderSent(it) }
                )
            }

            // Screen 5: Artist Agenda
            composable(Routes.AGENDA) {
                AgendaScreen(
                    appointments = appointments,
                    blockedSlots = blockedSlots,
                    onOpenAppointmentDetail = { id -> navController.navigate(Routes.appointmentDetail(id)) },
                    onOpenScheduleSettings = { navController.navigate(Routes.SCHEDULE_SETTINGS) }
                )
            }

            // Screen 6: Pending Requests
            composable(Routes.REQUESTS) {
                PendingRequestsScreen(
                    appointments = appointments,
                    profile = profile,
                    onOpenDetail = { id -> navController.navigate(Routes.appointmentDetail(id)) },
                    onApprove = { viewModel.approveRequestToAwaitingDeposit(it) },
                    onConfirmDeposit = { viewModel.confirmDepositReceived(it) },
                    onDecline = { viewModel.declineOrCancelAppointment(it) }
                )
            }

            // Screen 7: Appointment Detail
            composable(
                route = Routes.APPOINTMENT_DETAIL,
                arguments = listOf(navArgument("appointmentId") { type = NavType.LongType })
            ) { entry ->
                val apptId = entry.arguments?.getLong("appointmentId") ?: 0L
                val appt by viewModel.observeAppointment(apptId).collectAsStateWithLifecycle(initialValue = null)
                AppointmentDetailScreen(
                    appointment = appt,
                    profile = profile,
                    onBack = { navController.popBackStack() },
                    onOpenClientProfile = { clientId -> navController.navigate(Routes.clientDetail(clientId)) },
                    onApprove = { viewModel.approveRequestToAwaitingDeposit(it) },
                    onConfirmDeposit = { viewModel.confirmDepositReceived(it) },
                    onDeclineOrCancel = { viewModel.declineOrCancelAppointment(it) },
                    onMarkCompleted = { a, method, notes -> viewModel.markAppointmentCompleted(a, method, notes) },
                    onMarkNoShow = { viewModel.markAppointmentNoShow(it) },
                    onMarkReminderSent = { viewModel.markReminderSent(it) }
                )
            }

            // Screen 8: Services
            composable(Routes.SERVICES) {
                ServicesScreen(
                    services = services,
                    onBack = { navController.popBackStack() },
                    onSaveService = { viewModel.saveService(it) },
                    onDeleteService = { viewModel.deleteService(it) }
                )
            }

            // Screen 9: Clients List
            composable(Routes.CLIENTS) {
                ClientsListScreen(
                    clients = clients,
                    appointments = appointments,
                    onOpenClientDetail = { clientId -> navController.navigate(Routes.clientDetail(clientId)) },
                    onAddClient = { viewModel.saveClient(it) }
                )
            }

            // Screen 10: Client Technical Profile
            composable(
                route = Routes.CLIENT_DETAIL,
                arguments = listOf(navArgument("clientId") { type = NavType.LongType })
            ) { entry ->
                val clientId = entry.arguments?.getLong("clientId") ?: 0L
                val client by viewModel.observeClient(clientId).collectAsStateWithLifecycle(initialValue = null)
                val history by viewModel.observeClientAppointments(clientId).collectAsStateWithLifecycle(initialValue = emptyList())
                ClientDetailScreen(
                    client = client,
                    clientAppointments = history,
                    onBack = { navController.popBackStack() },
                    onSaveClient = { viewModel.saveClient(it) },
                    onOpenAppointmentDetail = { id -> navController.navigate(Routes.appointmentDetail(id)) }
                )
            }

            // Screen 11: Simple Finance
            composable(Routes.FINANCE) {
                FinanceScreen(
                    appointments = appointments,
                    onOpenAppointmentDetail = { id -> navController.navigate(Routes.appointmentDetail(id)) },
                    onOpenPixSettings = { navController.navigate(Routes.PIX_SETTINGS) }
                )
            }

            // Screen 12: Schedule Settings & Blocks
            composable(Routes.SCHEDULE_SETTINGS) {
                ScheduleSettingsScreen(
                    profile = profile,
                    blockedSlots = blockedSlots,
                    neighborhoodFees = neighborhoodFees,
                    onBack = { navController.popBackStack() },
                    onSaveProfile = { viewModel.saveProfile(it) },
                    onAddBlock = { viewModel.addBlockedSlot(it) },
                    onRemoveBlock = { viewModel.removeBlockedSlot(it) },
                    onAddNeighborhoodFee = { viewModel.addNeighborhoodFee(it) },
                    onDeleteNeighborhoodFee = { viewModel.deleteNeighborhoodFee(it) }
                )
            }

            // Screen 13: Pix Deposit Settings
            composable(Routes.PIX_SETTINGS) {
                PixSettingsScreen(
                    profile = profile,
                    onBack = { navController.popBackStack() },
                    onSaveProfile = { viewModel.saveProfile(it) }
                )
            }

            // Screen 14: Public Artist Bio Page
            composable(Routes.PUBLIC_BIO) {
                PublicBioPageScreen(
                    profile = profile,
                    services = services,
                    onStartBooking = { preselectedServiceId ->
                        viewModel.startNewBookingDraft(preselectedServiceId)
                        navController.navigate(Routes.CLIENT_BOOKING)
                    }
                )
            }

            // Screen 15: Client Booking Flow
            composable(Routes.CLIENT_BOOKING) {
                ClientBookingFlowScreen(
                    draft = bookingDraft,
                    profile = profile,
                    services = services,
                    appointments = appointments,
                    blockedSlots = blockedSlots,
                    neighborhoodFees = neighborhoodFees,
                    onBack = { navController.popBackStack() },
                    onUpdateDraft = { viewModel.updateBookingDraft(it) },
                    onContinueToPix = { navController.navigate(Routes.CLIENT_PIX) }
                )
            }

            // Screen 16: Pix Deposit Payment Screen
            composable(Routes.CLIENT_PIX) {
                PixDepositScreen(
                    draft = bookingDraft,
                    profile = profile,
                    services = services,
                    neighborhoodFees = neighborhoodFees,
                    onBack = { navController.popBackStack() },
                    onSubmitBooking = { depositPaidNow ->
                        viewModel.submitClientBooking(depositPaidNow) { newId ->
                            navController.navigate(Routes.clientConfirmation(newId)) {
                                popUpTo(Routes.PUBLIC_BIO) { inclusive = false }
                            }
                        }
                    }
                )
            }

            // Screen 17: Booking Confirmation Screen
            composable(
                route = Routes.CLIENT_CONFIRMATION,
                arguments = listOf(navArgument("appointmentId") { type = NavType.LongType })
            ) { entry ->
                val apptId = entry.arguments?.getLong("appointmentId") ?: 0L
                val createdAppt by viewModel.observeAppointment(apptId).collectAsStateWithLifecycle(initialValue = null)
                BookingConfirmationScreen(
                    appointment = createdAppt,
                    profile = profile,
                    onBackToPublicPage = {
                        navController.navigate(Routes.PUBLIC_BIO) {
                            popUpTo(Routes.PUBLIC_BIO) { inclusive = true }
                        }
                    },
                    onOpenInArtistDashboard = {
                        navController.navigate(Routes.REQUESTS) {
                            popUpTo(Routes.DASHBOARD) { inclusive = false }
                        }
                    }
                )
            }

            // Screen 18: Plans & Subscription
            composable(Routes.PLANS) {
                PlansScreen(
                    profile = profile,
                    onBack = { navController.popBackStack() },
                    onSelectPlan = { plan, annual ->
                        viewModel.selectPlan(plan, annual)
                    }
                )
            }
        }
    }
}
