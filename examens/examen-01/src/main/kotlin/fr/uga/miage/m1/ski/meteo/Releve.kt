package fr.uga.miage.m1.ski.meteo

data class Releve(val ventKmH: Int, val neigeCm: Int) {
    val risque: Risque
        get() = when {
            ventKmH >= 80 || neigeCm >= 50 -> Risque.FORT
            ventKmH >= 50 || neigeCm >= 20 -> Risque.MARQUE
            else -> Risque.FAIBLE
        }
}
