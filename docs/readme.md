# Android_courses

_Dernière mise à jour : 2026-12-02_

## Présentation

Application Android personnelle (un seul utilisateur) : inventaire de la maison
et liste de courses générée automatiquement, triée par rayon.

## Stack technique

Kotlin, Jetpack Compose, Room (SQLite). Hors ligne, sans serveur. Voir `docs/adr/001-choix-android-natif-room.md`.

## Structure des dossiers

| Dossier | Contenu |
|---------|---------|
| `docs/cdc/` | Cahiers des charges et spécifications |
| `docs/maquettes/` | Maquettes des écrans, source officielle — ouvrir `index.html` (voir `readme.md`) |
| `docs/adr/` | Décisions d'architecture |
| `docs/user/` | Documentation utilisateur (au fil des modules implémentés) |
| `docs/reviews/` | Relectures de code |
| `.claude/` | Règles importées |

## État d'avancement

- CDC V1 rédigé, questions ouvertes à trancher : `docs/cdc/001_inventaire_courses_v1.md`
- Code : non démarré

## Déploiement

APK installé directement sur le téléphone (pas de Play Store).

## Règles de travail

Ce projet suit les règles définies dans `pilot/IA/` :
- `regles_tout_projet_dev.md`
- `regles_charte_graphique.md`
