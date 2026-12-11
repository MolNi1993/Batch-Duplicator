package app.multicopy

import android.net.Uri

enum class ConflictPolicy { OVERWRITE, SKIP, RENAME }

/** Eine ausgewählte Quelle: entweder ein ganzer Ordner (Tree) oder eine einzelne Datei. */
data class SourceItem(
    val uri: Uri,
    val isTree: Boolean,
    val displayName: String
)

data class DestItem(
    /** Der per SAF freigegebene Baum (trägt die Berechtigung). */
    val treeUri: Uri,
    /** Das konkrete Zielverzeichnis innerhalb dieses Baums. */
    val docUri: Uri,
    val displayName: String
)

/** Phasen eines Kopierlaufs; die Texte dazu stehen in den Sprachressourcen. */
enum class Phase { IDLE, ANALYZING, COPYING, FINISHED, CANCELLED, TIMEOUT, ERROR }

data class CopyState(
    val running: Boolean = false,
    val finished: Boolean = false,
    val phase: Phase = Phase.IDLE,
    val currentFile: String = "",
    val currentDest: String = "",
    /** Während der Analyse gefundene Dateien. */
    val scannedFiles: Int = 0,
    val filesTotal: Int = 0,
    /** Verarbeitete Dateien (kopiert, übersprungen oder fehlgeschlagen). */
    val filesDone: Int = 0,
    /** Tatsächlich kopierte Dateien. */
    val copiedFiles: Int = 0,
    val bytesTotal: Long = 0L,
    val bytesDone: Long = 0L,
    val copiedBytes: Long = 0L,
    val errors: Int = 0,
    val skipped: Int = 0,
    /** Start des gesamten Laufs (Analyse + Kopieren). */
    val startedAt: Long = 0L,
    /** Start der Kopierphase – Grundlage der Restzeit. */
    val copyStartedAt: Long = 0L,
    val endedAt: Long = 0L,
    val errorMessage: String = "",
    val logPath: String? = null
) {
    val percent: Int
        get() = when {
            bytesTotal > 0L -> ((bytesDone * 100L) / bytesTotal).toInt().coerceIn(0, 100)
            filesTotal > 0 -> ((filesDone * 100) / filesTotal).coerceIn(0, 100)
            else -> 0
        }

    /** Vergangene Zeit seit dem Start; nach dem Ende eingefroren. */
    fun elapsedMs(now: Long = System.currentTimeMillis()): Long = when {
        startedAt <= 0L -> 0L
        endedAt > 0L -> (endedAt - startedAt).coerceAtLeast(0L)
        else -> (now - startedAt).coerceAtLeast(0L)
    }

    /** Geschätzte Restzeit in Millisekunden oder null, solange sie nicht seriös schätzbar ist. */
    fun remainingMs(now: Long = System.currentTimeMillis()): Long? {
        if (!running || phase != Phase.COPYING || copyStartedAt <= 0L) return null
        val elapsed = now - copyStartedAt
        return if (bytesTotal > 0L) Eta.remainingMs(bytesDone, bytesTotal, elapsed)
        else Eta.remainingMs(filesDone.toLong(), filesTotal.toLong(), elapsed)
    }
}
