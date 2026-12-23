package formation.cours

/** Ce que la page sait afficher. Non modifiable. */
interface Cours {
    fun titre(): String
    fun heures(): Int

    /** En centimes d'euro. */
    fun prix(): Int
}
