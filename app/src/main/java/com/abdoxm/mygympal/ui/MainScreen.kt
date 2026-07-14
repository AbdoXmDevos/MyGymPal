package com.abdoxm.mygympal.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abdoxm.mygympal.R
import com.abdoxm.mygympal.ui.navigation.NavGraph
import com.abdoxm.mygympal.ui.navigation.Screen
import com.abdoxm.mygympal.ui.theme.MyGymPalTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MainScreen(intent: Intent? = null) {
    val navController = rememberNavController()

    LaunchedEffect(intent) {
        intent?.data?.let { uri ->
            if (uri.scheme == "mygympal" && uri.host == "routine") {
                val routineId = uri.lastPathSegment
                if (routineId != null) {
                    navController.navigate(Screen.RoutineDetail.createRoute(routineId))
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show BottomAppBar on Home, History, Manager, and Settings screens
    val showBottomBar = currentRoute in listOf(Screen.Home.route, Screen.History.route, Screen.Manager.route, Screen.Settings.route)

    Scaffold(
        content = { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Ensure content is aware of the bottom bar padding when shown
                Box(modifier = Modifier.padding(bottom = if (showBottomBar) 80.dp else 0.dp)) {
                    NavGraph(navController = navController)
                }
                
                if (showBottomBar) {
                    CustomBottomNavigation(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                        navController = navController,
                        currentRoute = currentRoute
                    )
                }
            }
        }
    )
}

@Composable
fun CustomBottomNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    currentRoute: String?
) {
    Surface(
        modifier = modifier
            .height(72.dp)
            .fillMaxWidth(),
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.9f),
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // Home Item
            NavItem(
                iconRes = R.drawable.home,
                label = "Home",
                isSelected = currentRoute == Screen.Home.route,
                onClick = {
                    if (currentRoute != Screen.Home.route) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                }
            )

            // History Item
            NavItem(
                iconRes = R.drawable.time,
                label = "History",
                isSelected = currentRoute == Screen.History.route,
                onClick = {
                    if (currentRoute != Screen.History.route) {
                        navController.navigate(Screen.History.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )

            // Manager Item
            NavItem(
                iconRes = R.drawable.hammer,
                label = "Manager",
                isSelected = currentRoute == Screen.Manager.route,
                onClick = {
                    if (currentRoute != Screen.Manager.route) {
                        navController.navigate(Screen.Manager.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )

            // Settings Item
            NavItem(
                iconRes = R.drawable.setting,
                label = "Settings",
                isSelected = currentRoute == Screen.Settings.route,
                onClick = {
                    if (currentRoute != Screen.Settings.route) {
                        navController.navigate(Screen.Settings.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun NavItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isSelected) Color.White.copy(alpha = 0.15f) else Color.Transparent
    val contentColor = if (isSelected) Color.White else Color.Gray

    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            AnimatedVisibility (visible = isSelected) {
                Text(
                    text = label,
                    color = contentColor,
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomBottomNavigationPreview() {
    MyGymPalTheme {
        Box(modifier = Modifier.fillMaxSize().background(Color.LightGray)) {
            CustomBottomNavigation(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                navController = rememberNavController(),
                currentRoute = Screen.Home.route
            )
        }
    }
}
