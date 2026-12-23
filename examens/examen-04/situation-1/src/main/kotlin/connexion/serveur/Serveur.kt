package connexion.serveur

/** Nombre de fois où la session a été ouverte. Non modifiable. */
@Volatile
var ouvertures = 0
    private set

/** Opération lente. Non modifiable. */
fun ouvrirSession() {
    Thread.sleep(20)
    ouvertures++
}
