package carte

import carte.configuration.creerGeocodeur
import worldmap.WorldMapClient

fun main() {
    val client = WorldMapClient()
    val geocodeur = creerGeocodeur(client, 2)
    for (adresse in listOf("Gare", " gare ", "Campus", "Mairie", "GARE")) {
        try {
            println("$adresse : ${geocodeur.position(adresse)}")
        } catch (e: Exception) {
            println("$adresse : ${e.message}")
        }
    }
    println("Appels facturés : ${client.calls}")
}
