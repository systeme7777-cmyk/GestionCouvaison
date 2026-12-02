# Géomancie

Application Android de géomancie (l'art du sable), construite à partir du fichier Excel
« Voyance Telly Aldiouma ».

## Fonctions
- **Nouveau tirage** : saisie des 4 Mères (touchez une ligne : 1 ou 2 points) ou tirage au hasard.
- **Le thème** : bouclier des 16 maisons (Mères, Filles, Nièces, Témoins, Juge, Sentence), calculé
  selon les règles de l'Excel.
- **Synthèse** : le Juge, la Case (ce que veut le consultant), « Quand ? », les présages
  (Colaban, Massaya…), la santé.
- **Les 16 maisons** : sens de chaque figure dans chaque maison (table 16 × 16 de l'Excel).
- **Les 16 figures** : signification, correspondances (jour, mois, nom divin, métal…), sacrifices et arbres.
- **Consultations** : historique enregistré sur le téléphone.

## Structure
- `app/src/main/assets/geomancie.json` : toutes les données extraites de l'Excel.
- `Geomancie.kt` : calcul du bouclier. `Interpretation.kt` : règles de lecture.
- `ui/` : écrans (Jetpack Compose).

## Compiler
`./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.
La GitHub Action « Build APK Géomancie » compile aussi l'APK à chaque modification du dossier.

Captures d'écran (Paparazzi) : `./gradlew recordPaparazziDebug` → `app/src/test/snapshots/images/`.
