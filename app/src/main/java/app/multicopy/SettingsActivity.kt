package app.multicopy

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.text.format.DateUtils
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

/** Einstellungen: Sprache (Liste standardmäßig eingeklappt) und Debug-Protokoll. */
class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var langList: RadioGroup
    private lateinit var langHeader: TextView
    private lateinit var langArrow: ImageView
    private lateinit var tvLogStatus: TextView
    private lateinit var swManual: MaterialSwitch
    private lateinit var swPermanent: MaterialSwitch
    private lateinit var tilMinutes: TextInputLayout
    private lateinit var etMinutes: TextInputEditText
    private var expanded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        Ui.applySystemBarPadding(findViewById(R.id.root))
        prefs = Prefs(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        // ---------------------------------------------------- Sprache
        langList = findViewById(R.id.langList)
        langHeader = findViewById(R.id.langHeader)
        langArrow = findViewById(R.id.langArrow)
        expanded = savedInstanceState?.getBoolean(KEY_EXPANDED, false) ?: false
        val current = AppLocale.current(this)
        langHeader.text = getString(R.string.settings_language_header, current.nativeName)
        AppLocale.ordered().forEach { lang ->
            val rb = RadioButton(this).apply {
                id = View.generateViewId()
                text = lang.nativeName
                tag = lang.tag
                isChecked = lang.tag == current.tag
                textSize = 16f
                // Sprachnamen in fremder Schrift (z. B. Arabisch) bündig mit den übrigen ausrichten.
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            }
            langList.addView(rb, RadioGroup.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        langList.setOnCheckedChangeListener { group, checkedId ->
            val tag = group.findViewById<RadioButton>(checkedId)?.tag as? String ?: return@setOnCheckedChangeListener
            if (tag != AppLocale.current(this).tag) {
                DebugLog.line("UI language changed to $tag")
                AppLocale.set(this, tag)          // baut die Bildschirme in der neuen Sprache neu auf
            }
        }
        findViewById<View>(R.id.langToggle).setOnClickListener {
            expanded = !expanded
            applyExpanded()
        }
        applyExpanded()

        // ---------------------------------------------------- Debug-Protokoll
        tvLogStatus = findViewById(R.id.tvLogStatus)
        swManual = findViewById(R.id.swLogManual)
        swPermanent = findViewById(R.id.swLogPermanent)
        tilMinutes = findViewById(R.id.tilLogMinutes)
        etMinutes = findViewById(R.id.etLogMinutes)

        swManual.isChecked = DebugLog.manual
        swPermanent.isChecked = prefs.logPermanent
        etMinutes.setText(prefs.logMinutes.toString())
        tilMinutes.isEnabled = !prefs.logPermanent

        swManual.setOnCheckedChangeListener { _, on ->
            DebugLog.setManual(on)
            updateStatus()
        }
        swPermanent.setOnCheckedChangeListener { _, on ->
            prefs.logPermanent = on
            tilMinutes.isEnabled = !on
            DebugLog.line("Permanent logging: $on")
            updateStatus()
        }
        etMinutes.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val v = s?.toString()?.trim()?.toIntOrNull()
                if (v == null || v < LogPolicy.MIN_MINUTES || v > LogPolicy.MAX_MINUTES) {
                    tilMinutes.error = getString(R.string.settings_log_minutes_invalid)
                } else {
                    tilMinutes.error = null
                    if (v != prefs.logMinutes) {
                        prefs.logMinutes = v
                        DebugLog.line("Logging minutes after start: $v")
                    }
                }
                updateStatus()
            }
        })
        findViewById<MaterialButton>(R.id.btnOpenLogs).setOnClickListener {
            startActivity(Intent(this, LogActivity::class.java))
        }

        updateStatus()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    updateStatus()
                    delay(1_000L)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_EXPANDED, expanded)
    }

    private fun applyExpanded() {
        langList.visibility = if (expanded) View.VISIBLE else View.GONE
        langArrow.rotation = if (expanded) 180f else 0f
        findViewById<View>(R.id.langToggle).contentDescription =
            getString(if (expanded) R.string.settings_language_collapse else R.string.settings_language_expand)
    }

    private fun updateStatus() {
        val st = DebugLog.status()
        tvLogStatus.text = when {
            !st.active -> getString(R.string.settings_log_status_inactive)
            st.reason == LogPolicy.Reason.PERMANENT -> getString(R.string.settings_log_status_permanent)
            st.reason == LogPolicy.Reason.MANUAL -> getString(R.string.settings_log_status_manual)
            else -> getString(R.string.settings_log_status_active_until, formatTime(st.until))
        }
    }

    private fun formatTime(millis: Long): String {
        val time = DateFormat.getTimeFormat(this).format(Date(millis))
        val today = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = millis }
        val sameDay = today.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
        return if (sameDay) time
        else DateUtils.formatDateTime(this, millis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_NUMERIC_DATE) + " " + time
    }

    companion object {
        private const val KEY_EXPANDED = "lang_expanded"
    }
}
