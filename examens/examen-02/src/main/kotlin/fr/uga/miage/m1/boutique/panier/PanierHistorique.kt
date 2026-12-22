package fr.uga.miage.m1.boutique.panier

import fr.uga.miage.m1.boutique.catalogue.Article

/** Code actuel : à refaire. */
class PanierHistorique(private val distanceKm: Int) : Panier {
    private val articles = mutableListOf<Article>()
    private var mode = "RELAIS"

    override fun ajouter(article: Article) {
        articles += article
    }

    override fun choisirLivraison(code: String) {
        mode = code
    }

    override fun fraisCentimes(): Int {
        val poids = articles.sumOf { it.poidsKg }
        return when (mode) {
            "RELAIS" -> if (poids <= 5) 350 else 600
            "VELO" -> 400 + 50 * distanceKm
            "CAMION" -> 800 + 20 * distanceKm + 10 * poids
            else -> 0
        }
    }

    override fun delaiJours(): Int = when (mode) {
        "RELAIS" -> 4
        "CAMION" -> if (distanceKm > 200) 3 else 2
        else -> 0
    }

    override fun comparatif(): Map<String, Int> {
        val resultat = mutableMapOf<String, Int>()
        for (code in listOf("RELAIS", "VELO", "CAMION")) {
            mode = code
            resultat[code] = fraisCentimes()
        }
        return resultat
    }
}
