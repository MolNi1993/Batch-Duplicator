package app.multicopy

import android.net.Uri
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Ordnerauswahl per Häkchen innerhalb eines freigegebenen Basisordners.
 * Mehrere Ordner – auch auf verschiedenen Ebenen – lassen sich markieren; „Öffnen“ zeigt
 * Unterordner, „Alle hier“ markiert alle angezeigten Unterordner.
 */
class FolderBrowser(
    private val activity: AppCompatActivity,
    private val tree: Uri,
    private val source: Boolean,
    private val onApply: (List<Node>) -> Unit
) {

    data class Node(val uri: Uri, val name: String, val path: String)

    private val selected = LinkedHashMap<String, Node>()
    private val back = ArrayDeque<Node>()
    private var current: Node = Node(Saf.treeRootDocUri(tree), "", "")
    private var children: List<Node> = emptyList()
    private var generation = 0

    private val density = activity.resources.displayMetrics.density
    private val content = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        val pad = (16 * density).toInt()
        setPadding(pad, (8 * density).toInt(), pad, 0)
    }
    private val location = TextView(activity).apply { setTextIsSelectable(true) }
    private val count = TextView(activity).apply { alpha = 0.75f }
    private val up: Button
    private val all: Button
    private val none: Button
    private val rows = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    private val dialog: AlertDialog

    init {
        content.addView(location)
        content.addView(count)
        val tools = LinearLayout(activity)
        up = toolButton(tools, R.string.fb_up)
        all = toolButton(tools, R.string.fb_all)
        none = toolButton(tools, R.string.fb_none)
        content.addView(tools)
        val scroll = ScrollView(activity).apply { addView(rows) }
        content.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        dialog = MaterialAlertDialogBuilder(activity)
            .setTitle(if (source) R.string.fb_title_source else R.string.fb_title_dest)
            .setView(content)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.fb_apply, null)
            .create()
        dialog.setOnDismissListener { generation++ }

        up.setOnClickListener { back.removeFirstOrNull()?.let { load(it) } }
        all.setOnClickListener {
            if (children.isEmpty()) selected[Saf.identity(current.uri)] = current
            else children.forEach { selected[Saf.identity(it.uri)] = it }
            DebugLog.line("Folder picker: 'all here' -> ${selected.size} marked")
            draw()
        }
        none.setOnClickListener {
            selected.clear()
            draw()
        }
    }

    private fun toolButton(parent: LinearLayout, text: Int): Button {
        val b = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle)
        b.setText(text)
        b.textSize = 12f
        b.isAllCaps = false
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.marginEnd = (4 * density).toInt()
        parent.addView(b, lp)
        return b
    }

    fun show() {
        dialog.show()
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            (activity.resources.displayMetrics.heightPixels * 0.82).toInt()
        )
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { commit() }
        DebugLog.line("Folder picker opened (${if (source) "source" else "destination"})")
        load(current)
    }

    private fun alive(g: Int) =
        generation == g && dialog.isShowing && !activity.isFinishing && !activity.isDestroyed

    private fun load(next: Node) {
        current = next
        val g = ++generation
        location.setText(R.string.fb_loading)
        up.isEnabled = false; all.isEnabled = false; none.isEnabled = false
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.isEnabled = false
        rows.removeAllViews()
        activity.lifecycleScope.launch {
            try {
                val (named, result) = withContext(Dispatchers.IO) {
                    val cr = activity.contentResolver
                    var named = next
                    if (next.name.isEmpty()) {
                        val name = Saf.displayName(cr, next.uri).ifEmpty { activity.getString(R.string.fb_default_name) }
                        named = Node(next.uri, name, name)
                    }
                    val list = Saf.childDirs(cr, tree, next.uri).map { child ->
                        Node(child.uri, child.name, named.path + " / " + child.name)
                    }
                    named to list
                }
                if (alive(g)) {
                    current = named
                    children = result
                    draw()
                }
            } catch (t: Throwable) {
                DebugLog.error("Folder picker: folder could not be read", t)
                if (alive(g)) {
                    dialog.dismiss()
                    showError(activity, t)
                }
            }
        }
    }

    private fun draw() {
        if (!dialog.isShowing) return
        location.text = current.path + "\n" + activity.getString(R.string.fb_hint)
        updateCount()
        up.isEnabled = back.isNotEmpty(); all.isEnabled = true; none.isEnabled = true
        rows.removeAllViews()
        row(current, self = true)
        if (children.isEmpty()) {
            rows.addView(TextView(activity).apply {
                setText(R.string.fb_no_subfolders)
                alpha = 0.7f
                val p = (8 * density).toInt()
                setPadding(p, p, p, p)
            })
        }
        children.forEach { row(it, self = false) }
    }

    private fun updateCount() {
        count.text = activity.getString(R.string.fb_count, selected.size)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.isEnabled = selected.isNotEmpty()
    }

    private fun row(n: Node, self: Boolean) {
        val line = LinearLayout(activity).apply { gravity = android.view.Gravity.CENTER_VERTICAL }
        val check = CheckBox(activity).apply {
            text = if (self) activity.getString(R.string.fb_this_folder, n.name) else n.name
            isChecked = selected.containsKey(Saf.identity(n.uri))
            setOnCheckedChangeListener { _, on ->
                if (on) selected[Saf.identity(n.uri)] = n else selected.remove(Saf.identity(n.uri))
                updateCount()
            }
        }
        line.addView(check, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (!self) {
            val open = MaterialButton(activity, null, com.google.android.material.R.attr.borderlessButtonStyle)
            open.setText(R.string.fb_open)
            open.isAllCaps = false
            open.setOnClickListener {
                back.addFirst(current)
                load(n)
            }
            line.addView(open)
        }
        rows.addView(line)
    }

    private fun commit() {
        if (CopyBus.state.value.running) {
            dialog.dismiss()
            return
        }
        val nodes = selected.values.toList()
        DebugLog.line("Folder picker: ${nodes.size} folder(s) applied")
        dialog.dismiss()
        onApply(nodes)
    }

    companion object {
        fun showError(activity: AppCompatActivity, t: Throwable) {
            if (activity.isFinishing || activity.isDestroyed) return
            MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.fb_error_title)
                .setMessage(activity.getString(R.string.fb_error_msg, t.message ?: t.javaClass.simpleName))
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }
}
