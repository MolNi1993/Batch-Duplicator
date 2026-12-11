package app.multicopy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** Reine Logik ohne Android: Protokoll-Zeitfenster, Restzeit, Formate, Namenskonflikte. */
class LogicTest {

    private val h = 60L * 60L * 1000L
    private val min = 60_000L

    @Test
    fun log_activeDuringFirst24HoursAfterInstall() {
        val install = 1_000_000L
        val s = LogPolicy.status(install + 23 * h, install, install + 23 * h - 10 * min, 1, false, false)
        assertTrue(s.active)
        assertEquals(LogPolicy.Reason.FIRST_INSTALL, s.reason)
        assertEquals(install + 24 * h, s.until)
    }

    @Test
    fun log_afterFirstDay_onlyFirstMinuteAfterStart() {
        val install = 0L + 1
        val start = install + 3 * 24 * h
        assertTrue(LogPolicy.status(start + 30_000L, install, start, 1, false, false).active)
        assertEquals(LogPolicy.Reason.AFTER_START, LogPolicy.status(start + 30_000L, install, start, 1, false, false).reason)
        assertFalse(LogPolicy.status(start + 61_000L, install, start, 1, false, false).active)
    }

    @Test
    fun log_configurableMinutesAfterStart() {
        val install = 1L
        val start = install + 10 * 24 * h
        assertTrue(LogPolicy.status(start + 14 * min, install, start, 15, false, false).active)
        assertFalse(LogPolicy.status(start + 16 * min, install, start, 15, false, false).active)
    }

    @Test
    fun log_manualAndPermanent() {
        val install = 1L
        val start = install + 10 * 24 * h
        val late = start + 5 * h
        assertFalse(LogPolicy.status(late, install, start, 1, false, false).active)
        assertEquals(LogPolicy.Reason.MANUAL, LogPolicy.status(late, install, start, 1, false, true).reason)
        val p = LogPolicy.status(late, install, start, 1, true, false)
        assertTrue(p.active)
        assertEquals(LogPolicy.Reason.PERMANENT, p.reason)
        assertEquals(LogPolicy.OPEN_END, p.until)
    }

    @Test
    fun log_minutesAreClamped() {
        assertEquals(1, LogPolicy.clampMinutes(0))
        assertEquals(525_600, LogPolicy.clampMinutes(10_000_000))
    }

    @Test
    fun eta_unknownAtStart_thenProportional() {
        assertNull(Eta.remainingMs(0, 100, 10_000))
        assertNull(Eta.remainingMs(10, 100, 500))          // zu früh
        assertEquals(90_000L, Eta.remainingMs(10, 100, 10_000))
        assertEquals(0L, Eta.remainingMs(100, 100, 10_000))
        assertNull(Eta.remainingMs(5, 0, 10_000))
    }

    @Test
    fun copyState_elapsedFreezesAfterEnd() {
        val s = CopyState(running = false, finished = true, startedAt = 1_000L, endedAt = 61_000L)
        assertEquals(60_000L, s.elapsedMs(now = 999_999L))
        val r = CopyState(running = true, phase = Phase.COPYING, startedAt = 1_000L, copyStartedAt = 1_000L,
            bytesTotal = 1_000L, bytesDone = 250L)
        assertEquals(30_000L, r.remainingMs(now = 11_000L))
        assertEquals(25, r.percent)
    }

    @Test
    fun formats() {
        assertEquals("01:15", Formats.duration(75_000L))
        assertEquals("1:02:03", Formats.duration(3_723_000L))
        assertEquals("512 B", Formats.bytes(512L, Locale.ROOT))
        assertEquals("1.5 KB", Formats.bytes(1536L, Locale.ROOT))
        assertEquals("1,5 KB", Formats.bytes(1536L, Locale.GERMANY))
    }

    @Test
    fun uniqueName() {
        assertEquals("a.txt", Saf.uniqueName(setOf("b.txt"), "a.txt"))
        assertEquals("a (1).txt", Saf.uniqueName(setOf("a.txt"), "a.txt"))
        assertEquals("a (2).txt", Saf.uniqueName(setOf("a.txt", "a (1).txt"), "a.txt"))
        assertEquals("Ordner (1)", Saf.uniqueName(setOf("Ordner"), "Ordner"))
    }

    @Test
    fun elevenLanguages() {
        assertEquals(11, AppLocale.ALL.size)
        assertEquals(
            listOf("de", "en", "zh-CN", "hi", "es", "fr", "ar", "bn", "pt", "ru", "ur"),
            AppLocale.ALL.map { it.tag }
        )
        assertEquals(BuildConfig.DEFAULT_LANGUAGE, AppLocale.ordered().first().tag)
    }
}
