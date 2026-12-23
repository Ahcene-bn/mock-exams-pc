package boutique.livraison

/** Non modifiable. */
data class Envoi(val poidsKg: Int, val distanceKm: Int)

class LivraisonImpossible(code: String) : Exception("Livraison impossible : $code")

class ModeInconnu(code: String) : Exception("Mode inconnu : $code")
