package com.lee.dnf.feature.job.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lee.dnf.domain.model.Job

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobScreen(
    onNavigateSkillList: (String, String?) -> Unit,
    onBack: () -> Unit,
    viewModel: JobViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("직업 정보") },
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
                items(state.jobs) { job ->
                    JobExpandableItem(
                        job = job,
                        onJobClick = { onNavigateSkillList(job.jobId, null) },
                        onGrowClick = { growId -> onNavigateSkillList(job.jobId, growId) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun JobExpandableItem(
    job: Job,
    onJobClick: () -> Unit,
    onGrowClick: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        ListItem(
            modifier = Modifier.clickable { expanded = !expanded },
            headlineContent = { Text(job.jobName, fontWeight = FontWeight.Bold) },
            supportingContent = {
                Text(
                    text = "기본 직업 스킬 보기",
                    modifier = Modifier.clickable { onJobClick() },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            trailingContent = {
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }
        )
        
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp, end = 16.dp, bottom = 8.dp)
            ) {
                job.growths.forEach { grow ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clickable { onGrowClick(grow.jobGrowId) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = grow.jobGrowName,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
