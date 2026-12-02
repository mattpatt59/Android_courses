# Android_courses

_Dernière mise à jour : 2026-12-02_

## Présentation

Application Android personnelle (un seul utilisateur) : inventaire de la maison
et liste de courses générée automatiquement, triée par rayon.

## Stack technique

Kotlin, Jetpack Compose, Room (SQLite). Hors ligne, sans serveur. Voir `docs/adr/001-choix-android-natif-room.md`.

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
# APK : app/build/outputs/apk/debug/app-debug.apk
```

Émulateur (AVD `courses_test`, Pixel 7, image `android-36;google_apis;x86_64`) :

```bash
~/Android/Sdk/emulator/emulator -avd courses_test -no-window -no-audio -gpu swiftshader_indirect &
~/Android/Sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Compilation automatique (GitHub Actions)

`.github/workflows/build.yml` : à chaque push / pull request, GitHub compile l'APK debug et
lance les tests unitaires. L'APK se télécharge dans l'onglet **Actions** → le run → **Artifacts**
(`courses-debug-apk`, un zip contenant `app-debug.apk`).

Secret optionnel `DEBUG_KEYSTORE_BASE64` (clé de debug du PC encodée en base64) : l'APK de la CI
est alors signé comme celui du PC et s'installe par-dessus sans perte de données.

```bash
base64 -w0 ~/.android/debug.keystore | gh secret set DEBUG_KEYSTORE_BASE64
```

## Structure des dossiers

| Dossier | Contenu |
|---------|---------|
| `docs/cdc/` | Cahiers des charges et spécifications |
| `docs/maquettes/` | Maquettes des écrans, source officielle — ouvrir `index.html` (voir `readme.md`) |
| `docs/adr/` | Décisions d'architecture |
| `docs/user/` | Documentation utilisateur (au fil des modules implémentés) |
| `docs/reviews/` | Relectures de code |
| `app/src/main/java/fr/telec/courses/` | Code : `data/` (Room, sauvegarde JSON), `logique/` (règles de calcul, testées), `ui/` (écrans Compose, thème) |
| `app/src/test/` | Tests unitaires de la logique |
| `.github/workflows/` | Compilation automatique GitHub Actions |
| `CHANGELOG.md` | Suivi de version |
| `.claude/` | Règles importées |

## État d'avancement

- CDC V1 validé : `docs/cdc/001_inventaire_courses_v1.md`
- Code V1 (branche `feature/v1-app`) : Steps 1 à 6 faits, vérifiés sur émulateur ; 26 tests unitaires OK
- Reste : Step 7 — installation sur le téléphone, essai en magasin

## Déploiement

APK installé directement sur le téléphone (pas de Play Store). Android 8.0 minimum.

**Par câble USB (recommandé, permet les mises à jour en une commande)**

1. Téléphone : Paramètres → À propos du téléphone → toucher 7 fois « Numéro de build »
   (active les Options pour les développeurs).
2. Paramètres → Système → Options pour les développeurs → activer « Débogage USB ».
3. Brancher le câble, accepter « Autoriser le débogage USB » sur le téléphone.
4. PC :
   ```bash
   ~/Android/Sdk/platform-tools/adb devices        # le téléphone doit apparaître en « device »
   ~/Android/Sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   Si l'émulateur tourne aussi, cibler le téléphone avec `adb -d install -r …`.

**Sans câble** : copier `app-debug.apk` sur le téléphone (transfert USB, Drive, mail…),
l'ouvrir depuis le gestionnaire de fichiers, autoriser « Installer des applis inconnues »
pour cette appli, puis Installer.

**Mises à jour** : réinstaller par-dessus (`install -r`) conserve les données. L'APK est signé
avec la clé de debug du PC (`~/.android/debug.keystore`) : un APK compilé sur une autre machine
refusera de s'installer par-dessus. Il faudrait désinstaller, ce qui efface les données :
exporter une sauvegarde JSON avant.

## Règles de travail

Ce projet suit les règles définies dans `pilot/IA/` :
- `regles_tout_projet_dev.md`
- `regles_charte_graphique.md`
