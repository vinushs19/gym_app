package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.auth.signOutUser
import com.example.data.GymRepository
import com.example.model.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.components.EmptyStateCard
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MuscleGrowthScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_WORKOUT = "workout"
const val ROUTE_HISTORY = "history"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_GROWTH = "growth"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopDestinations = listOf(
    NavDestinationItem(ROUTE_DASHBOARD, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestinationItem(ROUTE_WORKOUT, "Workout", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
    NavDestinationItem(ROUTE_HISTORY, "History", Icons.Filled.History, Icons.Outlined.History),
    NavDestinationItem(ROUTE_PROGRESS, "Progress", Icons.AutoMirrored.Filled.ShowChart, Icons.AutoMirrored.Outlined.ShowChart),
    NavDestinationItem(ROUTE_GROWTH, "Growth", Icons.Filled.Analytics, Icons.Outlined.Analytics)
)

@Composable
fun IronPulseApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    AnimatedContent(
        targetState = currentUser?.uid,
        transitionSpec = {
            (fadeIn(tween(320, easing = FastOutSlowInEasing)) +
                scaleIn(initialScale = 0.97f, animationSpec = tween(320, easing = FastOutSlowInEasing))) togetherWith
                fadeOut(tween(220, easing = FastOutSlowInEasing))
        },
        label = "auth_root_transition"
    ) { uid ->
        if (uid == null) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        } else {
            key(uid) {
                AuthenticatedGymShell(
                    currentUserId = uid,
                    userName = currentUser?.displayName
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedGymShell(
    currentUserId: String,
    userName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GymViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GymViewModel(GymRepository(db), currentUserId)
            }
        }
    )

    val workoutsState by viewModel.workoutEntriesState.collectAsStateWithLifecycle()
    val measurementsState by viewModel.measurementsState.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val daySummaries by viewModel.daySummaries.collectAsStateWithLifecycle()
    val growthReport by viewModel.growthReport.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val selectedHistoryDate by viewModel.selectedHistoryDate.collectAsStateWithLifecycle()
    val availableExercises by viewModel.availableExercises.collectAsStateWithLifecycle()
    val selectedExerciseProgress by viewModel.selectedExerciseProgress.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = workoutsState::class,
                        transitionSpec = {
                            fadeIn(tween(240, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(180, easing = FastOutSlowInEasing))
                        },
                        label = "workout_data_state"
                    ) { _ ->
                        when (val wState = workoutsState) {
                            is UiState.Loading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                }
                            }

                            is UiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyStateCard(
                                        icon = Icons.Filled.Analytics,
                                        title = "Unable to load workout data",
                                        subtitle = wState.message
                                    )
                                }
                            }

                            is UiState.Success -> {
                                val entries = wState.data
                                val measurements = (measurementsState as? UiState.Success)?.data.orEmpty()

                                fun routeIndex(route: String?): Int =
                                    TopDestinations.indexOfFirst { it.route == route }.coerceAtLeast(0)

                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_DASHBOARD,
                                    modifier = Modifier.fillMaxSize(),
                                    enterTransition = {
                                        val forward = routeIndex(targetState.destination.route) >=
                                            routeIndex(initialState.destination.route)
                                        slideInHorizontally(
                                            animationSpec = tween(280, easing = FastOutSlowInEasing),
                                            initialOffsetX = { width -> if (forward) width / 5 else -width / 5 }
                                        ) + fadeIn(tween(240))
                                    },
                                    exitTransition = {
                                        val forward = routeIndex(targetState.destination.route) >=
                                            routeIndex(initialState.destination.route)
                                        slideOutHorizontally(
                                            animationSpec = tween(240, easing = FastOutSlowInEasing),
                                            targetOffsetX = { width -> if (forward) -width / 6 else width / 6 }
                                        ) + fadeOut(tween(180))
                                    },
                                    popEnterTransition = {
                                        val forward = routeIndex(targetState.destination.route) >=
                                            routeIndex(initialState.destination.route)
                                        slideInHorizontally(
                                            animationSpec = tween(280, easing = FastOutSlowInEasing),
                                            initialOffsetX = { width -> if (forward) width / 5 else -width / 5 }
                                        ) + fadeIn(tween(240))
                                    },
                                    popExitTransition = {
                                        val forward = routeIndex(targetState.destination.route) >=
                                            routeIndex(initialState.destination.route)
                                        slideOutHorizontally(
                                            animationSpec = tween(240, easing = FastOutSlowInEasing),
                                            targetOffsetX = { width -> if (forward) -width / 6 else width / 6 }
                                        ) + fadeOut(tween(180))
                                    }
                                ) {
                                composable(ROUTE_DASHBOARD) {
                                    DashboardScreen(
                                        userName = userName,
                                        summary = dashboardSummary,
                                        isWideScreen = useRail,
                                        onNavigateToWorkout = { navigateToTab(ROUTE_WORKOUT) },
                                        onNavigateToHistoryDate = { dateKey ->
                                            viewModel.selectHistoryDate(dateKey)
                                            navigateToTab(ROUTE_HISTORY)
                                        },
                                        onEditEntry = { entry ->
                                            viewModel.startEditingEntry(entry)
                                            navigateToTab(ROUTE_WORKOUT)
                                        },
                                        onDeleteEntry = { viewModel.deleteWorkoutEntry(it) },
                                        onSignOut = {
                                            signOutUser(credentialManager, scope)
                                        }
                                    )
                                }

                                composable(ROUTE_WORKOUT) {
                                    WorkoutScreen(
                                        editor = editorState,
                                        allEntries = entries,
                                        onDateChange = viewModel::updateEditorDate,
                                        onMuscleChange = viewModel::updateEditorMuscle,
                                        onExerciseChange = viewModel::updateEditorExercise,
                                        onNotesChange = viewModel::updateEditorNotes,
                                        onAddSet = viewModel::addSetRow,
                                        onRemoveSet = viewModel::removeSetRow,
                                        onWeightChange = viewModel::updateSetWeight,
                                        onRepsChange = viewModel::updateSetReps,
                                        onSave = viewModel::saveCurrentWorkoutEntry,
                                        onCancelEdit = viewModel::cancelEditing,
                                        onEditEntry = viewModel::startEditingEntry,
                                        onDeleteEntry = viewModel::deleteWorkoutEntry
                                    )
                                }

                                composable(ROUTE_HISTORY) {
                                    HistoryScreen(
                                        selectedDateKey = selectedHistoryDate,
                                        daySummaries = daySummaries,
                                        allEntries = entries,
                                        onSelectDate = viewModel::selectHistoryDate,
                                        onEditEntry = { entry ->
                                            viewModel.startEditingEntry(entry)
                                            navigateToTab(ROUTE_WORKOUT)
                                        },
                                        onDeleteEntry = viewModel::deleteWorkoutEntry,
                                        onNavigateToWorkout = { navigateToTab(ROUTE_WORKOUT) }
                                    )
                                }

                                composable(ROUTE_PROGRESS) {
                                    ProgressScreen(
                                        availableExercises = availableExercises,
                                        report = selectedExerciseProgress,
                                        isWideScreen = useRail,
                                        onSelectExercise = viewModel::selectProgressExercise,
                                        onNavigateToWorkout = { navigateToTab(ROUTE_WORKOUT) }
                                    )
                                }

                                    composable(ROUTE_GROWTH) {
                                        MuscleGrowthScreen(
                                            report = growthReport,
                                            measurements = measurements,
                                            onSaveMeasurement = viewModel::saveBodyMeasurement,
                                            onDeleteMeasurement = viewModel::deleteBodyMeasurement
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
}
