package sondage.edition

/** À refaire. */
class EditeurHistorique : Editeur, Sondage {
    private var texte = ""
    private var niveau = 0
    private var nombre = 0

    override fun section(titre: String) {
        texte += "  ".repeat(niveau) + "$titre :\n"
        niveau++
    }

    override fun question(texte: String, obligatoire: Boolean) {
        this.texte += "  ".repeat(niveau) + "- $texte\n"
        nombre++
    }

    override fun fin() {
        niveau--
    }

    override fun publier(): Sondage = this

    override fun texte(): String = texte.trimEnd()

    override fun questions(): Int = nombre

    // TODO on ne sait plus quelles questions sont obligatoires
    override fun minutes(): Int = nombre * 2
}
