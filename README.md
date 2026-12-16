# Quiz Offline

Application Android professionnelle développée en Java et XML.

## Architecture

Le projet utilise un seul module Android `app` avec quatre couches :

- `model` : entités métier indépendantes d'Android
- `persistence` : interfaces DAO, SQLite et transactions
- `business` : règles du quiz, score, historique et gestion des questions
- `presentation` : Actions pour coordonner les appels métier et Activities pour les écrans XML

Il n'y a plus de module `core` séparé. SQLite, les services, les DAO et les écrans restent dans le projet Android unique.

## Fonctionnalités

- Trois catégories : Programming, Networking, Database
- Banque locale initialisée hors ligne avec environ 1 000 questions
- Quiz de 10 questions tirées aléatoirement
- Compte à rebours de 20 secondes par question
- Résultats avec bonnes, mauvaises et sans réponse
- Historique SQLite et revue détaillée des réponses
- Ajout manuel de questions
- Confirmation avant effacement de l'historique
- ConstraintLayout, RecyclerView et Material Design

## Construction

- Java 17
- Android SDK 36
- SDK minimum 23
- Android Gradle Plugin 9.5.1
- Gradle 9.6

Compiler avec Android Studio ou avec Gradle :

```text
gradlew assembleDebug
```

Le projet a été validé avec une compilation `assembleDebug` réussie.
