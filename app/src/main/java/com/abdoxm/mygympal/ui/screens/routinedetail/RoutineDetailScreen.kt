package com.abdoxm.mygympal.ui.screens.routinedetail

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.abdoxm.mygympal.data.model.ExerciseSet
import com.abdoxm.mygympal.data.model.RoutineExercise
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailScreen(
    routineId: String,
    onBack: () -> Unit,
    onStartRoutine: (String) -> Unit,
    viewModel: RoutineDetailViewModel = viewModel()
) {
    val routine by viewModel.routine.collectAsState()
    var showExerciseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(routineId) {
        routineId.toLongOrNull()?.let { viewModel.loadRoutine(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(routine?.name ?: "Routine Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onStartRoutine(routineId) },
                        enabled = routine?.exercises?.isNotEmpty() == true
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start Routine",
                            tint = if (routine?.exercises?.isNotEmpty() == true) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.outline
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showExerciseDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Exercise") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (routine == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val r = routine!!
                if (r.exercises.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.FitnessCenter,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No exercises added yet.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                } else {
                    val listState = rememberLazyListState()
                    val dragDropState = rememberDragDropState(listState) { fromIndex, toIndex ->
                        viewModel.moveExercise(fromIndex, toIndex)
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .dragContainer(dragDropState),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(r.exercises, key = { _, exercise -> exercise.exerciseId }) { index, exercise ->
                            DraggableItem(dragDropState, index) { isDragging ->
                                val elevation by animateDpAsState(if (isDragging) 8.dp else 2.dp, label = "elevation")
                                RoutineExerciseItem(
                                    exercise = exercise,
                                    elevation = elevation,
                                    onUpdateSets = { sets -> 
                                        viewModel.updateExerciseSets(exercise.exerciseId, sets)
                                    },
                                    onRemove = {
                                        viewModel.removeExerciseFromRoutine(exercise.exerciseId)
                                    }
                                )
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(80.dp)) // Extra space at the bottom
                        }
                    }
                }
            }
        }
    }

    if (showExerciseDialog && routine != null) {
        ExerciseSelectionDialog(
            targetMuscles = routine!!.targetMuscles,
            onDismiss = { showExerciseDialog = false },
            onExerciseSelected = { exercise ->
                viewModel.addExerciseToRoutine(
                    RoutineExercise(
                        exerciseId = exercise.id,
                        exerciseTitle = exercise.title,
                        exerciseImageUrl = exercise.imageUrl,
                        sets = listOf(ExerciseSet())
                    )
                )
                showExerciseDialog = false
            }
        )
    }
}

@Composable
fun RoutineExerciseItem(
    exercise: RoutineExercise,
    elevation: androidx.compose.ui.unit.Dp = 2.dp,
    onUpdateSets: (List<ExerciseSet>) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Reorder,
                    contentDescription = "Reorder",
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    modifier = Modifier.padding(end = 8.dp)
                )

                if (exercise.exerciseImageUrl != null) {
                    AsyncImage(
                        model = exercise.exerciseImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.exerciseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            
            exercise.sets.forEachIndexed { index, set ->
                ExerciseSetRow(
                    index = index,
                    set = set,
                    onUpdateSet = { updatedSet ->
                        val updatedSets = exercise.sets.toMutableList()
                        updatedSets[index] = updatedSet
                        onUpdateSets(updatedSets)
                    },
                    onRemoveSet = {
                        val updatedSets = exercise.sets.toMutableList()
                        updatedSets.removeAt(index)
                        onUpdateSets(updatedSets)
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TextButton(
                onClick = {
                    val updatedSets = exercise.sets + ExerciseSet()
                    onUpdateSets(updatedSets)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Set")
            }
        }
    }
}

@Composable
fun rememberDragDropState(
    lazyListState: androidx.compose.foundation.lazy.LazyListState,
    onMove: (Int, Int) -> Unit
): DragDropState {
    val scope = rememberCoroutineScope()
    val state = remember(lazyListState) {
        DragDropState(
            lazyListState = lazyListState,
            onMove = onMove,
            scope = scope
        )
    }
    return state
}

class DragDropState(
    val lazyListState: androidx.compose.foundation.lazy.LazyListState,
    private val onMove: (Int, Int) -> Unit,
    private val scope: kotlinx.coroutines.CoroutineScope
) {
    var draggedDistance by mutableFloatStateOf(0f)
    var draggingItemIndex by mutableStateOf<Int?>(null)
    private var initialOffsets: Pair<Int, Int>? = null
    private var scrollJob: Job? = null

    val draggingItemOffset: Float?
        get() = draggingItemIndex?.let { itemIndex ->
            val offset = lazyListState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == itemIndex }
                ?.offset ?: 0
            draggedDistance + (initialOffsets?.first ?: 0) - offset
        }

    fun onDragStart(offset: androidx.compose.ui.geometry.Offset) {
        lazyListState.layoutInfo.visibleItemsInfo
            .firstOrNull { item ->
                offset.y.toInt() in item.offset..(item.offset + item.size)
            }?.also {
                draggingItemIndex = it.index
                initialOffsets = it.offset to it.size
            }
    }

    fun onDragInterrupted() {
        draggingItemIndex = null
        draggedDistance = 0f
        initialOffsets = null
        scrollJob?.cancel()
    }

    fun onDrag(offset: androidx.compose.ui.geometry.Offset) {
        draggedDistance += offset.y

        val draggingItem = draggingItemIndex?.let { index ->
            lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
        } ?: return

        val startOffset = draggingItem.offset + draggedDistance
        val middleOffset = startOffset + draggingItem.size / 2f

        val targetItem = lazyListState.layoutInfo.visibleItemsInfo.find { item ->
            middleOffset.toInt() in item.offset..item.offset + item.size &&
                    draggingItem.index != item.index
        }

        if (targetItem != null) {
            onMove(draggingItem.index, targetItem.index)
            draggingItemIndex = targetItem.index
        }

        handleScroll(middleOffset)
    }

    private fun handleScroll(middleOffset: Float) {
        val containerHeight = lazyListState.layoutInfo.viewportSize.height
        val scrollThreshold = containerHeight * 0.1f

        val scrollSpeed = when {
            middleOffset < scrollThreshold -> -(scrollThreshold - middleOffset) / scrollThreshold
            middleOffset > containerHeight - scrollThreshold -> (middleOffset - (containerHeight - scrollThreshold)) / scrollThreshold
            else -> 0f
        }

        if (scrollSpeed != 0f) {
            if (scrollJob?.isActive != true) {
                scrollJob = scope.launch {
                    while (true) {
                        lazyListState.scrollBy(scrollSpeed * 20f)
                        kotlinx.coroutines.delay(10)
                    }
                }
            }
        } else {
            scrollJob?.cancel()
        }
    }
}

fun Modifier.dragContainer(dragDropState: DragDropState): Modifier {
    return pointerInput(dragDropState) {
        detectDragGesturesAfterLongPress(
            onDrag = { change, offset ->
                change.consume()
                dragDropState.onDrag(offset)
            },
            onDragStart = { offset -> dragDropState.onDragStart(offset) },
            onDragEnd = { dragDropState.onDragInterrupted() },
            onDragCancel = { dragDropState.onDragInterrupted() }
        )
    }
}

@Composable
fun DraggableItem(
    dragDropState: DragDropState,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable (isDragging: Boolean) -> Unit
) {
    val dragging = index == dragDropState.draggingItemIndex
    val offset by animateDpAsState(
        if (dragging) dragDropState.draggingItemOffset?.let { it / 2.72f }?.dp ?: 0.dp else 0.dp,
        label = "offset"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = offset.toPx()
            }
            .zIndex(if (dragging) 1f else 0f)
    ) {
        content(dragging)
    }
}

@Composable
fun ExerciseSetRow(
    index: Int,
    set: ExerciseSet,
    onUpdateSet: (ExerciseSet) -> Unit,
    onRemoveSet: () -> Unit
) {
    var weightText by remember { mutableStateOf(if (set.weight == 0.0) "" else set.weight.toString().removeSuffix(".0")) }
    var repsText by remember { mutableStateOf(if (set.reps == 0) "" else set.reps.toString()) }

    // Sync weightText with set.weight if they diverge numerically
    LaunchedEffect(set.weight) {
        val currentWeight = weightText.toDoubleOrNull() ?: 0.0
        if (currentWeight != set.weight) {
            weightText = if (set.weight == 0.0) "" else set.weight.toString().removeSuffix(".0")
        }
    }

    // Sync repsText with set.reps if they diverge numerically
    LaunchedEffect(set.reps) {
        val currentReps = repsText.toIntOrNull() ?: 0
        if (currentReps != set.reps) {
            repsText = if (set.reps == 0) "" else set.reps.toString()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedTextField(
            value = weightText,
            onValueChange = { value ->
                // Allow empty, numeric, or decimal point (if not already present)
                if (value.isEmpty() || value.matches(Regex("""^\d*\.?\d*$"""))) {
                    weightText = value
                    val weight = value.toDoubleOrNull() ?: 0.0
                    onUpdateSet(set.copy(weight = weight))
                }
            },
            label = { Text("Kg") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = repsText,
            onValueChange = { value ->
                // Allow only digits
                if (value.isEmpty() || value.all { it.isDigit() }) {
                    repsText = value
                    val reps = value.toIntOrNull() ?: 0
                    onUpdateSet(set.copy(reps = reps) )
                }
            },
            label = { Text("Reps") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        IconButton(
            onClick = onRemoveSet,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Remove Set",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}
