# Courses

Application Android : l'inventaire de la maison, et une liste de courses qui se remplit toute seule,
triée par rayon.

| Inventaire | Achat | Fiche produit | Rayons |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/inventaire.png" width="200" alt="Inventaire : stock et besoin de chaque produit, par rayon"> | <img src="docs/images/achat.png" width="200" alt="Achat : liste des produits à acheter, cochés une fois pris"> | <img src="docs/images/fiche.png" width="200" alt="Fiche produit : rayon, unité, stock, seuil et cible"> | <img src="docs/images/rayons.png" width="200" alt="Gestion des rayons : ordre de passage en magasin"> |

## Comment ça marche

1. **À la maison**, on tient à jour le stock avec les boutons − et +.
2. Quand un produit passe sous son **seuil**, il s'ajoute à la liste, dans la quantité qui ramène
   le stock à la **cible**. Exemple : riz, seuil 1, cible 3 ; s'il n'en reste plus, en acheter 3.
3. **En magasin**, la liste suit l'ordre des rayons. Cocher un produit met le stock à jour.

Pour un besoin exceptionnel (recette, invités), on ajoute une quantité ponctuelle.

- **Hors ligne** : Internet ne sert qu'à vérifier les mises à jour, à la demande.
- **Sans compte ni publicité.**
- **Sauvegarde** : export et import dans un fichier JSON.

## Installer

Android 8.0 minimum.

1. Sur le téléphone, télécharger l'APK de la [dernière version](https://github.com/mattpatt59/Android_courses/releases/latest).
2. L'ouvrir et autoriser l'installation d'applis inconnues.

Mises à jour : menu ⋮ → À propos → « Vérifier les mises à jour ».

## Développement

Compilation, publication et organisation du projet : [docs/readme.md](docs/readme.md).
Changements : [CHANGELOG.md](CHANGELOG.md).

---

## À propos

Courses est mon premier projet Android, réalisé pour mon usage personnel.

Mon vrai métier, c'est l'électronique : **[T-Elec](https://t-elec.fr)** est un bureau d'études
indépendant, basé à Lille. Schéma, routage PCB, firmware, bancs de test : j'accompagne les produits
électroniques **de la conception à la série**.

Un projet électronique ? [Parlons-en](https://t-elec.fr).

*Matthieu Patteyn*
