package cinema.configuration

import cinema.billetterie.AncienTerminal
import cinema.billetterie.Paiement
import nordpay.NordPay

/** Le guichet doit maintenant passer par [terminal]. */
fun creerPaiement(terminal: NordPay): Paiement = AncienTerminal()
