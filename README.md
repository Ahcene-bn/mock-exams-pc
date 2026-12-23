# Examens blancs — Patrons et composants (MIAGE 2027)

Huit examens de **2 heures**, notés sur 20, **sans aucun document**. Chacun contient quatre mises en situation indépendantes, de difficulté croissante. Chaque situation cache un ou deux patrons, à trouver grâce aux mots-clés de l'énoncé.

> Ne pas ouvrir le dossier `prof/` ni un `réponse.md` avant d'avoir fini : ils contiennent les patrons cachés.

| Examen | Situation 1 | Situation 2 | Situation 3 | Situation 4 |
|---|---|---|---|---|
| [01](examens/examen-01/sujet.md) | Paiement au cinéma | Domaine skiable | Location de vélos | Archives départementales |
| [02](examens/examen-02/sujet.md) | Frais de livraison | Borne de recharge | Plan du musée | Certificats de la mairie |
| [03](examens/examen-03/sujet.md) | Réservation de séjours | Dossiers de la clinique | Relevés bancaires | Régie du théâtre |
| [04](examens/examen-04/sujet.md) | Connexions à la base | Contrats d'assurance | Atelier de réparation | Catalogue de formations |
| [05](examens/examen-05/sujet.md) | Badges du campus | Retouche photo | Recherche d'adresses | Sauvegardes |
| [06](examens/examen-06/sujet.md) | Contrats de travail | Export des fichiers | Éditeur de sondages | Salle des ventes |
| [07](examens/examen-07/sujet.md) | Fil d'actualité | Salles d'évasion | Plans de table | Billets d'avion |
| [08](examens/examen-08/sujet.md) | Machine à boissons | Devis de chantier | Sortie du parking | Jeu de plateau |

## Avant de commencer

1. Dans IntelliJ, recharger le projet Maven (fenêtre Maven, bouton « Reload All Maven Projects »).
2. Couper l'autocomplétion et l'assistant IA.
3. Ouvrir `sujet.md`, `copie.md` et StarUML. Lancer un chronomètre de 2 heures.

## Pendant l'examen

Pour **chacune** des quatre situations : le patron justifié, les questions de justification, le diagramme de classes, le diagramme de séquence, le code et les tests.

| Temps | Travail |
|---|---|
| 0 h 00 – 0 h 22 | Situation 1 |
| 0 h 22 – 0 h 48 | Situation 2 |
| 0 h 48 – 1 h 21 | Situation 3 |
| 1 h 21 – 1 h 55 | Situation 4 |
| 1 h 55 – 2 h 00 | Relecture |

Le `Main.kt` de chaque situation tourne dès le départ, mais son résultat est faux : c'est le code à refaire. Aucun test n'est fourni, il faut les écrire.

## Après les 2 heures

1. Ouvrir `réponse.md` et se noter avec le barème de `sujet.md`.
2. Copier chaque `CorrectionTest` dans `situation-N/src/test/kotlin/<paquet>/` et le lancer. Il n'utilise que `Configuration.kt` et le code fourni : il vérifie donc aussi une solution différente du corrigé.
