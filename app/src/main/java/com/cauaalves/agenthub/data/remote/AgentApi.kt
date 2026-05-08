package com.cauaalves.agenthub.data.remote

import com.cauaalves.agenthub.domain.model.Agent
import com.cauaalves.agenthub.domain.model.AgentStatus
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AgentApi {
    @GET("agents")
    suspend fun getAgents(): List<AgentDto>

    @POST("agents/{id}/toggle")
    suspend fun toggleAgent(@Path("id") id: String): AgentDto
}

data class AgentDto(
    val id: String,
    val name: String,
    val description: String,
    val status: String,
    val totalRuns: Int,
    val successRate: Double,
    val failedRuns: Int,
    val lastRun: Long
)

fun AgentDto.toDomain(): Agent = Agent(
    id = id,
    name = name,
    description = description,
    status = when (status.lowercase()) {
        "online" -> AgentStatus.ONLINE
        "error" -> AgentStatus.ERROR
        "paused" -> AgentStatus.PAUSED
        else -> AgentStatus.OFFLINE
    },
    totalRuns = totalRuns,
    successRate = successRate,
    failedRuns = failedRuns,
    lastRun = lastRun
)
