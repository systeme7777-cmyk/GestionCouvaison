# Variante « Carrés Magiques Complet »

Version complète avec le khatim **Zodiaque** (retiré de la version vendue) et la
correction de **Rakoun Hakim** (éléments 1·5·9·13, 2·6·10·14, 3·7·11·15, 4·8·12·16).

Pour la construire : copier `carres-magiques/`, remplacer dans `web/` les fichiers
de ce dossier (index.html, techniques.js, sw.js, zodiaque.jpg), puis dans
`android/app/build.gradle.kts` mettre `applicationId = "com.carresmagiques.complet"`
et dans le manifeste `android:label="Carrés Magiques Complet"`.
Les deux applications peuvent ainsi être installées côte à côte.
