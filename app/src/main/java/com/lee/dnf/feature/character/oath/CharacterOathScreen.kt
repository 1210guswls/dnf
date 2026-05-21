package com.lee.dnf.feature.character.oath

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterOathScreen(
    onBack: () -> Unit,
    viewModel: CharacterOathViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("장착 서약") },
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
            val oathData = state.oath
            val error = state.errorMessage
            
            if (error != null) {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("오류 발생: $error", color = MaterialTheme.colorScheme.error)
                }
            } else if (oathData == null || (oathData.oath == null && oathData.decisions.isEmpty())) {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("장착된 서약 정보가 없습니다.")
                        Text("(110레벨 미만이거나 서약을 진행하지 않은 캐릭터일 수 있습니다.)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    oathData.oath?.let { oath ->
                        item {
                            Text("서약 아이템", style = MaterialTheme.typography.titleMedium)
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(model = oath.getImageUrl(), contentDescription = null, modifier = Modifier.size(48.dp))
                                    Column(modifier = Modifier.padding(start = 16.dp)) {
                                        Text(oath.itemName)
                                        Text("포인트: ${oath.oathPoint}")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    if (oathData.decisions.isNotEmpty()) {
                        item {
                            Text("서약 결정 (Crystals)", style = MaterialTheme.typography.titleMedium)
                        }

                        items(oathData.decisions) { decision ->
                            ListItem(
                                leadingContent = { AsyncImage(model = decision.getImageUrl(), contentDescription = null, modifier = Modifier.size(40.dp)) },
                                headlineContent = { Text(decision.itemName) },
                                supportingContent = { Text("슬롯 ${decision.slotNo} | 포인트: ${decision.oathPoint}") }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
