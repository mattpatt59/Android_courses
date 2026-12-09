package fr.telec.courses.logique

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionTest {

    @Test
    fun lecture() {
        assertEquals(listOf(1, 2, 0), Version.lire("v1.2.0"))
        assertEquals(listOf(0, 1), Version.lire(" 0.1 "))
        assertNull(Version.lire(""))
        assertNull(Version.lire("derniere"))
        assertNull(Version.lire("1.2.0-beta"))
        assertNull(Version.lire("1.-2"))
    }

    @Test
    fun comparaison() {
        assertTrue(Version.plusRecente(listOf(0, 2, 0), listOf(0, 1, 9)))
        assertTrue(Version.plusRecente(listOf(0, 10), listOf(0, 9)))
        assertTrue(Version.plusRecente(listOf(1, 0, 1), listOf(1)))
        assertFalse(Version.plusRecente(listOf(1), listOf(1, 0, 0)))
        assertFalse(Version.plusRecente(listOf(0, 9, 9), listOf(1, 0, 0)))
    }
}
