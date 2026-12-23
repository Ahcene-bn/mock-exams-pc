package nordpay

/** Bibliothèque du fournisseur, livrée compilée. Non modifiable. */
class NordPay {
    var online = true

    /** Every request received, for debugging. */
    val journal = mutableListOf<String>()
    private var counter = 0

    /** Returns 0 when accepted, 51 for insufficient funds, 91 when offline, another code otherwise. */
    fun startTransaction(amountInCents: Long, currency: String): Int {
        journal.add("$amountInCents $currency")
        if (!online) return 91
        if (currency != "EUR") return 12
        if (amountInCents > 90000) return 5
        if (amountInCents > 30000) return 51
        counter++
        return 0
    }

    /** Reference of the last accepted transaction. */
    fun lastReference(): String = "NP-$counter"
}
