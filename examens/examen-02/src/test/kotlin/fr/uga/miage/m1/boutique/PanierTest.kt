package fr.uga.miage.m1.boutique

import fr.uga.miage.m1.boutique.catalogue.Article
import fr.uga.miage.m1.boutique.configuration.creerPanier
import fr.uga.miage.m1.boutique.livraison.LivraisonImpossible
import fr.uga.miage.m1.boutique.livraison.ModeInconnu
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class PanierTest {
    private fun panier(distanceKm: Int, vararg poids: Int) = creerPanier(distanceKm).apply {
        poids.forEach { ajouter(Article("article", it)) }
    }

    @Test
    fun `le relais est le mode par defaut`() {
        val panier = panier(10, 2, 3)
        assertEquals(350, panier.fraisCentimes())
        assertEquals(4, panier.delaiJours())
    }

    @Test
    fun `le relais coute plus cher au dela de 5 kg`() {
        assertEquals(600, panier(10, 6).fraisCentimes())
    }

    @Test
    fun `le velo est facture au kilometre`() {
        val panier = panier(8, 2)
        panier.choisirLivraison("VELO")
        assertEquals(800, panier.fraisCentimes())
        assertEquals(1, panier.delaiJours())
    }

    @Test
    fun `le camion depend de la distance et du poids`() {
        val panier = panier(201, 30)
        panier.choisirLivraison("CAMION")
        assertEquals(5120, panier.fraisCentimes())
        assertEquals(3, panier.delaiJours())
        val proche = panier(200, 30)
        proche.choisirLivraison("CAMION")
        assertEquals(2, proche.delaiJours())
    }

    @Test
    fun `le velo accepte les limites exactes`() {
        val panier = panier(15, 10)
        panier.choisirLivraison("VELO")
        assertEquals(1150, panier.fraisCentimes())
    }

    @Test
    fun `le velo refuse un colis trop lourd ou trop loin`() {
        listOf(panier(5, 11), panier(16, 1)).forEach {
            it.choisirLivraison("VELO")
            assertThrows<LivraisonImpossible> { it.fraisCentimes() }
            assertThrows<LivraisonImpossible> { it.delaiJours() }
        }
    }

    @Test
    fun `les frais suivent les articles ajoutes apres le choix`() {
        val panier = panier(5, 2)
        panier.choisirLivraison("CAMION")
        assertEquals(920, panier.fraisCentimes())
        panier.ajouter(Article("fromage", 8))
        assertEquals(1000, panier.fraisCentimes())
    }

    @Test
    fun `un code inconnu ne change pas le choix`() {
        val panier = panier(5, 2)
        panier.choisirLivraison("VELO")
        assertThrows<ModeInconnu> { panier.choisirLivraison("FUSEE") }
        assertEquals(650, panier.fraisCentimes())
    }

    @Test
    fun `le comparatif ne garde que les modes possibles`() {
        assertEquals(mapOf("RELAIS" to 350, "VELO" to 650, "CAMION" to 920), panier(5, 2).comparatif())
        val lourd = panier(5, 20)
        assertEquals(mapOf("RELAIS" to 600, "CAMION" to 1100), lourd.comparatif())
        assertEquals(600, lourd.fraisCentimes())
    }
}
