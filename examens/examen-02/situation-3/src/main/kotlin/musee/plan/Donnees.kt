package musee.plan

/**
 * Le plan réel, dans l'ordre :
 *
 * Musée
 *   Aile Renaissance
 *     Salle 1 : Vénus (4 min), Portrait (2 min)
 *     Aile Dessins
 *       Salle 2 : Étude (1 min)
 *   Salle Accueil : Fresque (8 min)
 *   Salle Travaux : vide
 *
 * L'ancien modèle ne sait pas ranger une aile dans une aile, ni une salle hors d'une aile.
 */
fun ailesDuMusee(): List<Aile> = listOf(
    Aile("Renaissance", listOf(Salle("1", listOf(Oeuvre("Vénus", 4), Oeuvre("Portrait", 2))))),
    Aile("Dessins", listOf(Salle("2", listOf(Oeuvre("Étude", 1))))),
    Aile("Divers", listOf(Salle("Accueil", listOf(Oeuvre("Fresque", 8))), Salle("Travaux", listOf())))
)
