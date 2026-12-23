package clinique

import clinique.configuration.creerDossiers
import clinique.dossiers.Agent
import clinique.dossiers.ArchiveCentrale
import clinique.dossiers.Journal
import clinique.ecran.Ecran

fun main() {
    val archive = ArchiveCentrale()
    val journal = Journal()
    val dossiers = creerDossiers(archive, journal)
    val roy = Ecran(dossiers, Agent("Roy", "CARDIO", true))
    val blanc = Ecran(dossiers, Agent("Blanc", "PEDIATRIE", false))

    println(roy.ouvrir("CARDIO-12"))
    println(roy.ouvrir("CARDIO-12"))
    println(blanc.ouvrir("CARDIO-12"))
    println("Appels facturés : ${archive.appels}")
    println("Journal : ${journal.lignes}")
}
