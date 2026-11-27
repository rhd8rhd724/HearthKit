package dev.hearthkit.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeRulesTest {

    @Test
    fun `missing or blank name falls back to the default`() {
        assertEquals(HomeRules.DEFAULT_NAME, HomeRules.normalize(null))
        assertEquals(HomeRules.DEFAULT_NAME, HomeRules.normalize("   "))
    }

    @Test
    fun `names are trimmed and lowercased`() {
        assertEquals("base", HomeRules.normalize("  Base "))
        assertEquals("mine_2", HomeRules.normalize("MINE_2"))
    }

    @Test
    fun `invalid names are rejected`() {
        assertNull(HomeRules.normalize("my.home"))
        assertNull(HomeRules.normalize("two words"))
        assertNull(HomeRules.normalize("a".repeat(HomeRules.MAX_NAME_LENGTH + 1)))
    }

    @Test
    fun `new home is allowed only below the limit`() {
        assertTrue(HomeRules.canCreate(setOf("a"), "b", limit = 2))
        assertFalse(HomeRules.canCreate(setOf("a", "b"), "c", limit = 2))
    }

    @Test
    fun `overwriting an existing home ignores the limit`() {
        assertTrue(HomeRules.canCreate(setOf("a", "b"), "a", limit = 2))
    }
}
