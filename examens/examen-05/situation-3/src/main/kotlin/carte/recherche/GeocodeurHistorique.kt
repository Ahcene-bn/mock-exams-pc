package carte.recherche

import worldmap.WorldMapClient

/** À refaire. */
class GeocodeurHistorique(private val client: WorldMapClient) : Geocodeur {
    override fun position(adresse: String): Position {
        val r = client.search(adresse)
        return Position(r!![0], r[1])
    }
}
