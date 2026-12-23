package banquet.edition

import banquet.salle.Ronde
import banquet.salle.Table

/** À refaire. */
class EditeurHistorique(private val tables: MutableMap<Int, Table>) : Editeur {
    private var derniereAction = ""
    private var derniereTable = 0

    override fun asseoir(nom: String, table: Int) {
        tables.getValue(table).invites.add(nom)
        derniereAction = "asseoir"
        derniereTable = table
    }

    override fun vider(table: Int) {
        tables.getValue(table).vider()
        derniereAction = "vider"
        derniereTable = table
    }

    override fun annuler() {
        if (derniereAction == "asseoir") {
            tables.getValue(derniereTable).invites.removeLast()
        } else if (derniereAction == "vider") {
            // on ne sait plus qui était assis
            tables[derniereTable] = Ronde(8)
        }
    }

    override fun variante(): Editeur = EditeurHistorique(tables)

    override fun plan(): String = tables.map { (numero, table) -> "$numero ${table.texte()}" }.joinToString(" | ")
}
