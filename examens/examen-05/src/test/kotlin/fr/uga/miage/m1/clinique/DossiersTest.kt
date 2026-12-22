package fr.uga.miage.m1.clinique

import fr.uga.miage.m1.clinique.audit.Journal
import fr.uga.miage.m1.clinique.configuration.creerDossiers
import fr.uga.miage.m1.clinique.dossiers.AccesRefuse
import fr.uga.miage.m1.clinique.hebergeur.DossiersDistants
import fr.uga.miage.m1.clinique.personnel.Employe
import fr.uga.miage.m1.clinique.personnel.Role
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class DossiersTest {
    private val medecin = Employe("Dr Roux", Role.MEDECIN)
    private val infirmier = Employe("Mme Colin", Role.INFIRMIER)
    private val administratif = Employe("M. Petit", Role.ADMINISTRATIF)

    private val journal = Journal()
    private var heure = 0L
    private var connexions = 0
    private val distant by lazy { DossiersDistants() }
    private val dossiers by lazy {
        creerDossiers({ connexions++; distant }, journal, { heure })
    }

    @Test
    fun `aucune connexion tant que personne ne demande rien`() {
        dossiers
        assertEquals(0, connexions)
    }

    @Test
    fun `la connexion n'est ouverte qu'une fois`() {
        dossiers.lire(12, medecin)
        dossiers.lire(13, medecin)
        dossiers.ajouterNote(12, "RAS", medecin)
        assertEquals(1, connexions)
    }

    @Test
    fun `un administratif est refuse sans appeler l'hebergeur`() {
        assertThrows<AccesRefuse> { dossiers.lire(12, administratif) }
        assertThrows<AccesRefuse> { dossiers.ajouterNote(12, "x", administratif) }
        assertEquals(0, connexions)
    }

    @Test
    fun `un infirmier lit mais n'ecrit pas`() {
        assertEquals("Mme Blanc", dossiers.lire(12, infirmier).patient)
        assertThrows<AccesRefuse> { dossiers.ajouterNote(12, "x", infirmier) }
        assertEquals(1, distant.appelsFactures)
    }

    @Test
    fun `une seconde lecture dans les 5 minutes n'est pas facturee`() {
        dossiers.lire(12, medecin)
        heure = 299_999
        dossiers.lire(12, infirmier)
        assertEquals(1, distant.appelsFactures)
    }

    @Test
    fun `un dossier est perime a 5 minutes exactement`() {
        dossiers.lire(12, medecin)
        heure = 300_000
        dossiers.lire(12, medecin)
        assertEquals(2, distant.appelsFactures)
    }

    @Test
    fun `les droits sont verifies meme si le dossier est disponible localement`() {
        dossiers.lire(12, medecin)
        assertThrows<AccesRefuse> { dossiers.lire(12, administratif) }
    }

    @Test
    fun `une note rend perime le seul dossier concerne`() {
        dossiers.lire(12, medecin)
        dossiers.lire(13, medecin)
        dossiers.ajouterNote(12, "Tension normale", medecin)
        assertEquals(listOf("Allergie pénicilline", "Tension normale"), dossiers.lire(12, medecin).notes)
        dossiers.lire(13, medecin)
        assertEquals(4, distant.appelsFactures)
    }

    @Test
    fun `toutes les demandes sont tracees`() {
        dossiers.lire(12, medecin)
        dossiers.lire(12, infirmier)
        assertThrows<AccesRefuse> { dossiers.ajouterNote(12, "x", administratif) }
        assertEquals(
            listOf(
                "LECTURE dossier=12 par=Dr Roux : OK",
                "LECTURE dossier=12 par=Mme Colin : OK",
                "ECRITURE dossier=12 par=M. Petit : REFUSE",
            ),
            journal.lignes,
        )
    }

    @Test
    fun `la trace est ecrite meme si l'hebergeur echoue`() {
        assertThrows<NoSuchElementException> { dossiers.lire(99, medecin) }
        assertEquals(listOf("LECTURE dossier=99 par=Dr Roux : OK"), journal.lignes)
    }
}
