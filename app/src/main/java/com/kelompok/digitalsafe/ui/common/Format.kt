package com.kelompok.digitalsafe.ui.common

// "2026-12-01T08:30:15.123+00:00" -> "2026-12-01 08:30"
fun formatDate(raw: String?): String =
    raw?.take(16)?.replace('T', ' ') ?: "-"
