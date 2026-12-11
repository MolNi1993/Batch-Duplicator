package app.multicopy

import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.view.View
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.material.button.MaterialButton
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class UiTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        CopyBus.set(CopyState())
        CopyBus.closing = false
    }

    @After
    fun tearDown() {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
    }

    private fun markLanguageChosen() {
        Prefs(ctx).languageChosen = true
    }

    @Test
    fun firstStart_setsDefaultLanguageOfThisEdition() {
        assertEquals(BuildConfig.DEFAULT_LANGUAGE, Prefs(ctx).languageTag)
    }

    @Test
    fun firstStart_languageScreenOnlyWhenConfigured() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val next = shadowOf(controller.get()).nextStartedActivity
        if (BuildConfig.ASK_LANGUAGE_ON_FIRST_START) {
            assertNotNull("Sprachwahl erwartet", next)
            assertEquals(LanguageActivity::class.java.name, next.component?.className)
            assertTrue(controller.get().isFinishing)
        } else {
            assertTrue(next == null || next.component?.className != LanguageActivity::class.java.name)
            assertFalse(controller.get().isFinishing)
        }
    }

    @Test
    fun languageScreen_listsElevenLanguages_andContinueOpensMain() {
        val a = Robolectric.buildActivity(LanguageActivity::class.java).setup().get()
        val group = a.findViewById<RadioGroup>(R.id.langGroup)
        assertEquals(11, group.childCount)
        a.findViewById<MaterialButton>(R.id.btnContinue).performClick()
        assertTrue(Prefs(ctx).languageChosen)
        assertEquals(MainActivity::class.java.name, shadowOf(a).nextStartedActivity.component?.className)
    }

    @Test
    fun settings_languageListCollapsedByDefault() {
        markLanguageChosen()
        val a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val list = a.findViewById<RadioGroup>(R.id.langList)
        assertEquals(View.GONE, list.visibility)
        assertEquals(11, list.childCount)
        a.findViewById<View>(R.id.langToggle).performClick()
        assertEquals(View.VISIBLE, list.visibility)
    }

    @Test
    fun allStringsPresentInAllElevenLanguages() {
        val ids = R.string::class.java.fields.map { it.getInt(null) }
        val base = ctx.resources
        val englishNames = ids.associateWith { base.getResourceEntryName(it) }
        for (lang in AppLocale.ALL) {
            val cfg = Configuration(base.configuration)
            cfg.setLocale(Locale.forLanguageTag(lang.tag))
            val res = ctx.createConfigurationContext(cfg).resources
            val probe = res.getString(R.string.btn_start)
            if (lang.tag != "en") {
                assertFalse("${lang.tag}: btn_start ist nicht übersetzt", probe == "Start copying")
            }
            for ((id, name) in englishNames) {
                if (name.startsWith("abc_") || name.startsWith("m3_") || name.startsWith("material_") ||
                    name.startsWith("mtrl_")) continue
                val v = res.getString(id)
                assertTrue("${lang.tag}: $name leer", v.isNotBlank())
            }
            assertEquals(3, res.getStringArray(R.array.conflict_options).size)
        }
    }

    @Test
    fun mainScreen_rendersInAllElevenLanguages_rtlForArabicAndUrdu() {
        markLanguageChosen()
        for (lang in AppLocale.ALL) {
            val isRtl = lang.tag == "ar" || lang.tag == "ur"
            val qualifier = Locale.forLanguageTag(lang.tag).let {
                if (it.country.isNotEmpty()) "${it.language}-r${it.country}" else it.language
            } + if (isRtl) "-ldrtl" else ""
            RuntimeEnvironment.setQualifiers(qualifier)
            val a = Robolectric.buildActivity(MainActivity::class.java).setup().get()
            val start = a.findViewById<MaterialButton>(R.id.btnStart).text.toString()
            val expected = a.resources.getString(R.string.btn_start)
            assertEquals(expected, start)
            assertTrue(a.findViewById<TextView>(R.id.tvPhase).text.isNotBlank())
            val rtl = a.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
            assertEquals("${lang.tag} RTL", isRtl, rtl)
            a.finish()
        }
    }

    @Test
    fun reset_clearsSelectionOptionsAndProgress() {
        markLanguageChosen()
        val p = Prefs(ctx)
        p.saveSources(listOf(SourceItem(Uri.parse("content://x/tree/a"), true, "A")))
        p.saveDests(listOf(DestItem(Uri.parse("content://x/tree/b"), Uri.parse("content://x/tree/b/document/b"), "B")))
        p.conflictIndex = 2
        p.createSubfolder = false
        CopyBus.set(CopyState(finished = true, phase = Phase.FINISHED, startedAt = 1L, endedAt = 2L))

        val a = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        a.resetInputs()

        assertTrue(p.loadSources().isEmpty())
        assertTrue(p.loadDests().isEmpty())
        assertEquals(0, p.conflictIndex)
        assertTrue(p.createSubfolder)
        assertEquals(Phase.IDLE, CopyBus.state.value.phase)
        assertEquals(BuildConfig.DEFAULT_LANGUAGE, p.languageTag)   // Sprache bleibt
    }

    @Test
    fun exitButton_closesTheApp() {
        markLanguageChosen()
        val a = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        a.findViewById<MaterialButton>(R.id.btnExit).performClick()
        shadowOf(a.mainLooper).idle()
        assertTrue(a.isFinishing)
        CopyBus.closing = false
    }

    @Test
    fun progress_showsElapsedAndRemainingTime() {
        markLanguageChosen()
        val now = System.currentTimeMillis()
        CopyBus.set(
            CopyState(
                running = true, phase = Phase.COPYING, startedAt = now - 20_000L, copyStartedAt = now - 10_000L,
                filesTotal = 10, filesDone = 5, bytesTotal = 1_000_000L, bytesDone = 500_000L
            )
        )
        val a = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(a.mainLooper).idle()
        val time = a.findViewById<TextView>(R.id.tvTime).text.toString()
        val detail = a.findViewById<TextView>(R.id.tvDetail).text.toString()
        assertTrue(detail, detail.contains("50"))
        assertTrue(time, time.contains("00:20") || time.contains("00:19") || time.contains("00:21"))
        assertTrue(time, time.contains("00:10") || time.contains("00:09") || time.contains("00:11"))
        CopyBus.set(CopyState())
    }

    @Test
    fun saf_subfolderStartsAtItsOwnDocument() {
        val tree = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3ABase")
        assertEquals("primary:Base", android.provider.DocumentsContract.getDocumentId(Saf.treeRootDocUri(tree)))
        val sub = android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, "primary:Base/Sub")
        assertEquals("primary:Base/Sub", android.provider.DocumentsContract.getDocumentId(Saf.treeRootDocUri(sub)))
        assertFalse(Saf.identity(tree) == Saf.identity(sub))
    }
}
