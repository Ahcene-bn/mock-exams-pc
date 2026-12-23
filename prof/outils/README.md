# Outils des examens

À lancer depuis la racine du dépôt. `TMP` désigne un dossier temporaire **hors** du dépôt.

| Commande | Rôle |
|---|---|
| `python prof/outils/nouvel_examen.py source.txt` | crée (ou remplace) un examen à partir d'un fichier source ; format décrit en tête du script |
| `python prof/outils/corriges.py "$TMP/v" 01 02` | copie les examens, applique les corrigés, compile, lance tests et `Main` (avant et après) |
| `python prof/outils/mots.py 01` | cherche les mots révélateurs dans les fichiers visibles |
| `python prof/outils/couverture.py` | vérifie que le plan couvre les 16 patrons |
| `node diagrammes.mjs <racine du dépôt> 01 02` | vérifie les diagrammes Mermaid ; à copier dans `$TMP/mm` après `npm i mermaid jsdom` |

Conventions d'un `réponse.md` : blocs ` ```kotlin ` commençant par `// fichier : situation-1/paquet/Fichier.kt` ou `// test : situation-1/paquet/Test.kt`, et des lignes ``Fichiers à supprimer : `situation-1/paquet/Fichier.kt` ``.
