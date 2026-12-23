package archives.fonds

/** À refaire. */
class Lettre(val titre: String, val annee: Int, val pages: Int)

class Photo(val titre: String, val annee: Int)

class Dossier(
    val titre: String,
    val lettres: List<Lettre>,
    val photos: List<Photo>,
    val dossiers: List<Dossier>
)
