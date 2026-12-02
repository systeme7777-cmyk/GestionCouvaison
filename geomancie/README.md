# ASTRO GEOMANCIE

**BY GIGABYTES ANSAR**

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
- **Numérotation** : bouton sur le thème. On numérote à partir de la maison de la première figure
  (la figure de la maison 1 porte le n° n → la maison n reçoit le n° 1, puis on continue en tournant).
- **Le problème** : total des points des maisons 1 à 12, divisé par 12 ; le reste donne la maison
  du problème (reste 0 → maison 12), affichée en rouge.
- **Le Damir** : maisons 13 et 14 paires → postes ouverts (un point) Air + Eau des maisons 1 à 15, ÷ 12 ;
  impaires → postes ouverts Feu + Terre, ÷ 9. Le reste donne la maison, affichée en vert clair.
- **Sakla (combinaison)** : choisir des maisons (ex. 3, 5, 11, 15) ; leurs figures sont additionnées
  et l'application indique si la figure obtenue est dans le thème (et dans quelles maisons).
- **Maisons 13 à 16** : لوح, قلم, عرش, كرسي ; signes du Bélier aux Poissons sur les maisons 1 à 12.
- **Sacrifices selon la maison** : pour chaque figure, le sacrifice selon la maison où elle tombe
  (d'après « Apprentissage de la géomancie », p. 123-138), avec le jour et les bénéficiaires.
- **Astres et dignités** : chaque figure liée à son astre (tableau de l'utilisateur), table des
  dignités des planètes dans les 12 signes, jours lunaires négatifs (3, 5, 13, 16, 21, 26).
- **Langues** : français, anglais et arabe (sélecteur sur l'accueil, affichage de droite à gauche en arabe).

## Activation
L'application demande un code au premier lancement (Internet nécessaire une seule fois).
Les empreintes SHA-256 de 100 codes sont dans la table `astro_codes` du projet Supabase
« Gestion Couvaison » ; la fonction `astro_activer(p_code, p_appareil)` marque un code comme
utilisé par un téléphone (le même téléphone peut se réactiver, un autre est refusé).
Les codes en clair ne sont pas dans ce dépôt.
Suivi : `select count(*) total, count(utilise_le) utilises from astro_codes;`

## Structure
- `app/src/main/assets/geomancie.json` : toutes les données extraites de l'Excel (français).
- `geomancie_en.json`, `geomancie_ar.json` : traductions (générées depuis `traductions/`).
- `Geomancie.kt` : calcul du bouclier. `Interpretation.kt` : règles de lecture.
- `ui/` : écrans (Jetpack Compose).

## Compiler
`./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.
La GitHub Action « Build APK Géomancie » compile aussi l'APK à chaque modification du dossier.

Captures d'écran (Paparazzi) : `./gradlew recordPaparazziDebug` → `app/src/test/snapshots/images/`.
