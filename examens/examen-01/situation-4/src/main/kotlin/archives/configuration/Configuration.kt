package archives.configuration

import archives.fonds.fondsPerrin
import archives.service.Archiviste
import archives.service.ArchivisteHistorique

/** Rend le service branché sur le fonds de démonstration. */
fun creerArchiviste(): Archiviste = ArchivisteHistorique(fondsPerrin())
