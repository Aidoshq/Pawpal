package com.example.pawpal.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pawpal.domain.model.CareTask

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompletedTasksScreen(
    petName: String,
    tasks: List<CareTask>,
    isLoading: Boolean,
    error: String?,
    onBackClick: () -> Unit,
    onRestore: (String) -> Unit,
    onRetry: () -> Unit
) {

    val completed = tasks.filter { it.isCompleted }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Completed Tasks") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                Text(
                    text = "$petName's care history",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme
                        .colorScheme.primaryContainer
                ) {
                    Column(Modifier.padding(24.dp)) {

                        Text(
                            completed.size.toString(),
                            style = MaterialTheme
                                .typography.displayMedium
                        )

                        Text("Completed tasks")
                    }
                }
            }

            if (isLoading) {
                item {
                    LinearProgressIndicator(
                        Modifier.fillMaxWidth()
                    )
                }
            }

            if (error != null) {
                item {
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error
                    )
                    TextButton(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }

            if (completed.isEmpty() &&
                !isLoading && error == null
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Spacer(Modifier.height(16.dp))

                        Text("No completed tasks yet")

                        Text(
                            "Finished tasks will appear here.",
                            style = MaterialTheme
                                .typography.bodySmall
                        )
                    }
                }
            }

            items(completed, key = { it.id }) { task ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Column(Modifier.padding(18.dp)) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Completed",
                                tint = MaterialTheme
                                    .colorScheme.primary
                            )

                            Spacer(Modifier.width(10.dp))

                            Text(
                                task.title,
                                style = MaterialTheme
                                    .typography.titleMedium
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(task.time)

                        if (task.notes.isNotBlank()) {
                            Text(task.notes)
                        }

                        TextButton(
                            onClick = { onRestore(task.id) }
                        ) {
                            Text("Restore task")
                        }
                    }
                }
            }
        }
    }
}
