package com.nithyan.dailytasks.feature.insights

import com.nithyan.dailytasks.domain.usecase.CompletionStats

enum class InsightsPeriod {
    DAILY,
    WEEKLY,
    MONTHLY
}

data class InsightsUiState(
    val selectedPeriod: InsightsPeriod = InsightsPeriod.DAILY,
    val stats: CompletionStats = CompletionStats(0, 0, 0, 0, 0f),
    val isLoading: Boolean = false
)

sealed interface InsightsUiIntent {
    data class SelectPeriod(val period: InsightsPeriod) : InsightsUiIntent
}
