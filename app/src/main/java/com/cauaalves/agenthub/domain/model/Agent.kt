package com.cauaalves.agenthub.domain.model

enum class AgentStatus {
    ONLINE, OFFLINE, ERROR, PAUSED
}

data class Agent(
    val id: String,
    val name: String,
    val description: String,
    val status: AgentStatus,
    val totalRuns: Int,
    val successRate: Double,
    val failedRuns: Int,
    val lastRun: Long
)
