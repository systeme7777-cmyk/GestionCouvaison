# ASTRO GEOMANCIE — installer sur iPhone sans l'App Store

Le fichier d'installation iPhone est **ASTRO_GEOMANCIE.ipa**.

Un iPhone n'accepte une application que si elle est **signée avec un compte Apple**.
Le fichier .ipa est donc signé au moment de l'installation, avec l'une des deux méthodes ci-dessous.

---

## Méthode 1 — Gratuite, avec Sideloadly (un ordinateur est nécessaire)

Il faut : un ordinateur Windows ou Mac, un câble USB et un identifiant Apple (Apple ID) gratuit.

1. Sur l'ordinateur, installer **iTunes** (Windows) puis **Sideloadly** : https://sideloadly.io
2. Brancher l'iPhone en USB, le déverrouiller et toucher « Se fier à cet ordinateur ».
3. Ouvrir Sideloadly et glisser le fichier **ASTRO_GEOMANCIE.ipa** dans la fenêtre.
4. Taper votre Apple ID, puis cliquer sur **Start** (le mot de passe est envoyé seulement à Apple).
5. Sur l'iPhone : **Réglages → Général → VPN et gestion de l'appareil** → toucher votre
   Apple ID → **Faire confiance**.
6. Sur iOS 16 ou plus : **Réglages → Confidentialité et sécurité → Mode développeur → Activer**
   (l'iPhone redémarre).
7. Ouvrir ASTRO GEOMANCIE et entrer un code d'activation.

**Limite d'Apple avec un compte gratuit** : l'application doit être re-signée **tous les 7 jours**
(rebrancher l'iPhone et refaire « Start » dans Sideloadly ; les consultations sont conservées).
Au maximum 3 applications installées de cette façon par iPhone.

---

## Méthode 2 — Avec un compte Apple Developer (99 USD par an) : installation par lien

C'est la méthode la plus proche d'un APK :

- jusqu'à **100 iPhones par an** (cela correspond aux 100 codes d'activation) ;
- l'application reste valable **1 an**, sans rebrancher l'iPhone ;
- installation **directement depuis un lien**, sans ordinateur.

Il faut enregistrer l'identifiant (UDID) de chaque iPhone avant de lui donner l'application.
Avec ce compte, la fabrication de l'application signée et du lien d'installation peut être
automatisée dans GitHub.

---

## Pourquoi pas un simple fichier comme l'APK ?

Apple bloque l'installation de toute application non signée sur iPhone, en dehors de l'Union
européenne. C'est une règle d'Apple : aucun fichier ne peut la contourner.
