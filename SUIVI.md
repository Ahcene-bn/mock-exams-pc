# Suivi du projet

Dernière mise à jour : 22 décembre 2026. Ce fichier ne révèle aucun patron caché.

## Où on en est

- [x] Analyse du cours, des TP et de Refactoring Guru
- [x] Six examens à **une** situation (`examens/examen-01` à `06`), corrigés vérifiés : tous les tests passent
- [x] Plan de 8 examens à 4 situations, qui couvre les 16 patrons à savoir et des mélanges
- [ ] Recevoir les annales (un ami doit les envoyer) et les déposer dans `annales/`
- [ ] Analyser les annales : style des questions, barème, code fourni ou non ; ajuster le plan
- [ ] Écrire l'examen 1 au bon format, le faire tester, corriger le tir sur la durée
- [ ] Écrire les examens 2 à 8

## Décisions prises

| Sujet | Décision |
|---|---|
| Format | 2 h, 4 situations, difficulté croissante, aucun document |
| Rendu | pour chaque situation : patron justifié, diagramme de classes, diagramme de séquence, code, tests |
| Conditions | IntelliJ sans autocomplétion ; l'étudiant écrit les tests, aucun n'est fourni |
| Temps conseillé (estimation) | 22 / 26 / 32 / 35 min, puis 5 min de relecture |
| Barème provisoire | 3 / 4 / 6 / 7 points, à revoir avec les annales |
| Six examens existants | mauvais format (une situation, tests fournis) : à raccourcir et réutiliser dans les nouveaux |
| Ordre | attendre les annales avant d'écrire, sauf demande contraire |

## Question en attente

- Supprimer les anciens `examens/sujet-01.md` à `sujet-08.md` et `examens/README.md` ? Ils sont faux (45 min) et leurs liens donnent le nom des patrons, mais ils ne sont pas sur GitHub : suppression définitive, donc **pas sans un oui**.

## Sources

Dans le dossier parent `Patron-Composants` :
- cours : `pc-mock-exams.git/patron_création.pdf`, `patron_structurel.pdf`, `patron_comportementaux.pdf` (schémas repris de Refactoring Guru) ;
- livre : `Lecture/` (Gamma et al.) ;
- TP : `PC-KOTLIN-TPS`, `pc-adapteur-…`, `pc-composite-2-…`, `pc-decorateur-…`, `pc-factory-…`, `pc-proxy-…`, `pc-reactif-…` ;
- sans TP de cours trouvé : Builder, Singleton, Prototype, Itérateur, Observateur, Stratégie, Visiteur, Méthode (des liens GitHub seraient utiles).
