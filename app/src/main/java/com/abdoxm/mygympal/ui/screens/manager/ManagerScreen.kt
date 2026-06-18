package com.abdoxm.mygympal.ui.screens.manager

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.abdoxm.mygympal.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerScreen(
    onNavigateToExerciseTypes: () -> Unit,
    onNavigateToExercises: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manager Hub") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ManagerHubCard(
                    title = "Exercise Types",
                    description = "Manage categories like Dumbbells, Barbell, etc.",
                    icon = Icons.Default.Category,
                    onClick = onNavigateToExerciseTypes
                )
            }
            item {
                ManagerHubCard(
                    title = "Exercises",
                    description = "Manage the list of exercises and their details.",
                    icon = Icons.Default.FitnessCenter,
                    onClick = onNavigateToExercises
                )
            }
        }
    }
}

@Composable
fun ManagerHubCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleLarge)
                Text(text = description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
