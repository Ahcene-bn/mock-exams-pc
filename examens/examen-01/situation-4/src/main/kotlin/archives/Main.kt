package archives

import archives.configuration.creerArchiviste

fun main() {
    val archiviste = creerArchiviste()
    println("Pages : ${archiviste.pages()}")
    println("Communicables en 2027 : ${archiviste.communicables(2027)}")
    println(archiviste.export())
}
