package archives.service

import archives.fonds.Dossier

/** À refaire. */
class ArchivisteHistorique(private val fonds: Dossier) : Archiviste {

    override fun pages(): Int {
        var total = 0
        for (l in fonds.lettres) total += l.pages
        total += fonds.photos.size
        for (d in fonds.dossiers) {
            for (l in d.lettres) total += l.pages
            total += d.photos.size
        }
        return total
    }

    override fun communicables(annee: Int): List<String> {
        val titres = mutableListOf<String>()
        for (l in fonds.lettres) if (annee - l.annee >= 75) titres.add(l.titre)
        for (d in fonds.dossiers) {
            for (l in d.lettres) if (annee - l.annee >= 75) titres.add(l.titre)
            // TODO les photos ont été oubliées
        }
        return titres
    }

    override fun export(): String {
        var texte = "[${fonds.titre}]\n"
        for (l in fonds.lettres) texte += "  ${l.titre} (${l.pages} p.)\n"
        for (d in fonds.dossiers) texte += "  [${d.titre}]\n"
        return texte.trimEnd()
    }
}
