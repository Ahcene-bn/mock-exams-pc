package fr.uga.miage.m1.clinique.configuration

import fr.uga.miage.m1.clinique.audit.Journal
import fr.uga.miage.m1.clinique.dossiers.Dossiers

/**
 * Rend l'objet que reçoivent les quinze écrans. Gardez la signature, changez le corps.
 *
 * @param ouvrirConnexion crée l'accès à l'hébergeur ; ouvre la connexion dès qu'on l'appelle
 * @param maintenant heure courante en millisecondes
 */
@Suppress("UNUSED_PARAMETER")
fun creerDossiers(
    ouvrirConnexion: () -> Dossiers,
    journal: Journal,
    maintenant: () -> Long,
): Dossiers = ouvrirConnexion()
