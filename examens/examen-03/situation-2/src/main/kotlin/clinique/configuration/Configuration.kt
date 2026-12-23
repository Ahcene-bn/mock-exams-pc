package clinique.configuration

import clinique.dossiers.ArchiveCentrale
import clinique.dossiers.Dossiers
import clinique.dossiers.Journal

/** Aujourd'hui les écrans parlent directement à l'archive. */
fun creerDossiers(archive: ArchiveCentrale, journal: Journal): Dossiers = archive
