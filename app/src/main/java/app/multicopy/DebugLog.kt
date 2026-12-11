package app.multicopy

import android.content.Context
import android.os.Build
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Ausführliches Debug-Protokoll als .txt-Datei – eine Datei je App-Nutzung (Sitzung).
 * Geschrieben wird nur, solange [LogPolicy] es erlaubt; Zeilen außerhalb des Zeitfensters entfallen.
 * Die Protokolltexte sind bewusst englisch (einheitlich für alle Oberflächensprachen).
 */
object DebugLog {

    private const val FILE_PREFIX = "DebugLog_"
    private const val KEEP_FILES = 50

    private val lock = Any()
    private val stamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT)
    private val fileStamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT)

    private var app: Context? = null
    private var firstInstall = 0L
    private var file: File? = null
    private var writer: FileWriter? = null
    private var mainClaimed = false

    @Volatile
    var sessionStart = 0L
        private set

    /** Manuell sofort aktiviert – gilt bis zum Beenden der App oder bis zum Ausschalten. */
    @Volatile
    var manual = false
        private set

    /** Nur für Tests: feste Erstinstallationszeit. */
    @Volatile
    var firstInstallOverride: Long? = null

    fun init(context: Context) {
        app = context.applicationContext
        firstInstall = try {
            val pm = context.packageManager
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0).firstInstallTime
        } catch (_: Throwable) {
            0L
        }
    }

    fun firstInstallTime(): Long = firstInstallOverride ?: firstInstall

    fun status(now: Long = System.currentTimeMillis()): LogPolicy.Status {
        val ctx = app ?: return LogPolicy.Status(false, 0L, null)
        val p = Prefs(ctx)
        return LogPolicy.status(now, firstInstallTime(), sessionStart, p.logMinutes, p.logPermanent, manual)
    }

    fun isActive(): Boolean = status().active

    /** Neue Sitzung = neuer App-Start. Schließt die bisherige Datei. */
    fun startSession(reason: String) {
        synchronized(lock) {
            closeLocked()
            sessionStart = System.currentTimeMillis()
            manual = false
            mainClaimed = false
        }
        line("Session started ($reason)")
    }

    /**
     * Vom Hauptbildschirm bei einem frischen Öffnen aufgerufen. Gehört das Öffnen noch zum gerade
     * gestarteten Prozess, bleibt die Sitzung; sonst (App erneut geöffnet) beginnt eine neue.
     */
    fun onMainOpened() {
        val reopen: Boolean
        synchronized(lock) {
            reopen = mainClaimed
            mainClaimed = true
        }
        if (reopen) {
            startSession("app reopened")
            synchronized(lock) { mainClaimed = true }
        }
        line("Main screen opened")
    }

    fun setManual(on: Boolean) {
        if (on) {
            manual = true
            line("Logging manually activated")
        } else {
            line("Logging manually deactivated")
            manual = false
        }
    }

    fun line(text: String) {
        val st = status()
        if (!st.active) return
        synchronized(lock) {
            try {
                if (writer == null) openLocked(st)
                writer?.append(stamp.format(Date()))?.append("  ")?.append(text)?.append('\n')
                writer?.flush()
            } catch (_: Throwable) {
                // Protokollierung darf die App niemals stören.
            }
        }
    }

    fun section(title: String) {
        line("")
        line("──────── $title ────────")
    }

    fun error(text: String, t: Throwable? = null) {
        line("[ERROR] $text")
        if (t != null) {
            val sw = StringWriter()
            t.printStackTrace(PrintWriter(sw))
            line(sw.toString().trim())
        }
    }

    fun currentFile(): File? = synchronized(lock) { file }

    fun close() {
        synchronized(lock) { closeLocked() }
    }

    private fun openLocked(st: LogPolicy.Status) {
        val ctx = app ?: return
        val f = File(dir(ctx), FILE_PREFIX + fileStamp.format(Date()) + ".txt")
        file = f
        val w = FileWriter(f, true)
        writer = w
        val full = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT)
        val reason = when (st.reason) {
            LogPolicy.Reason.FIRST_INSTALL -> "first 24 hours after installation"
            LogPolicy.Reason.AFTER_START -> "first ${Prefs(ctx).logMinutes} minute(s) after app start"
            LogPolicy.Reason.MANUAL -> "manually activated"
            LogPolicy.Reason.PERMANENT -> "permanent logging enabled"
            null -> "-"
        }
        val until = if (st.until == LogPolicy.OPEN_END) "open end" else full.format(Date(st.until))
        w.append(ctx.getString(R.string.app_name)).append(" – debug log\n")
        w.append("Created:      ").append(full.format(Date())).append('\n')
        w.append("App version:  ").append(BuildConfig.VERSION_NAME)
            .append(" (").append(BuildConfig.VERSION_CODE.toString()).append(")\n")
        w.append("Device:       ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
        w.append("Android:      ").append(Build.VERSION.RELEASE)
            .append(" (API ").append(Build.VERSION.SDK_INT.toString()).append(")\n")
        w.append("UI language:  ").append(AppLocale.current(ctx).tag).append('\n')
        w.append("Logging:      ").append(reason).append(", until ").append(until).append('\n')
        w.append('\n')
        w.flush()
        prune(ctx)
    }

    private fun closeLocked() {
        try {
            writer?.flush()
            writer?.close()
        } catch (_: Throwable) {
        }
        writer = null
        file = null
    }

    fun dir(context: Context): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        val d = File(base, "logs")
        if (!d.exists()) d.mkdirs()
        return d
    }

    fun listLogs(context: Context): List<File> =
        dir(context).listFiles { f -> f.isFile && f.name.endsWith(".txt") }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()

    /** Hält die Anzahl der Protokolle in Grenzen. */
    fun prune(context: Context, keep: Int = KEEP_FILES) {
        val files = listLogs(context)
        if (files.size > keep) files.drop(keep).forEach { runCatching { it.delete() } }
    }
}
