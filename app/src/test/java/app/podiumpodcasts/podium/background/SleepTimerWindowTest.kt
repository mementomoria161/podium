package app.podiumpodcasts.podium.background

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerWindowTest {
    private fun t(h: Int, m: Int = 0) = h * 60 + m

    @Test
    fun windowAcrossMidnight() {
        assertTrue(isInSleepTimerWindow(t(23), t(22), t(6)))
        assertTrue(isInSleepTimerWindow(t(2), t(22), t(6)))
        assertTrue(isInSleepTimerWindow(t(22), t(22), t(6)))
        assertFalse(isInSleepTimerWindow(t(6), t(22), t(6)))
        assertFalse(isInSleepTimerWindow(t(12), t(22), t(6)))
    }

    @Test
    fun windowSameDay() {
        assertTrue(isInSleepTimerWindow(t(14, 30), t(13), t(15)))
        assertFalse(isInSleepTimerWindow(t(15), t(13), t(15)))
        assertFalse(isInSleepTimerWindow(t(12, 59), t(13), t(15)))
    }
}
