package com.abdoxm.mygympal.ui.screens.manager

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Exercise

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExerciseScreen(
    exerciseId: String? = null,
    onBack: () -> Unit,
    viewModel: ExerciseViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val exerciseTypes by viewModel.exerciseTypes.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var typeId by remember { mutableStateOf("") }
    var selectedBodyParts by remember { mutableStateOf(emptySet<BodyPart>()) }

    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState, exerciseId) {
        if (!isLoaded && exerciseId != null && uiState is ExerciseUiState.Success) {
            val exercise = (uiState as ExerciseUiState.Success).exercises.find { it.id == exerciseId }
            if (exercise != null) {
                title = exercise.title
                description = exercise.description
                imageUrl = exercise.imageUrl ?: ""
                typeId = exercise.typeId
                selectedBodyParts = exercise.targetedBodyParts.toSet()
                isLoaded = true
            }
        }
    }

    var typeExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (exerciseId == null) "Add Exercise" else "Edit Exercise") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Image URL") },
                modifier = Modifier.fillMaxWidth()
            )

            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = !typeExpanded }
            ) {
                OutlinedTextField(
                    value = exerciseTypes.find { it.id == typeId }?.name ?: "Select Type",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Exercise Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    exerciseTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.name) },
                            onClick = {
                                typeId = type.id
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            Text(text = "Targeted Body Parts", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BodyPart.values().forEach { bodyPart ->
                    FilterChip(
                        selected = selectedBodyParts.contains(bodyPart),
                        onClick = {
                            selectedBodyParts = if (selectedBodyParts.contains(bodyPart)) {
                                selectedBodyParts - bodyPart
                            } else {
                                selectedBodyParts + bodyPart
                            }
                        },
                        label = { Text(bodyPart.displayName) }
                    )
                }
            }

            Button(
                onClick = {
                    val newExercise = Exercise(
                        id = exerciseId ?: "",
                        title = title,
                        description = description,
                        imageUrl = imageUrl.ifBlank { null },
                        typeId = typeId,
                        targetedBodyParts = selectedBodyParts.toList()
                    )
                    if (exerciseId == null) {
                        viewModel.addExercise(newExercise)
                    } else {
                        viewModel.updateExercise(newExercise)
                    }
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && typeId.isNotBlank() && selectedBodyParts.isNotEmpty()
            ) {
                Text("Save")
            }
        }
    }
}
