package carte.recherche

/** Utilisée par tous les écrans. Non modifiable. */
interface Geocodeur {
    /** Rend la position, ou lève AdresseInconnue ou QuotaAtteint. */
    fun position(adresse: String): Position
}

data class Position(val latitude: Double, val longitude: Double)

class AdresseInconnue(adresse: String) : Exception("Adresse inconnue : $adresse")

class QuotaAtteint : Exception("Nombre d'appels du jour atteint")
