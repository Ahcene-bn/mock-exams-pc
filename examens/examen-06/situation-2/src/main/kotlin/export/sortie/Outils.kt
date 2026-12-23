package export.sortie

/** Retire les espaces. Non modifiable. */
fun reduire(texte: String): String = texte.replace(" ", "")

/** Remplace chaque caractère par le suivant : « ab » donne « bc ». Non modifiable. */
fun decaler(texte: String): String = texte.map { it + 1 }.joinToString("")
