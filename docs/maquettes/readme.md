# Maquettes V1 — écrans de l'application

_Dernière mise à jour : 2026-12-02_

Source des maquettes du CDC 001. Vue en ligne (privée) :
https://claude.ai/artifact/JAmRysWDkzQmbd2i9NsNEm

| Fichier | Écran | CDC |
|---------|-------|-----|
| `Main.dc.html` | 1 — Inventaire (défaut), interactif | F1 |
| `Achat.dc.html` | 2 — Achat, interactif | F2 |
| `AjoutPonctuel.dc.html` | 3 — Ajout d'un besoin ponctuel, interactif | F2 |
| `Rayon.dc.html` | 4 — Écran rayon | F6 |
| `FicheProduit.dc.html` | 5 — Fiche produit | F3 |
| `Menu.dc.html` | 6 — Menu ⋮ | F7 |
| `GestionRayons.dc.html` | 7 — Gestion des rayons | F4 |
| `canvas.json` | Disposition des 7 écrans sur le canevas | — |

## Lecture

**Hors ligne, sans dépendance** : ouvrir `index.html` dans un navigateur (double-clic).
Les 7 écrans s'affichent côte à côte ; un clic sur un titre ouvre l'écran seul.
Chaque `.dc.html` s'ouvre aussi directement.

Les écrans 1 à 3 sont interactifs (−/+, saisie directe des nombres, cases d'achat,
recherche). Les liens entre écrans fonctionnent.

Sans connexion, les polices Inter / Space Grotesk (Google Fonts) sont remplacées
par la police système : la mise en page reste correcte.

## Comment ça marche

Les `.dc.html` sont au format du canevas en ligne : HTML + gabarits `{{…}}` +
une classe JS `Component extends DCLogic`. Ils chargent `./support.js` :

- **en ligne**, le canevas fournit son propre `support.js` ;
- **dans le dépôt**, `support.js` est notre moteur local (≈ 250 lignes, sans
  dépendance), qui gère le sous-ensemble utilisé ici (`{{…}}`, `sc-for`,
  `sc-if`, `onClick` / `onInput` / `onSubmit`).

Il n'y a donc **qu'une seule source** par écran, lisible des deux côtés.
`support.js` et `index.html` ne sont **pas** à publier sur le canevas en ligne.

## Mise à jour

Le dépôt fait foi : si la version en ligne est perdue, tout est ici. Toute
retouche de maquette est faite ici **et** republiée sur le canevas en ligne,
dans la même session. Si une maquette utilise un élément du format que
`support.js` ne gère pas encore, compléter `support.js` dans le même commit.
