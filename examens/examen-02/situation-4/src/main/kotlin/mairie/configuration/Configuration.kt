package mairie.configuration

import mairie.guichet.Guichet
import mairie.guichet.GuichetHistorique

/** Ouvre un nouveau guichet. Appelée plusieurs fois par jour. */
fun creerGuichet(): Guichet = GuichetHistorique()
