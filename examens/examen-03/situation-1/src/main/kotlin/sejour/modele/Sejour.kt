package sejour.modele

/** Gardez les noms des propriétés, le reste peut changer. */
class Sejour(
    val destination: String,
    val nuits: Int,
    val hotel: String?,
    val vol: String?,
    val petitDejeuner: Boolean,
    val activites: List<String>
)

class SejourInvalide(raison: String) : Exception(raison)
