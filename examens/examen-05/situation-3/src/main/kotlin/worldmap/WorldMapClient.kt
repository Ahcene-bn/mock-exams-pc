package worldmap

/** WorldMap online service, billed per call. Non modifiable. */
class WorldMapClient {
    /** Number of billed calls. */
    var calls = 0
        private set
    private val places = mapOf(
        "gare" to doubleArrayOf(5.714, 45.191),
        "campus" to doubleArrayOf(5.767, 45.193),
        "mairie" to doubleArrayOf(5.736, 45.186)
    )

    /** Returns [longitude, latitude], or null when nothing is found. Case does not matter. */
    fun search(query: String): DoubleArray? {
        calls++
        return places[query.trim().lowercase()]
    }
}
