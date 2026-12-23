package archives.fonds

/**
 * Le fonds de démonstration, dans l'ordre :
 *
 * Famille Perrin (dossier)
 *   Lettre de 1912 (lettre, 1912, 3 pages)
 *   Usine (dossier)
 *     Contrat (lettre, 1965, 12 pages)
 *     Atelier (photo, 1931)
 *     Procès (dossier)
 *       Jugement (lettre, 1938, 40 pages)
 *       Façade (photo, 1970)
 *   Divers (dossier vide)
 */
fun fondsPerrin(): Dossier {
    val proces = Dossier("Procès", listOf(Lettre("Jugement", 1938, 40)), listOf(Photo("Façade", 1970)), listOf())
    val usine = Dossier("Usine", listOf(Lettre("Contrat", 1965, 12)), listOf(Photo("Atelier", 1931)), listOf(proces))
    val divers = Dossier("Divers", listOf(), listOf(), listOf())
    return Dossier("Famille Perrin", listOf(Lettre("Lettre de 1912", 1912, 3)), listOf(), listOf(usine, divers))
}
