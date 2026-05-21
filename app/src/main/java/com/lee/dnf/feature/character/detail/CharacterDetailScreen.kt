package com.lee.dnf.feature.character.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    onBack: () -> Unit,
    onMenuClick: (String) -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.character?.characterName ?: "캐릭터 상세") },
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
            state.character?.let { char ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 03. 기본 정보 영역
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = char.getImageUrl(zoom = 3),
                                contentDescription = null,
                                modifier = Modifier.size(100.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(char.characterName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text("Lv.${char.level} | ${char.serverId.uppercase()}", style = MaterialTheme.typography.bodyMedium)
                                Text("${char.jobName} > ${char.jobGrowName}", style = MaterialTheme.typography.bodyMedium)
                                char.fame?.let {
                                    Text("명성: $it", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                // 던담 정보 표시 (스크래핑 결과)
                                state.dundamInfo?.let { dundam ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("던담 딜: ${dundam.damage}", color = androidx.compose.ui.graphics.Color(0xFFE91E63), fontWeight = FontWeight.ExtraBold)
                                    if (dundam.ranking.isNotEmpty()) {
                                        Text("랭킹: ${dundam.ranking}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 상세 메뉴 섹션
                    Text("상세 정보 더보기", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    val detailMenus = listOf(
                        "능력치 조회" to "character_status",
                        "장착 장비 조회" to "character_equip",
                        "장착 아바타 조회" to "character_avatar",
                        "장착 크리쳐 조회" to "character_creature",
                        "장착 서약 조회" to "character_oath",
                        "안개 융화 조회" to "character_mist",
                        "스킬 스타일 조회" to "character_skill",
                        "버프 강화 조회" to "buff_equip",
                        "타임라인 조회" to "character_timeline"
                    )

                    detailMenus.forEach { (title, route) ->
                        OutlinedButton(
                            onClick = { onMenuClick(route) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(title)
                        }
                    }
                }
            }
        }
    }
}
