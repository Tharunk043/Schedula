package com.example.shedula.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.shedula.ui.screens.*
import com.example.shedula.viewmodel.AppointmentsViewModel

@Composable
fun SchedulaNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {

    // 🔥 ONE SHARED INSTANCE FOR ENTIRE NAVGRAPH
    val appointmentsViewModel: AppointmentsViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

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

        // ── Booking ───────────────────────────────────────────
        composable(
            route = Screen.Booking.route,
            arguments = listOf(navArgument("doctorId") { type = NavType.StringType })
        ) { backStack ->
            val doctorId = backStack.arguments?.getString("doctorId") ?: return@composable

            BookingScreen(
                doctorId = doctorId,
                onBack = { navController.popBackStack() },
                onPatientDetails = {
                    navController.navigate(Screen.PatientDetails.createRoute(it))
                }
            )
        }

        // ── Patient Details ───────────────────────────────────
        composable(
            route = Screen.PatientDetails.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) {
            PatientDetailsScreen(
                onBack = { navController.popBackStack() },
                onPaymentDone = {
                    navController.navigate(Screen.MyAppointments.route) {
                        popUpTo(Screen.SearchDoctor.route)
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
                    navController.navigate(Screen.Booking.createRoute(doctorId))
                },
                onFeedback = { id ->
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

        composable(Screen.Feedback.route,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStack ->
            val appointmentId = backStack.arguments?.getString("appointmentId") ?: return@composable
            FeedbackScreen(appointmentId, onBack = { navController.popBackStack() }, onDone = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> safeNavigate(navController, route) }
            )
        }

        composable(Screen.RateApp.route) {
            RateAppScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.PersonalInformation.route) {
            PersonalInformationScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Support.route) {
            SupportScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.FamilyManagement.route) {
            FamilyManagementScreen(onBack = { navController.popBackStack() })
        }

    }
}

private fun safeNavigate(navController: NavHostController, route: String) {
    navController.navigate(route) {
        launchSingleTop = true
        restoreState = true
    }
}