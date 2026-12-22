# Outils de vérification

À lancer depuis la racine du dépôt. `TMP` désigne un dossier temporaire **hors** du dépôt.

| Script | Rôle |
|---|---|
| `couverture.py` | vérifie que le plan couvre les 16 patrons (seuls une fois, et en mélange) |
| `corriges.py <TMP/copie>` | copie le dépôt et y applique le code des `réponse.md` ; **le dossier de destination est effacé s'il existe** |
| `diagrammes.mjs <racine du dépôt>` | vérifie la syntaxe des diagrammes Mermaid des corrigés |

```shell
python prof/outils/couverture.py
python prof/outils/corriges.py "$TMP/copie" && cd "$TMP/copie" && mvn -q -B -T 3 test -Dmaven.test.failure.ignore=true
# diagrammes : installer les dépendances hors du dépôt
mkdir -p "$TMP/mm" && cp prof/outils/diagrammes.mjs "$TMP/mm" && cd "$TMP/mm" && npm init -y && npm i mermaid jsdom && node diagrammes.mjs "<racine du dépôt>"
```

Conventions lues par `corriges.py` dans un `réponse.md` : blocs ` ```kotlin ` commençant par `// fichier: chemin` ou `// test: chemin`, et une ligne ``Fichiers à supprimer : `chemin` ``.
Les numéros d'examens et les paquets sont écrits en dur dans `corriges.py` et `diagrammes.mjs` : les adapter pour les examens à 4 situations.
