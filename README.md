# Bible App

Application Android Kotlin / Jetpack Compose pour l'Étape 1 : lecture d'une liste dynamique de versets, présentés avec le composant réutilisable `VerseCard`. Les favoris sont conservés lors d'une rotation; les versets peuvent être copiés ou partagés. Les données sont locales aux ressources de l'application.

## Arborescence

```text
app/src/main/java/com/example/bibleapplication/
├── MainActivity.kt
├── model/
│   ├── Verse.kt
│   └── VerseRepository.kt
└── ui/
    ├── atoms/
    ├── molecules/
    ├── components/
    ├── screens/
    └── theme/
        ├── Color.kt
        ├── Type.kt
        └── Theme.kt
```

Les textes et libellés de l'interface se trouvent dans `app/src/main/res/values/strings.xml`.

## Membres du groupe

- MONTCHO Odilon
- LODOUHOUE Magnifica
- AHOTON Lydia
- AHOUANSSOU Fani

## Répartition des tâches

- `feat/atoms-resources` : ressources des versets et libellés, modèle et composants atoms.
- `feat/molecules` : en-tête des versets et rangée d'actions.
- `feat/verse-card` : assemblage de la carte `VerseCard`.
- `feat/reading-screen` : écran de lecture, état des favoris, partage/copie et intégration finale.

## Capture d'écran

Ajouter la capture de l'écran final dans [`docs/screenshot.png`](docs/screenshot.png).

## Lancer le projet

1. Ouvrir le projet dans Android Studio et attendre la synchronisation Gradle.
2. Sélectionner un émulateur ou connecter un appareil Android.
3. Lancer la configuration `app` (ou exécuter `.\gradlew.bat :app:installDebug` depuis PowerShell).
