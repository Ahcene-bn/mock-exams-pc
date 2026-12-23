package devis.chiffrage

/** Appelé par l'écran, avec des noms toujours différents et qui existent. Non modifiable. */
interface Devis {
    /** Crée un lot vide. [remise] en %. */
    fun lot(nom: String, remise: Int)

    /** Crée un poste. [prix] en centimes pour une unité. */
    fun poste(nom: String, quantite: Int, prix: Int, heures: Int)

    /** Place un lot ou un poste dans un lot. Appelé au plus une fois avec succès par [nom]. */
    fun placer(nom: String, lot: String)

    fun montant(nom: String): Int
    fun heures(nom: String): Int
}

class PlacementImpossible(nom: String, lot: String) : Exception("Impossible de placer $nom dans $lot")
