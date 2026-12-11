package app.multicopy

import java.util.Locale

object Formats {
    fun bytes(value: Long, locale: Locale = Locale.getDefault()): String {
        if (value < 1024) return "$value B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        var v = value.toDouble() / 1024.0
        var i = 0
        while (v >= 1024.0 && i < units.size - 1) {
            v /= 1024.0
            i++
        }
        return String.format(locale, "%.1f %s", v, units[i])
    }

    /** 75 000 ms -> "01:15", 3 723 000 ms -> "1:02:03". Ziffern bewusst lateinisch. */
    fun duration(millis: Long): String {
        val totalSec = (millis.coerceAtLeast(0L) + 500L) / 1000L
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.ROOT, "%02d:%02d", m, s)
    }
}
