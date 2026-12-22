package fr.uga.miage.m1.recharge

import fr.uga.miage.m1.recharge.borne.ActionRefusee
import fr.uga.miage.m1.recharge.configuration.creerBorne
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class BorneTest {
    private val borne by lazy { creerBorne() }

    private fun refuse(affichage: String, vararg actions: () -> Unit) = actions.forEach {
        assertThrows<ActionRefusee> { it() }
        assertEquals(affichage, borne.afficheur(), "une action refusée ne doit rien changer")
    }

    @Test
    fun `parcours complet`() {
        assertEquals("Branchez votre véhicule", borne.afficheur())
        borne.brancher()
        assertEquals("Présentez votre badge", borne.afficheur())
        borne.badger("UGA-1")
        assertEquals("Charge en cours : 0 Wh", borne.afficheur())
        borne.fournir(1000)
        borne.fournir(500)
        assertEquals("Charge en cours : 1500 Wh", borne.afficheur())
        borne.badger("UGA-1")
        assertEquals("Terminé : 1500 Wh, débranchez", borne.afficheur())
        borne.debrancher()
        assertEquals("Branchez votre véhicule", borne.afficheur())
    }

    @Test
    fun `le compteur repart de zero pour le vehicule suivant`() {
        borne.brancher(); borne.badger("UGA-1"); borne.fournir(10); borne.badger("UGA-1"); borne.debrancher()
        borne.brancher(); borne.badger("UGA-2")
        assertEquals("Charge en cours : 0 Wh", borne.afficheur())
    }

    @Test
    fun `on peut renoncer avant de badger`() {
        borne.brancher()
        borne.debrancher()
        assertEquals("Branchez votre véhicule", borne.afficheur())
    }

    @Test
    fun `refus sur une borne inutilisee`() = refuse(
        "Branchez votre véhicule",
        { borne.badger("UGA-1") }, { borne.fournir(1) }, { borne.debrancher() }, { borne.reinitialiser() },
    )

    @Test
    fun `refus avant le badge`() {
        borne.brancher()
        refuse(
            "Présentez votre badge",
            { borne.brancher() }, { borne.badger("VISA-1") }, { borne.fournir(1) }, { borne.reinitialiser() },
        )
    }

    @Test
    fun `refus pendant la charge`() {
        borne.brancher(); borne.badger("UGA-1"); borne.fournir(7)
        refuse(
            "Charge en cours : 7 Wh",
            { borne.brancher() }, { borne.badger("UGA-2") }, { borne.debrancher() }, { borne.reinitialiser() },
        )
    }

    @Test
    fun `refus une fois la charge terminee`() {
        borne.brancher(); borne.badger("UGA-1"); borne.fournir(7); borne.badger("UGA-1")
        refuse(
            "Terminé : 7 Wh, débranchez",
            { borne.brancher() }, { borne.badger("UGA-1") }, { borne.fournir(1) }, { borne.reinitialiser() },
        )
    }

    @Test
    fun `une panne peut survenir a tout moment`() {
        val etapes = listOf<() -> Unit>(
            {}, { borne.brancher() }, { borne.badger("UGA-1") }, { borne.badger("UGA-1") },
        )
        for (n in 1..etapes.size) {
            etapes.take(n).forEach { it() }
            borne.signalerPanne()
            assertEquals("Hors service", borne.afficheur())
            borne.reinitialiser()
            assertEquals("Branchez votre véhicule", borne.afficheur())
        }
    }

    @Test
    fun `une borne en panne refuse tout sauf la reinitialisation`() {
        borne.signalerPanne()
        borne.signalerPanne()
        refuse(
            "Hors service",
            { borne.brancher() }, { borne.badger("UGA-1") }, { borne.fournir(1) }, { borne.debrancher() },
        )
        borne.reinitialiser()
        assertEquals("Branchez votre véhicule", borne.afficheur())
    }
}
