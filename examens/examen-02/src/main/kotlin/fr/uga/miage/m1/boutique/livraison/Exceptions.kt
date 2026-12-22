package fr.uga.miage.m1.boutique.livraison

class LivraisonImpossible(message: String) : RuntimeException(message)

class ModeInconnu(code: String) : RuntimeException("Mode de livraison inconnu : $code")
