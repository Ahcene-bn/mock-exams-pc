package archives.service

/** Les traitements demandés sur le fonds. Non modifiable. */
interface Archiviste {
    fun pages(): Int
    fun communicables(annee: Int): List<String>
    fun export(): String
}
