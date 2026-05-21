package com.lee.dnf.feature.character.skill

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterSkillScreen(
    onBack: () -> Unit,
    viewModel: CharacterSkillViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("스킬 스타일") },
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
                state.skillStyle?.let { style ->
                    item {
                        Text("액티브 스킬", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(style.active) { skill ->
                        ListItem(
                            headlineContent = { Text(skill.name) },
                            supportingContent = { Text("Level: ${skill.level} (요구 Lv.${skill.requiredLevel})") }
                        )
                        HorizontalDivider()
                    }

                    item {
                        Text("패시브 스킬", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(style.passive) { skill ->
                        ListItem(
                            headlineContent = { Text(skill.name) },
                            supportingContent = { Text("Level: ${skill.level} (요구 Lv.${skill.requiredLevel})") }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
