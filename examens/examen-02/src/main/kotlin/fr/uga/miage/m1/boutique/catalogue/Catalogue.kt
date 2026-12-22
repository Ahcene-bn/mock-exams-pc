package fr.uga.miage.m1.boutique.catalogue

class ArticleInconnu(nom: String) : RuntimeException("Article inconnu : $nom")

/** Les produits en vente cette semaine. */
class Catalogue {
    private val articles = listOf(
        Article("Noix de Grenoble", 2),
        Article("Bleu du Vercors", 1),
        Article("Caisse de pommes", 9),
        Article("Miel de montagne", 1),
    ).associateBy { it.nom }

    fun trouver(nom: String): Article = articles[nom] ?: throw ArticleInconnu(nom)
}
