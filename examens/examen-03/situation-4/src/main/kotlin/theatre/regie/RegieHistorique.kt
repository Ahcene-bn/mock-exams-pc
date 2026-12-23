package theatre.regie

import theatre.materiel.Console

/** À refaire. */
class RegieHistorique(private val console: Console) : Regie {
    private var numero = 0

    override fun go() {
        numero++
        when (numero) {
            1 -> console.regler("scène", 80)
            2 -> {
                console.regler("scène", 20)
                console.jouer("tonnerre")
                console.regler("fond", 100)
                console.regler("scène", 60)
            }
            3 -> console.jouer("silence")
        }
    }

    override fun retour() {
        numero--
        console.regler("scène", 0)
        console.regler("fond", 0)
    }
}
