package campus.configuration

import campus.guichet.Borne
import campus.guichet.Guichet
import campus.guichet.Secretariat
import campus.services.Coffre
import campus.services.Scolarite

fun creerBorne(scolarite: Scolarite, coffre: Coffre): Guichet = Borne(scolarite, coffre)

fun creerSecretariat(scolarite: Scolarite, coffre: Coffre): Guichet = Secretariat(coffre)
