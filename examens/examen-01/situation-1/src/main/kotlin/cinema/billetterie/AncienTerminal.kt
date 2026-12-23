package cinema.billetterie

/** Terminal en fin de vie : il perd les centimes et ne refuse jamais rien. */
class AncienTerminal : Paiement {
    private var numero = 0

    override fun encaisser(montant: Double): Recu {
        numero++
        return Recu("T$numero", montant.toInt().toDouble())
    }
}
