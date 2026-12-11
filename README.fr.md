<p align="center">
  <img src="docs/icon.png" width="112" alt="Icône de l’appli Batch Duplicator">
</p>

<h1 align="center">Batch Duplicator</h1>

<p align="center">
  <b>Copier des dossiers et des fichiers vers de nombreux dossiers de destination en une fois – hors ligne.</b><br>
  Plusieurs destinations · Dossiers à cocher · Copie en arrière-plan · 11 langues
</p>

<p align="center">
  <a href="LICENSE"><img alt="Licence : Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="Aucune autorisation Internet" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <b>Français</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Batch Duplicator copie des dossiers entiers (avec tous leurs sous-dossiers) et des fichiers individuels vers **autant de dossiers de destination que vous voulez, en une seule passe**. L’appli utilise le Storage Access Framework d’Android : elle fonctionne avec la mémoire interne, les cartes SD, les clés USB et les fournisseurs de documents – sans l’autorisation large « tous les fichiers ». Sur le téléphone, l’appli s’appelle **Duplicator**.

**Téléchargement :** l’APK se trouve sur la [page des versions](../../releases/latest). Nécessite Android 7.0 ou plus récent.

## Captures d’écran

<p align="center">
  <img src="docs/screenshots/fr/1_language.png" width="250" alt="Premier démarrage : choix de la langue">
  <img src="docs/screenshots/fr/2_main.png" width="250" alt="Copie vers deux destinations">
  <img src="docs/screenshots/fr/3_settings.png" width="250" alt="Paramètres : langue et journal">
</p>

## Fonctions

- **Cocher des dossiers au lieu de les choisir un par un** – autorisez une fois un dossier de base, puis cochez autant de dossiers que vous voulez à n’importe quel niveau (« Ouvrir », « Niveau supérieur », « Tous ici », « Aucun »). Un sous-dossier coché est copié seul, pas tout le dossier de base.
- **Plusieurs destinations en une passe** – tout est copié dans chaque destination. « Tous ici » prend tous les sous-dossiers d’un dossier comme destinations d’un seul geste.
- **Conflits de noms :** écraser, ignorer ou renommer (garder les deux).
- **Progression** avec pourcentage, temps écoulé et temps restant estimé – dans l’appli et dans la notification.
- **Continue en arrière-plan** comme service au premier plan. Si Android 15+ arrête la tâche à sa limite de 6 heures, elle s’arrête proprement ; relancez avec « Ignorer » pour continuer.
- **11 langues :** anglais, allemand, chinois mandarin, hindi, espagnol, français, arabe, bengali, portugais, russe, ourdou (écriture de droite à gauche prise en charge). Choisie au premier démarrage, modifiable dans les paramètres.
- **Journal de débogage (.txt) :** actif pendant les 24 premières heures après l’installation, puis pendant la première minute après chaque démarrage. Dans les paramètres : journaliser maintenant, régler les minutes après chaque démarrage (1–525600) ou journaliser en permanence. Afficher, partager, enregistrer ou supprimer depuis le menu – rien n’est envoyé.
- Boutons **Réinitialiser** et **Quitter** toujours visibles en bas.
- Pas d’autorisation Internet, pas de publicité, pas de pistage, pas de sauvegarde cloud des données de l’appli.

## Utilisation

1. Touchez **Choisir des dossiers** et autorisez un dossier de base ; cochez les dossiers à copier (ou touchez **Ajouter des fichiers**).
2. Touchez **Choisir les dossiers de destination**, autorisez l’accès et cochez une ou plusieurs destinations.
3. Réglez les options (sous-dossier, conflits de noms) et touchez **Lancer la copie**.

## Compiler depuis le code source

Prérequis : Android Studio ou JDK 17+ avec le SDK Android (plateforme 35).

```bash
./gradlew assembleRelease        # Windows: gradlew.bat assembleRelease
./gradlew testReleaseUnitTest
```

Sans configuration supplémentaire, la version release est signée avec votre clé de débogage locale. Pour signer avec votre propre clé, créez `signing.properties` dans le dossier du projet (ignoré par git) avec `storeFile`, `storePassword`, `keyAlias` et `keyPassword`.

Les textes de l’interface sont générés depuis `tools/strings_data.py` (`python3 tools/gen_strings.py app/src/main/res`).

## Détails techniques

Kotlin, Views + Material 3, minSdk 24 (Android 7.0), targetSdk 35. 20 tests automatisés (JUnit + Robolectric).

## Licence

Apache License 2.0 – voir [LICENSE](LICENSE).
