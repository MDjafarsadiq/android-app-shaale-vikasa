package com.mindmatrix.shaalevikas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mindmatrix.shaalevikas.data.SchoolRepository
import com.mindmatrix.shaalevikas.model.Need

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedsDashboardScreen(repository: SchoolRepository) {
    var needs by remember { mutableStateOf(repository.getAllNeeds()) }
    val schoolInfo = remember { repository.getSchoolInfo() }
    var overallProgress by remember { mutableStateOf(repository.getOverallProgress()) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editingNeed by remember { mutableStateOf<Need?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var needToDelete by remember { mutableStateOf<Need?>(null) }

    // Show edit dialog
    if (showEditDialog) {
        EditNeedScreen(
            need = editingNeed,
            onSave = { savedNeed ->
                if (editingNeed == null) {
                    repository.addNeed(savedNeed)
                } else {
                    repository.updateNeed(savedNeed)
                }
                needs = repository.getAllNeeds()
                overallProgress = repository.getOverallProgress()
                showEditDialog = false
                editingNeed = null
            },
            onCancel = {
                showEditDialog = false
                editingNeed = null
            }
        )
        return // Return early to show only the edit screen
    }

    // Delete confirmation dialog
    if (showDeleteDialog && needToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Need?") },
            text = { Text("Are you sure you want to delete \"${needToDelete?.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        needToDelete?.let {
                            repository.deleteNeed(it.id)
                            needs = repository.getAllNeeds()
                            overallProgress = repository.getOverallProgress()
                        }
                        showDeleteDialog = false
                        needToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNeed = null
                    showEditDialog = true
                }
            ) {
                Icon(Icons.Default.Add, "Add Need")
            }
        }
    ) { paddingValues ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 80.dp), // Extra bottom padding for FAB
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // School Info Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = schoolInfo?.name ?: "School Name",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = schoolInfo?.location ?: "Location",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Overall Progress
                    Text(
                        text = "Overall Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = overallProgress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${String.format("%.1f", overallProgress)}% of total funds collected",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        
        // Section Header
        item {
            Text(
                text = "Current Needs",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        // Needs List
        items(needs) { need ->
            NeedCard(
                need = need,
                repository = repository,
                onEdit = {
                    editingNeed = need
                    showEditDialog = true
                },
                onDelete = {
                    needToDelete = need
                    showDeleteDialog = true
                }
            )
        }

        // Bottom spacer for better scrolling
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    }
}

@Composable
fun NeedCard(
    need: Need,
    repository: SchoolRepository,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = remember { repository.getProgressPercentage(need) }
    val donors = remember { repository.getDonorsForNeed(need.id) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = when (need.priority) {
                "High" -> MaterialTheme.colorScheme.errorContainer
                "Medium" -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header with title and priority badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = need.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = when (need.priority) {
                        "High" -> MaterialTheme.colorScheme.error
                        "Medium" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = need.priority,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = need.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Cost and Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "₹${String.format("%,.0f", need.amountCollected)} / ₹${String.format("%,.0f", need.costEstimate)}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${String.format("%.0f", progress)}%",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Donors count
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Donors",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${donors.size} donor(s) contributed",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Admin Actions with better visibility
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Edit Button with elevated style
                Button(
                    onClick = onEdit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 4.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Delete Button with elevated style
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        width = 2.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
