# CDC — Inventaire & liste de courses (V1)

**Date demande :** 2026-12-02
**Date création :** 2026-12-02
**Statut :** PARTIELLEMENT IMPLÉMENTÉ

---

## Contexte

Application Android personnelle (1 seul utilisateur) pour gérer les courses sous
forme d'**inventaire** : on tient à jour ce qu'on a, et la liste de courses se
**génère automatiquement**, triée par **rayon**.

Principes :
- On raisonne en **rayons**, pas en magasins. Une ampoule est dans « Maison et papeterie »,
  qu'on l'achète chez un magasin de bricolage ou en hypermarché.
- Fonctionnement **hors ligne** : en magasin, le réseau est souvent absent.
  Seule exception : la vérification des mises à jour, à la demande (F8).
- Pas de compte, pas de serveur, pas de Play Store (APK installé directement).

Choix de plateforme : voir [ADR 001](../adr/001-choix-android-natif-room.md).

---

## Vocabulaire

| Terme | Définition | Exemple |
|---|---|---|
| **Stock** | Quantité actuellement à la maison | Riz : 0 |
| **Seuil** | Seuil de réassort : on rachète quand `stock < seuil` | Riz : 1 |
| **Cible** | Stock visé après l'achat : on complète jusqu'à la cible | Riz : 3 |
| **Ponctuel** | **Forçage** du besoin (soirée, recette…). S'il est renseigné, il **remplace** le besoin auto | Pâte brisée : 2 |
| **Besoin auto** | `cible − stock` si `stock < seuil`, sinon 0 | Riz : 3 |
| **Besoin** | `ponctuel` s'il est > 0, sinon `besoin auto` : ce qu'on doit acheter | Riz : 3 |

Un produit avec `seuil = cible = 0` n'est **jamais réassorti automatiquement**.
Il n'apparaît dans la liste que s'il a un besoin ponctuel (cas des bananes).
Son couple `[seuil – cible]` n'est pas affiché (on montre `—` à la place de `[0 – 0]`).

### Exemples (validés sur la maquette)

