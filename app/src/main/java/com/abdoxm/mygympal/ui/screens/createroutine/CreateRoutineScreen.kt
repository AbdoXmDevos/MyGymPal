package com.abdoxm.mygympal.ui.screens.createroutine

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abdoxm.mygympal.R
import com.abdoxm.mygympal.data.local.AppDatabase
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Day
import com.abdoxm.mygympal.data.repository.RoutineRepository
import com.abdoxm.mygympal.ui.theme.MyGymPalTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoutineScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = RoutineRepository(database.routineDao(),database.routineHistoryDao())

    val viewModel: CreateRoutineViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CreateRoutineViewModel(repository) as T
            }
        }
    )

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    
    val routineName = viewModel.routineName
    val selectedDay = viewModel.selectedDay
    val replaceDay = viewModel.replaceDay
    val selectedBodyParts = viewModel.selectedBodyParts

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (pagerState.currentPage) {
                            0 -> "Routine Info"
                            1 -> "Select Body Parts"
                            else -> "Summary"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Page Indicator
            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1) / 3f },
                modifier = Modifier.fillMaxWidth(),
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                userScrollEnabled = false // Control navigation via buttons
            ) { page ->
                when (page) {
                    0 -> RoutineInfoPage(
                        name = routineName,
                        onNameChange = { viewModel.onNameChange(it) },
                        selectedDay = selectedDay,
                        replaceDay = replaceDay,
                        onReplaceDayToggle = { viewModel.onReplaceDayToggle(it) },
                        onDayToggle = { viewModel.onDayToggle(it) },
                        onNext = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        }
                    )
                    1 -> BodyPartSelectorPage(
                        selectedParts = selectedBodyParts,
                        onPartToggle = { viewModel.onPartToggle(it) },
                        onNext = {
                            scope.launch { pagerState.animateScrollToPage(2) }
                        }
                    )
                    2 -> RoutineSummaryPage(
                        name = routineName,
                        selectedDay = selectedDay,
                        replaceDay = replaceDay,
                        selectedParts = selectedBodyParts,
                        onFinish = {
                            viewModel.saveRoutine {
                                onBack()
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineInfoPage(
    name: String,
    onNameChange: (String) -> Unit,
    selectedDay: Day?,
    replaceDay: Day?,
    onDayToggle: (Day?) -> Unit,
    onReplaceDayToggle: (Day?) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Name",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text("e.g. Chest Day") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Training Days",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Day.entries.forEach { day ->
                val isSelected = selectedDay == day
                FilterChip(
                    selected = isSelected,
                    onClick = { onDayToggle(day) },
                    label = { Text(if(isSelected) day.displayName else day.displayName.subSequence(0, 3).toString()) },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Replace Days (in case of training day miss)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Day.entries.forEach { day ->
                val isSelected = replaceDay == day
                FilterChip(
                    selected = isSelected,
                    onClick = { onReplaceDayToggle(day) },
                            label = { Text(if(isSelected) day.displayName else day.displayName.subSequence(0, 3).toString()) },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            enabled = name.isNotBlank() && selectedDay != null,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Select Target Muscles", modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
fun BodyPartSelectorPage(
    selectedParts: Set<BodyPart>,
    onPartToggle: (BodyPart) -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Target Muscles",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, bottom = 16.dp)
        )

        // Body Image Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.Black, RoundedCornerShape(16.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            // Layered Image Stacking
            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                // 1. Base Body (Original Image, no tint)
                Image(
                    painter = painterResource(id = R.drawable.body_neutral),
                    contentDescription = "Base Body",
                    modifier = Modifier.fillMaxSize()
                )

                // 2. Stack and animate individual muscle highlights
                BodyPart.entries.forEach { part ->
                    val isSelected = selectedParts.contains(part)
                    val resId = context.resources.getIdentifier(
                        "body_${part.id}",
                        "drawable",
                        context.packageName
                    )

                    if (resId != 0) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(animationSpec = tween(400)) + 
                                    expandIn(expandFrom = Alignment.Center) + 
                                    scaleIn(initialScale = 0.8f),
                            exit = fadeOut(animationSpec = tween(400)) + 
                                   shrinkOut(shrinkTowards = Alignment.Center) + 
                                   scaleOut(targetScale = 0.8f)
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = part.displayName,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (part == BodyPart.BACK) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isSelected,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(105.dp)
                                .offset(x = (-35).dp, y = (-20).dp),
                            enter = fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.8f),
                            exit = fadeOut(animationSpec = tween(400)) + scaleOut(targetScale = 0.8f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.body_back_extra),
                                contentDescription = "Back Extra",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Muscle Selection Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(250.dp)
        ) {
            items(BodyPart.entries) { part ->
                val isSelected = selectedParts.contains(part)
                val backgroundColor by animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                    else MaterialTheme.colorScheme.surface
                )
                val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                   else MaterialTheme.colorScheme.onSurface

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(backgroundColor)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary 
                                    else Color.LightGray.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onPartToggle(part) }
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = contentColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = part.displayName,
                            color = contentColor,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedParts.isNotEmpty()
        ) {
            Text("Next: Review Routine")
        }
    }
}

@Composable
fun RoutineSummaryPage(
    name: String,
    selectedDay: Day?,
    replaceDay: Day?,
    selectedParts: Set<BodyPart>,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            modifier = Modifier.size(80.dp),
            shape = RoundedCornerShape(40.dp),
            color = Color(0xFF4CAF50).copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = Color(0xFF4CAF50)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Summary",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                DetailRow(label = "Name", value = name)
                Spacer(modifier = Modifier.height(16.dp))
                DetailRow(
                    label = "Training Days",
                    value = selectedDay?.displayName ?: "None"
                )
                Spacer(modifier = Modifier.height(16.dp))
                DetailRow(
                    label = "Replace Days",
                    value = replaceDay?.displayName ?: "None"
                )
                Spacer(modifier = Modifier.height(16.dp))
                DetailRow(
                    label = "Muscles", 
                    value = selectedParts.joinToString { it.displayName }
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Create Routine", modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
