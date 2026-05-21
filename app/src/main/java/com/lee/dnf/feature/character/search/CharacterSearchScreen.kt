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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is CharacterContract.SideEffect.NavigateToDetail -> {
                    onNavigateDetail(effect.serverId, effect.characterId)
                }
            }
        }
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
            Box(modifier = Modifier.weight(1f)) {
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (state.characters.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.characters) { character ->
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
                Text(
                    "최근 검색 이력 (길게 눌러 이동 / 밀어서 삭제)", 
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // 2. 최근 검색 이력 (Reorderable + Swipe to Delete)
            Box(modifier = Modifier.weight(1f)) {
                if (state.recentCharacters.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("검색 이력이 없습니다.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    val lazyListState = rememberLazyListState()
                    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
                        viewModel.dispatch(CharacterContract.Intent.ReorderRecent(from.index, to.index))
                    }

                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = state.recentCharacters,
                            key = { _, char -> char.characterId }
                        ) { index, character ->
                            ReorderableItem(reorderableState, key = character.characterId) { isDragging ->
                                val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp, label = "elevation")
                                
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            viewModel.dispatch(CharacterContract.Intent.DeleteRecent(character.characterId))
                                            true
                                        } else false
                                    }
                                )

                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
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
                                            modifier = Modifier.longPressDraggableHandle()
                                        ) {
                                            CharacterItem(
                                                character = character,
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
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        ),
        leadingContent = {
            if (showHandle) {
                Icon(Icons.Default.Menu, contentDescription = "Drag Handle", modifier = Modifier.padding(end = 8.dp), tint = Color.Gray)
            }
            AsyncImage(
                model = character.getImageUrl(zoom = 1),
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                contentScale = ContentScale.Crop
            )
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
