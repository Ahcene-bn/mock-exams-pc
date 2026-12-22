package fr.uga.miage.m1.recharge.compteur

import fr.uga.miage.m1.recharge.borne.Borne

/** Transmet à la borne l'énergie fournie minute par minute. À ne pas modifier. */
class CompteurElectrique(private val borne: Borne, private val wattheuresParMinute: Int) {
    fun laisserCharger(minutes: Int) = repeat(minutes) { borne.fournir(wattheuresParMinute) }
}
