package fr.uga.miage.m1.evasion

import fr.uga.miage.m1.evasion.configuration.creerOrganisateur
import fr.uga.miage.m1.evasion.salle.ThemeInconnu
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotSame

class OrganisateurTest {
    private val organisateur by lazy { creerOrganisateur() }

    @Test
    fun `la salle Pharaon est coherente`() {
        val salle = organisateur.preparer("PHARAON")
        assertEquals(
            "Un tombeau égyptien éclairé à la torche — Quel animal garde les pyramides de Gizeh ?",
            salle.ambiance(),
        )
        assertEquals("Le sarcophage pivote lentement", salle.tenter(" Sphinx "))
    }

    @Test
    fun `la salle Espace est coherente`() {
        val salle = organisateur.preparer("ESPACE")
        assertEquals(
            "Une station orbitale silencieuse — Quelle planète est surnommée la planète rouge ?",
            salle.ambiance(),
        )
        assertEquals("Le sas se dépressurise et s'ouvre", salle.tenter(" MARS "))
    }

    @Test
    fun `une mauvaise reponse n'ouvre pas la serrure`() {
        assertEquals("Mauvaise réponse", organisateur.preparer("ESPACE").tenter("sphinx"))
        assertEquals("Mauvaise réponse", organisateur.preparer("PHARAON").tenter("mars"))
    }

    @Test
    fun `un theme inconnu est refuse`() {
        assertThrows<ThemeInconnu> { organisateur.preparer("DINOSAURES") }
    }

    @Test
    fun `deux salles preparees sont distinctes`() {
        assertNotSame(organisateur.preparer("ESPACE"), organisateur.preparer("ESPACE"))
    }
}
