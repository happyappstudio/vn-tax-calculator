package com.happyappstudio.vntax.core.monetization

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPacingTest {

    @Test
    fun backoffGrowsAndResets() {
        val backoff = AdBackoff(firstDelay = 30, maxDelay = 100)
        assertTrue(backoff.canRequest(0))

        backoff.onFailed(0)
        assertFalse(backoff.canRequest(29))
        assertTrue(backoff.canRequest(30))

        backoff.onFailed(30)
        assertFalse(backoff.canRequest(89))
        assertTrue(backoff.canRequest(90))

        repeat(50) { backoff.onFailed(90) }
        assertTrue(backoff.canRequest(190))

        backoff.onLoaded()
        assertTrue(backoff.canRequest(0))
    }

    @Test
    fun interstitialNeedsFinishedTaskAndInterval() {
        val pacer = InterstitialPacer(minInterval = 120)
        assertFalse(pacer.shouldShow(0))

        pacer.onTaskFinished()
        assertTrue(pacer.shouldShow(5))

        pacer.onShown(5)
        assertFalse(pacer.shouldShow(500))

        pacer.onTaskFinished()
        assertFalse(pacer.shouldShow(124))
        assertTrue(pacer.shouldShow(125))
    }
}
