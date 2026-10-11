package com.nithyan.japacounter.core.utils

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.nithyan.japacounter.presentation.statistics.StatisticsUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DatePeriod(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    ALL_TIME("All Time")
}

fun generateJapaReportText(
    uiState: StatisticsUiState,
    selectedMantraId: Long? = null,
    datePeriod: DatePeriod = DatePeriod.ALL_TIME
): String {
    val dateFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    val currentDateStr = dateFormat.format(Date())

    val filteredStats = if (selectedMantraId != null && selectedMantraId != -1L) {
        uiState.mantraStats.filter { it.mantraId == selectedMantraId }
    } else {
        uiState.mantraStats
    }

    val sb = StringBuilder()
    sb.append("🙏 *JAPA COUNTER - PRACTICE REPORT* 🙏\n")
    sb.append("📅 *Date:* $currentDateStr (${datePeriod.label})\n")
    sb.append("------------------------------------------\n\n")

    if (selectedMantraId == null || selectedMantraId == -1L) {
        sb.append("📊 *PRACTICE SUMMARY*\n")
        sb.append("• Total Japa Repetitions: *${uiState.totalRepetitions}*\n")
        sb.append("• Total Malas Completed: *${uiState.totalMalas}*\n")
        sb.append("• Total Sessions Completed: *${uiState.totalSessions}*\n")
        sb.append("• Current Streak: *🔥 ${uiState.currentStreak} Days*\n")
        sb.append("• Longest Streak: *🏆 ${uiState.longestStreak} Days*\n\n")
        sb.append("------------------------------------------\n\n")
    }

    sb.append("📿 *MANTRA PRACTICE BREAKDOWN*\n\n")

    if (filteredStats.isEmpty()) {
        sb.append("No practice recorded for the selected mantra yet.\n")
    } else {
        filteredStats.forEachIndexed { index, stat ->
            sb.append("${index + 1}. *${stat.mantraName}*\n")
            sb.append("   • Repetitions: *${stat.totalRepetitions} Japa*\n")
            sb.append("   • Malas: *${stat.totalMalas} Malas*\n")
            sb.append("   • Sessions: *${stat.sessionCount} Completed*\n\n")
        }
    }

    sb.append("------------------------------------------\n")
    sb.append("✨ _Shared from Japa Counter App - Mindful & Peaceful Practice_")

    return sb.toString()
}

fun shareReportAsWhatsAppMessage(
    context: Context,
    reportText: String
) {
    try {
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, reportText)
        }

        // Try direct WhatsApp package if available, else open system chooser
        try {
            whatsappIntent.setPackage("com.whatsapp")
            context.startActivity(whatsappIntent)
        } catch (_: Exception) {
            val chooser = Intent.createChooser(whatsappIntent, "Share Japa Report via WhatsApp / Messages")
            context.startActivity(chooser)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Could not share report: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
