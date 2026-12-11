package app.multicopy

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/** Die 11 Oberflächensprachen und ihre Umschaltung. */
object AppLocale {

    data class Lang(val tag: String, val nativeName: String)

    /** Reihenfolge laut Vorgabe; die Standardsprache der Ausgabe steht in [ordered] vorne. */
    val ALL: List<Lang> = listOf(
        Lang("de", "Deutsch"),
        Lang("en", "English"),
        Lang("zh-CN", "中文（普通话）"),
        Lang("hi", "हिन्दी"),
        Lang("es", "Español"),
        Lang("fr", "Français"),
        Lang("ar", "العربية"),
        Lang("bn", "বাংলা"),
        Lang("pt", "Português"),
        Lang("ru", "Русский"),
        Lang("ur", "اردو")
    )

    fun ordered(defaultTag: String = BuildConfig.DEFAULT_LANGUAGE): List<Lang> {
        val first = ALL.firstOrNull { it.tag == defaultTag } ?: return ALL
        return listOf(first) + ALL.filter { it != first }
    }

    fun byLocale(locale: Locale?): Lang? {
        if (locale == null) return null
        return ALL.firstOrNull { Locale.forLanguageTag(it.tag).language == locale.language }
    }

    /** Beim Start: Standardsprache festlegen (erster Start) bzw. die gespeicherte Sprache halten. */
    fun init(context: Context) {
        val prefs = Prefs(context)
        val stored = prefs.languageTag
        if (stored == null) {
            prefs.languageTag = BuildConfig.DEFAULT_LANGUAGE
            apply(BuildConfig.DEFAULT_LANGUAGE)
        } else if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            apply(stored)
        }
    }

    fun set(context: Context, tag: String) {
        Prefs(context).languageTag = tag
        apply(tag)
    }

    private fun apply(tag: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    /** Aktuell gültige Sprache (berücksichtigt auch die System-Spracheinstellung pro App ab Android 13). */
    fun current(context: Context): Lang {
        val fromSystem = byLocale(AppCompatDelegate.getApplicationLocales()[0])
        if (fromSystem != null) return fromSystem
        val tag = Prefs(context).languageTag ?: BuildConfig.DEFAULT_LANGUAGE
        return ALL.firstOrNull { it.tag == tag } ?: ALL.first { it.tag == BuildConfig.DEFAULT_LANGUAGE }
    }

    /** Kontext in der App-Sprache – für Dienst und Benachrichtigungen (vor Android 13 nötig). */
    fun wrap(base: Context): Context {
        val lang = current(base)
        val locale = Locale.forLanguageTag(lang.tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
