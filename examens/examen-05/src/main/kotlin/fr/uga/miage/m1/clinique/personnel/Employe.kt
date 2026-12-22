package fr.uga.miage.m1.clinique.personnel

enum class Role { MEDECIN, INFIRMIER, ADMINISTRATIF }

data class Employe(val nom: String, val role: Role)
