package fr.uga.miage.m1.assurance

import fr.uga.miage.m1.assurance.configuration.creerPortefeuille
import fr.uga.miage.m1.assurance.contrats.Contrat
import fr.uga.miage.m1.assurance.contrats.ContratAuto
import fr.uga.miage.m1.assurance.contrats.ContratHabitation
import fr.uga.miage.m1.assurance.contrats.ContratSante
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PortefeuilleTest {
    private val auto = ContratAuto("A1", "AB-123-CD", 5, jeuneConducteur = false)
    private val jeune = ContratAuto("A2", "EF-456-GH", 5, jeuneConducteur = true)
    private val maison = ContratHabitation("H1", 100, piscine = true)
    private val studio = ContratHabitation("H2", 20, piscine = false)
    private val sante = ContratSante("S1", listOf("Camille", "Sacha"))

    private fun portefeuille(vararg contrats: Contrat) =
        creerPortefeuille().apply { contrats.forEach(::ajouter) }

    @Test
    fun `un portefeuille vide ne produit rien`() {
        val vide = portefeuille()
        assertEquals(0, vide.primeTotaleCentimes())
        assertEquals("", vide.exporter())
        assertEquals(emptyList(), vide.anomalies())
    }

    @Test
    fun `chaque type de contrat a sa prime`() {
        assertEquals(40000, portefeuille(auto).primeTotaleCentimes())
        assertEquals(60000, portefeuille(jeune).primeTotaleCentimes())
        assertEquals(20000, portefeuille(maison).primeTotaleCentimes())
        assertEquals(3000, portefeuille(studio).primeTotaleCentimes())
        assertEquals(96000, portefeuille(sante).primeTotaleCentimes())
    }

    @Test
    fun `la prime totale additionne tous les contrats`() {
        val tous = portefeuille(auto, jeune, maison, studio, sante)
        assertEquals(219000, tous.primeTotaleCentimes())
        assertEquals(219000, tous.primeTotaleCentimes(), "un second calcul doit donner le même total")
    }

    @Test
    fun `l'export suit l'ordre d'ajout`() {
        assertEquals("SANTE;S1;2\nAUTO;A1;AB-123-CD;5\nHAB;H1;100", portefeuille(sante, auto, maison).exporter())
    }

    @Test
    fun `l'export ne divulgue pas les beneficiaires`() {
        assertFalse("Camille" in portefeuille(sante).exporter())
    }

    @Test
    fun `les anomalies dependent du type de contrat`() {
        val suspects = portefeuille(
            auto,
            ContratAuto("A3", "XX", 0, jeuneConducteur = false),
            ContratHabitation("H3", 8, piscine = false),
            ContratSante("S2", emptyList()),
        )
        assertEquals(
            listOf(
                "A3 : puissance invalide",
                "H3 : surface sous le minimum légal",
                "S2 : aucun bénéficiaire",
            ),
            suspects.anomalies(),
        )
    }
}
