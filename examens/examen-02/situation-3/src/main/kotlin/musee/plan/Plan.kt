package musee.plan

/** À refaire. */
class Oeuvre(val titre: String, val minutes: Int)

class Salle(val nom: String, val oeuvres: List<Oeuvre>)

class Aile(val nom: String, val salles: List<Salle>)
