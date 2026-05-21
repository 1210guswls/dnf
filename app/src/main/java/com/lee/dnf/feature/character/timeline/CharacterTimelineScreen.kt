package com.lee.dnf.feature.character.timeline

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterTimelineScreen(
    onBack: () -> Unit,
    viewModel: CharacterTimelineViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("캐릭터 타임라인") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading && state.events.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                itemsIndexed(state.events) { index, event ->
                    // 스크롤이 마지막에서 5번째 아이템에 도달하면 다음 데이터 로드
                    if (index >= state.events.size - 5 && state.nextCursor != null && !state.isPaging) {
                        viewModel.dispatch(CharacterTimelineContract.Intent.LoadMore)
                    }

                    ListItem(
                        leadingContent = {
                            event.getImageUrl()?.let { url ->
                                AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(40.dp))
                            } ?: Box(modifier = Modifier.size(40.dp))
                        },
                        headlineContent = { Text(event.name) },
                        supportingContent = {
                            Column {
                                Text(event.detail)
                                Text(event.date, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    )
                    HorizontalDivider()
                }

                if (state.isPaging) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }
}
