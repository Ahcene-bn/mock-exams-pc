package fr.uga.miage.m1.clinique

import fr.uga.miage.m1.clinique.audit.Journal
import fr.uga.miage.m1.clinique.configuration.creerDossiers
import fr.uga.miage.m1.clinique.ecrans.EcranConsultation
import fr.uga.miage.m1.clinique.ecrans.EcranSaisie
import fr.uga.miage.m1.clinique.hebergeur.DossiersDistants
import fr.uga.miage.m1.clinique.personnel.Employe
import fr.uga.miage.m1.clinique.personnel.Role

fun main() {
    val medecin = Employe("Dr Roux", Role.MEDECIN)
    val infirmier = Employe("Mme Colin", Role.INFIRMIER)
    val administratif = Employe("M. Petit", Role.ADMINISTRATIF)

    val journal = Journal()
    val dossiers = creerDossiers(::DossiersDistants, journal, System::currentTimeMillis)
    val consultation = EcranConsultation(dossiers)
    val saisie = EcranSaisie(dossiers)

    println("Le poste a démarré")
    consultation.ouvrir(12, administratif)
    consultation.ouvrir(12, medecin)
    consultation.ouvrir(12, infirmier)
    saisie.noter(12, "Tension normale", infirmier)
    saisie.noter(12, "Tension normale", medecin)
    consultation.ouvrir(12, infirmier)

    println("--- Journal d'audit ---")
    journal.lignes.forEach(::println)
}
