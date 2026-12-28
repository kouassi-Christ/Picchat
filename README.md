# 💬 Picchat — Édition Christus

**Picchat** est une application de messagerie rapide, sécurisée et 100 % gratuite, créée et personnalisée par **Tinsou Christ alias Christus**, élève en **Terminale A2 (TLE A2)** au **Collège Catholique Notre Dame de Toute Grâce (CCA)**.

> 💬 « J'ai créé **Picchat** pour converser avec mes proches, simplement et en toute sécurité. »

- 📱 Package : `im.picchat.app` (**100 % autonome** — cohabite avec n'importe quelle autre messagerie)
- 🎨 Design : palette unique **violet aurore + ambre doré** — boutons, bulles, écrans clairs et sombres entièrement recolorés
- ⚡ Icône exclusive : bulle blanche + éclair corail sur fond turquoise nuit
- 🛠 Version : 1.1 — basée sur le moteur de messagerie le plus sûr au monde (chiffrement de bout en bout)

---

## ✨ Ce qui rend Picchat différent

1. **Identité propre** : nom, package, icônes et couleurs — rien à voir avec l'original
2. **Palette « Aurore Violette »** : violet aurore `#6D28D9` + éclair ambre `#FFB300` sur fonds nuit profond
3. **Nouvelles icônes** dans toutes les densités (legacy + adaptatives Android 12+)
4. **Page créateur intégrée** : Réglages → Aide → coordonnées directes WhatsApp (wa.me/2250546841168) / Gmail (voldigoanos295@gmail.com)
5. **Chiffrement de bout en bout** : tes messages, appels et fichiers ne sont lisibles que par toi et ton correspondant
6. **Autonome** : installation sans toucher à aucune autre application

---

## 📂 Structure du dépôt

```
Picchat/
├── app/               → application principale (Kotlin, interface, logique)
├── core/              → bibliothèques internes (UI, utilitaires, base de données)
├── feature/           → modules par fonctionnalité (réglages, appels…)
├── build-logic/       → configuration de compilation Gradle
├── .github/
│   ├── workflows/build-apk.yml → pipeline de compilation (GitHub Actions)
│   └── scripts/build.sh        → script de build officiel
└── reproducible-builds/ → image Docker de compilation reproductible
```

---

## 🔨 Compiler l'APK

La compilation passe par le **pipeline officiel** (GitHub Actions) :

1. Onglet **Actions** → « Build release » → **Run workflow**
2. Paramètres : `repo = private`, `ref = main`, `kind = release`, `type = website`
3. ~1 heure plus tard, l'APK non signé est disponible dans les **Artifacts**
4. Signature puis installation sur Android

Sur PC (Android Studio) : ouvrir le projet, puis **Build → Build APK(s)**.

---

## ✏️ Personnaliser Picchat

Les fichiers clés pour faire évoluer l'app :

- `app/src/main/res/values/strings.xml` → textes affichés
- `core/ui/src/main/res/values/core_colors.xml` → couleurs principales
- `app/src/main/res/mipmap-*/ic_launcher.png` → icônes
- `feature/app-settings/.../HelpSettingsScreen.kt` → page créateur

---

## 📬 Contact

**Tinsou Christ (Christus)** — créateur de Picchat
- 💬 WhatsApp : [wa.me/2250546841168](https://wa.me/2250546841168)
- 📧 Gmail : voldigoanos295@gmail.com
- 🏫 Terminale A2 · Collège Catholique Notre Dame de Toute Grâce (CCA)

---

## 📄 Note de droits

Picchat est un projet personnel réalisé à des fins privées et familiales, basé sur le code open source de Signal (AGPL v3). Les marques et contenus originaux restent la propriété de leurs auteurs. **Ne pas redistribuer publiquement** sous le nom « Signal » ni sous une identité prêtant à confusion — c'est l'édition Christus, unique et personnelle. 😎


---

## 🆕 Nouveautés v1.1

- 🎨 **Identité visuelle « Aurore Violette »** : violet aurore `#6D28D9` + ambre doré `#FFB300`, fonds nuit violette, formes ultra-arrondies
- 🔘 **Bouton principal centré** en bas de l'écran (et non plus en bas à droite)
- 🔗 **Liens d'invitation Picchat** : `https://picchat.group/#…` (les anciens liens signal.group restent acceptés)
- 🌐 **Page d'invitation officielle** : https://kouassi-christ.github.io/Picchat/ (déployée via GitHub Pages)
- 🧹 **Dé-branding complet** : aucun « Signal » visible, support redirigé vers le créateur
- ℹ️ Version affichée : **1.1**
