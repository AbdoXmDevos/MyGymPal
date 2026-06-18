package com.abdoxm.mygympal.ui.screens.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.ExerciseType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseTypeListScreen(
    onBack: () -> Unit,
    viewModel: ExerciseTypeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var typeToEdit by remember { mutableStateOf<ExerciseType?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Exercise Types") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Type")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is ExerciseTypeUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is ExerciseTypeUiState.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.types) { type ->
                            ExerciseTypeItem(
                                type = type,
                                onEdit = { typeToEdit = type },
                                onDelete = {
                                    viewModel.deleteExerciseType(
                                        typeId = type.id,
                                        onSuccess = {},
                                        onError = { message ->
                                            // Show error snackbar
                                        }
                                    )
                                }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(80.dp)) // To avoid FAB overlap
                        }
                    }

                }
                is ExerciseTypeUiState.Error -> {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditTypeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, bodyParts, iconUrl ->
                viewModel.addExerciseType(name, bodyParts, iconUrl)
                showAddDialog = false
            }
        )
    }

    if (typeToEdit != null) {
        AddEditTypeDialog(
            type = typeToEdit,
            onDismiss = { typeToEdit = null },
            onConfirm = { name, bodyParts, iconUrl ->
                viewModel.updateExerciseType(typeToEdit!!.copy(name = name, bodyParts = bodyParts, iconUrl = iconUrl))
                typeToEdit = null
            }
        )
    }
}

@Composable
fun ExerciseTypeItem(
    type: ExerciseType,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(140.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Image with Fade
            if (type.iconUrl != null) {
                AsyncImage(
                    model = type.iconUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.6f)
                        .offset(x = (-40).dp)
                        .align(Alignment.CenterStart),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.3f)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Content Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = type.name,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    if (type.bodyParts.isNotEmpty()) {
                        Text(
                            text = type.bodyParts.joinToString(", ") { it.displayName },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 4.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier.padding(end = 8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditTypeDialog(
    type: ExerciseType? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, List<BodyPart>, String?) -> Unit
) {
    var name by remember { mutableStateOf(type?.name ?: "") }
    var selectedBodyParts by remember { mutableStateOf(type?.bodyParts?.toSet() ?: emptySet()) }
    var iconUrl by remember { mutableStateOf(type?.iconUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (type == null) "Add Exercise Type" else "Edit Exercise Type") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Targeted Body Parts", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BodyPart.entries.forEach { bodyPart ->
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

                OutlinedTextField(
                    value = iconUrl,
                    onValueChange = { iconUrl = it },
                    label = { Text("Icon URL (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, selectedBodyParts.toList(), iconUrl.ifBlank { null }) },
                enabled = name.isNotBlank() && selectedBodyParts.isNotEmpty()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
