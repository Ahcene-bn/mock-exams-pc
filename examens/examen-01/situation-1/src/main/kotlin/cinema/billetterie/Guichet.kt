package cinema.billetterie

/** Non modifiable. */
class Guichet(private val paiement: Paiement) {

    fun vendre(places: Int): String =
        try {
            val recu = paiement.encaisser(places * 9.95)
            "$places place(s), reçu ${recu.numero} : ${"%.2f".format(recu.montant)} euros"
        } catch (e: PaiementRefuse) {
            "$places place(s), paiement refusé : ${e.message}"
        }
}
