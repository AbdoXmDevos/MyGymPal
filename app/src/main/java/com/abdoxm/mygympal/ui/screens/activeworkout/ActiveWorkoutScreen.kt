package com.abdoxm.mygympal.ui.screens.activeworkout

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.abdoxm.mygympal.data.model.RoutineExercise

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    routineId: String,
    onBack: () -> Unit,
    viewModel: ActiveWorkoutViewModel = viewModel()
) {
    val routine by viewModel.routine.collectAsState()
    val completedSets by viewModel.completedSets.collectAsState()
    val workoutTimeSeconds by viewModel.workoutTimeSeconds.collectAsState()
    val restTimeSeconds by viewModel.restTimeSeconds.collectAsState()

    LaunchedEffect(routineId) {
        routineId.toLongOrNull()?.let { viewModel.loadRoutine(it) }
    }

    if (routine == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val exercises = routine!!.exercises
    val totalSets = exercises.sumOf { it.sets.size }
    val doneSets = completedSets.values.sumOf { it.size }
    val progress = if (totalSets > 0) doneSets.toFloat() / totalSets else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(routine!!.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatTime(workoutTimeSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Text(
                        text = "$doneSets / $totalSets sets",
                        modifier = Modifier.padding(end = 16.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(exercises) { exerciseIndex, exercise ->
                        val exerciseCompletedSets = completedSets[exerciseIndex] ?: emptySet()
                        val isAllSetsDone = exerciseCompletedSets.size == exercise.sets.size && exercise.sets.isNotEmpty()
                        
                        ActiveExerciseCard(
                            exercise = exercise,
                            completedSetIndexes = exerciseCompletedSets,
                            isAllSetsDone = isAllSetsDone,
                            onToggleSet = { setIndex -> viewModel.toggleSetCompleted(exerciseIndex, setIndex) },
                            onToggleExercise = { viewModel.toggleExerciseCompleted(exerciseIndex) }
                        )
                    }
                }

                Button(
                    onClick = {
                        viewModel.finishWorkout(onBack)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (progress == 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(if (progress == 1f) "FINISH WORKOUT" else "END SESSION", fontWeight = FontWeight.Bold)
                }
            }

            // Rest Timer Overlay
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = restTimeSeconds > 0,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 8.dp,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("REST: ${restTimeSeconds}s", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            }
                            TextButton(onClick = { viewModel.skipRest() }) {
                                Text("SKIP", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveExerciseCard(
    exercise: RoutineExercise,
    completedSetIndexes: Set<Int>,
    isAllSetsDone: Boolean,
    onToggleSet: (Int) -> Unit,
    onToggleExercise: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAllSetsDone) 
                Color.LightGray
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Image | Title | Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (exercise.exerciseImageUrl != null) {
                    AsyncImage(
                        model = exercise.exerciseImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Text(
                    text = exercise.exerciseTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                // Main Exercise Checkbox
                Checkbox(
                    checked = isAllSetsDone,
                    onCheckedChange = { onToggleExercise() },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                )
            }
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            // Interactive Sets List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                exercise.sets.forEachIndexed { index, set ->
                    val isSetDone = completedSetIndexes.contains(index)
                    
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSet(index) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSetDone) 
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) 
                        else 
                            Color.Transparent,
                        border = if (isSetDone) 
                            null 
                        else 
                            androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSetDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (isSetDone) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                        } else {
                                            Text("${index + 1}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.width(16.dp))
                                
                                Text(
                                    text = "${set.weight}kg x ${set.reps} reps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSetDone) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSetDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Checkbox(
                                checked = isSetDone,
                                onCheckedChange = { onToggleSet(index) },
                                modifier = Modifier.scale(0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatTime(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
