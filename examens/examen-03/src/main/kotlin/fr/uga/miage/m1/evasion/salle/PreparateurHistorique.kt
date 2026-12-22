package fr.uga.miage.m1.evasion.salle

import fr.uga.miage.m1.evasion.elements.Decor
import fr.uga.miage.m1.evasion.elements.Enigme
import fr.uga.miage.m1.evasion.elements.Serrure
import fr.uga.miage.m1.evasion.pharaon.DecorPharaon
import fr.uga.miage.m1.evasion.pharaon.EnigmePharaon
import fr.uga.miage.m1.evasion.pharaon.SerrurePharaon

/** Code actuel : à refaire. */
class PreparateurHistorique : Organisateur {
    override fun preparer(theme: String): Salle {
        val decor = decor(theme)
        val enigme = enigme(theme)
        val serrure = serrure(theme)
        return object : Salle {
            override fun ambiance() = "${decor.description} — ${enigme.enonce}"
            override fun tenter(reponse: String) =
                if (enigme.estJuste(reponse)) serrure.ouvrir() else "Mauvaise réponse"
        }
    }

    private fun decor(theme: String): Decor =
        if (theme == "PHARAON") DecorPharaon() else throw ThemeInconnu(theme)

    private fun enigme(theme: String): Enigme =
        if (theme == "PHARAON") EnigmePharaon() else throw ThemeInconnu(theme)

    private fun serrure(theme: String): Serrure =
        if (theme == "PHARAONS") SerrurePharaon() else SerrureParDefaut()

    private class SerrureParDefaut : Serrure {
        override fun ouvrir() = "Le sas se dépressurise et s'ouvre"
    }
}
