package com.happyappstudio.vntax.core.monetization

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdShelfTest {

    private val destroyed = mutableListOf<String>()
    private val shelf = AdShelf<String>(maxAge = 100) { destroyed += it }

    @Test
    fun reusesUnseenAdWhenNoNewAd() {
        shelf.put("A", 0)
        val a = shelf.take(1)!!
        assertNull(shelf.take(2))

        shelf.giveBack(a, 3)

        assertEquals("A", shelf.take(4)?.ad)
        assertEquals(emptyList<String>(), destroyed)
    }

    @Test
    fun neverShowsSeenAdAgain() {
        shelf.put("A", 0).isSeen = true

        shelf.giveBack(shelf.take(1)!!, 2)

        assertEquals(listOf("A"), destroyed)
        assertNull(shelf.take(3))
    }

    @Test
    fun prefersNewAdAndKeepsOnlyLatestUnseenAd() {
        shelf.put("A", 0)
        val a = shelf.take(1)!!
        shelf.put("B", 2)
        shelf.giveBack(a, 3)

        val b = shelf.take(4)!!
        assertEquals("B", b.ad)

        shelf.giveBack(b, 5)
        assertEquals(listOf("A"), destroyed)
        assertEquals("B", shelf.take(6)?.ad)
    }

    @Test
    fun destroysExpiredAds() {
        shelf.put("A", 0)
        val a = shelf.take(1)!!
        shelf.giveBack(a, 50)
        shelf.put("B", 0)

        assertNull(shelf.take(101))
        assertEquals(setOf("A", "B"), destroyed.toSet())

        shelf.put("C", 200)
        shelf.giveBack(shelf.take(201)!!, 301)
        assertEquals(3, destroyed.size)
        assertNull(shelf.take(302))
    }
}
