package com.lee.dnf.feature.item.set_detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetItemDetailScreen(
    onBack: () -> Unit,
    onNavigateItemDetail: (String) -> Unit,
    viewModel: SetItemDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.item?.setItemName ?: "세트 상세") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            state.item?.let { setItem ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(setItem.setItemName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider()
                    }

                    item {
                        Text("구성 아이템", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    items(setItem.items) { item ->
                        ListItem(
                            modifier = Modifier.clickable { onNavigateItemDetail(item.itemId) },
                            leadingContent = {
                                AsyncImage(
                                    model = item.getImageUrl(),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp)
                                )
                            },
                            headlineContent = { Text(item.itemName) },
                            supportingContent = { Text("${item.slotName ?: ""} | ${item.itemRarity}") }
                        )
                        HorizontalDivider()
                    }

                    item {
                        Text("세트 효과", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    if (setItem.options.isEmpty()) {
                        item {
                            Text("등록된 세트 효과 설명이 없습니다.", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    items(setItem.options) { option ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                if (!option.explain.isNullOrBlank()) {
                                    Text("장비 효과", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = option.explain,
                                        style = MaterialTheme.typography.bodySmall,
                                        lineHeight = 18.sp
                                    )
                                }
                                
                                if (!option.buffExplain.isNullOrBlank()) {
                                    if (!option.explain.isNullOrBlank()) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                    }
                                    Text("버프 효과", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = option.buffExplain,
                                        style = MaterialTheme.typography.bodySmall,
                                        lineHeight = 18.sp
                                    )
                                }

                                if (option.status.isNotEmpty()) {
                                    if (!option.explain.isNullOrBlank() || !option.buffExplain.isNullOrBlank()) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                    }
                                    Text("수치 효과", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    option.status.forEach { stat ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(stat.name, style = MaterialTheme.typography.bodySmall)
                                            Text(stat.value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            } ?: Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(state.errorMessage ?: "데이터를 불러올 수 없습니다.")
            }
        }
    }
}
