package assurance.contrats

/** Classes partagées avec dix applications. */
interface Contrat

class Auto(val plaque: String, val valeur: Int, val jeune: Boolean) : Contrat

class Habitation(val adresse: String, val surface: Int, val inondable: Boolean) : Contrat

class Voyage(val pays: String, val jours: Int, val europe: Boolean) : Contrat
