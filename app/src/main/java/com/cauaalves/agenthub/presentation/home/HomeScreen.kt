package com.cauaalves.agenthub.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cauaalves.agenthub.domain.model.Agent
import com.cauaalves.agenthub.domain.model.AgentStatus
import com.cauaalves.agenthub.presentation.theme.AppColors
import com.cauaalves.agenthub.presentation.widgets.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAgentClick: (String) -> Unit,
    viewModel: AgentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState is AgentUiState.Loading) {
            viewModel.loadAgents()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AgentHub",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.loadAgents() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Atualizar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppColors.Background,
                    titleContentColor = AppColors.Foreground,
                    actionIconContentColor = AppColors.Foreground
                )
            )
        },
        containerColor = AppColors.Background
    ) { padding ->
        when (val state = uiState) {
            is AgentUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppColors.Primary)
                }
            }
            is AgentUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = AppColors.Destructive,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = state.message,
                            color = AppColors.Destructive,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
            is AgentUiState.Success -> {
                if (state.agents.isEmpty() && searchQuery.isBlank()) {
                    EmptyAgentsState(modifier = Modifier.padding(padding))
                } else {
                    HomeContent(
                        agents = state.agents,
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onAgentClick = onAgentClick,
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyAgentsState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Construction,
                contentDescription = null,
                tint = AppColors.MutedForeground,
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "Nenhum agente encontrado",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = AppColors.Foreground,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = "Adicione um agente para começar a monitorar",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AppColors.MutedForeground
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HomeContent(
    agents: List<Agent>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAgentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val onlineCount = agents.count { it.status == AgentStatus.ONLINE }
    val errorCount = agents.count { it.status == AgentStatus.ERROR }
    val pausedCount = agents.count { it.status == AgentStatus.PAUSED }
    val totalRuns = agents.sumOf { it.totalRuns }

    val sortedAgents = agents.sortedWith(
        compareBy<Agent> {
            when (it.status) {
                AgentStatus.ONLINE -> 0
                AgentStatus.ERROR -> 1
                AgentStatus.PAUSED -> 2
                AgentStatus.OFFLINE -> 3
            }
        }.thenByDescending { it.lastRun }
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = AppColors.Primary.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "Online",
                    value = "$onlineCount",
                    icon = Icons.Default.PlayArrow,
                    iconColor = AppColors.Success,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Com Erro",
                    value = "$errorCount",
                    icon = Icons.Default.ErrorOutline,
                    iconColor = AppColors.Destructive,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Pausados",
                    value = "$pausedCount",
                    icon = Icons.Default.Construction,
                    iconColor = AppColors.Warning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "Execuções",
                    value = formatNumber(totalRuns),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    iconColor = AppColors.Info,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Total Agentes",
                    value = "${agents.size}",
                    icon = Icons.Default.Construction,
                    iconColor = AppColors.Primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar agentes...", color = AppColors.MutedForeground) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = AppColors.MutedForeground
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = searchQuery.isNotBlank(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpar",
                                tint = AppColors.MutedForeground
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.Primary,
                    unfocusedBorderColor = AppColors.Border,
                    focusedTextColor = AppColors.Foreground,
                    unfocusedTextColor = AppColors.Foreground,
                    focusedContainerColor = AppColors.Card,
                    unfocusedContainerColor = AppColors.Card
                )
            )
        }

        if (sortedAgents.isEmpty() && searchQuery.isNotBlank()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum agente encontrado para \"$searchQuery\"",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = AppColors.MutedForeground
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seus Agentes",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "${sortedAgents.size} agentes ativos no momento",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.MutedForeground)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(sortedAgents, key = { it.id }) { agent ->
                AgentCard(
                    agent = agent,
                    onClick = { onAgentClick(agent.id) }
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        border = BorderStroke(1.dp, AppColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 22.sp),
                color = AppColors.Foreground
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = AppColors.MutedForeground,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
private fun AgentCard(
    agent: Agent,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        border = BorderStroke(1.dp, if (agent.status == AgentStatus.ERROR) AppColors.Destructive.copy(alpha = 0.3f) else AppColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                when (agent.status) {
                                    AgentStatus.ONLINE -> AppColors.Success.copy(alpha = 0.12f)
                                    AgentStatus.ERROR -> AppColors.Destructive.copy(alpha = 0.12f)
                                    AgentStatus.PAUSED -> AppColors.Warning.copy(alpha = 0.12f)
                                    AgentStatus.OFFLINE -> AppColors.MutedForeground.copy(alpha = 0.12f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Construction,
                            contentDescription = null,
                            tint = when (agent.status) {
                                AgentStatus.ONLINE -> AppColors.Success
                                AgentStatus.ERROR -> AppColors.Destructive
                                AgentStatus.PAUSED -> AppColors.Warning
                                AgentStatus.OFFLINE -> AppColors.MutedForeground
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = agent.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp)
                        )
                        Text(
                            text = agent.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = AppColors.MutedForeground
                            ),
                            maxLines = 1
                        )
                    }
                }
                StatusBadge(status = agent.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                StatItem(
                    icon = Icons.Outlined.PlayCircleOutline,
                    label = "${agent.totalRuns}",
                    subtitle = "Execuções"
                )
                StatItem(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    label = "${(agent.successRate * 100).toInt()}%",
                    subtitle = "Sucesso"
                )
                StatItem(
                    icon = Icons.Outlined.Schedule,
                    label = formatTimeAgo(agent.lastRun),
                    subtitle = "Última exec."
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    label: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.MutedForeground,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = AppColors.Foreground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = AppColors.MutedForeground
            )
        }
    }
}

private fun formatNumber(num: Int): String {
    return if (num >= 1000) "${(num / 1000.0).format(1)}k" else "$num"
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60000
    val hours = diff / 3600000
    val days = diff / 86400000
    return when {
        minutes < 1 -> "Agora"
        minutes < 60 -> "${minutes}min"
        hours < 24 -> "${hours}h"
        else -> "${days}d"
    }
}

private fun Double.format(digits: Int) = java.lang.String.format("%.${digits}f", this)
