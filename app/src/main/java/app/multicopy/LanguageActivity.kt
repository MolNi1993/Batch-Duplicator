package app.multicopy

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

/**
 * Sprachwahl beim allerersten Start (nur in der Ausgabe mit ASK_LANGUAGE_ON_FIRST_START).
 * Die Auswahl wirkt sofort; „Weiter“ öffnet den Hauptbildschirm.
 */
class LanguageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_language)
        Ui.applySystemBarPadding(findViewById(R.id.root))
        if (savedInstanceState == null) DebugLog.line("First-start language screen shown")

        val group = findViewById<RadioGroup>(R.id.langGroup)
        val current = AppLocale.current(this)
        AppLocale.ordered().forEach { lang ->
            val rb = RadioButton(this).apply {
                id = View.generateViewId()
                text = lang.nativeName
                tag = lang.tag
                textSize = 18f
                // Sprachnamen in fremder Schrift (z. B. Arabisch) bündig mit den übrigen ausrichten.
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                isChecked = lang.tag == current.tag
                val p = (6 * resources.displayMetrics.density).toInt()
                setPadding(paddingLeft, p, paddingRight, p)
            }
            group.addView(rb, RadioGroup.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        group.setOnCheckedChangeListener { g, checkedId ->
            val tag = g.findViewById<RadioButton>(checkedId)?.tag as? String ?: return@setOnCheckedChangeListener
            if (tag != AppLocale.current(this).tag) {
                DebugLog.line("First-start language picked: $tag")
                AppLocale.set(this, tag)   // Bildschirm erscheint sofort in der gewählten Sprache
            }
        }
        findViewById<MaterialButton>(R.id.btnContinue).setOnClickListener {
            val prefs = Prefs(this)
            prefs.languageChosen = true
            prefs.flush()
            DebugLog.line("First-start language confirmed: ${AppLocale.current(this).tag}")
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
