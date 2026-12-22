package fr.uga.miage.m1.ski

import fr.uga.miage.m1.ski.configuration.creerRegie
import fr.uga.miage.m1.ski.exploitation.Equipement
import fr.uga.miage.m1.ski.journal.Journal
import fr.uga.miage.m1.ski.materiel.EcranCaisse
import fr.uga.miage.m1.ski.materiel.PasserelleSms
import fr.uga.miage.m1.ski.materiel.Sirene
import fr.uga.miage.m1.ski.meteo.Releve
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class RegieTest {
    private val journal = Journal()
    private val sms = PasserelleSms(journal)
    private val regie by lazy { creerRegie(EcranCaisse(journal), sms, Sirene(journal)) }

    private val calme = Releve(10, 0)
    private val tempete = Releve(95, 10)
    private val texteSms = "SMS Risque FORT : fermeture des pistes"

    @Test
    fun `sans equipement en service rien ne se passe`() {
        regie.nouveauReleve(tempete)
        assertEquals(emptyList(), journal.lignes)
    }

    @Test
    fun `les equipements sont servis dans l'ordre de mise en service`() {
        regie.mettreEnService(Equipement.SIRENE)
        regie.mettreEnService(Equipement.ECRAN)
        regie.mettreEnService(Equipement.SMS)
        regie.nouveauReleve(tempete)
        assertEquals(listOf("SIRENE ON", "ECRAN vent=95 neige=10 risque=FORT", texteSms), journal.lignes)
    }

    @Test
    fun `une double mise en service ne double pas l'affichage`() {
        regie.mettreEnService(Equipement.ECRAN)
        regie.mettreEnService(Equipement.ECRAN)
        regie.nouveauReleve(calme)
        assertEquals(listOf("ECRAN vent=10 neige=0 risque=FAIBLE"), journal.lignes)
    }

    @Test
    fun `un equipement retire ne recoit plus rien`() {
        regie.mettreEnService(Equipement.ECRAN)
        regie.nouveauReleve(calme)
        regie.retirer(Equipement.ECRAN)
        regie.nouveauReleve(tempete)
        assertEquals(1, journal.lignes.size)
    }

    @Test
    fun `un equipement ne recoit que les releves suivant sa mise en service`() {
        regie.nouveauReleve(calme)
        regie.mettreEnService(Equipement.ECRAN)
        assertEquals(emptyList(), journal.lignes)
        regie.nouveauReleve(tempete)
        assertEquals(listOf("ECRAN vent=95 neige=10 risque=FORT"), journal.lignes)
    }

    @Test
    fun `un releve identique au precedent est ignore`() {
        regie.mettreEnService(Equipement.ECRAN)
        regie.nouveauReleve(calme)
        regie.nouveauReleve(calme.copy())
        assertEquals(1, journal.lignes.size)
    }

    @Test
    fun `une panne SMS n'empeche pas la sirene de sonner`() {
        sms.enPanne = true
        regie.mettreEnService(Equipement.SMS)
        regie.mettreEnService(Equipement.SIRENE)
        regie.nouveauReleve(tempete)
        assertEquals(listOf("SIRENE ON"), journal.lignes)
    }

    @Test
    fun `la sirene ne sonne qu'une fois puis s'arrete`() {
        regie.mettreEnService(Equipement.SIRENE)
        regie.nouveauReleve(calme)
        regie.nouveauReleve(tempete)
        regie.nouveauReleve(Releve(100, 10))
        regie.nouveauReleve(calme)
        assertEquals(listOf("SIRENE ON", "SIRENE OFF"), journal.lignes)
    }
}
