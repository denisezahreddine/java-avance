# KanbanBoard — TP 1 : le socle

Application de gestion de tâches type Kanban (Programmation Avancée Java, Coding Factory).

## Équipe

- Denise Zahreddine
- _Membre 2_
- _Membre 3_
- _Membre 4_

## Lancer le projet

Prérequis : JDK 17 ou plus.

```bash
# Avec Maven
mvn compile exec:java -Dexec.mainClass=fr.codingfactory.kanban.App

# Sans Maven
javac -d out $(find src/main/java -name "*.java")
java -cp out fr.codingfactory.kanban.App
```

Ou ouvrir le dossier dans l'IDE (projet Maven) et lancer `App.main`.

## Structure

```
fr.codingfactory.kanban
├── App.java          // main de démonstration
├── model/            // Statut, Priorite, Utilisateur, Tache, Projet
├── repository/       // Identifiable, Repository, InMemoryRepository
├── exception/        // KanbanException et ses sous-classes
└── service/          // Statistiques
```

## Réponses aux questions

### Q1. Pourquoi un record pour `Utilisateur` mais pas pour `Tache` ?

Un `Utilisateur` est une simple donnée **immuable** : il ne change pas après sa création. Le record
génère automatiquement le constructeur, les accesseurs, `equals`, `hashCode` et `toString`, et tous
ses champs sont `final`.

Une `Tache` est **mutable** : son statut, sa priorité, son assignation et ses étiquettes évoluent.
Un record ne le permet pas (champs `final`, pas de setter). De plus, le record base `equals`/`hashCode`
sur **tous** ses champs, alors qu'on veut une égalité basée **uniquement sur l'identifiant** pour la
tâche. Enfin, une tâche contient de la logique métier (règles de transition, `estEnRetard`).

### Q2. Que se passerait-il dans un `HashSet<Tache>` si `equals` utilisait aussi le statut, et qu'on changeait le statut après l'ajout ?

Le `hashCode` serait lui aussi calculé avec le statut (le contrat impose que deux objets égaux aient le
même hash). La tâche est rangée dans le « seau » correspondant à son hash **au moment de l'ajout**.
Si on change ensuite son statut, son hash change, mais elle reste dans l'ancien seau. Résultat :

- `set.contains(tache)` renvoie `false` alors que la tâche est dans le set ;
- `set.remove(tache)` ne la supprime pas ;
- on peut ré-ajouter la même tâche : elle apparaît **deux fois** dans le set.

Le set est corrompu. C'est pourquoi `equals` et `hashCode` ne doivent reposer que sur des champs
immuables, ici l'identifiant `final`.

### Q3. Pourquoi `getTaches()` ne renvoie-t-il pas directement la liste interne ?

Pour respecter **l'encapsulation**. Si on renvoyait la liste interne, n'importe quel code appelant
pourrait faire `projet.getTaches().add(...)` ou `.clear()` et contourner les règles du projet (par
exemple l'interdiction des doublons dans `ajouterTache`). En renvoyant une vue non modifiable
(`Collections.unmodifiableList`), toute tentative de modification lève une
`UnsupportedOperationException` : seul le `Projet` contrôle son état interne.

### Q4. Pourquoi la borne `T extends Identifiable<ID>` est-elle nécessaire dans `InMemoryRepository` ?

Le repository stocke les entités dans une `Map<ID, T>` et doit donc appeler `entite.getId()` dans `save`
pour obtenir la clé. Sans la borne, `T` serait vu comme un simple `Object` et le compilateur refuserait
l'appel à `getId()`. La borne garantit à la compilation que tout `T` possède un identifiant de type `ID`,
et empêche de créer un repository pour un type qui n'en aurait pas (ex. `InMemoryRepository<String, Long>`
ne compile pas).

### Q5. Pourquoi `Predicate<? super T>` plutôt que `Predicate<T>` ?

Un filtre qui sait tester un **super-type** de `T` sait aussi tester un `T` (principe PECS :
*Producer Extends, Consumer Super* — le prédicat **consomme** des `T`). Le joker `? super T` permet
donc de réutiliser des prédicats plus généraux.

Exemple qui ne compilerait pas avec `Predicate<T>` :

```java
Predicate<Identifiable<Long>> idPair = e -> e.getId() % 2 == 0;
Predicate<Object> nonNull = Objects::nonNull;

Repository<Tache, Long> taches = new InMemoryRepository<>();
taches.findAll(idPair);   // OK avec ? super T ; erreur avec Predicate<Tache>
taches.findAll(nonNull);  // idem
```

Le même prédicat `idPair` peut ainsi servir pour les repositories de `Tache`, `Utilisateur` et `Projet`.

## Notes pour mardi (pattern State)

Les règles de transition de `Tache.changerStatut` sont codées avec des `if` :

- les règles sont dispersées et deviennent difficiles à lire si on en ajoute ;
- ajouter un statut (ex. `BLOQUEE`) oblige à modifier `Tache` (violation du principe ouvert/fermé) ;
- rien ne décrit explicitement « depuis tel statut, on peut aller vers… ».

## Bonus réalisés

- `nombreParStatut()` renvoie une `EnumMap` avec tous les statuts (y compris à 0)
- `partitionRetard()` avec `partitioningBy`
- `delaiMoyenParPriorite()`
- Identifiants automatiques : `InMemoryRepository(Supplier<ID>)` + `nextId()` (avec un `AtomicLong`)
- Tri au choix : `trier(Comparator<? super Tache>)` (pattern Strategy)
- Recherche par mot-clé dans le titre ou les étiquettes, insensible à la casse
