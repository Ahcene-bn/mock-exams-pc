# Examens blancs — Patrons et composants (MIAGE 2027)

> **Attention au format.** Le véritable examen comporte **quatre mises en situation** en 2 h, de difficulté croissante. Les six sujets ci-dessous n'en ont qu'une : ils servent d'entraînement approfondi, en attendant les sujets au bon format.
> Ne pas ouvrir le dossier `prof/` : il contient les solutions des sujets à venir.

Chaque dossier `examens/examen-0X` se fait **sans aucun document** et est noté sur 20.

| Examen | Mise en situation |
|--------|-------------------|
| [01](examens/examen-01/sujet.md) | Le domaine skiable de Chamrousse |
| [02](examens/examen-02/sujet.md) | Les frais de livraison de Belledonne Market |
| [03](examens/examen-03/sujet.md) | Les salles d'évasion de Mystère & Cie |
| [04](examens/examen-04/sujet.md) | Le portefeuille de Vercors Assurances |
| [05](examens/examen-05/sujet.md) | Les dossiers médicaux de la clinique des Alpes |
| [06](examens/examen-06/sujet.md) | Les bornes de recharge du campus |

## Contenu d'un examen

- `sujet.md` : l'énoncé à lire en premier.
- `src/` : le mini-projet Kotlin à compléter ou à refaire, avec ses tests.
- `copie.md` : la feuille où rédiger les réponses.
- `uml/` : les diagrammes StarUML.
- `réponse.md` : le corrigé avec barème. **À ouvrir seulement après les 2 heures.**

## Organisation conseillée

| Temps | Travail |
|-------|---------|
| 0 h 00 – 0 h 25 | Lire le sujet et le code, lancer `Main.kt`, partie A |
| 0 h 25 – 1 h 00 | Diagrammes de classes et de séquence |
| 1 h 00 – 1 h 45 | Implémentation |
| 1 h 45 – 2 h 00 | Partie D et relecture |

## Lancer les tests d'un examen

Dans IntelliJ, recharger le projet Maven puis lancer la classe de test de l'examen. En ligne de commande :

```shell
mvn -pl examens/examen-01 test
```

Les tests échouent en grande partie au départ : c'est normal.
