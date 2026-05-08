package com.cauaalves.agenthub.presentation.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cauaalves.agenthub.domain.model.AgentStatus
import com.cauaalves.agenthub.presentation.theme.AppColors

@Composable
fun StatusBadge(status: AgentStatus) {
    val (label, color, bgColor) = when (status) {
        AgentStatus.ONLINE -> Triple("Online", AppColors.Success, AppColors.Success.copy(alpha = 0.12f))
        AgentStatus.OFFLINE -> Triple("Offline", AppColors.MutedForeground, AppColors.MutedForeground.copy(alpha = 0.12f))
        AgentStatus.ERROR -> Triple("Erro", AppColors.Destructive, AppColors.Destructive.copy(alpha = 0.12f))
        AgentStatus.PAUSED -> Triple("Pausado", AppColors.Warning, AppColors.Warning.copy(alpha = 0.12f))
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = color, radius = size.minDimension / 2)
        }
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
