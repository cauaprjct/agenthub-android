package com.cauaalves.agenthub.presentation.detail

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cauaalves.agenthub.domain.model.Agent
import com.cauaalves.agenthub.domain.model.AgentStatus
import com.cauaalves.agenthub.presentation.home.AgentLog
import com.cauaalves.agenthub.presentation.home.AgentUiState
import com.cauaalves.agenthub.presentation.home.AgentViewModel
import com.cauaalves.agenthub.presentation.theme.AppColors
import com.cauaalves.agenthub.presentation.widgets.StatusBadge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentDetailScreen(
    agentId: String,
    onBackClick: () -> Unit,
    viewModel: AgentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when (val state = uiState) {
                        is AgentUiState.Success -> {
                            val agent = state.agents.find { it.id == agentId }
                            Text(
                                text = agent?.name ?: "Agente",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        else -> Text("Agente")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppColors.Background,
                    titleContentColor = AppColors.Foreground,
                    navigationIconContentColor = AppColors.Foreground,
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
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            is AgentUiState.Success -> {
                val agent = state.agents.find { it.id == agentId }
                if (agent != null) {
                    AgentDetailContent(
                        agent = agent,
                        logs = viewModel.logsForAgent(agentId),
                        onToggle = { viewModel.toggleAgentStatus(agentId) },
                        onRestart = { viewModel.restartAgent(agentId) },
                        modifier = Modifier.padding(padding)
                    )
                } else {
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
                                text = "Agente não encontrado",
                                color = AppColors.Destructive,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentDetailContent(
    agent: Agent,
    logs: List<AgentLog>,
    onToggle: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Card),
                border = BorderStroke(1.dp, AppColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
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
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = when (agent.status) {
                                        AgentStatus.ONLINE -> AppColors.Success
                                        AgentStatus.ERROR -> AppColors.Destructive
                                        AgentStatus.PAUSED -> AppColors.Warning
                                        AgentStatus.OFFLINE -> AppColors.MutedForeground
                                    },
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = agent.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp)
                                )
                                Text(
                                    text = agent.description,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = AppColors.MutedForeground
                                    )
                                )
                            }
                        }
                        StatusBadge(status = agent.status)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionButton(
                            label = if (agent.status == AgentStatus.ONLINE) "Pausar" else "Iniciar",
                            icon = if (agent.status == AgentStatus.ONLINE) Icons.Default.Pause else Icons.Default.PlayArrow,
                            color = AppColors.Primary,
                            onClick = onToggle,
                            modifier = Modifier.weight(1f)
                        )
                        ActionButton(
                            label = "Reiniciar",
                            icon = Icons.Default.Replay,
                            color = AppColors.Info,
                            onClick = onRestart,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Métricas",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.PlayCircleOutline,
                    label = "Execuções",
                    value = "${agent.totalRuns}",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.CheckCircleOutline,
                    label = "Sucesso",
                    value = "${(agent.successRate * 100).format(1)}%",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.ErrorOutline,
                    label = "Falhas",
                    value = "${agent.failedRuns}",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.Schedule,
                    label = "Última Exec.",
                    value = formatDate(agent.lastRun),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Card),
                border = BorderStroke(1.dp, AppColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Tendência de Sucesso",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp)
                    )
                    MiniSparkline(
                        data = generateTrendData(agent.successRate),
                        color = if (agent.successRate >= 0.9) AppColors.Success else if (agent.successRate >= 0.7) AppColors.Warning else AppColors.Destructive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Logs Recentes",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (logs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum log disponível",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AppColors.MutedForeground
                        )
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                LogItem(log = log)
            }
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
        )
    }
}

@Composable
private fun MetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.Primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 20.sp),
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
private fun MiniSparkline(
    data: List<Float>,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val min = data.minOrNull() ?: 0f
    val max = data.maxOrNull() ?: 1f
    val range = (max - min).coerceAtLeast(0.01f)

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val stepX = width / (data.size - 1)

        val points = data.mapIndexed { index, value ->
            androidx.compose.ui.geometry.Offset(
                x = index * stepX,
                y = height - ((value - min) / range * height * 0.8f + height * 0.1f)
            )
        }

        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }

        drawPath(
            path = path,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
        )

        val fillPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(points.first().x, height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0.0f)),
                startY = 0f,
                endY = height
            )
        )

        points.forEach { point ->
            drawCircle(
                color = color,
                radius = 3.dp.toPx(),
                center = point
            )
        }
    }
}

@Composable
private fun LogItem(log: AgentLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Card),
        border = BorderStroke(1.dp, AppColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (log.isSuccess) AppColors.Success.copy(alpha = 0.12f)
                        else AppColors.Destructive.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (log.isSuccess) Icons.Default.CheckCircleOutline else Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = if (log.isSuccess) AppColors.Success else AppColors.Destructive,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = AppColors.Foreground,
                        fontSize = 14.sp
                    )
                )
                Text(
                    text = formatDate(log.timestamp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = AppColors.MutedForeground,
                        fontSize = 11.sp
                    )
                )
            }

            Text(
                text = formatTimeAgo(log.timestamp),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = AppColors.MutedForeground,
                    fontSize = 11.sp
                )
            )
        }
    }
}

private fun generateTrendData(successRate: Double): List<Float> {
    val base = (successRate * 100).toFloat()
    return (0..9).map { i ->
        (base + kotlin.math.sin(i * 0.8f) * 8 + (kotlin.random.Random.nextFloat() * 6 - 3))
            .coerceIn(0f, 100f)
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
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
