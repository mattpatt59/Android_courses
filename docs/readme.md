# Android_courses

_Dernière mise à jour : 2026-12-10_

## Présentation

Application Android personnelle (un seul utilisateur) : inventaire de la maison
et liste de courses générée automatiquement, triée par rayon.

## Stack technique

Kotlin, Jetpack Compose, Room (SQLite). Hors ligne, sans serveur (Internet : uniquement pour vérifier
les mises à jour, à la demande). Voir `docs/adr/001-choix-android-natif-room.md`.

| Élément | Version |
|---------|---------|
| JDK | 17 (Temurin 17.0.21) |
| Android Gradle Plugin | 9.5.3 (Kotlin intégré) |
| Kotlin | 2.5.0 |
| Compose BOM | 2026.12.00 (Material 3) |
| Room | 2.8.5 (KSP) |
| compileSdk / targetSdk / minSdk | 37.2 / 36 / 26 (Android 8.0) |

Versions centralisées dans `gradle/libs.versions.toml`. Package : `fr.telec.courses`.

### Compiler et tester (ligne de commande, sans Android Studio)

JDK et SDK installés dans le dossier utilisateur (`~/Android/jdk/`, `~/Android/Sdk/`), sans droits root.

```bash
# le proxy système bloque Gradle : le désactiver pour la commande
unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy
export JAVA_HOME=~/Android/jdk/jdk-17.0.21.1+2 ANDROID_HOME=~/Android/Sdk
./gradlew assembleDebug testDebugUnitTest
# APK : app/build/outputs/apk/debug/app-courses_V<version>_<commit>-debug.apk
```

Émulateur (AVD `courses_test`, Pixel 7, image `android-36;google_apis;x86_64`) :

```bash
~/Android/Sdk/emulator/emulator -avd courses_test -no-window -no-audio -gpu swiftshader_indirect &
~/Android/Sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-courses_*-debug.apk
```

### Compilation automatique (GitHub Actions)

`.github/workflows/build.yml` : à chaque push / pull request, GitHub compile l'APK debug et
lance les tests unitaires. L'APK se télécharge dans l'onglet **Actions** → le run → **Artifacts**
(`courses-debug-apk`, un zip contenant `app-courses_V<version>_<commit>-debug.apk`).

Secret optionnel `DEBUG_KEYSTORE_BASE64` (clé de debug du PC encodée en base64) : l'APK de la CI
est alors signé comme l'APK debug du PC et s'installe par-dessus sans perte de données.

```bash
base64 -w0 ~/.android/debug.keystore | gh secret set DEBUG_KEYSTORE_BASE64
```

## Structure des dossiers

| Dossier | Contenu |
|---------|---------|
| `docs/cdc/` | Cahiers des charges et spécifications |
| `docs/maquettes/` | Maquettes des écrans, source officielle — ouvrir `index.html` (voir `readme.md`) |
| `docs/images/` | Captures d'écran du `README.md` (page d'accueil GitHub) |
| `docs/adr/` | Décisions d'architecture |
| `docs/user/` | Documentation utilisateur (au fil des modules implémentés) |
| `docs/reviews/` | Relectures de code |
| `app/src/main/java/fr/telec/courses/` | Code : `data/` (Room, sauvegarde JSON), `logique/` (règles de calcul, testées), `ui/` (écrans Compose, thème) |
| `app/src/test/` | Tests unitaires de la logique |
| `.github/workflows/` | Compilation automatique GitHub Actions |
| `CHANGELOG.md` | Suivi de version |
| `.claude/` | Règles importées de `pilot/IA/` (local, exclu de Git) |

## État d'avancement

- CDC V1 validé : `docs/cdc/001_inventaire_courses_v1.md`
- Code V1, version 0.1.0 publiée (branche `main`) : Steps 1 à 6 bis faits, vérifiés sur émulateur ; 31 tests unitaires OK
- Reste : Step 7 — installation sur le téléphone, essai en magasin

## Déploiement

APK installé directement sur le téléphone (pas de Play Store). Android 8.0 minimum.

Sur le téléphone, toujours installer l'APK **release** (Release GitHub, ou `./gradlew assembleRelease`) : les APK
debug (PC et CI) sont signés avec une autre clé et ne peuvent pas le remplacer.

**Par câble USB (recommandé, permet les mises à jour en une commande)**

1. Téléphone : Paramètres → À propos du téléphone → toucher 7 fois « Numéro de build »
   (active les Options pour les développeurs).
2. Paramètres → Système → Options pour les développeurs → activer « Débogage USB ».
3. Brancher le câble, accepter « Autoriser le débogage USB » sur le téléphone.
4. PC :
   ```bash
   ~/Android/Sdk/platform-tools/adb devices        # le téléphone doit apparaître en « device »
   ~/Android/Sdk/platform-tools/adb install -r app/build/outputs/apk/release/app-courses_*-release.apk
   ```
   Si l'émulateur tourne aussi, cibler le téléphone avec `adb -d install -r …`.

**Sans câble** : copier `app-courses_V<version>_<commit>-release.apk` sur le téléphone (transfert USB, Drive, mail…),
l'ouvrir depuis le gestionnaire de fichiers, autoriser « Installer des applis inconnues »
pour cette appli, puis Installer.

**Mises à jour** : réinstaller par-dessus (`install -r`) conserve les données, si l'APK est signé
avec la même clé. Passer d'un APK debug à un APK release oblige à désinstaller, ce qui efface les
données : exporter une sauvegarde JSON avant.

### Clé de signature

- Original : `~/Android/cles/courses-release.jks` ; mot de passe : `keystore.properties`
  (racine du projet, exclu de Git, copie dans `~/Android/cles/`).
- Copie pour la publication : secrets GitHub `RELEASE_KEYSTORE_BASE64` et `RELEASE_KEYSTORE_PASSWORD`
  (chiffrés, impossibles à relire).
- **À sauvegarder hors du PC** (gestionnaire de mots de passe, disque externe) : les secrets GitHub
  ne se récupèrent pas. Clé perdue = plus aucune mise à jour possible sans désinstaller.
- Ne jamais la commiter : le dépôt est destiné à devenir public.

### Publier une version (GitHub Actions)

1. `app/build.gradle.kts` : augmenter `versionCode` (+1) **et** `versionAppli` (ex. `0.2.0`, en tête du fichier).
2. `CHANGELOG.md` à jour, commit et push.
3. Pousser l'étiquette `v` + `versionAppli` :
   ```bash
   git tag v0.2.0 && git push origin v0.2.0
   ```

`.github/workflows/release.yml` compile, teste, signe, puis crée la Release avec l'APK. Il refuse
de publier si l'étiquette ne correspond pas à `versionAppli` ou si la signature n'est pas la bonne.
Essai sans publier : onglet **Actions** → **Release** → **Run workflow**.

L'appli détecte la version par Menu ⋮ → À propos → « Vérifier les mises à jour »
(dépôt public uniquement).

## Règles de travail

Ce projet suit les règles définies dans `pilot/IA/` :
- `regles_tout_projet_dev.md`
- `regles_charte_graphique.md`
