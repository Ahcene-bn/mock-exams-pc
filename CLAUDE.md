# Examens blancs — Patrons et composants (MIAGE 2027)

Répondre en français, simplement. Au début d'une session, lire `SUIVI.md` (avancement), puis `prof/NE-PAS-OUVRIR.md` (plan détaillé) avant d'écrire un sujet.

## Règle la plus importante

L'étudiant doit trouver **lui-même** le patron caché. Ne jamais l'écrire ailleurs que dans le `réponse.md` de l'examen et dans `prof/` : ni dans la conversation, ni dans un texte ou une description d'outil visible, ni dans un sujet, un nom de paquet, de classe ou de test, ni dans un commit.
Exception : s'il a fini un examen et demande la correction, on peut parler de cet examen-là.

## L'examen réel

- 2 h, **aucun document** : ni cours, ni TP, ni internet.
- **4 mises en situation** de la vie réelle du développement, de difficulté croissante ; chacune cache **un ou deux** patrons, à deviner grâce aux mots-clés de l'énoncé.
- Pour **chacune des 4** : lire la doc, trouver et justifier le patron, diagramme de classes **et** diagramme de séquence dans StarUML, implémentation en Kotlin, tests.
- Plusieurs **questions de justification** par sujet : pourquoi ce patron, pourquoi ce choix technique, en quoi il est meilleur qu'un autre.
- Il code dans IntelliJ **sans autocomplétion** et écrit **lui-même les tests** : ne pas en fournir avec le sujet.

## Écrire un examen

- De vrais mini-projets à compléter ou à refaire (plusieurs paquets, `Main.kt`, code existant mal conçu), pas un ou deux fichiers.
- L'énoncé se suffit à lui-même et ne renvoie jamais au cours.
- 25 à 50 lignes à écrire par situation, tests compris ; fournir tout ce qui n'apprend rien.
- `réponse.md` : patron, mots-clés de l'énoncé, réponses aux questions de justification, diagrammes, code, tests de correction.
- Vérifier avant de livrer : le code de départ compile, chaque corrigé passe ses tests, les diagrammes sont valides, aucun mot ne trahit le patron (`prof/outils/README.md`).

## Patrons à savoir (diapos du cours)

- Création : Singleton, Builder, Factory, Abstract Factory, Prototype.
- Structurels : Adaptateur, Proxy, Composite, Décorateur.
- Comportementaux : Commande, Itérateur, Observateur, État, Stratégie, Visiteur, Méthode.
- Non exigés, jamais la réponse attendue : Médiateur, Mémento, Chaîne de responsabilité, Flyweight, Bridge, Façade.

## Pratique

- Commits et push libres (`git push Main Main`) ; il ne s'intéresse pas à git, il veut des examens prêts à faire.
- `annales/` reste local, ne jamais le publier.
- Mettre `SUIVI.md` à jour après chaque étape ou décision.
