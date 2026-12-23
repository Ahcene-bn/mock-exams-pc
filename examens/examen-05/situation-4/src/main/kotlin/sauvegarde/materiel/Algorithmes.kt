package sauvegarde.materiel

/** « a  b » donne « ab ». Non modifiable. */
fun sansEspaces(texte: String): String = texte.replace(" ", "")

/** « aaab » donne « 3a1b ». Non modifiable. */
fun repetitions(texte: String): String {
    var resultat = ""
    var i = 0
    while (i < texte.length) {
        var fin = i
        while (fin < texte.length && texte[fin] == texte[i]) fin++
        resultat += "${fin - i}${texte[i]}"
        i = fin
    }
    return resultat
}
