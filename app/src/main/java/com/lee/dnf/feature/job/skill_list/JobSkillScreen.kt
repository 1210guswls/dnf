package com.lee.dnf.feature.job.skill_list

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobSkillScreen(
    onNavigateSkillDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: JobSkillViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("스킬 목록") },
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
                items(state.skills) { skill ->
                    ListItem(
                        modifier = Modifier.clickable { onNavigateSkillDetail(skill.skillId) },
                        leadingContent = {
                            AsyncImage(
                                model = skill.getImageUrl(),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )
                        },
                        headlineContent = { Text(skill.name) },
                        supportingContent = { Text("요구 Lv.${skill.requiredLevel} | ${skill.type}") }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
