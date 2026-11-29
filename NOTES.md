# Notes du lab 3

## 1. Pourquoi des composables *stateless* ? Trois avantages pour `QuestionContent`

- l'état (index, saisie, indice, chrono) pourra être déplacé dans un `QuizViewModel` exposé par un `StateFlow`, sans modifier `QuestionContent`. Il reçoit ses données en paramètres et remonte les événements (`onInputChange`, `onHint`, `onSubmit`).
- on peut tester l'écran seul en lui passant des valeurs choisies (saisie vide, indice demandé), sans moteur de quiz ni réseau. On vérifie par exemple que « Valider » est désactivé quand le champ est vide, grâce aux `testTag`.
- un `@Preview` n'a besoin que de quelques paramètres factices (un `Pokemon` de `FakePokemons`, une saisie, une durée). Aucun dépôt ni état à construire.

## 2. Pourquoi la `contentDescription` de l'image grise doit-elle être générique ?

L'arbre de sémantique est lu par TalkBack et les autres services d'accessibilité, par les outils de test et par toute application qui a la permission d'accessibilité. Si la description contenait « Pikachu », le jeu serait révélé à voix haute ou lisible par un autre programme. On utilise donc « Pokémon mystère » tant que l'image est grise, et jamais le nom. Sur Android, on le vérifie en activant TalkBack et en écoutant ce qui est lu, ou avec le *Layout Inspector* d'Android Studio, qui montre les propriétés de sémantique des composables.

## 3. Que se recompose-t-il quand on tape une lettre ?

La saisie `input` est un état de `QuizRoute`, donc `QuizRoute` se recompose et rappelle `QuestionContent` avec la nouvelle valeur. Se recomposent vraiment le champ de réponse et le bouton « Valider » (son `enabled` dépend de `input`). Les composables dont les paramètres n'ont pas changé sont sautés : la barre de progression, les textes de progression et de points, l'invite et `PokemonImage` (même `url`, même `grayscale`). L'image n'est donc pas rechargée : `AsyncImage` reçoit le même `model`.

## 4. Que devient une partie en cours après un changement de langue ou de thème sur Android ?

Elle est perdue. Ces changements recréent l'`Activity`, et l'état est stocké avec `remember`, qui ne survit pas à la recréation. L'écran revient à l'accueil, le moteur est recréé avec de nouveaux Pokémon et les scores ajoutés disparaissent. Au lab 4, l'état sera dans un `ViewModel`, qui survit aux changements de configuration, et la navigation (Navigation 3) conservera la pile d'écrans.

## 5. Pourquoi `index = quiz.results.size - 1` dans la révélation ?

`submit` ajoute le résultat à `results` et fait avancer `currentIndex`, qui désigne alors la question suivante. La question qu'on révèle est la dernière soumise, donc `results.size - 1`. Avec `currentIndex`, on afficherait « Question 2 / 5 » en révélant la première, et « Question 6 / 5 » après la dernière.

## 6. Le filtre gris empêche-t-il vraiment de tricher ?

Non, le filtre n'est qu'un effet d'affichage sur une image publique. Deux contournements :

- **Le Pokédex de l'application :** il affiche les mêmes images en couleur avec leurs noms, il suffit d'y chercher la silhouette.
- **L'adresse de l'image :** l'URL est publique et suit un motif simple (`.../sprites/{id}/regular.png`). Avec un outil réseau (proxy, inspecteur du navigateur), on voit l'image d'origine en couleur, et l'identifiant dans l'URL permet de retrouver le Pokémon.

On peut aussi reconnaître la silhouette elle-même, ou décompiler l'application (voir la question 5 du lab 1).
