import androidx.compose.material.MaterialTheme
import androidx.compose.material.lightColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.graphics.Color
import database.DatabaseHelper
import model.Administrator
import model.CommunityEvent
import model.EventStatus
import model.Reservation
import model.ReservationStatus
import model.Student
import repository.AdministratorRepository
import repository.EventRepository
import repository.ReservationRepository
import repository.StudentRepository
import service.AdminEventService
import service.AnalyticsService
import service.AuthService
import service.EventService
import service.ReservationService
import service.StudentService
import ui.AdminAnalyticsScreen
import ui.AdminEventsScreen
import ui.AdminPortalScreen
import ui.CampusBackground
import ui.CampusBlue
import ui.CampusNavy
import ui.CampusText
import ui.EventFormScreen
import ui.EventListScreen
import ui.InitialAdminSetupScreen
import ui.LoginScreen
import ui.RegisterScreen
import ui.ReservationListScreen
import ui.StudentPortalScreen
import java.util.UUID

fun main() {
    val dbHelper = DatabaseHelper()
    dbHelper.createTables()

    val studentRepository = StudentRepository(dbHelper)
    val administratorRepository = AdministratorRepository(dbHelper)
    // Local coursework demo account, persisted in SQLite on first launch.
    if (administratorRepository.findAdminByUsername("admin1") == null) {
        administratorRepository.addAdministrator(
            Administrator(username = "admin1", password = "adminpass", roleLevel = "Administrator")
        )
    }
    val eventRepository = EventRepository(dbHelper)
    val reservationRepository = ReservationRepository(dbHelper)

    val studentService = StudentService(studentRepository)
    val authService = AuthService(studentRepository, administratorRepository)
    val eventService = EventService(eventRepository)
    val reservationService = ReservationService(reservationRepository, eventRepository)
    val adminEventService = AdminEventService(eventRepository, reservationRepository)
    val analyticsService = AnalyticsService(eventRepository, reservationRepository)
    adminEventService.completePastEvents()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Campus Community Event System",
            state = rememberWindowState()
        ) {
            MaterialTheme(
                colors = lightColors(
                    primary = CampusBlue,
                    primaryVariant = CampusNavy,
                    secondary = CampusNavy,
                    background = CampusBackground,
                    surface = Color.White,
                    onPrimary = Color.White,
                    onSecondary = Color.White,
                    onBackground = CampusText,
                    onSurface = CampusText
                )
            ) {
                var currentScreen by remember { mutableStateOf("LOGIN") }
                var currentStudent by remember { mutableStateOf<Student?>(null) }
                var selectedEvent by remember { mutableStateOf<CommunityEvent?>(null) }
                var dataVersion by remember { mutableStateOf(0) }
                var hasAdministrator by remember {
                    mutableStateOf(administratorRepository.hasAnyAdministrators())
                }

                when (currentScreen) {
                    "LOGIN" -> LoginScreen(
                        onLoginClick = { username, password ->
                            when (val user = authService.login(username.trim(), password)) {
                                is Student -> {
                                    currentStudent = user
                                    currentScreen = "STUDENT_PORTAL"
                                    true
                                }
                                is Administrator -> {
                                    currentStudent = null
                                    currentScreen = "ADMIN_PORTAL"
                                    true
                                }
                                else -> false
                            }
                        },
                        onRegisterClick = { currentScreen = "REGISTER" },
                        showInitialAdminSetup = !hasAdministrator,
                        onInitialAdminSetupClick = { currentScreen = "INITIAL_ADMIN_SETUP" }
                    )

                    "INITIAL_ADMIN_SETUP" -> InitialAdminSetupScreen(
                        onCreateAdmin = { username, password ->
                            if (administratorRepository.hasAnyAdministrators()) {
                                hasAdministrator = true
                                currentScreen = "LOGIN"
                                false
                            } else {
                                val saved = runCatching {
                                    administratorRepository.addAdministrator(
                                        Administrator(username, password, "Administrator")
                                    )
                                }.isSuccess
                                if (saved) {
                                    hasAdministrator = true
                                    currentScreen = "LOGIN"
                                }
                                saved
                            }
                        }
                    )

                    "REGISTER" -> RegisterScreen(
                        onRegisterClick = { studentId, fullName, course, email, username, password ->
                            val registered = studentService.registerNewStudent(
                                Student(studentId, fullName, course, email, username, password)
                            )
                            if (registered) currentScreen = "LOGIN"
                            registered
                        },
                        onBackToLoginClick = { currentScreen = "LOGIN" }
                    )

                    "STUDENT_PORTAL" -> StudentPortalScreen(
                        onViewAllEvents = { currentScreen = "STUDENT_EVENTS" },
                        onSearchEvents = { currentScreen = "STUDENT_EVENTS" },
                        onMakeReservation = { currentScreen = "STUDENT_EVENTS" },
                        onViewMyReservations = { currentScreen = "STUDENT_RESERVATIONS" },
                        onCancelReservation = { currentScreen = "STUDENT_RESERVATIONS" },
                        onLogout = {
                            currentStudent = null
                            currentScreen = "LOGIN"
                        },
                        featuredEvent = eventService.getAllEvents().firstOrNull { it.status == EventStatus.UPCOMING }
                    )

                    "STUDENT_EVENTS" -> {
                        val events = remember(dataVersion) { eventService.getAllEvents() }
                        EventListScreen(
                            events = events,
                            remainingCapacity = { event -> reservationService.remainingCapacity(event.eventId) },
                            onReserve = { event ->
                                val student = currentStudent
                                if (student == null) {
                                    "Please log in again before making a reservation."
                                } else {
                                    val reservation = Reservation(
                                        reservationId = "R-${UUID.randomUUID()}",
                                        student = student,
                                        event = event,
                                        status = ReservationStatus.ACTIVE
                                    )
                                    if (reservationService.createReservation(reservation)) {
                                        dataVersion++
                                        """CAMPUS COMMUNITY
EVENT RESERVATION
Student: ${student.fullName}
Student ID: ${student.studentId}
Event: ${event.title}
Category: ${event.category}
Date: ${event.date}
Time: ${event.time}
Location: ${event.location}
Reservation ID: ${reservation.reservationId}"""
                                    } else {
                                        "This event is full, unavailable, or you already have an active reservation for it."
                                    }
                                }
                            },
                            onBack = { currentScreen = "STUDENT_PORTAL" }
                        )
                    }

                    "STUDENT_RESERVATIONS" -> {
                        val student = currentStudent
                        val reservations = remember(dataVersion, student?.studentId) {
                            if (student == null) emptyList() else reservationService.reservationsForStudent(student.studentId)
                        }
                        ReservationListScreen(
                            reservations = reservations,
                            onCancel = { reservation ->
                                val cancelled = student?.let {
                                    reservationService.cancelStudentReservation(reservation.reservationId, it.studentId)
                                } ?: false
                                if (cancelled) dataVersion++
                                cancelled
                            },
                            onBack = { currentScreen = "STUDENT_PORTAL" }
                        )
                    }

                    "ADMIN_PORTAL" -> AdminPortalScreen(
                        totalEvents = analyticsService.getTotalEvents(),
                        upcomingEvents = analyticsService.getUpcomingEventCount(),
                        completedEvents = analyticsService.getCompletedEventCount(),
                        cancelledEvents = analyticsService.getCancelledEventCount(),
                        onViewAllEvents = { currentScreen = "ADMIN_EVENTS" },
                        onAddNewEvent = {
                            selectedEvent = null
                            currentScreen = "ADMIN_EVENT_FORM"
                        },
                        onModifyEvent = { currentScreen = "ADMIN_EVENTS" },
                        onCancelEvent = { currentScreen = "ADMIN_EVENTS" },
                        onViewAnalytics = { currentScreen = "ADMIN_ANALYTICS" },
                        onLogout = { currentScreen = "LOGIN" }
                    )

                    "ADMIN_EVENTS" -> {
                        val events = remember(dataVersion) { eventService.getAllEvents() }
                        AdminEventsScreen(
                            events = events,
                            reservationCount = { event -> reservationRepository.countActiveReservationsForEvent(event.eventId) },
                            onAdd = {
                                selectedEvent = null
                                currentScreen = "ADMIN_EVENT_FORM"
                            },
                            onEdit = { event ->
                                selectedEvent = event
                                currentScreen = "ADMIN_EVENT_FORM"
                            },
                            onCancel = { event ->
                                val cancelled = adminEventService.cancelEvent(event.eventId)
                                if (cancelled) dataVersion++
                                cancelled
                            },
                            onBack = { currentScreen = "ADMIN_PORTAL" }
                        )
                    }

                    "ADMIN_EVENT_FORM" -> EventFormScreen(
                        event = selectedEvent,
                        onSave = { event ->
                            val saved = if (selectedEvent == null) {
                                adminEventService.addNewEvent(event)
                            } else {
                                adminEventService.modifyEvent(event)
                            }
                            if (saved) {
                                dataVersion++
                                currentScreen = "ADMIN_EVENTS"
                            }
                            saved
                        },
                        onBack = { currentScreen = "ADMIN_EVENTS" }
                    )

                    "ADMIN_ANALYTICS" -> AdminAnalyticsScreen(
                        analytics = remember(dataVersion) { analyticsService.getAnalytics() },
                        onBack = { currentScreen = "ADMIN_PORTAL" }
                    )
                }
            }
        }
    }
}
