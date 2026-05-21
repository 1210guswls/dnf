package com.lee.dnf.feature.auction.sold

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuctionSoldScreen(
    onBack: () -> Unit,
    viewModel: AuctionSoldViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("경매장 시세 검색") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.dispatch(AuctionSoldContract.Intent.UpdateQuery(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("아이템명 입력") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    viewModel.dispatch(AuctionSoldContract.Intent.Search)
                    keyboardController?.hide()
                }),
                trailingIcon = {
                    IconButton(onClick = { 
                        viewModel.dispatch(AuctionSoldContract.Intent.Search)
                        keyboardController?.hide()
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.items) { item ->
                        AuctionSoldItem(item)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun AuctionSoldItem(item: com.lee.dnf.domain.model.AuctionSold) {
    val priceFormat = DecimalFormat("#,###")
    
    ListItem(
        leadingContent = {
            AsyncImage(
                model = item.getImageUrl(),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
        },
        headlineContent = { 
            Text(
                text = if (item.reinforce > 0) "+${item.reinforce} ${item.itemName}" else item.itemName,
                fontWeight = FontWeight.Bold
            )
        },
        supportingContent = {
            Column {
                Text("${item.itemRarity} | 수량: ${item.count}개")
                Text("판매일: ${item.soldDate}", style = MaterialTheme.typography.bodySmall)
            }
        },
        trailingContent = {
            Text(
                text = priceFormat.format(item.price) + " Gold",
                color = Color(0xFFFFA500), // Gold Color
                fontWeight = FontWeight.Bold
            )
        }
    )
}
