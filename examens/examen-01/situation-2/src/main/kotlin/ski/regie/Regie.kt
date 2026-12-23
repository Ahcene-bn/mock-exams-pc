package ski.regie

enum class Statut { OUVERTE, FERMEE }

/** Non modifiable. */
interface Regie {
    fun statut(piste: String): Statut
    fun changer(piste: String, nouveau: Statut)
}
