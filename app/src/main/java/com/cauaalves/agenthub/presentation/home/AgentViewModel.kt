package com.cauaalves.agenthub.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cauaalves.agenthub.domain.model.Agent
import com.cauaalves.agenthub.domain.model.AgentStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AgentUiState {
    data object Loading : AgentUiState()
    data class Success(val agents: List<Agent>, val logs: List<AgentLog>) : AgentUiState()
    data class Error(val message: String) : AgentUiState()
}

data class AgentLog(
    val id: String,
    val agentId: String,
    val message: String,
    val timestamp: Long,
    val isSuccess: Boolean
)

class AgentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<AgentUiState>(AgentUiState.Loading)
    val uiState: StateFlow<AgentUiState> = _uiState

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private var allAgents = listOf<Agent>()
    private var allLogs = listOf<AgentLog>()

    init {
        loadAgents()
    }

    fun loadAgents() {
        viewModelScope.launch {
            _uiState.value = AgentUiState.Loading
            try {
                allAgents = listOf(
                    Agent(
                        id = "1",
                        name = "Web Scraper Bot",
                        description = "Coleta dados de preços de e-commerce",
                        status = AgentStatus.ONLINE,
                        totalRuns = 12453,
                        successRate = 0.98,
                        failedRuns = 249,
                        lastRun = System.currentTimeMillis() - 120000
                    ),
                    Agent(
                        id = "2",
                        name = "Email Automation",
                        description = "Envio automático de newsletters",
                        status = AgentStatus.ONLINE,
                        totalRuns = 8560,
                        successRate = 0.95,
                        failedRuns = 428,
                        lastRun = System.currentTimeMillis() - 300000
                    ),
                    Agent(
                        id = "3",
                        name = "PDF Extractor",
                        description = "Extrai dados de notas fiscais",
                        status = AgentStatus.ERROR,
                        totalRuns = 4320,
                        successRate = 0.72,
                        failedRuns = 1209,
                        lastRun = System.currentTimeMillis() - 900000
                    ),
                    Agent(
                        id = "4",
                        name = "Social Media Poster",
                        description = "Posta conteúdo em redes sociais",
                        status = AgentStatus.PAUSED,
                        totalRuns = 2100,
                        successRate = 0.89,
                        failedRuns = 231,
                        lastRun = System.currentTimeMillis() - 86400000
                    ),
                    Agent(
                        id = "5",
                        name = "Data Sync",
                        description = "Sincroniza banco de dados com CRM",
                        status = AgentStatus.OFFLINE,
                        totalRuns = 670,
                        successRate = 0.92,
                        failedRuns = 54,
                        lastRun = System.currentTimeMillis() - 172800000
                    )
                )

                allLogs = generateMockLogs()
                _uiState.value = AgentUiState.Success(allAgents, allLogs)
            } catch (e: Exception) {
                _uiState.value = AgentUiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        val current = _uiState.value
        if (current is AgentUiState.Success) {
            val filtered = if (query.isBlank()) {
                allAgents
            } else {
                allAgents.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
                }
            }
            _uiState.value = AgentUiState.Success(filtered, allLogs)
        }
    }

    fun toggleAgentStatus(id: String) {
        val current = _uiState.value
        if (current is AgentUiState.Success) {
            allAgents = allAgents.map {
                if (it.id == id) {
                    val newStatus = when (it.status) {
                        AgentStatus.ONLINE -> AgentStatus.PAUSED
                        AgentStatus.PAUSED -> AgentStatus.ONLINE
                        AgentStatus.ERROR -> AgentStatus.ONLINE
                        AgentStatus.OFFLINE -> AgentStatus.ONLINE
                    }
                    it.copy(status = newStatus)
                } else it
            }
            val filtered = filterAgents(allAgents, _searchQuery.value)
            _uiState.value = AgentUiState.Success(filtered, allLogs)
        }
    }

    fun restartAgent(id: String) {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is AgentUiState.Success) {
                allAgents = allAgents.map {
                    if (it.id == id) {
                        it.copy(status = AgentStatus.ONLINE, lastRun = System.currentTimeMillis())
                    } else it
                }
                val filtered = filterAgents(allAgents, _searchQuery.value)
                _uiState.value = AgentUiState.Success(filtered, allLogs)
                delay(500)
            }
        }
    }

    fun logsForAgent(agentId: String): List<AgentLog> {
        return allLogs.filter { it.agentId == agentId }.sortedByDescending { it.timestamp }
    }

    private fun filterAgents(agents: List<Agent>, query: String): List<Agent> {
        return if (query.isBlank()) agents else agents.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
        }
    }

    private fun generateMockLogs(): List<AgentLog> {
        val now = System.currentTimeMillis()
        val logs = mutableListOf<AgentLog>()
        var counter = 1

        allAgents.forEach { agent ->
            val agentLogs = (1..5).map { i ->
                val isSuccess = when (agent.status) {
                    AgentStatus.ERROR -> i > 1
                    AgentStatus.OFFLINE -> false
                    else -> i != 3
                }
                AgentLog(
                    id = "${counter++}",
                    agentId = agent.id,
                    message = if (isSuccess) "Execução #${agent.totalRuns - i + 1} concluída"
                              else "Execução #${agent.totalRuns - i + 1} falhou: ${randomError()}",
                    timestamp = now - i * 300000L,
                    isSuccess = isSuccess
                )
            }
            logs.addAll(agentLogs)
        }
        return logs
    }

    private fun randomError(): String {
        val errors = listOf("timeout", "auth failed", "rate limit", "connection reset", "parse error")
        return errors.random()
    }
}
