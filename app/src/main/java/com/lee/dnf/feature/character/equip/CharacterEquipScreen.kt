package com.lee.dnf.feature.character.equip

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
fun CharacterEquipScreen(
    onBack: () -> Unit,
    viewModel: CharacterEquipViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("장착 장비") },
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(state.equipment) { item ->
                    ListItem(
                        leadingContent = {
                            AsyncImage(
                                model = item.getImageUrl(),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )
                        },
                        headlineContent = { Text(item.itemName) },
                        supportingContent = { 
                            Text("${item.slotName} | ${item.itemRarity}") 
                        },
                        trailingContent = {
                            if (item.reinforce > 0) Text("+${item.reinforce}")
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
