package com.example.shedula.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.shedula.ui.screens.*
import com.example.shedula.ui.screens.appointments.*
import com.example.shedula.ui.screens.profile.*
import com.example.shedula.ui.screens.doctors.*
import com.example.shedula.ui.screens.support.*
import com.example.shedula.ui.screens.reviews.*
import com.example.shedula.ui.screens.legal.*
import com.example.shedula.ui.screens.engagement.*
import com.example.shedula.ui.screens.login.LoginScreen
import com.example.shedula.ui.screens.login.SplashScreen
import com.example.shedula.viewmodel.*

@Composable
fun SchedulaNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route
) {

    // 🔥 SHARED INSTANCES FOR ENTIRE NAVGRAPH
    val appointmentsViewModel: AppointmentsViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // ── Splash ────────────────────────────────────────────
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashDone = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Login ─────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.SearchDoctor.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Search Doctor ─────────────────────────────────────
        composable(Screen.SearchDoctor.route) {
            SearchDoctorScreen(
                onDoctorClick = { doctorId ->
                    navController.navigate(Screen.DoctorProfile.createRoute(doctorId))
                },
                onNavigate = { route -> safeNavigate(navController, route) },
                currentRoute = Screen.SearchDoctor.route
            )
        }

        // ── Doctor Profile ────────────────────────────────────
        composable(
            route = Screen.DoctorProfile.route,
            arguments = listOf(navArgument("doctorId") { type = NavType.StringType })
        ) { backStack ->
            val doctorId = backStack.arguments?.getString("doctorId") ?: return@composable

            DoctorProfileScreen(
                doctorId = doctorId,
                onBack = { navController.popBackStack() },
                onBookAppointment = {
                    navController.navigate(Screen.Booking.createRoute(it))
                },
                onChat = {
                    navController.navigate(Screen.Chat.createRoute(it))
                }
            )
        }

        composable(
            route = Screen.Booking.route,
            arguments = listOf(
                navArgument("doctorId") { type = NavType.StringType },
                navArgument("rescheduleId") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStack ->
            val doctorId = backStack.arguments?.getString("doctorId") ?: return@composable
            val rescheduleId = backStack.arguments?.getString("rescheduleId")
            val bookingVm: BookingViewModel = viewModel()

            // 🔥 Load rescheduling data if ID exists
            LaunchedEffect(rescheduleId) {
                if (rescheduleId != null) {
                    bookingVm.loadRescheduleData(rescheduleId)
                }
            }

            BookingScreen(
                doctorId = doctorId,
                onBack = { navController.popBackStack() },
                onViewAppointments = {
                    navController.navigate(Screen.MyAppointments.route) {
                        popUpTo(Screen.SearchDoctor.route)
                    }
                },
                onPatientDetails = { mode ->
                    val appointmentId = bookingVm.uiState.value.createdAppointmentId ?: ""
                    if (mode == "reschedule") {
                        // 🔄 Show reschedule confirm screen with new date/time
                        val newDate = bookingVm.uiState.value.selectedDate
                        val newTime = bookingVm.uiState.value.selectedTime
                        navController.navigate(Screen.RescheduleConfirm.createRoute(appointmentId, newDate, newTime))
                    } else {
                        navController.navigate(Screen.PatientDetails.createRoute(appointmentId, mode))
                    }
                },
                vm = bookingVm
            )
        }

        // ── Patient Details ───────────────────────────────────
        composable(
            route = Screen.PatientDetails.route,
            arguments = listOf(
                navArgument("appointmentId") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
            val mode = backStackEntry.arguments?.getString("mode") ?: "new"
            PatientDetailsScreen(
                appointmentId = appointmentId,
                mode = mode,
                onBack = { navController.popBackStack() },
                onComplete = {
                    navController.navigate(Screen.ReviewDetails.createRoute(appointmentId))
                }
            )
        }

        // ── Review Details ────────────────────────────────────
        composable(
            route = Screen.ReviewDetails.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStack ->
            val appointmentId = backStack.arguments?.getString("appointmentId") ?: ""
            ReviewDetailsScreen(
                appointmentId = appointmentId,
                onBack = { navController.popBackStack() },
                onPaymentSuccess = { id ->
                    navController.navigate(Screen.BookingSuccess.createRoute(id)) {
                        popUpTo(Screen.SearchDoctor.route) { inclusive = false }
                    }
                },
                onNavigateToPayment = { id ->
                    navController.navigate(Screen.Payment.createRoute(id))
                }
            )
        }

        // ── Payment Screen ──────────────────────────────────
        composable(
            route = Screen.Payment.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStack ->
            val appointmentId = backStack.arguments?.getString("appointmentId") ?: ""
            com.example.shedula.ui.screens.payment.PaymentScreen(
                appointmentId = appointmentId,
                onBack = { navController.popBackStack() },
                onPaymentSuccess = { id ->
                    navController.navigate(Screen.BookingSuccess.createRoute(id)) {
                        // Clear booking stack entirely
                        popUpTo(Screen.SearchDoctor.route) { inclusive = false }
                    }
                }
            )
        }

        // ── Booking Success ───────────────────────────────────
        composable(
            route = Screen.BookingSuccess.route,
            arguments = listOf(
                navArgument("appointmentId") { type = NavType.StringType },
                navArgument("isReschedule") { 
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStack ->
            val appointmentId = backStack.arguments?.getString("appointmentId") ?: ""
            val isReschedule = backStack.arguments?.getBoolean("isReschedule") ?: false
            BookingSuccessScreen(
                appointmentId = appointmentId,
                isReschedule = isReschedule,
                onViewAppointments = {
                    navController.navigate(Screen.MyAppointments.route) {
                        // Back from Success always goes to SearchDoctor — never re-enters booking
                        popUpTo(Screen.SearchDoctor.route) { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = Screen.AppointmentCancellation.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val appointmentId = backStackEntry.arguments?.getString("appointmentId") ?: ""
            AppointmentCancellationScreen(
                appointmentId = appointmentId,
                onBack = { navController.popBackStack() },
                onConfirm = {
                    navController.popBackStack(Screen.MyAppointments.route, false)
                }
            )
        }

        // ── Reschedule Confirm ────────────────────────────────────
        composable(
            route = Screen.RescheduleConfirm.route,
            arguments = listOf(
                navArgument("appointmentId") { type = NavType.StringType },
                navArgument("newDate") { type = NavType.StringType },
                navArgument("newTime") { type = NavType.StringType }
            )
        ) { backStack ->
            val appointmentId = backStack.arguments?.getString("appointmentId") ?: return@composable
            val newDate = (backStack.arguments?.getString("newDate") ?: "").replace("|","/").replace("_"," ")
            val newTime = (backStack.arguments?.getString("newTime") ?: "").replace("-",":").replace("_"," ")
            RescheduleConfirmScreen(
                appointmentId = appointmentId,
                newDate = newDate,
                newTime = newTime,
                onBack = { navController.popBackStack() },
                onConfirm = {
                    navController.navigate(Screen.BookingSuccess.createRoute(appointmentId, isReschedule = true)) {
                        popUpTo(Screen.SearchDoctor.route) { inclusive = false }
                    }
                }
            )
        }

        // ── My Appointments ───────────────────────────────────
        composable(
            route = "my_appointments?feedbackSuccess={feedbackSuccess}",
            arguments = listOf(
                navArgument("feedbackSuccess") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->

            val feedbackSuccess =
                backStackEntry.arguments?.getBoolean("feedbackSuccess") ?: false

            MyAppointmentsScreen(
                vm = appointmentsViewModel,
                onAppointmentClick = { id ->
                    navController.navigate(Screen.AppointmentDetails.createRoute(id))
                },
                onNavigate = { route -> safeNavigate(navController, route) },
                currentRoute = Screen.MyAppointments.route,
                feedbackSuccess = feedbackSuccess   // 👈 PASS THIS
            )
        }
        // ── Appointment Details ───────────────────────────────
        composable(
            route = Screen.AppointmentDetails.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStack ->

            val appointmentId =
                backStack.arguments?.getString("appointmentId") ?: return@composable

            AppointmentDetailsScreen(
                appointmentId = appointmentId,
                onBack = { navController.popBackStack() },
                onCancel = {
                    appointmentsViewModel.cancelAppointment(appointmentId)
                },
                onReschedule = { doctorId ->
                    navController.navigate(Screen.Booking.createRoute(doctorId, appointmentId))
                },
                onFeedback = { id, _ ->
                    navController.navigate(Screen.Feedback.createRoute(id))
                },
                onChat = { doctorId ->
                    navController.navigate(Screen.Chat.createRoute(doctorId))
                },
                onReEngage = { id ->
                    navController.navigate(Screen.ReEngagement.createRoute(id))
                },
                onNavigate = { route -> safeNavigate(navController, route) }
            )
        }

        // ── Feedback ──────────────────────────────────────────
        composable(
            route = Screen.Feedback.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStack ->
            val appointmentId = backStack.arguments?.getString("appointmentId") ?: ""
            FeedbackScreen(
                appointmentId = appointmentId,
                onBack = { navController.popBackStack() },
                onDone = {
                    navController.navigate(Screen.MyAppointments.route) {
                        popUpTo(Screen.MyAppointments.route) { inclusive = true }
                    }
                },
                vm = appointmentsViewModel
            )
        }

        // ── Rate App ──────────────────────────────────────────
        composable(route = Screen.RateApp.route) {
            RateAppScreen(onBack = { navController.popBackStack() })
        }

        // ── Reminders ─────────────────────────────────────────
        composable(Screen.Reminders.route) {
            RemindersScreen(
                vm = appointmentsViewModel,   // ✅ shared VM
                onAppointmentClick = { id ->
                    navController.navigate(Screen.AppointmentDetails.createRoute(id))
                },
                onNavigate = { route -> safeNavigate(navController, route) },
                currentRoute = Screen.Reminders.route
            )
        }

        // ── Records ───────────────────────────────────────────
        composable(Screen.Records.route) {
            RecordsScreen(
                vm = appointmentsViewModel,   // ✅ shared VM
                onNavigate = { route -> safeNavigate(navController, route) },
                currentRoute = Screen.Records.route
            )
        }

        // ── Other Screens (unchanged) ─────────────────────────
        composable(Screen.Chat.route,
            arguments = listOf(navArgument("doctorId") { type = NavType.StringType })
        ) { backStack ->
            val doctorId = backStack.arguments?.getString("doctorId") ?: return@composable
            ChatScreen(doctorId = doctorId, onBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> safeNavigate(navController, route) },
                vm = profileViewModel
            )
        }

        composable(Screen.PersonalInformation.route) {
            PersonalInformationScreen(
                onBack = { navController.popBackStack() },
                vm = profileViewModel
            )
        }

        composable(Screen.Support.route) {
            SupportScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.FamilyManagement.route) {
            FamilyManagementScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.SavedAddresses.route) {
            SavedAddressScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("privacy_policy") {
            PrivacyPolicyScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable("about_us") {
            AboutUsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("terms_conditions") {
            TermsConditionsScreen(
                onBack = { navController.popBackStack() }
            )
        }

    }
}

private fun safeNavigate(navController: NavHostController, route: String) {
    navController.navigate(route) {
        launchSingleTop = true
        restoreState = true
    }
}