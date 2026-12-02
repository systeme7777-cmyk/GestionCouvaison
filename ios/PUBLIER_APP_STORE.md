# ASTRO GEOMANCIE — publier la version iPhone

Le code iOS (Swift/SwiftUI) est dans `ios/`. GitHub Actions le compile sur un Mac à chaque
modification (workflow « Build iOS ASTRO GEOMANCIE ») et prend des captures sur le simulateur.

## 1. Compte Apple Developer
- Inscription : https://developer.apple.com/programs/ (99 USD par an).
- Identifiant de l'app (Bundle ID) : `com.gigabytesansar.astrogeomancie`.
- Dans App Store Connect, créer l'app « ASTRO GEOMANCIE » avec ce Bundle ID.

## 2. Compiler et envoyer
**Avec un Mac :**
1. Installer Xcode (App Store) et XcodeGen : `brew install xcodegen`.
2. `cd ios && xcodegen generate && open AstroGeomancie.xcodeproj`.
3. Dans Xcode : cible AstroGeomancie → Signing & Capabilities → choisir votre « Team ».
4. Product → Archive → Distribute App → App Store Connect.

**Sans Mac :** créer une clé API App Store Connect et un certificat de distribution, les ajouter
comme secrets du dépôt GitHub ; un workflow peut alors signer et envoyer l'app sur TestFlight.

## 3. Points de règlement Apple à anticiper
- **Paiement** : Apple interdit de débloquer une app iOS avec un code vendu en dehors de
  l'App Store (règle 3.1.1). Pour l'iPhone, il faut soit vendre l'app payante sur l'App Store,
  soit un achat intégré (In-App Purchase). Le code d'activation reste utilisable sur Android.
- **Catégorie « voyance »** : Apple considère la voyance comme une catégorie saturée
  (règle 4.3) ; mettre en avant ce qui rend l'app unique (méthode, calculs, astres, sacrifices).
