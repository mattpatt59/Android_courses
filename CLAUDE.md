# Android_courses

Application Android personnelle : inventaire + liste de courses par rayon.
Vue d'ensemble : `docs/readme.md`. Spécification : `docs/cdc/`.

## Règles applicables

Source de vérité : `/home/matthieu/T_ELEC/pilot/IA/` (copies ci-dessous, sync mensuelle).

@.claude/regles_tout_projet_dev.md
@.claude/regles_charte_graphique.md

Pas encore de règles spécifiques Android dans `pilot/IA/` (ni template `settings_*.json`).

## Spécifique au projet

- Phase actuelle : **CDC uniquement, pas de code** tant que le CDC n'est pas validé.
- Charte graphique : **T-Elec** (CDC 001, Q6). Couleurs centralisées dans le thème Compose.
- Kotlin : `if` utilisé comme expression (`val x = if (a) b else c`) **interdit**, même motif
  que le ternaire (règles §F) : `if/else` explicite. À remonter dans un futur
  `regles_projet_dev_android.md`.
- Suivi de version : à définir au démarrage du code (cf. `pilot/IA/suivi/README.md` X4).