| Produit | Stock | Seuil – Cible | Ponctuel | Besoin |
|---|---|---|---|---|
| Bananes | 0 | — (0 – 0) | 5 | **5** |
| Carottes | 0 kg | 1 – 1 kg | 0 | **1 kg** |
| Pâtes (1 kg) | 1 | 1 – 3 | 0 | **0** (1 n'est pas < 1) |
| Riz (1 kg) | 0 | 1 – 3 | 0 | **3** |

---

## Fonctionnalités V1

### F1 — Dashboard, mode **Inventaire** (« Full »)

Liste de tous les produits groupés par rayon, rayons dans leur ordre de passage.

```
▼ Fruits et légumes                         [mode : besoins]
  Produit              Stock   Seuil–Cible   Besoin
  Bananes                0         —            5
  Carottes             0 kg     1–1 kg        1 kg
══════════════════════════════════════════════
▼ Produits secs                              [mode : tout]
  Pâtes (1 kg)           1       1–3           0
  Riz (1 kg)             0       1–3           3
```

**Clic sur l'en-tête d'un rayon** : il passe tour à tour par 3 modes d'affichage,
et le mode actif est indiqué dans le titre :
1. **Caché** : seul l'en-tête est visible (avec le nombre de produits en besoin)
2. **Besoins** : seuls les produits avec `besoin > 0`
3. **Tout** : tous les produits du rayon

Le mode de chaque rayon est mémorisé.

**Appui long sur l'en-tête d'un rayon** : ouvre l'écran du rayon (F6).

**Sur chaque ligne produit :**
- boutons **`−` / `+`** : le stock varie du **pas** du produit (1, 0,5 kg, 0,25 L…) ;
- **tap sur un nombre** : saisie directe, sans passer par la fiche produit
  (MP 2026-12-02). Une feuille s'ouvre en bas d'écran avec le clavier numérique :
  - **Stock** → champ stock ;
  - **Seuil–Cible** → deux champs seuil et cible (contrôle `cible >= seuil`) ;
  - **Besoin** → champ **ponctuel** (forçage) ; `0` = retour au calcul seuil / cible.

  Valeurs `>= 0`, virgule ou point acceptés. « Valider » enregistre, « Annuler »
  ou tap hors de la feuille abandonne. Les nombres éditables sont soulignés en
  pointillés ;
- **appui long** sur le produit : ouvre la **fiche produit** (configuration, F3).

Le mode **Inventaire est l'écran par défaut** au lancement de l'appli.

### F2 — Dashboard, mode **Achat**

Affiche uniquement les produits avec `besoin > 0`. Les rayons sans aucun besoin
sont masqués.

```
▼ Fruits et légumes
  Bananes                  5      [ ]
  Carottes               1 kg     [ ]
══════════════════════════════════════════════
▼ Produits secs
  Riz (1 kg)               3      [ ]
```

- **Clic sur la case** : l'achat de la quantité « Besoin » est validé
  (`checked = 1`, stock mis à jour). La ligne reste visible, barrée,
  et un nouveau clic annule l'achat.
- Les lignes cochées restent barrées jusqu'au bouton **« Terminer les courses »**,
  qui retire de la liste **uniquement les lignes cochées** (`checked` remis à 0).
  Les produits non cochés restent dans la liste. Un clic de travers ne fait donc
  rien disparaître.
- **Appui long** : saisie de la quantité réellement achetée (en manque, pas trouvé,
  promo prise en plus…). Voir les règles de calcul ci-dessous.
- **En-tête de rayon** : un clic replie ou déplie le rayon (pas de 3 modes ici).
- **Bouton « + » (ajout ponctuel)** : recherche d'un produit existant et saisie de la
  quantité ponctuelle. S'il n'existe pas, on le crée à la volée (nom, rayon, quantité).

### F3 — Fiche produit (création / modification)

Accès : **appui long** sur un produit en mode Inventaire (modification), ou bouton
« + » de l'écran rayon (création dans ce rayon).

Champs : nom, **rayon (modifiable : le produit peut changer de rayon)**, unité,
**pas**, stock, seuil, cible, ponctuel, ordre (facultatif). Suppression d'un produit
(avec confirmation).

Le **pas** est propre à chaque produit : 1 (à l'unité), 0,5 kg, 1 kg, 0,25 L…
C'est la valeur ajoutée ou retirée par les boutons `−` / `+`.

### F4 — Gestion des rayons (menu ⋮)

Créer, renommer et supprimer un rayon (seulement s'il est vide), et le **réordonner**
(glisser-déposer) selon l'ordre de passage en magasin.

### F6 — Écran rayon

Accès : **appui long** sur l'en-tête d'un rayon (mode Inventaire).
Liste de tous les produits du rayon, avec un bouton **« + »** pour créer un produit
directement dans ce rayon. Un clic sur un produit ouvre sa fiche (F3).

### F7 — Menu ⋮ (en haut à droite)

- Gestion des rayons : ajout, suppression, renommage, ordre (F4)
- Export JSON / Import JSON (F5)
- À propos (F8)

### F5 — Sauvegarde JSON

- **Export** : fichier JSON complet (rayons + produits). Il passe par le sélecteur
  de fichiers Android, qui propose déjà Google Drive comme destination s'il est
  installé, sans rien développer de plus.
- **Import** : **remplace** toutes les données après confirmation.

### F8 — À propos et mises à jour (MP 2026-12-10)

- Version de l'appli avec son commit git court (MP 2026-12-20), version du schéma.
- Auteur : « Application Android réalisée par Matthieu Patteyn — T-Elec », « Bureau d'études
  électronique, de la conception à la série », logo,
  lien vers https://t-elec.fr (ouvert dans le navigateur).
- **Vérifier les mises à jour** : bouton, jamais automatique. L'appli lit la dernière
  Release GitHub et compare son étiquette (`v0.2.0`) à la version installée. Si elle est
  plus récente, « Télécharger » ouvre la page de la Release dans le navigateur.
  Nécessite un dépôt public ; sinon : « Aucune version publiée pour le moment ».

---

## Règles de calcul

### Besoin

```
si stock < seuil   : besoin_auto = cible − stock
sinon              : besoin_auto = 0

si ponctuel > 0    : besoin = ponctuel        -- forçage
sinon              : besoin = besoin_auto
```

### Validation d'un achat de quantité `X`

```
stock    = stock + X
ponctuel = max(0, ponctuel − X)        -- le ponctuel est servi en premier
```
Le besoin auto se recalcule tout seul à partir du nouveau stock.

Exemple : ponctuel forcé à 5, on n'en trouve que 3. Le stock augmente de 3 et
le ponctuel passe à 2 (il reste forcé). Une fois le ponctuel à 0, le besoin auto
reprend la main à partir du nouveau stock.

### Annulation

À la validation, on mémorise sur le produit la quantité achetée (`qte_achetee`)
et le ponctuel d'avant (`ponctuel_avant`). Décocher la case **inverse** l'opération :
```
stock    = stock − qte_achetee
ponctuel = ponctuel_avant
checked  = 0
```

### Terminer les courses

```sql
UPDATE produit SET checked = 0, qte_achetee = 0, ponctuel_avant = 0 WHERE checked = 1;
```
(En V2, on insère d'abord ces lignes dans la table d'historique `achat`.)

---

## Présentation technique

### Structures / types (SQLite via Room)

```sql
CREATE TABLE rayon (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nom         TEXT    NOT NULL UNIQUE,
    ordre       INTEGER NOT NULL,              -- ordre de passage en magasin
    affichage   INTEGER NOT NULL DEFAULT 1     -- 0 caché / 1 besoins / 2 tout (mode Inventaire)
);

CREATE TABLE produit (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    rayon_id    INTEGER NOT NULL REFERENCES rayon(id) ON DELETE RESTRICT,
    nom         TEXT    NOT NULL,              -- ex : "Pâtes (1 kg)"
    unite       TEXT    NOT NULL DEFAULT '',   -- '' (pièce), 'kg', 'L'…
    pas         REAL    NOT NULL DEFAULT 1,    -- incrément des boutons − / + (1, 0.5, 0.25…)
    stock       REAL    NOT NULL DEFAULT 0,
    seuil       REAL    NOT NULL DEFAULT 0,
    cible       REAL    NOT NULL DEFAULT 0,
    ponctuel    REAL    NOT NULL DEFAULT 0,
    ordre       INTEGER,                       -- ordre dans le rayon ; NULL = alphabétique
    -- Mode Achat : état "dans le caddie" jusqu'à "Terminer les courses"
    checked         INTEGER NOT NULL DEFAULT 0,    -- 1 = acheté (ligne barrée)
    qte_achetee     REAL    NOT NULL DEFAULT 0,    -- pour l'annulation
    ponctuel_avant  REAL    NOT NULL DEFAULT 0,    -- pour l'annulation
    CHECK (cible >= seuil),
    CHECK (pas > 0),
    CHECK (stock >= 0 AND seuil >= 0 AND ponctuel >= 0)
);
CREATE INDEX idx_produit_rayon ON produit(rayon_id);

-- Vue de calcul (Room @DatabaseView)
CREATE VIEW v_produit_besoin AS
SELECT p.*,
       CASE WHEN p.stock < p.seuil THEN p.cible - p.stock ELSE 0 END AS besoin_auto,
       CASE WHEN p.ponctuel > 0       THEN p.ponctuel
            WHEN p.stock < p.seuil    THEN p.cible - p.stock
            ELSE 0 END                                                AS besoin
FROM produit p;
```

Requête du mode Achat :
```sql
SELECT v.*, r.nom AS rayon_nom
FROM v_produit_besoin v JOIN rayon r ON r.id = v.rayon_id
WHERE v.besoin > 0 OR v.checked = 1
ORDER BY r.ordre,
         v.ordre IS NULL, v.ordre,      -- produits ordonnés d'abord, puis les NULL
         v.nom COLLATE NOCASE;          -- alphabétique (et départage)
```

### Format JSON de sauvegarde

```json
{
  "format": "courses-backup",
  "version_schema": 1,
  "version_appli": "0.1.1",
  "commit_appli": "7a964be",
  "date_export": "2026-12-02T19:00:00",
  "rayons":   [ { "id": 1, "nom": "Fruits et légumes", "ordre": 1, "affichage": 1 } ],
  "produits": [ { "id": 1, "rayon_id": 1, "nom": "Carottes", "unite": "kg",
                  "pas": 0.5, "stock": 0, "seuil": 1, "cible": 1, "ponctuel": 0, "ordre": null } ]
}
```
L'état du caddie (`checked`, `qte_achetee`, `ponctuel_avant`) n'est pas exporté.
`version_appli` (MP 2026-12-20) indique quelle version de l'appli a fait l'export ; l'import
ne le lit pas (seul `version_schema` compte), et un fichier sans ce champ reste valide.
Idem pour `commit_appli` (MP 2026-12-20) : commit git court de la compilation, « inconnu »
si l'appli a été compilée hors dépôt git.

### Rayons par défaut (MP 2026-12-20)

Au premier lancement, la base contient ces rayons, dans cet ordre, **sans aucun produit** :
Fruits et légumes, Boulangerie, Épicerie salée, Apéritif, Épicerie sucrée / petit-déj, Boissons,
Boucherie / charcuterie / traiteur, Crèmerie et œufs, Surgelés, Hygiène et entretien,
Maison et papeterie.

### Stack

| Élément | Choix |
|---|---|
| Langage | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Base | Room (SQLite) |
| Réseau | Permission INTERNET, uniquement pour vérifier les mises à jour (F8) |
| Distribution | APK installé directement |
| Langue | Français uniquement |

### Fichiers impactés

À détailler à l'étape 1 (création du projet Android).

---

## Hors périmètre V1 (→ V2)

- Prix unitaire, estimation du montant du panier
- Historique des achats (consultation, statistiques) : table `achat` alimentée
  au moment de « Terminer les courses »
- Sauvegarde automatique sur Drive
- Scan de codes-barres : **écarté**

---

## Questions ouvertes

- [x] **Q1 — Ponctuel** : c'est un **forçage**, qui remplace le besoin auto (pas d'addition).
- [x] **Q2 — Session de courses** : les lignes restent barrées jusqu'à « Terminer les courses ».
- [x] **Q3 — Mise à jour du stock** : `−` / `+` sur la ligne, **appui long** = fiche produit.
- [x] **Q4 — Ajout ponctuel** : bouton « + » en mode Achat, recherche ou création à la volée.
- [x] **Q5 — Unités et pas** : le pas est configurable par produit (colonne `pas`).
- [x] **Q6 — Charte graphique** : charte T-Elec appliquée (couleurs centralisées dans le thème, faciles à changer).
- [x] **Q7 — Rayons en mode Achat** : replier / déplier uniquement.
- [x] **Q8 — Ordre des produits** : colonne `ordre`, et ordre alphabétique si elle est NULL.
- [x] **Q9 — Création d'un produit** : appui long sur le rayon → écran rayon → « + ».
      Le rayon d'un produit est modifiable dans sa fiche.
- [x] **Q10 — Menu ⋮** : gestion des rayons, export / import JSON, à propos.

> 💬 MP : ...

---

## Planning

- [x] Step 1 — Création du projet Android (Kotlin, Compose, Room), schéma v1, rayons par défaut (sans produit depuis le 2026-12-20)
- [x] Step 2 — Dashboard mode Inventaire (F1) + 3 modes d'affichage des rayons
- [x] Step 3 — Fiche produit (F3) + mise à jour rapide du stock
- [x] Step 4 — Dashboard mode Achat (F2) : validation, appui long, annulation, « Terminer »
- [x] Step 5 — Écran rayon (F6) + gestion des rayons (F4)
- [x] Step 6 — Menu ⋮ (F7) : export / import JSON (F5), à propos
- [x] Step 6 bis — À propos T-Elec, vérification des mises à jour (F8), clé de signature
- [ ] Step 7 — Build APK, installation sur le téléphone, essai en magasin

---

## Intégration

### Dépendances

Aucune dépendance externe hors des bibliothèques AndroidX (Compose, Room).

### Impact sur l'existant

Nouveau projet.

---

## Décisions prises

- [x] **Plateforme** : Android natif + Room — hors ligne, aucun serveur (ADR 001)
- [x] **Magasins** : pas de notion de magasin, uniquement des rayons ordonnés
- [x] **Stock** : quantités avec seuil / cible + besoin ponctuel (pas de simples états)
- [x] **Achat** : cocher met à jour le stock, l'appui long permet d'ajuster la quantité
- [x] **Sauvegarde** : export / import JSON manuel en V1
- [x] **Codes-barres** : non
- [x] **Ponctuel** : forçage, remplace le besoin auto (Q1)
- [x] **Session de courses** : lignes cochées barrées jusqu'à « Terminer les courses » (Q2)
- [x] **Charte** : T-Elec, couleurs centralisées dans le thème Compose (Q6)
- [x] **Prix, historique** : V2
- [x] **Mise à jour du stock** : `−` / `+` sur la ligne, appui long = fiche produit (Q3)
- [x] **Pas** : configurable par produit (Q5)
- [x] **État coché** : colonne `checked` sur `produit` (pas de table de session).
      « Terminer les courses » ne retire que les lignes cochées
- [x] **Écran par défaut** : dashboard en mode Inventaire
- [x] **Ajout ponctuel** : bouton « + » en mode Achat (Q4)
- [x] **Rayons en mode Achat** : replier / déplier seulement (Q7)
- [x] **Ordre des produits** : `ordre`, puis alphabétique si NULL (Q8)
- [x] **Création de produit** : via l'écran rayon (appui long sur le rayon) ; rayon modifiable (Q9)
- [x] **Menu ⋮** : rayons, export / import, à propos (Q10)
- [x] **Mises à jour** : vérification à la demande dans l'appli, via les Releases GitHub (F8)
- [x] **Signature** : clé dédiée aux versions publiées, distincte de la clé de debug
- [x] **Publication** : compilée et signée par GitHub Actions, clé dans les secrets GitHub (MP 2026-12-10)
- [x] **Sauvegarde automatique Android** (`allowBackup`) : laissée active, copie possible sur le compte
      Google de l'utilisateur, pour récupérer les données en cas de perte du téléphone (MP 2026-12-10)

---

## Notes

- Maquettes V1 (7 écrans, charte T-Elec) : source dans `docs/maquettes/` (fait foi),
  vue en ligne https://claude.ai/artifact/JAmRysWDkzQmbd2i9NsNEm (privé, 2026-12-02) — Inventaire (défaut), Achat, Besoin ponctuel, Écran rayon,
  Fiche produit, Menu ⋮, Gestion des rayons. Validées par MP le 2026-12-02 (CDC commité).
- Pas de fichier `regles_projet_dev_android.md` dans `pilot/IA/` : à créer quand
  le code démarre. Point déjà tranché (MP 2026-12-02) : `val x = if (a) b else c`
  est **interdit** (illisible), comme le ternaire. On écrit un `if/else` explicite.
- Pas de template `settings_android.json` non plus.
