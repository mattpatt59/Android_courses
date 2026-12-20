# Changelog

## [Non publié]

### Ajouté
- Page d'accueil GitHub (`README.md`) avec captures d'écran et présentation de T-Elec.
- À propos : activité de T-Elec (bureau d'études électronique).
- Export JSON : champs `version_appli` et `commit_appli` (version et commit git de l'appli qui a fait l'export).
- À propos : commit git de la compilation affiché à côté de la version.

### Modifié
- Nom des APK compilés : `app-courses_V<version>_<commit>-debug.apk` (ou `-release`).
- Premier lancement : nouveaux rayons par défaut (épicerie salée / sucrée, apéritif, boissons,
  boucherie / traiteur, crèmerie et œufs, hygiène et entretien, maison et papeterie…), sans produit d'exemple.

## [0.1.0] - 2026-12-10

### Ajouté
- Projet Android (Kotlin, Jetpack Compose, Room), schéma BDD v1, jeu de données d'exemple au premier lancement.
- Tableau de bord, mode Inventaire : stock par rayon, boutons −/+ au pas du produit, saisie directe
  au toucher d'un nombre (stock, seuil–cible, besoin / forçage ponctuel), 3 modes d'affichage par rayon
  (caché / besoins / tout).
- Tableau de bord, mode Achat : liste des besoins par rayon, cocher = acheté (stock + besoin),
  appui long = quantité réellement achetée, décocher = annulation, « Terminer » vide le caddie.
- Besoin ponctuel : recherche sans accents ni majuscules, création d'un produit à la volée.
- Fiche produit : création, modification, suppression ; explication du besoin calculé.
- Écran rayon (appui long sur un en-tête) et gestion des rayons : ordre par glisser-déposer,
  renommer, supprimer (rayon vide uniquement), ajouter.
- Menu ⋮ : export / import JSON (sélecteur de fichiers Android), à propos.
- Tests unitaires de la logique métier (besoin, achat, quantités, listes, validation, sauvegarde JSON).
- Charte T-Elec dans le thème Compose (`ui/theme/`).
- À propos : présentation T-Elec (logo, lien vers le site), bouton « Vérifier les mises à jour »
  (Releases GitHub, permission INTERNET).
- Clé de signature dédiée aux APK release.
- Publication par GitHub Actions : une étiquette `vX.Y.Z` crée la Release avec l'APK signé.
- Compilation automatique GitHub Actions : APK debug + tests unitaires à chaque push.
