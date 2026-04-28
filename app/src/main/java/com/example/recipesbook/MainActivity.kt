package com.example.recipesbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipesbook.ui.*
import com.example.recipesbook.ui.theme.RecipesBookTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecipesBookTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val onboardingViewModel: OnboardingViewModel = hiltViewModel()
    val onboardingState by onboardingViewModel.uiState

    val showBars = currentRoute != "onboarding" &&
            (currentRoute == "home" || currentRoute == "explore" || currentRoute == "favorites")

    MainScreen(
        showTopBar = showBars,
        showBottomBar = showBars,
        currentRoute = currentRoute ?: if (onboardingState.isOnboardingCompleted) "home" else "onboarding",
        onNavigate = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (onboardingState.isOnboardingCompleted) "home" else "onboarding",
            enterTransition = {
                val ii = getRouteIndex(initialState.destination.route)
                val ti = getRouteIndex(targetState.destination.route)
                when {
                    ii != -1 && ti != -1 && ti > ii -> slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(280))
                    ii != -1 && ti != -1 && ti < ii -> slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(280))
                    ii != -1 && ti != -1 -> fadeIn(tween(280))
                    else -> slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(280))
                }
            },
            exitTransition = {
                val ii = getRouteIndex(initialState.destination.route)
                val ti = getRouteIndex(targetState.destination.route)
                when {
                    ii != -1 && ti != -1 && ti > ii -> slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(280))
                    ii != -1 && ti != -1 && ti < ii -> slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(280))
                    ii != -1 && ti != -1 -> fadeOut(tween(280))
                    else -> slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(280))
                }
            },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(280)) },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(280)) }
        ) {
            composable("onboarding") {
                OnboardingScreen(onFinished = {
                    onboardingViewModel.completeOnboarding()
                    navController.navigate("home") { popUpTo("onboarding") { inclusive = true } }
                })
            }
            composable("home") {
                HomeScreen(
                    viewModel = hiltViewModel(),
                    onMealClick = { navController.navigate("detail/$it") },
                    contentPadding = innerPadding
                )
            }
            composable("explore") {
                ExploreScreen(
                    viewModel = hiltViewModel(),
                    onMealClick = { navController.navigate("detail/$it") },
                    contentPadding = innerPadding
                )
            }
            composable("favorites") {
                FavoriteScreen(
                    viewModel = hiltViewModel(),
                    onMealClick = { navController.navigate("detail/$it") },
                    contentPadding = innerPadding
                )
            }
            composable(
                route = "detail/{mealId}",
                arguments = listOf(navArgument("mealId") { type = NavType.StringType }),
                enterTransition = {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(350)) +
                            fadeIn(tween(350))
                },
                popExitTransition = {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(350)) +
                            fadeOut(tween(350))
                }
            ) { backStackEntry ->
                DetailScreen(
                    mealId = backStackEntry.arguments?.getString("mealId"),
                    viewModel = hiltViewModel(),
                    onBackClick = { navController.popBackStack() },
                    contentPadding = innerPadding
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    showTopBar: Boolean = true,
    showBottomBar: Boolean = true,
    currentRoute: String = "home",
    onNavigate: (String) -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AnimatedVisibility(visible = showTopBar, enter = fadeIn(), exit = fadeOut()) {
                AppTopBar()
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                AppBottomBar(currentRoute = currentRoute, onNavigate = onNavigate)
            }
        }
    ) { innerPadding ->
        content(innerPadding)
    }
}

@Composable
fun AppTopBar() {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: avatar circle
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Center: title with leaf accent
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = "RecipeBook",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Right: notification bell
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AppBottomBar(currentRoute: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple("home", Icons.Default.Home, "Home"),
        Triple("explore", Icons.Default.Search, "Explore"),
        Triple("favorites", Icons.Default.Favorite, "Saved")
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (route, icon, label) ->
                val selected = currentRoute == route
                BottomNavItem(
                    icon = icon,
                    label = label,
                    selected = selected,
                    onClick = { onNavigate(route) }
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Transparent)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 42.dp else 36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun getRouteIndex(route: String?): Int = when (route?.substringBefore("/")) {
    "home" -> 0; "explore" -> 1; "favorites" -> 2; else -> -1
}