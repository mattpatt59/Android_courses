# ADR — Choix de la plateforme : Android natif + Room

**Date :** 2026-12-02
**Statut :** ACCEPTÉ

---

## Contexte

Application de courses personnelle, un seul utilisateur. Elle doit être utilisable
**en magasin**, où le réseau est souvent faible ou absent. Les deux options
envisagées au départ : une application Android ou une application web en PHP.

---

## Options envisagées

| Option | Avantages | Inconvénients |
|--------|-----------|---------------|
| **A — Android natif (Kotlin, Compose, Room/SQLite)** | Hors ligne natif, aucun hébergement, interface fluide à une main, données locales | Prise en main d'Android Studio, pas d'accès depuis le PC |
| B — Web PHP / MySQL | Stack déjà maîtrisée, accessible depuis le PC | Dépend du réseau en magasin, serveur à héberger et à sécuriser (auth, HTTPS) pour un seul utilisateur |
| C — PWA (web installable, hors ligne) | Une seule base de code, utilisable hors ligne | Stockage navigateur (IndexedDB) moins fiable, logique de synchronisation à écrire si un serveur est ajouté |

---

## Décision

**Choix : Option A — Android natif + Room**

Raison : le fonctionnement hors ligne en magasin est la contrainte principale.
Pour un seul utilisateur, un serveur n'apporte que de la complexité (hébergement,
sécurité, réseau). Room repose sur SQLite, ce qui permet de concevoir le modèle
directement en SQL.

---

## Conséquences

- Les données ne sont que sur le téléphone : l'**export JSON** est indispensable
  dès la V1 (perte ou changement de téléphone).
- Pas d'accès depuis le PC. Si le besoin apparaît (partage, saisie au PC), il
  faudra un ADR de synchronisation.
- Nouvelle technologie dans l'écosystème T-Elec : aucun `regles_projet_dev_android.md`
  ni `settings_android.json` n'existe encore dans `pilot/IA/`.
