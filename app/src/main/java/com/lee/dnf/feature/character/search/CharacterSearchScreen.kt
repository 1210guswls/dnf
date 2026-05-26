package com.lee.dnf.feature.character.search

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.lee.dnf.domain.model.Character
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CharacterSearchScreen(
    onNavigateDetail: (serverId: String, characterId: String) -> Unit,
    onNavigateDundam: (serverId: String, characterId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: CharacterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current
    val lazyListState = rememberLazyListState()
    var characterToDelete by remember { mutableStateOf<Character?>(null) }

    // 정렬 순서가 바뀔 때마다 리스트 최상단으로 스크롤
    LaunchedEffect(state.sortOrder) {
        lazyListState.scrollToItem(0)
    }

    LaunchedEffect(Unit) {
        viewModel.dispatch(CharacterContract.Intent.LoadInitialData)
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is CharacterContract.SideEffect.NavigateToDetail -> {
                    onNavigateDetail(effect.serverId, effect.characterId)
                }
            }
        }
    }

    if (characterToDelete != null) {
        AlertDialog(
            onDismissRequest = { characterToDelete = null },
            title = { Text("기록 삭제") },
            text = { Text("${characterToDelete?.characterName} 캐릭터를 최근 검색 기록에서 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = {
                    characterToDelete?.let { viewModel.dispatch(CharacterContract.Intent.DeleteRecent(it.characterId)) }
                    characterToDelete = null
                }) { Text("삭제") }
            },
            dismissButton = {
                TextButton(onClick = { characterToDelete = null }) { Text("취소") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("캐릭터 검색") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SearchSection(state, viewModel, keyboardController)

            // 1. 검색 결과
            Box(modifier = Modifier.weight(0.35f)) {
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.characters.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(
                            items = state.characters,
                            key = { it.characterId + "_search" } // 💡 중복 키 쉴드 결합
                        ) { character ->
                            CharacterItem(
                                character = character,
                                onClick = { viewModel.dispatch(CharacterContract.Intent.ClickCharacter(character)) },
                                onDundamClick = { onNavigateDundam(character.serverId, character.characterId) }
                            )
                            HorizontalDivider()
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("검색 결과가 없습니다.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "최근 검색 이력",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { viewModel.dispatch(CharacterContract.Intent.RefreshAllDundam) },
                        enabled = !state.isRefreshingDundam,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        if (state.isRefreshingDundam) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("갱신 중 (${state.refreshProgress}/${state.refreshTotal})", fontSize = 11.sp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("전체 던담 갱신", fontSize = 11.sp)
                        }
                    }
                }
            }

            // 2. 정렬 옵션 (Chip)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterContract.SortOrder.values().forEach { order ->
                    FilterChip(
                        selected = state.sortOrder == order,
                        onClick = { viewModel.dispatch(CharacterContract.Intent.ChangeSortOrder(order)) },
                        label = { Text(order.label, fontSize = 11.sp) },
                        modifier = Modifier.height(28.dp)
                    )
                }
            }

            // 3. 최근 검색 이력
            Box(modifier = Modifier.weight(0.65f)) {
                if (state.recentCharacters.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("검색 이력이 없습니다.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
                        viewModel.dispatch(CharacterContract.Intent.ReorderRecent(from.index, to.index))
                    }

                    // 정렬 순서가 RECENT 일 때만 드래그 앤 드롭이 활성화되도록 분기 가드 장착
                    val isDragEnabled = state.sortOrder == CharacterContract.SortOrder.RECENT

                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = state.recentCharacters,
                            key = { _, char -> char.characterId + "_recent" }
                        ) { index, character ->
                            ReorderableItem(reorderableState, key = character.characterId + "_recent") { isDragging ->
                                val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp, label = "elevation")
                                val isCurrentlyRefreshing = state.currentlyRefreshingId == character.characterId

                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            characterToDelete = character
                                            false // 💡 바로 삭제하지 않고 스와이프를 다시 되돌림 (팝업 확인 후 삭제)
                                        } else false
                                    }
                                )

                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    modifier = Modifier.zIndex(if (isDragging) 1f else 0f),
                                    backgroundContent = {
                                        val color by animateColorAsState(
                                            if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) Color.Red else Color.Transparent,
                                            label = "color"
                                        )
                                        Box(Modifier.fillMaxSize().background(color).padding(horizontal = 20.dp), contentAlignment = Alignment.CenterEnd) {
                                            Icon(Icons.Default.Delete, "Delete", tint = Color.White)
                                        }
                                    },
                                    content = {
                                        Surface(
                                            shadowElevation = elevation,
                                            modifier = if (isDragEnabled) {
                                                Modifier.longPressDraggableHandle()
                                            } else Modifier
                                        ) {
                                            CharacterItem(
                                                character = character,
                                                showRefreshing = isCurrentlyRefreshing,
                                                onClick = { viewModel.dispatch(CharacterContract.Intent.ClickCharacter(character)) },
                                                onDundamClick = { onNavigateDundam(character.serverId, character.characterId) },
                                                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                                            )
                                        }
                                    }
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchSection(
    state: CharacterContract.State,
    viewModel: CharacterViewModel,
    keyboardController: androidx.compose.ui.platform.SoftwareKeyboardController?
) {
    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            Button(onClick = { expanded = true }) {
                Text(state.selectedServer?.serverName ?: "서버 선택")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.servers.forEach { server ->
                    DropdownMenuItem(
                        text = { Text(server.serverName) },
                        onClick = {
                            viewModel.dispatch(CharacterContract.Intent.SelectServer(server))
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.dispatch(CharacterContract.Intent.UpdateSearchQuery(it)) },
            modifier = Modifier.weight(1f),
            placeholder = { Text("캐릭터명") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                viewModel.dispatch(CharacterContract.Intent.Search)
                keyboardController?.hide()
            }),
            trailingIcon = {
                IconButton(onClick = { 
                    viewModel.dispatch(CharacterContract.Intent.Search)
                    keyboardController?.hide()
                }) {
                    Icon(Icons.Default.Search, contentDescription = null)
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CharacterItem(
    character: Character,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onDundamClick: (() -> Unit)? = null,
    showHandle: Boolean = false,
    showRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        ),
        leadingContent = {
            Box(contentAlignment = Alignment.Center) {
                if (showRefreshing) {
                    CircularProgressIndicator(modifier = Modifier.size(56.dp), strokeWidth = 2.dp)
                }
                AsyncImage(
                    model = character.getImageUrl(zoom = 1),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp).alpha(if (showRefreshing) 0.5f else 1f),
                    contentScale = ContentScale.Crop
                )
            }
        },
        headlineContent = {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(character.characterName, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lv.${character.level}", style = MaterialTheme.typography.bodySmall)
            }
        },
        supportingContent = {
            Column {
                Text("${character.jobName} > ${character.jobGrowName}")
                character.fame?.let {
                    Text("명성: $it", color = MaterialTheme.colorScheme.primary)
                }
                // 최근 검색 내역에 저장된 던담 정보 표시
                if (!character.dundamDamage.isNullOrBlank()) {
                    Text(
                        "던담: ${character.dundamDamage}", 
                        color = Color(0xFFE91E63),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End) {
                Text(character.serverId.uppercase(), style = MaterialTheme.typography.labelSmall)
                if (onDundamClick != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onDundamClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("던담", fontSize = 10.sp)
                    }
                }
            }
        }
    )
}
