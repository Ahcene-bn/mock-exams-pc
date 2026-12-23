# Suivi du projet

Dernière mise à jour : 23 décembre 2026. Ce fichier ne révèle aucun patron caché.

## Où on en est

- [x] Analyse du cours, des TP et de Refactoring Guru
- [x] Plan de 8 examens qui couvre les 16 patrons à savoir et des mélanges
- [x] Fouille de `annales/` et de tout `Master 1 Miage` : **aucun sujet d'examen de patrons**
- [x] Examens 1 à 8 écrits au bon format et vérifiés : le code de départ compile, les corrigés passent leurs tests, les diagrammes sont valides
- [ ] L'étudiant fait l'examen 1 et dit si 2 h est réaliste ; ajuster les suivants
- [ ] Si un vrai sujet arrive : comparer la forme des questions et le barème, puis ajuster

## Décisions prises

| Sujet | Décision |
|---|---|
| Format | 2 h, 4 situations, difficulté croissante, aucun document |
| Patrons | **un ou deux** par situation, à deviner grâce aux mots-clés |
| Rendu | pour chaque situation : patron justifié, questions de justification, diagramme de classes, diagramme de séquence, code, tests |
| Conditions | IntelliJ sans autocomplétion ; l'étudiant écrit les tests, aucun n'est fourni |
| Temps conseillé (estimation, jamais testé) | 22 / 26 / 33 / 34 min, puis 5 min de relecture |
| Barème (choix personnel) | 4 / 4 / 6 / 6 points |

## Question en attente

- Supprimer les anciens `examens/sujet-01.md` à `sujet-08.md` et `examens/README.md` ? Ils sont faux (45 min) et leurs liens donnent le nom des patrons, mais ils ne sont pas sur GitHub : suppression définitive, donc **pas sans un oui**.

## Ce que contient `annales/` (fouillé le 23 décembre 2026)

- Tous les PDF, photos et zips portent sur **un seul projet** de conception UML et Java, « Dilemme des prisonniers » : énoncés n° 2, 3, 5 et 6, sujet d'origine, dossiers et code d'étudiants. Ce n'est pas un examen de patrons.
- Seul point utile : l'énoncé n° 6 donne des points bonus pour ajouter un patron **et expliquer son intérêt dans le contexte**, ce qui ressemble aux questions de justification.
- Les zips sont décompressés dans `annales/_extrait/`, les originaux n'ont pas bougé.
- Travaux d'autres étudiants : ne rien publier, ne pas reprendre ce thème.

Dans `Master 1 Miage`, les seuls examens trouvés concernent d'autres matières (systèmes, bases de données, PDL). Quelques scans et fichiers n'ont pas pu être lus, dont `Patron-Composants/Choix.pdf`, qui ne s'ouvre pas.

## Sources

Dans le dossier parent `Patron-Composants` :
- cours : `pc-mock-exams.git/patron_création.pdf`, `patron_structurel.pdf`, `patron_comportementaux.pdf` (schémas repris de Refactoring Guru) ;
- livre : `Lecture/` (Gamma et al.) ;
- TP : `PC-KOTLIN-TPS`, `pc-adapteur-…`, `pc-composite-2-…`, `pc-decorateur-…`, `pc-factory-…`, `pc-proxy-…`, `pc-reactif-…` ;
- sans TP trouvé : Builder, Prototype, Visiteur, Méthode.
