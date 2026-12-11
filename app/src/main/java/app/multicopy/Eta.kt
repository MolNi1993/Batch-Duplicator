package app.multicopy

/** Restzeit-Schätzung aus bisherigem Durchsatz. */
object Eta {
    /** Erst nach dieser Laufzeit wird eine Restzeit angezeigt (vorher zu unruhig). */
    const val MIN_ELAPSED_MS = 1_500L

    /**
     * @param done   bisher erledigte Einheiten (Bytes oder Dateien)
     * @param total  Gesamtzahl der Einheiten
     * @param elapsedMs Laufzeit, in der [done] erledigt wurde
     * @return Restzeit in ms, 0 wenn fertig, null wenn (noch) nicht schätzbar
     */
    fun remainingMs(done: Long, total: Long, elapsedMs: Long): Long? {
        if (total <= 0L) return null
        if (done >= total) return 0L
        if (done <= 0L || elapsedMs < MIN_ELAPSED_MS) return null
        val rate = done.toDouble() / elapsedMs.toDouble()          // Einheiten pro ms
        if (rate <= 0.0) return null
        val rest = (total - done).toDouble() / rate
        return if (rest.isFinite()) rest.toLong().coerceAtLeast(0L) else null
    }
}
