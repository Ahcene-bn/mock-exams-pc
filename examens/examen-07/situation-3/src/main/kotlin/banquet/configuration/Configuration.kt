package banquet.configuration

import banquet.edition.Editeur
import banquet.edition.EditeurHistorique
import banquet.salle.Honneur
import banquet.salle.Ronde

/** Table 1 : ronde, 2 places. Table 2 : d'honneur, 4 places, présidée par Mamie. */
fun creerEditeur(): Editeur = EditeurHistorique(mutableMapOf(1 to Ronde(2), 2 to Honneur(4, "Mamie")))
