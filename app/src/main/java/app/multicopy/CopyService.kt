package app.multicopy

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Vordergrund-Dienst: kopiert weiter, auch wenn die App im Hintergrund ist
 * oder der Bildschirm ausgeschaltet wird – innerhalb der 6-Stunden-Grenze von Android.
 */
class CopyService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val main = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    @Volatile
    private var lastNotifyAt = 0L

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLocale.wrap(base))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                DebugLog.line("Cancel requested (notification or app)")
                CopyBus.requestCancel()
                if (!CopyBus.state.value.running) stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> startJob(intent)
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    /**
     * Android 15+: Ein Vordergrund-Dienst vom Typ „dataSync“ darf höchstens 6 Stunden je 24 Stunden laufen.
     * Wird die Grenze erreicht, endet der Lauf sauber mit Hinweis statt mit einem Absturz.
     */
    override fun onTimeout(startId: Int, fgsType: Int) {
        DebugLog.line("Android foreground time limit reached (type $fgsType) – stopping the copy run")
        CopyBus.markTimedOut()
        main.postDelayed({
            if (CopyBus.state.value.running) {
                DebugLog.line("Run did not stop in time – stopping the service")
                stopForegroundCompat()
                stopSelf()
            }
        }, 4_000L)
    }

    private fun startJob(intent: Intent) {
        if (CopyBus.state.value.running) return

        val sourceUris = intent.getStringArrayListExtra(EXTRA_SOURCE_URIS).orEmpty()
        val sourceIsTree = intent.getBooleanArrayExtra(EXTRA_SOURCE_IS_TREE) ?: BooleanArray(sourceUris.size)
        val sourceNames = intent.getStringArrayListExtra(EXTRA_SOURCE_NAMES).orEmpty()
        val destUris = intent.getStringArrayListExtra(EXTRA_DEST_URIS).orEmpty()
        val destDocUris = intent.getStringArrayListExtra(EXTRA_DEST_DOC_URIS).orEmpty()
        val destNames = intent.getStringArrayListExtra(EXTRA_DEST_NAMES).orEmpty()
        val createSubfolder = intent.getBooleanExtra(EXTRA_CREATE_SUBFOLDER, true)
        val policy = runCatching {
            ConflictPolicy.valueOf(intent.getStringExtra(EXTRA_POLICY) ?: ConflictPolicy.OVERWRITE.name)
        }.getOrDefault(ConflictPolicy.OVERWRITE)

        val sources = sourceUris.mapIndexed { i, u ->
            SourceItem(Uri.parse(u), sourceIsTree.getOrElse(i) { false }, sourceNames.getOrElse(i) { "?" })
        }
        val dests = destUris.mapIndexed { i, u ->
            val tree = Uri.parse(u)
            val doc = destDocUris.getOrNull(i)?.let { Uri.parse(it) } ?: Saf.treeRootDocUri(tree)
            DestItem(tree, doc, destNames.getOrElse(i) { "?" })
        }

        if (sources.isEmpty() || dests.isEmpty()) {
            stopSelf()
            return
        }

        val startedAt = System.currentTimeMillis()
        CopyBus.resetForNewRun()
        CopyBus.set(CopyState(running = true, phase = Phase.ANALYZING, startedAt = startedAt))
        startForegroundCompat(buildProgressNotification(CopyBus.state.value))
        acquireWakeLock()

        // Sekundentakt: vergangene Zeit und Restzeit laufen auch bei großen Einzeldateien weiter.
        scope.launch {
            while (isActive && CopyBus.state.value.running) {
                maybeNotify(force = true)
                delay(1_000L)
            }
        }

        scope.launch {
            try {
                DebugLog.section("Copy run")
                DebugLog.line("Create source folder as subfolder: $createSubfolder")
                DebugLog.line("On name conflict: ${policy.name.lowercase()}")
                DebugLog.section("Sources (${sources.size})")
                sources.forEach { DebugLog.line((if (it.isTree) "[folder] " else "[file]   ") + it.displayName + "  ->  " + it.uri) }
                DebugLog.section("Destinations (${dests.size})")
                dests.forEach { DebugLog.line("[dest]   " + it.displayName + "  ->  " + it.docUri) }

                val persisted = contentResolver.persistedUriPermissions.map { it.uri.toString() }.toSet()
                (sources.map { it.uri } + dests.map { it.treeUri })
                    .filterNot { it.toString() in persisted }
                    .forEach { DebugLog.line("[note] no persisted permission for: $it") }

                DebugLog.section("Scan")
                val engine = CopyEngine(this@CopyService) { transform ->
                    CopyBus.update { st -> st.transform() }
                    maybeNotify(force = false)
                }
                val plan = engine.scan(sources)

                val totalBytes = plan.totalBytes * dests.size
                val totalFiles = plan.fileCount * dests.size
                CopyBus.update {
                    it.copy(
                        phase = Phase.COPYING,
                        filesTotal = totalFiles,
                        bytesTotal = totalBytes,
                        copyStartedAt = System.currentTimeMillis(),
                        logPath = DebugLog.currentFile()?.absolutePath
                    )
                }
                DebugLog.line("Total work: $totalFiles copy operations, ${Formats.bytes(totalBytes)}")

                DebugLog.section("Copy")
                val result = engine.run(plan, dests, createSubfolder, policy)

                val endedAt = System.currentTimeMillis()
                val phase = when {
                    CopyBus.timedOut -> Phase.TIMEOUT
                    result.cancelled -> Phase.CANCELLED
                    else -> Phase.FINISHED
                }
                DebugLog.section("Summary")
                DebugLog.line("Copied:     ${result.copiedFiles} of $totalFiles")
                DebugLog.line("Skipped:    ${result.skipped}")
                DebugLog.line("Errors:     ${result.errors}")
                DebugLog.line("Data:       ${Formats.bytes(result.copiedBytes)}")
                DebugLog.line("Duration:   ${Formats.duration(endedAt - startedAt)}")
                DebugLog.line("Result:     ${phase.name.lowercase()}")

                CopyBus.update {
                    it.copy(
                        running = false,
                        finished = true,
                        phase = phase,
                        errors = result.errors,
                        skipped = result.skipped,
                        filesDone = result.processedFiles,
                        copiedFiles = result.copiedFiles,
                        copiedBytes = result.copiedBytes,
                        endedAt = endedAt,
                        logPath = DebugLog.currentFile()?.absolutePath
                    )
                }
                showFinalNotification(CopyBus.state.value)
            } catch (t: Throwable) {
                DebugLog.error("Unexpected abort", t)
                CopyBus.update {
                    it.copy(
                        running = false,
                        finished = true,
                        phase = Phase.ERROR,
                        errorMessage = t.message ?: t.javaClass.simpleName,
                        endedAt = System.currentTimeMillis(),
                        logPath = DebugLog.currentFile()?.absolutePath
                    )
                }
                showFinalNotification(CopyBus.state.value)
            } finally {
                DebugLog.line("Copy run ended.")
                releaseWakeLock()
                stopForegroundCompat()
                stopSelf()
            }
        }
    }

    // ------------------------------------------------------------ Benachrichtigungen

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val progress = NotificationChannel(
                CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW
            )
            progress.description = getString(R.string.channel_desc)
            progress.setShowBadge(false)
            nm.createNotificationChannel(progress)
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_DONE, getString(R.string.channel_done_name), NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
    }

    private fun contentIntent(): PendingIntent {
        val i = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            this, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelIntent(): PendingIntent {
        val i = Intent(this, CopyService::class.java).setAction(ACTION_CANCEL)
        return PendingIntent.getService(
            this, 1, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildProgressNotification(s: CopyState): Notification {
        val title = Ui.phaseText(this, s.phase)
        val line1 = if (s.phase == Phase.ANALYZING) getString(R.string.progress_scanning, s.scannedFiles)
        else getString(R.string.notif_progress, s.percent, s.filesDone, s.filesTotal)
        val line2 = Ui.timeLine(this, s)
        val big = buildString {
            append(line1)
            if (line2.isNotEmpty()) append('\n').append(line2)
            if (s.currentFile.isNotEmpty()) append('\n').append(s.currentFile)
        }
        val indeterminate = s.phase == Phase.ANALYZING || (s.bytesTotal <= 0L && s.filesTotal <= 0)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name) + " · " + title)
            .setContentText(if (line2.isNotEmpty()) "$line1 · $line2" else line1)
            .setStyle(NotificationCompat.BigTextStyle().bigText(big))
            .setSmallIcon(R.drawable.ic_stat_copy)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(100, s.percent, indeterminate)
            .setContentIntent(contentIntent())
            .addAction(0, getString(R.string.action_cancel), cancelIntent())
            .build()
    }

    private fun maybeNotify(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastNotifyAt < 700L) return
        lastNotifyAt = now
        val s = CopyBus.state.value
        if (!s.running || CopyBus.closing) return
        try {
            NotificationManagerCompat.from(this).notify(NOTIF_ID, buildProgressNotification(s))
        } catch (_: SecurityException) {
        }
    }

    private fun showFinalNotification(s: CopyState) {
        // Beim Beenden der App keine neue Abschlussmeldung mehr anzeigen.
        if (CopyBus.closing) return
        val text = Ui.summary(this, s)
        val warn = s.phase != Phase.FINISHED || s.errors > 0
        val n = NotificationCompat.Builder(this, CHANNEL_DONE)
            .setContentTitle(getString(if (warn) R.string.notif_done_warn else R.string.notif_done))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setSmallIcon(R.drawable.ic_stat_copy)
            .setAutoCancel(true)
            .setContentIntent(contentIntent())
            .build()
        try {
            NotificationManagerCompat.from(this).notify(NOTIF_ID_DONE, n)
        } catch (_: SecurityException) {
        }
    }

    private fun startForegroundCompat(n: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, n)
        }
    }

    @Suppress("DEPRECATION")
    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MultiCopy::copy").apply {
                setReferenceCounted(false)
                acquire(6 * 60 * 60 * 1000L)
            }
        } catch (t: Throwable) {
            DebugLog.error("Wake lock not available", t)
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Throwable) {
        }
        wakeLock = null
    }

    override fun onDestroy() {
        releaseWakeLock()
        main.removeCallbacksAndMessages(null)
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "app.multicopy.START"
        const val ACTION_CANCEL = "app.multicopy.CANCEL"

        const val EXTRA_SOURCE_URIS = "source_uris"
        const val EXTRA_SOURCE_IS_TREE = "source_is_tree"
        const val EXTRA_SOURCE_NAMES = "source_names"
        const val EXTRA_DEST_URIS = "dest_uris"
        const val EXTRA_DEST_DOC_URIS = "dest_doc_uris"
        const val EXTRA_DEST_NAMES = "dest_names"
        const val EXTRA_CREATE_SUBFOLDER = "create_subfolder"
        const val EXTRA_POLICY = "policy"

        private const val CHANNEL_ID = "copy_progress"
        private const val CHANNEL_DONE = "copy_done"
        private const val NOTIF_ID = 4711
        private const val NOTIF_ID_DONE = 4712
    }
}
