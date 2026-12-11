package app.multicopy

import android.content.Context
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** Kleine gemeinsame Oberflächen-Hilfen. */
object Ui {

    /**
     * Ab Android 15 zeichnen Apps randlos. Der Wurzel-View bekommt deshalb Innenabstände für
     * Status-, Navigationsleiste, Kamera-Aussparung und Tastatur.
     */
    fun applySystemBarPadding(root: View) {
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout() or
                        WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    fun phaseText(context: Context, phase: Phase): String = context.getString(
        when (phase) {
            Phase.IDLE -> R.string.phase_idle
            Phase.ANALYZING -> R.string.phase_analyzing
            Phase.COPYING -> R.string.phase_copying
            Phase.FINISHED -> R.string.phase_finished
            Phase.CANCELLED -> R.string.phase_cancelled
            Phase.TIMEOUT -> R.string.phase_timeout
            Phase.ERROR -> R.string.phase_error
        }
    )

    /** „Vergangene Zeit: 01:23 · Restzeit: ca. 02:10“ */
    fun timeLine(context: Context, s: CopyState, now: Long = System.currentTimeMillis()): String {
        if (s.startedAt <= 0L) return ""
        val elapsed = Formats.duration(s.elapsedMs(now))
        if (!s.running) return context.getString(R.string.time_elapsed_only, elapsed)
        val rem = s.remainingMs(now)
        val remText = if (rem == null) context.getString(R.string.time_remaining_unknown)
        else context.getString(R.string.time_remaining_about, Formats.duration(rem))
        return context.getString(R.string.time_line, elapsed, remText)
    }

    /** Fortschrittszeile mit Prozent, Dateien und Datenmenge. */
    fun detailLine(context: Context, s: CopyState): String = when {
        s.running && s.phase == Phase.ANALYZING ->
            context.getString(R.string.progress_scanning, s.scannedFiles)
        s.running -> {
            val base = context.getString(
                R.string.progress_detail,
                s.percent, s.filesDone, s.filesTotal,
                Formats.bytes(s.bytesDone), Formats.bytes(s.bytesTotal)
            )
            if (s.errors > 0) base + " · " + context.getString(R.string.progress_errors, s.errors) else base
        }
        s.finished -> summary(context, s)
        else -> ""
    }

    fun summary(context: Context, s: CopyState): String {
        val duration = Formats.duration(s.elapsedMs())
        return when (s.phase) {
            Phase.FINISHED -> context.getString(
                R.string.summary_done, s.copiedFiles, s.skipped, Formats.bytes(s.copiedBytes), duration, s.errors
            )
            Phase.CANCELLED -> context.getString(R.string.summary_cancelled, s.copiedFiles, duration, s.errors)
            Phase.TIMEOUT -> context.getString(R.string.summary_timeout, s.copiedFiles)
            Phase.ERROR -> context.getString(R.string.summary_error, s.errorMessage)
            else -> ""
        }
    }
}
