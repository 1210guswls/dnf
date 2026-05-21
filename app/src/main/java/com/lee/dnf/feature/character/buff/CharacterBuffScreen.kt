package com.lee.dnf.feature.character.buff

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
fun CharacterBuffScreen(
    onBack: () -> Unit,
    viewModel: CharacterBuffViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("버프 스킬 강화") },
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
                // Buff Equipment (12)
                state.buffEquip?.let { buff ->
                    item {
                        Text("장착 장비 [${buff.info.skillName}]", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(buff.equipment) { item ->
                        ListItem(
                            leadingContent = { AsyncImage(model = item.getImageUrl(), contentDescription = null, modifier = Modifier.size(40.dp)) },
                            headlineContent = { Text(item.itemName) },
                            supportingContent = { Text(item.slotName) }
                        )
                        HorizontalDivider()
                    }
                }

                // Buff Avatar (13)
                state.buffAvatar?.let { buff ->
                    item {
                        Text("장착 아바타 [${buff.info.skillName}]", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(buff.avatars) { item ->
                        ListItem(
                            leadingContent = { AsyncImage(model = item.getImageUrl(), contentDescription = null, modifier = Modifier.size(40.dp)) },
                            headlineContent = { Text(item.itemName) },
                            supportingContent = { Text(item.slotName) }
                        )
                        HorizontalDivider()
                    }
                }

                // Buff Creature (14)
                state.buffCreature?.let { buff ->
                    item {
                        Text("장착 크리쳐 [${buff.info.skillName}]", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(buff.creatures) { item ->
                        ListItem(
                            leadingContent = { AsyncImage(model = item.getImageUrl(), contentDescription = null, modifier = Modifier.size(40.dp)) },
                            headlineContent = { Text(item.itemName) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
