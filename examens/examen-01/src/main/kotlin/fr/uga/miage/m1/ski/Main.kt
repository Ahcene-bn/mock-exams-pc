package fr.uga.miage.m1.ski

import fr.uga.miage.m1.ski.configuration.creerRegie
import fr.uga.miage.m1.ski.exploitation.Equipement
import fr.uga.miage.m1.ski.journal.Journal
import fr.uga.miage.m1.ski.materiel.EcranCaisse
import fr.uga.miage.m1.ski.materiel.PasserelleSms
import fr.uga.miage.m1.ski.materiel.Sirene
import fr.uga.miage.m1.ski.meteo.LecteurReleves

/** Rejoue la journée de samedi. Avec le code actuel, le programme plante à 11:00. */
fun main() {
    val journal = Journal()
    val sms = PasserelleSms(journal)
    val regie = creerRegie(EcranCaisse(journal), sms, Sirene(journal))
    Equipement.entries.forEach(regie::mettreEnService)

    for ((heure, releve) in LecteurReleves("samedi.csv").lire()) {
        if (heure == "11:00") sms.enPanne = true
        if (heure == "12:00") regie.retirer(Equipement.ECRAN)
        journal.lignes.clear()
        regie.nouveauReleve(releve)
        println("$heure  ${journal.lignes}")
    }
}
