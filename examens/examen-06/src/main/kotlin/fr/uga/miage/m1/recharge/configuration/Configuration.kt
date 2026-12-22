package fr.uga.miage.m1.recharge.configuration

import fr.uga.miage.m1.recharge.borne.Borne
import fr.uga.miage.m1.recharge.borne.BorneHistorique

/** Rend une borne inutilisée. Gardez la signature, changez le corps. */
fun creerBorne(): Borne = BorneHistorique()
