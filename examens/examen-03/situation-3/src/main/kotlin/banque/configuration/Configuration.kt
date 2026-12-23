package banque.configuration

import banque.compta.Comptabilite
import banque.importation.Importateur
import banque.importation.ImportateurHistorique

fun creerImportateur(compta: Comptabilite): Importateur = ImportateurHistorique(compta)
