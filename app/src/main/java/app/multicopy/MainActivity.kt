package app.multicopy

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {

    private val sources = ArrayList<SourceItem>()
    private val dests = ArrayList<DestItem>()
    private lateinit var prefs: Prefs

    private lateinit var srcContainer: LinearLayout
    private lateinit var dstContainer: LinearLayout
    private lateinit var tvSrcEmpty: TextView
    private lateinit var tvDstEmpty: TextView
    private lateinit var tvPhase: TextView
    private lateinit var tvDetail: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvCurrent: TextView
    private lateinit var progress: LinearProgressIndicator
    private lateinit var btnStart: MaterialButton
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnReset: MaterialButton
    private lateinit var btnExit: MaterialButton
    private lateinit var bottomBar: View
    private lateinit var swSubfolder: MaterialSwitch
    private lateinit var spConflict: Spinner

    private val main = Handler(Looper.getMainLooper())
    private var exiting = false

    // ------------------------------------------------------------ Auswahl

    private val pickSourceTree = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) openFolderBrowser(uri, source = true) }

    private val pickDestTree = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) openFolderBrowser(uri, source = false) }

    /** Wie OpenMultipleDocuments, fordert aber dauerhaft speicherbare Rechte an. */
    private class OpenMultipleDocumentsPersistable :
        ActivityResultContracts.OpenMultipleDocuments() {
        override fun createIntent(context: Context, input: Array<String>): Intent =
            super.createIntent(context, input).addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
    }

    private val pickSourceFiles = registerForActivityResult(
        OpenMultipleDocumentsPersistable()
    ) { uris ->
        if (uris.isNullOrEmpty()) return@registerForActivityResult
        if (CopyBus.state.value.running) {
            snack(getString(R.string.running_already)); return@registerForActivityResult
        }
        var added = 0
        for (u in uris) {
            try {
                contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (t: SecurityException) {
                DebugLog.error("No persistable permission for file", t)
            }
            if (sources.none { it.uri == u }) {
                sources.add(SourceItem(u, false, Saf.displayName(contentResolver, u)))
                added++
            }
        }
        DebugLog.line("Files added as sources: $added")
        refreshSources()
    }

    private fun openFolderBrowser(tree: Uri, source: Boolean) {
        if (CopyBus.state.value.running) {
            snack(getString(R.string.running_already)); return
        }
        val mode = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                if (source) 0 else Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        try {
            contentResolver.takePersistableUriPermission(tree, mode)
        } catch (t: SecurityException) {
            DebugLog.error("Folder permission could not be stored", t)
        }
        DebugLog.line("Base folder granted (${if (source) "source" else "destination"}): $tree")
        try {
            FolderBrowser(this, tree, source) { nodes -> addFolders(tree, nodes, source) }.show()
        } catch (t: Throwable) {
            DebugLog.error("Folder picker could not be opened", t)
            FolderBrowser.showError(this, t)
        }
    }

    private fun addFolders(tree: Uri, nodes: List<FolderBrowser.Node>, source: Boolean) {
        if (CopyBus.state.value.running) {
            snack(getString(R.string.running_already)); return
        }
        val existing = HashSet<String>()
        if (source) sources.filter { it.isTree }.forEach { existing.add(Saf.identity(it.uri)) }
        else dests.forEach { existing.add(Saf.identity(it.docUri)) }
        var added = 0
        for (n in nodes) {
            if (!existing.add(Saf.identity(n.uri))) continue
            if (source) sources.add(SourceItem(n.uri, true, n.path))
            else dests.add(DestItem(tree, n.uri, n.path))
            added++
        }
        DebugLog.line("${if (source) "Source" else "Destination"} folders added: $added")
        if (source) refreshSources() else refreshDests()
        Toast.makeText(this, getString(R.string.fb_added, added), Toast.LENGTH_SHORT).show()
    }

    private val askNotify = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        DebugLog.line("Notification permission granted: $granted")
        if (!granted) snack(getString(R.string.notif_denied))
    }

    // ------------------------------------------------------------ Lebenszyklus

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        // GitHub-Ausgabe: beim allerersten Start zuerst die Sprache wählen lassen.
        if (BuildConfig.ASK_LANGUAGE_ON_FIRST_START && !prefs.languageChosen) {
            startActivity(Intent(this, LanguageActivity::class.java))
            finish()
            return
        }
        if (savedInstanceState == null) DebugLog.onMainOpened()

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        Ui.applySystemBarPadding(findViewById(R.id.root))
        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))

        srcContainer = findViewById(R.id.srcContainer)
        dstContainer = findViewById(R.id.dstContainer)
        tvSrcEmpty = findViewById(R.id.tvSrcEmpty)
        tvDstEmpty = findViewById(R.id.tvDstEmpty)
        tvPhase = findViewById(R.id.tvPhase)
        tvDetail = findViewById(R.id.tvDetail)
        tvTime = findViewById(R.id.tvTime)
        tvCurrent = findViewById(R.id.tvCurrent)
        progress = findViewById(R.id.progress)
        btnStart = findViewById(R.id.btnStart)
        btnCancel = findViewById(R.id.btnCancel)
        btnReset = findViewById(R.id.btnReset)
        btnExit = findViewById(R.id.btnExit)
        bottomBar = findViewById(R.id.bottomBar)
        swSubfolder = findViewById(R.id.swSubfolder)
        spConflict = findViewById(R.id.spConflict)

        spConflict.adapter = ArrayAdapter.createFromResource(
            this, R.array.conflict_options, android.R.layout.simple_spinner_item
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        swSubfolder.isChecked = prefs.createSubfolder
        spConflict.setSelection(prefs.conflictIndex.coerceIn(0, 2), false)
        swSubfolder.setOnCheckedChangeListener { _, v ->
            prefs.createSubfolder = v
            DebugLog.line("Option 'source folder as subfolder': $v")
        }
        spConflict.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (prefs.conflictIndex != position) {
                    prefs.conflictIndex = position
                    DebugLog.line("Option 'on conflict': $position")
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<MaterialButton>(R.id.btnAddSrcFolder).setOnClickListener {
            DebugLog.line("Button: choose source folders")
            pickSourceTree.launch(null)
        }
        findViewById<MaterialButton>(R.id.btnAddSrcFiles).setOnClickListener {
            DebugLog.line("Button: add source files")
            pickSourceFiles.launch(arrayOf("*/*"))
        }
        findViewById<MaterialButton>(R.id.btnAddDest).setOnClickListener {
            DebugLog.line("Button: choose destination folders")
            pickDestTree.launch(null)
        }
        btnStart.setOnClickListener { start() }
        btnCancel.setOnClickListener { cancelRun() }
        btnReset.setOnClickListener { confirmReset() }
        btnExit.setOnClickListener { exitApp() }

        sources.addAll(prefs.loadSources())
        dests.addAll(prefs.loadDests())
        refreshSources()
        refreshDests()
        DebugLog.line("Restored selection: ${sources.size} source(s), ${dests.size} destination(s)")

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { CopyBus.state.collectLatest { render(it) } }
                // Sekundentakt für vergangene Zeit und Restzeit.
                launch {
                    while (true) {
                        delay(1_000L)
                        val s = CopyBus.state.value
                        if (s.running) render(s)
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED && savedInstanceState == null
        ) {
            askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ------------------------------------------------------------ Listen

    private fun refreshSources() {
        prefs.saveSources(sources)
        srcContainer.removeAllViews()
        tvSrcEmpty.visibility = if (sources.isEmpty()) View.VISIBLE else View.GONE
        sources.forEachIndexed { i, item ->
            addRow(srcContainer, if (item.isTree) R.drawable.ic_folder else R.drawable.ic_file, item.displayName) {
                DebugLog.line("Source removed: ${item.displayName}")
                sources.removeAt(i)
                refreshSources()
                releaseUnused()
            }
        }
    }

    private fun refreshDests() {
        prefs.saveDests(dests)
        dstContainer.removeAllViews()
        tvDstEmpty.visibility = if (dests.isEmpty()) View.VISIBLE else View.GONE
        dests.forEachIndexed { i, item ->
            addRow(dstContainer, R.drawable.ic_target, item.displayName) {
                DebugLog.line("Destination removed: ${item.displayName}")
                dests.removeAt(i)
                refreshDests()
                releaseUnused()
            }
        }
    }

    private fun addRow(parent: LinearLayout, iconRes: Int, text: String, onRemove: () -> Unit) {
        val row = LayoutInflater.from(this).inflate(R.layout.row_item, parent, false)
        row.findViewById<ImageView>(R.id.icon).setImageResource(iconRes)
        row.findViewById<TextView>(R.id.name).text = text
        row.findViewById<ImageButton>(R.id.remove).setOnClickListener {
            if (CopyBus.state.value.running) snack(getString(R.string.running_already)) else onRemove()
        }
        parent.addView(row)
    }

    private fun releaseUnused() {
        val used = sources.map { it.uri } + dests.map { it.treeUri } + dests.map { it.docUri }
        val n = Saf.releaseUnusedPermissions(this, used)
        if (n > 0) DebugLog.line("Released $n folder/file permission(s) no longer needed")
    }

    // ------------------------------------------------------------ Start / Abbruch

    private fun start() {
        DebugLog.line("Button: start copying")
        if (CopyBus.state.value.running) {
            snack(getString(R.string.running_already)); return
        }
        if (sources.isEmpty()) {
            snack(getString(R.string.need_source)); return
        }
        if (dests.isEmpty()) {
            snack(getString(R.string.need_dest)); return
        }
        prefs.conflictIndex = spConflict.selectedItemPosition
        val policy = when (spConflict.selectedItemPosition) {
            1 -> ConflictPolicy.SKIP
            2 -> ConflictPolicy.RENAME
            else -> ConflictPolicy.OVERWRITE
        }
        val intent = Intent(this, CopyService::class.java).apply {
            action = CopyService.ACTION_START
            putStringArrayListExtra(CopyService.EXTRA_SOURCE_URIS, ArrayList(sources.map { it.uri.toString() }))
            putExtra(CopyService.EXTRA_SOURCE_IS_TREE, sources.map { it.isTree }.toBooleanArray())
            putStringArrayListExtra(CopyService.EXTRA_SOURCE_NAMES, ArrayList(sources.map { it.displayName }))
            putStringArrayListExtra(CopyService.EXTRA_DEST_URIS, ArrayList(dests.map { it.treeUri.toString() }))
            putStringArrayListExtra(CopyService.EXTRA_DEST_DOC_URIS, ArrayList(dests.map { it.docUri.toString() }))
            putStringArrayListExtra(CopyService.EXTRA_DEST_NAMES, ArrayList(dests.map { it.displayName }))
            putExtra(CopyService.EXTRA_CREATE_SUBFOLDER, swSubfolder.isChecked)
            putExtra(CopyService.EXTRA_POLICY, policy.name)
        }
        try {
            ContextCompat.startForegroundService(this, intent)
        } catch (t: Throwable) {
            DebugLog.error("Copy service could not be started", t)
            snack(getString(R.string.error_generic, t.message ?: t.javaClass.simpleName))
        }
    }

    private fun cancelRun() {
        DebugLog.line("Button: cancel")
        CopyBus.requestCancel()
        startService(Intent(this, CopyService::class.java).setAction(CopyService.ACTION_CANCEL))
    }

    // ------------------------------------------------------------ Zurücksetzen

    private fun confirmReset() {
        DebugLog.line("Button: reset")
        if (CopyBus.state.value.running) {
            snack(getString(R.string.running_already)); return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reset_confirm_title)
            .setMessage(R.string.reset_confirm_msg)
            .setNegativeButton(R.string.exit_back, null)
            .setPositiveButton(R.string.btn_reset) { _, _ -> resetInputs() }
            .show()
    }

    /** Setzt Auswahl, Optionen und Fortschrittsanzeige zurück. Sprache und Protokoll bleiben. */
    fun resetInputs() {
        if (CopyBus.state.value.running) {
            snack(getString(R.string.running_already)); return
        }
        sources.clear()
        dests.clear()
        prefs.resetInputs()
        swSubfolder.isChecked = true
        spConflict.setSelection(0)
        prefs.createSubfolder = true
        prefs.conflictIndex = 0
        refreshSources()
        refreshDests()
        releaseUnused()
        CopyBus.clearIfIdle()
        getSystemService(NotificationManager::class.java)?.cancelAll()
        DebugLog.line("Inputs reset")
        snack(getString(R.string.reset_done))
    }

    // ------------------------------------------------------------ Beenden

    private fun exitApp() {
        DebugLog.line("Button: exit app")
        if (CopyBus.state.value.running) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.exit_confirm_title)
                .setMessage(R.string.exit_confirm_msg)
                .setNegativeButton(R.string.exit_back, null)
                .setPositiveButton(R.string.exit_confirm_yes) { _, _ -> stopAndExit() }
                .show()
        } else {
            stopAndExit()
        }
    }

    private fun stopAndExit() {
        if (exiting) return
        exiting = true
        CopyBus.closing = true
        CopyBus.requestCancel()
        var wait: AlertDialog? = null
        if (CopyBus.state.value.running) {
            startService(Intent(this, CopyService::class.java).setAction(CopyService.ACTION_CANCEL))
            wait = MaterialAlertDialogBuilder(this)
                .setTitle(R.string.exit_wait_title)
                .setMessage(R.string.exit_wait_msg)
                .setCancelable(false)
                .show()
        }
        val started = System.currentTimeMillis()
        main.post(object : Runnable {
            override fun run() {
                if (CopyBus.state.value.running && System.currentTimeMillis() - started < 15_000L) {
                    main.postDelayed(this, 200L); return
                }
                stopService(Intent(this@MainActivity, CopyService::class.java))
                getSystemService(NotificationManager::class.java)?.cancelAll()
                wait?.dismiss()
                prefs.flush()
                DebugLog.line("App exited by the user")
                DebugLog.close()
                finishAndRemoveTask()
                // Prozess vollständig beenden: der nächste Start ist ein echter Neustart.
                main.postDelayed({ Process.killProcess(Process.myPid()) }, 300L)
            }
        })
    }

    // ------------------------------------------------------------ Anzeige

    private fun render(s: CopyState) {
        tvPhase.text = Ui.phaseText(this, s.phase)
        btnStart.isEnabled = !s.running
        btnCancel.isEnabled = s.running
        btnReset.isEnabled = !s.running

        val indeterminate = s.running && (s.phase == Phase.ANALYZING || (s.bytesTotal <= 0L && s.filesTotal <= 0))
        if (progress.isIndeterminate != indeterminate) {
            progress.visibility = View.INVISIBLE
            progress.isIndeterminate = indeterminate
            progress.visibility = View.VISIBLE
        }
        if (!indeterminate) progress.setProgressCompat(if (s.phase == Phase.IDLE) 0 else s.percent, true)

        tvDetail.text = Ui.detailLine(this, s)
        tvTime.text = Ui.timeLine(this, s)
        tvTime.visibility = if (tvTime.text.isNullOrEmpty()) View.GONE else View.VISIBLE
        tvCurrent.text = when {
            s.running && s.currentFile.isNotEmpty() ->
                if (s.currentDest.isNotEmpty()) getString(R.string.current_to, s.currentDest, s.currentFile)
                else s.currentFile
            s.finished && s.logPath != null -> getString(R.string.last_log, File(s.logPath).name)
            else -> ""
        }
    }

    private fun snack(msg: String) {
        Snackbar.make(findViewById(R.id.root), msg, Snackbar.LENGTH_LONG)
            .setAnchorView(bottomBar)
            .show()
    }

    // ------------------------------------------------------------ Menü

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_settings -> {
            startActivity(Intent(this, SettingsActivity::class.java)); true
        }
        R.id.action_logs -> {
            startActivity(Intent(this, LogActivity::class.java)); true
        }
        R.id.action_last_log -> {
            val last = DebugLog.listLogs(this).firstOrNull()
            if (last == null) snack(getString(R.string.log_none))
            else startActivity(
                Intent(this, LogActivity::class.java).putExtra(LogActivity.EXTRA_OPEN, last.absolutePath)
            )
            true
        }
        R.id.action_reset -> {
            confirmReset(); true
        }
        R.id.action_exit -> {
            exitApp(); true
        }
        R.id.action_about -> {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.app_name)
                .setMessage(getString(R.string.about_text, getString(R.string.app_name), BuildConfig.VERSION_NAME))
                .setPositiveButton(android.R.string.ok, null)
                .show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
