package com.lee.dnf.feature.item.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.lee.dnf.domain.model.Item

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemSearchScreen(
    onNavigateDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ItemSearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("아이템 검색") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.dispatch(ItemSearchContract.Intent.UpdateQuery(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("아이템명 입력") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    viewModel.dispatch(ItemSearchContract.Intent.Search)
                    keyboardController?.hide()
                }),
                trailingIcon = {
                    IconButton(onClick = { 
                        viewModel.dispatch(ItemSearchContract.Intent.Search)
                        keyboardController?.hide()
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )

            if (state.isLoading && state.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(state.items) { index, item ->
                        // 마지막에 가까워지면 더 로드 요청 (API 제약상 UI에서만 트리거)
                        if (index >= state.items.size - 5 && !state.isPaging) {
                            viewModel.dispatch(ItemSearchContract.Intent.LoadMore)
                        }

                        ItemListItem(item, onClick = { onNavigateDetail(item.itemId) })
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun ItemListItem(item: Item, onClick: () -> Unit = {}) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        leadingContent = {
            AsyncImage(
                model = item.getImageUrl(),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
        },
        headlineContent = { Text(item.itemName, fontWeight = FontWeight.Bold) },
        supportingContent = {
            Text("${item.itemRarity} | ${item.itemTypeDetail} | Lv.${item.level}")
        },
        trailingContent = {
            Text(item.itemType, style = MaterialTheme.typography.labelSmall)
        }
    )
}
