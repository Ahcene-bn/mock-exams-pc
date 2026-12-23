package banquet.edition

/** Non modifiable. */
interface Editeur {
    fun asseoir(nom: String, table: Int)
    fun vider(table: Int)
    fun annuler()
    fun variante(): Editeur
    fun plan(): String
}

class TableComplete(table: Int) : Exception("La table $table est complète")
