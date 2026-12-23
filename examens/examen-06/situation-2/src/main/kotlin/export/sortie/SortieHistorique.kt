package export.sortie

/** À refaire. */
class SortieHistorique(
    private val disque: Disque,
    private val reduire: Boolean,
    private val chiffrer: Boolean,
    private val signer: Boolean
) : Sortie {
    override fun ecrire(texte: String) {
        var resultat = texte
        if (signer) resultat = "$resultat#${resultat.length}"
        if (chiffrer) resultat = decaler(resultat)
        if (reduire) resultat = reduire(resultat)
        disque.ecrire(resultat)
    }
}
