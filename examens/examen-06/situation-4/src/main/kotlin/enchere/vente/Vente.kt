package enchere.vente

/** Utilisée par les écrans. Non modifiable. */
interface Vente {
    fun encherir(nom: String, montant: Int)

    /** Un coup de marteau. */
    fun sonner(nom: String)
    fun prix(): Int
    fun gagnant(): String?

    /** OUVERTE, DERNIER APPEL ou CLOSE. */
    fun moment(): String
}

class OffreRefusee(montant: Int) : Exception("offre trop basse : $montant")

class VenteClose : Exception("vente close")
