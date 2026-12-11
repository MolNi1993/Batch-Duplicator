package app.multicopy

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.util.Date

/** Zeigt die Debug-Protokolle und gibt sie aus (anzeigen, teilen, speichern, löschen). */
class LogActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var tvEmpty: TextView
    private var pendingExport: File? = null

    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        val src = pendingExport
        pendingExport = null
        if (uri == null || src == null) return@registerForActivityResult
        try {
            contentResolver.openOutputStream(uri)?.use { out -> src.inputStream().use { it.copyTo(out) } }
            snack(getString(R.string.log_saved))
        } catch (t: Throwable) {
            snack(getString(R.string.error_generic, t.message ?: t.javaClass.simpleName))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_log)
        Ui.applySystemBarPadding(findViewById(R.id.root))
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        container = findViewById(R.id.container)
        tvEmpty = findViewById(R.id.tvEmpty)

        if (savedInstanceState == null) {
            intent.getStringExtra(EXTRA_OPEN)?.let { path ->
                val f = File(path)
                if (f.exists()) showLog(f)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        container.removeAllViews()
        val logs = DebugLog.listLogs(this)
        tvEmpty.visibility = if (logs.isEmpty()) View.VISIBLE else View.GONE
        val dateFmt = DateFormat.getDateFormat(this)
        val timeFmt = DateFormat.getTimeFormat(this)

        for (f in logs) {
            val v = LayoutInflater.from(this).inflate(R.layout.row_log, container, false)
            v.findViewById<TextView>(R.id.logName).text = f.name
            val d = Date(f.lastModified())
            v.findViewById<TextView>(R.id.logMeta).text =
                dateFmt.format(d) + "  " + timeFmt.format(d) + "  ·  " + Formats.bytes(f.length())
            v.findViewById<MaterialButton>(R.id.btnView).setOnClickListener { showLog(f) }
            v.findViewById<MaterialButton>(R.id.btnShare).setOnClickListener { share(f) }
            v.findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
                pendingExport = f
                createDoc.launch(f.name)
            }
            container.addView(v)
        }
    }

    private fun showLog(f: File) {
        val text = try {
            val max = 400_000
            if (f.length() > max) getString(R.string.log_truncated) + "\n\n" + f.readText().takeLast(max)
            else f.readText()
        } catch (t: Throwable) {
            getString(R.string.log_read_error, t.message ?: t.javaClass.simpleName)
        }
        val tv = TextView(this).apply {
            setText(text)
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextIsSelectable(true)
            textDirection = View.TEXT_DIRECTION_LTR
            val p = (16 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
        }
        val scroll = android.widget.ScrollView(this).apply { addView(tv) }
        MaterialAlertDialogBuilder(this)
            .setTitle(f.name)
            .setView(scroll)
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(R.string.log_share) { _, _ -> share(f) }
            .setNegativeButton(R.string.log_delete) { _, _ ->
                if (DebugLog.currentFile()?.absolutePath == f.absolutePath) DebugLog.close()
                f.delete(); refresh()
            }
            .show()
    }

    private fun share(f: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", f)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, f.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(send, getString(R.string.log_share)))
        } catch (t: Throwable) {
            snack(getString(R.string.error_generic, t.message ?: t.javaClass.simpleName))
        }
    }

    private fun snack(msg: String) =
        Snackbar.make(findViewById(R.id.root), msg, Snackbar.LENGTH_LONG).show()

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.log_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_delete_all -> {
            MaterialAlertDialogBuilder(this)
                .setMessage(R.string.log_delete_all_confirm)
                .setPositiveButton(R.string.log_delete) { _, _ ->
                    DebugLog.close()
                    DebugLog.listLogs(this).forEach { it.delete() }
                    refresh()
                }
                .setNegativeButton(R.string.action_cancel, null)
                .show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_OPEN = "open_log"
    }
}
