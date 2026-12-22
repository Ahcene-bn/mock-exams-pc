# Examen blanc 02 — Les frais de livraison de Belledonne Market

**Durée : 2 h — 20 points — Aucun document autorisé : ni cours, ni TP, ni internet, ni IA**

## 1. Mise en situation

Belledonne Market vend en ligne des produits de producteurs isérois. Au moment de payer, le client choisit un mode de livraison, peut en changer autant de fois qu'il veut, et voit le prix se mettre à jour. Il peut aussi demander un tableau comparatif de tous les modes.

Le calcul se trouve aujourd'hui dans `PanierHistorique`.

> **Fil de discussion de l'équipe**
>
> — *Marketing* : « Pour Noël, on lance la livraison en traîneau, dix jours seulement. Et on retire le point relais en août. »
>
> — *Développeur* : « Le `when` des frais et le `when` des délais se ressemblent. J'ai ajouté le vélo dans l'un et oublié l'autre, on a annoncé 0 jour de délai pendant une semaine. »
>
> — *Testeuse* : « Pour vérifier le tarif camion, je dois construire un panier complet. »
>
> — *Logistique* : « Les coursiers à vélo refusent les colis trop lourds, mais le site les propose quand même. »

## 2. Règles de gestion

Tous les montants sont en **centimes** (`Int`). Le poids est le poids total du panier.

| Code | Frais | Délai | Restriction |
|------|-------|-------|-------------|
| `RELAIS` | 350 jusqu'à 5 kg inclus, 600 au-delà | 4 jours | aucune |
| `VELO` | 400 + 50 par km | 1 jour | 10 kg maximum, 15 km maximum |
| `CAMION` | 800 + 20 par km + 10 par kg | 2 jours, 3 si la distance dépasse 200 km | aucune |

| N° | Règle |
|----|-------|
| R1 | Le mode par défaut d'un panier est `RELAIS`. |
| R2 | Demander les frais ou le délai avec un mode dont la restriction n'est pas respectée lève `LivraisonImpossible`. |
| R3 | Choisir un code inconnu lève `ModeInconnu` et laisse le choix précédent en place. |
| R4 | Le comparatif donne les frais de chaque mode **possible** pour ce panier. Il ne change pas le mode choisi. |
| R5 | Si des articles sont ajoutés après le choix du mode, frais et délai suivent. |

**Contraintes techniques**

- Ajouter ou retirer un mode ne doit pas modifier la classe qui représente le panier.
- Le tarif d'un mode doit pouvoir être testé sans construire de panier.
- Aucun `when` ni `if` portant sur le code du mode dans le calcul.

## 3. Le projet fourni

Un projet Kotlin/Maven qui compile et s'exécute, dans le paquet `fr.uga.miage.m1.boutique`. Lancez `Main.kt` avant de commencer pour constater les défauts.

| Paquet | Contenu |
|--------|---------|
| `catalogue` | articles en vente |
| `livraison` | `Envoi` et exceptions, à compléter |
| `panier` | `Panier` (interface à conserver) et `PanierHistorique` **à refaire** |
| `paiement` | affichage de la page de paiement, non modifiable |
| `configuration` | `creerPanier`, qui relie les objets : gardez la signature, changez le corps |

Les autres choix (nouvelles classes, nouveaux paquets, suppression de l'ancien code) vous appartiennent. Une partie des tests échoue au départ : c'est normal.

## 4. Travail demandé

### Partie A — Analyse (4 pts)

1. Quels principes de conception le code actuel viole-t-il ? Appuyez-vous sur la discussion. **(1,5 pt)**
2. Quel patron de conception répond à ce besoin ? Justifiez par son **intention**. **(1,5 pt)**
3. Citez un autre patron de structure proche et expliquez pourquoi ce n'est pas lui. **(1 pt)**

### Partie B — Modélisation avec StarUML (8 pts)

4. **Diagramme de classes** de votre solution, avec le rôle de chaque classe dans le patron. **(4,5 pts)**
5. **Diagramme de séquence** : le client choisit `VELO`, consulte les frais, ajoute un article lourd, consulte à nouveau les frais (refus), puis choisit `CAMION`. **(3,5 pts)**

### Partie C — Implémentation en Kotlin (6 pts)

6. Implémentez votre solution. L'ancien code doit disparaître, `creerPanier` doit créer vos objets, `Main.kt` doit fonctionner sans modification et tous les tests fournis doivent passer. Écrivez en plus **un test** qui vérifie un tarif sans passer par le panier.

### Partie D — Évolution (2 pts)

7. Listez précisément ce qu'il faut créer et modifier pour ajouter le mode `TRAINEAU`. **(1 pt)**
8. En Kotlin, on pourrait remplacer vos classes par de simples fonctions `(Envoi) -> Int`. Qu'y gagne-t-on, et qu'y perd-on ici ? **(1 pt)**

## 5. Rendu

Diagrammes (`.mdj` et export image) dans `uml/`, réponses rédigées dans `copie.md`, code dans `src/main/kotlin`.
