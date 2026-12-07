package com.example.pawpal.presentation.screen

import com.example.pawpal.domain.model.Pet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pawpal.presentation.viewmodel.TipsUiState
import com.example.pawpal.presentation.viewmodel.TipsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(
    onBackClick: () -> Unit = {},
    tipsViewModel: TipsViewModel = koinViewModel()
) {

    val state by tipsViewModel.uiState
        .collectAsStateWithLifecycle()

    var selected by rememberSaveable {
        mutableStateOf("All")
    }

    val categories = listOf(
        "All", "Dogs", "Cats", "Rabbits"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pet Care Tips") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = tipsViewModel::loadTips
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh tips"
                        )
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

            Text(
                text = "Small steps for a healthier, happier pet.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories, key = { it }) { category ->
                    FilterChip(
                        selected = selected == category,
                        onClick = { selected = category },
                        label = { Text(category) }
                    )
                }
            }

            when (val current = state) {

                TipsUiState.Loading -> {

                    Box(
                        Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                TipsUiState.Empty -> {

                    Box(
                        Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No tips available")
                    }
                }

                is TipsUiState.Error -> {

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            current.message,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(onClick = tipsViewModel::loadTips) {
                            Text("Retry")
                        }
                    }
                }

                is TipsUiState.Success -> {

                    if (current.fromCache) {
                        Surface(
                            color = MaterialTheme
                                .colorScheme.secondaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Showing saved tips offline",
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    val filtered = current.items.filter {
                        selected == "All" ||
                            it.animal.equals(selected, ignoreCase = true)
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No tips for this category")
                        }
                    } else {

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            items(filtered, key = { it.id }) { tip ->

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp)
                                ) {

                                    Column(
                                        Modifier.padding(18.dp)
                                    ) {

                                        Row(
                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {

                                            Icon(
                                                Icons.Default.Pets,
                                                contentDescription = null,
                                                tint = MaterialTheme
                                                    .colorScheme.primary
                                            )

                                            Spacer(Modifier.width(8.dp))

                                            Text(
                                                tip.category + " / " + tip.animal,
                                                style = MaterialTheme
                                                    .typography.labelMedium,
                                                color = MaterialTheme
                                                    .colorScheme.primary
                                            )
                                        }

                                        Spacer(Modifier.height(12.dp))

                                        Text(
                                            tip.title,
                                            style = MaterialTheme
                                                .typography.titleLarge
                                        )

                                        Spacer(Modifier.height(8.dp))

                                        Text(
                                            tip.text,
                                            style = MaterialTheme
                                                .typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
