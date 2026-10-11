package com.nithyan.japacounter.core.utils

import android.content.Context
import android.content.Intent

fun shareApplication(context: Context) {
    val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(
            Intent.EXTRA_TEXT,
            "Track your daily Japa and Malas with peace and mindfulness using the Japa Counter app! 🙏\nDownload now and start your spiritual journey:\n$playStoreUrl"
        )
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Japa Counter via")
    context.startActivity(shareIntent)
}

fun shareTextReport(context: Context, reportTitle: String, reportText: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_SUBJECT, reportTitle)
        putExtra(Intent.EXTRA_TEXT, reportText)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Japa Report via")
    context.startActivity(shareIntent)
}
