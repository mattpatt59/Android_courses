package fr.telec.courses.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MiseAJourTest {

    @Test
    fun nouvelle_version() {
        assertEquals(
            MiseAJour.Etat.Disponible("0.2.0"),
            MiseAJour.interpreter("""{"tag_name":"v0.2.0"}""", "0.1.0"),
        )
    }

    @Test
    fun a_jour() {
        assertEquals(MiseAJour.Etat.AJour, MiseAJour.interpreter("""{"tag_name":"v0.1.0"}""", "0.1.0"))
        assertEquals(MiseAJour.Etat.AJour, MiseAJour.interpreter("""{"tag_name":"v0.1.0"}""", "0.2.0"))
    }

    @Test
    fun reponse_illisible() {
        for (json in listOf("", "<html>", "{}", """{"tag_name":"test"}""")) {
            assertTrue(MiseAJour.interpreter(json, "0.1.0") is MiseAJour.Etat.Erreur)
        }
    }
}
