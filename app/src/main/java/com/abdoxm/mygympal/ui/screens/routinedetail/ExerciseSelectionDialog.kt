package com.abdoxm.mygympal.ui.screens.routinedetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Exercise
import com.abdoxm.mygympal.ui.screens.manager.ExerciseUiState
import com.abdoxm.mygympal.ui.screens.manager.ExerciseViewModel

@Composable
fun ExerciseSelectionDialog(
    targetMuscles: Set<BodyPart>,
    onDismiss: () -> Unit,
    onExerciseSelected: (Exercise) -> Unit,
    viewModel: ExerciseViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Exercise") },
        text = {
            Box(modifier = Modifier.sizeIn(minHeight = 300.dp, maxHeight = 500.dp)) {
                when (val state = uiState) {
                    is ExerciseUiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is ExerciseUiState.Success -> {
                        val filteredExercises = state.exercises.filter { exercise ->
                            exercise.targetedBodyParts.any { it in targetMuscles }
                        }
                        
                        if (filteredExercises.isEmpty()) {
                            Text(
                                "No exercises found for these muscles.",
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(filteredExercises) { exercise ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onExerciseSelected(exercise) },
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (exercise.imageUrl != null) {
                                                AsyncImage(
                                                    model = exercise.imageUrl,
                                                    contentDescription = null,
                                                    modifier = Modifier
                                                        .size(60.dp)
                                                        .clip(MaterialTheme.shapes.small),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(60.dp)
                                                        .clip(MaterialTheme.shapes.small)
                                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Default.FitnessCenter,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.outline
                                                    )
                                                }
                                            }
                                            
                                            Column(
                                                modifier = Modifier
                                                    .padding(start = 12.dp)
                                                    .weight(1f)
                                            ) {
                                                Text(
                                                    text = exercise.title,
                                                    color = Color.Black,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = exercise.targetedBodyParts.joinToString { it.displayName },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is ExerciseUiState.Error -> {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
