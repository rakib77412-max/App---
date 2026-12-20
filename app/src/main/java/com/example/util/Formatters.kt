package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTk(amount: Double): String {
    return if (amount == amount.toLong().toDouble()) {
        "${amount.toLong()}"
    } else {
        String.format(Locale.US, "%.2f", amount)
    }
}

fun formatIndianNumber(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    nf.maximumFractionDigits = 0
    return nf.format(amount)
}

fun formatTournamentDate(timestamp: Long): String {
    if (timestamp <= 0L) return "TBA"
    return try {
        val sdf = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.US)
        sdf.format(Date(timestamp))
    } catch (_: Exception) {
        "TBA"
    }
}

fun formatRelativeTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val diffSec = (System.currentTimeMillis() - timestamp) / 1000L
    return when {
        diffSec < 60L -> "Just now"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86400L -> "${diffSec / 3600L}h ago"
        diffSec < 604800L -> "${diffSec / 86400L}d ago"
        else -> SimpleDateFormat("dd MMM", Locale.US).format(Date(timestamp))
    }
}

fun formatFullDateTime(timestamp: Long): String {
    if (timestamp <= 0L) return "N/A"
    return try {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(timestamp))
    } catch (_: Exception) {
        "N/A"
    }
}

fun formatTimeRemaining(startTime: Long, nowMs: Long): String {
    if (startTime <= 0L) return "TBA"
    val diff = startTime - nowMs
    if (diff <= 0L) return "Starting Soon"
    val days = diff / 86_400_000L
    val hours = (diff % 86_400_000L) / 3_600_000L
    val minutes = (diff % 3_600_000L) / 60_000L
    val seconds = (diff % 60_000L) / 1_000L
    return buildString {
        if (days > 0) append("${days}d ")
        if (hours > 0 || days > 0) append("${hours}h ")
        append("${minutes}m ${seconds}s")
    }.trim().ifBlank { "Now" }
}
