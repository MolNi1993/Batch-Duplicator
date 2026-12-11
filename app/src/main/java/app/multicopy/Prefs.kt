package app.multicopy

import android.content.Context
import android.net.Uri

/** Merkt sich Auswahl, Optionen und Einstellungen über App-Starts hinweg. */
class Prefs(context: Context) {

    // Dateiname bleibt unverändert, damit gespeicherte Auswahlen ein Update überstehen.
    private val sp = context.applicationContext.getSharedPreferences("multicopy", Context.MODE_PRIVATE)

    var conflictIndex: Int
        get() = sp.getInt("conflict", 0)
        set(v) = sp.edit().putInt("conflict", v).apply()

    var createSubfolder: Boolean
        get() = sp.getBoolean("subfolder", true)
        set(v) = sp.edit().putBoolean("subfolder", v).apply()

    /** Sprachkennung der Oberfläche (z. B. "de", "zh-CN"); null = noch nie festgelegt. */
    var languageTag: String?
        get() = sp.getString("ui_language", null)
        set(v) = sp.edit().putString("ui_language", v).apply()

    /** Wurde der Sprachwahl-Bildschirm beim ersten Start bereits bestätigt? */
    var languageChosen: Boolean
        get() = sp.getBoolean("ui_language_chosen", false)
        set(v) = sp.edit().putBoolean("ui_language_chosen", v).apply()

    var logMinutes: Int
        get() = LogPolicy.clampMinutes(sp.getInt("log_minutes", LogPolicy.DEFAULT_MINUTES))
        set(v) = sp.edit().putInt("log_minutes", LogPolicy.clampMinutes(v)).apply()

    var logPermanent: Boolean
        get() = sp.getBoolean("log_permanent", false)
        set(v) = sp.edit().putBoolean("log_permanent", v).apply()

    fun saveSources(items: List<SourceItem>) {
        sp.edit()
            .putString("src", items.joinToString("\n") { "${it.isTree}\t${clean(it.displayName)}\t${it.uri}" })
            .apply()
    }

    fun loadSources(): List<SourceItem> = (sp.getString("src", "") ?: "")
        .split("\n").filter { it.isNotBlank() }.mapNotNull { row ->
            val p = row.split("\t")
            if (p.size < 3) null
            else SourceItem(Uri.parse(p[2]), p[0].toBoolean(), p[1])
        }

    fun saveDests(items: List<DestItem>) {
        sp.edit()
            .putString("dst", items.joinToString("\n") { "${clean(it.displayName)}\t${it.treeUri}\t${it.docUri}" })
            .apply()
    }

    fun loadDests(): List<DestItem> = (sp.getString("dst", "") ?: "")
        .split("\n").filter { it.isNotBlank() }.mapNotNull { row ->
            val p = row.split("\t")
            when {
                p.size >= 3 -> DestItem(Uri.parse(p[1]), Uri.parse(p[2]), p[0])
                p.size == 2 -> Uri.parse(p[1]).let { t -> DestItem(t, Saf.treeRootDocUri(t), p[0]) }
                else -> null
            }
        }

    /** Eingaben (Auswahl und Optionen) auf Werkseinstellung; Sprache und Protokoll bleiben. */
    fun resetInputs() {
        sp.edit()
            .remove("src").remove("dst")
            .remove("conflict").remove("subfolder")
            .commit()
    }

    /** Alles sofort auf die Platte schreiben (vor dem Beenden). */
    fun flush() {
        sp.edit().commit()
    }

    private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')
}
