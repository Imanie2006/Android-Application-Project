# 🍽️Readme du Livrable 4 de l application U_Taste  
**SEG2505 – Introduction au genie logiciel**  
Université d’Ottawa – Automne 2025  

---

##  A propos du Groupe 4
- **Dépôt GitHub :** Tag Delivrable-4  
- **Membres :**
  - Mathias Chabi – 300459116  
  - Karmen SEGDA - 300449847 
  - Rawda Massaoudou Tahirou - 300447519 

---

## Introduction

Au cours des livrables précédents, nous avons bâti progressivement les fondations de l’application **uTaste**. Le **livrable 1** a permis de mettre en place la structure du projet, la configuration du dépôt GitHub, ainsi que la gestion et l’authentification des utilisateurs. Le **livrable 2** a introduit les premières fonctionnalités du rôle *Chef*, notamment la création et la gestion des recettes avec une base de données SQLite. Le **livrable 3** a enrichi ce rôle grâce à l’intégration de l’API OpenFoodFacts, au calcul du bilan nutritionnel et à l’ajout de tests unitaires automatisés.

Dans ce quatrième livrable, nous complétons l’application avec les fonctionnalités dédiées au rôle *Vendeur* en intégrant :
- la consultation du bilan calorique des recettes
- l’enregistrement des ventes avec une note et une appréciation
- l’affichage du bilan complet des ventes (nombre de ventes par recette et note moyenne).

Dans la suite de ce Readme, nous tenterons d apporter plus dinformation concernent le contenue du livrable.

---

## Processus de reconstruction

### Prérequis
- **Android Studio 2023.3 ou supérieur**
- **JDK 17+**
- **SDK Android 33+**
- **Connexion Internet** (pour l’appel à l’API OpenFoodFacts)

### Étapes d’installation et d’exécution
1. Cloner le dépôt GitHub de l’équipe :
   ```bash
   git clone https://github.com/uOttawa-2025-2026-seg2505-projet/Groupe-04-repo.git
2. Ouvrir le dossier avec Android Studio.

3. Synchroniser Gradle ; le projet se configure automatiquement.

4. Lancer l’application sur un émulateur Android ou un appareil physique.

5. À la première exécution, la base SQLite est initialisée avec les utilisateurs par défaut.
   
## Structure du projet

uTaste/
│
├── src/
│   └── main/
│       ├── java/com/example/u_taste/
│       │   ├── activities/         # Fenêtres et écrans Android (Admin, Chef, Waiter…)
│       │   ├── dao/                # Interfaces DAO (Room)
│       │   ├── database/           # AppDatabase (Room) et configuration SQLite
│       │   ├── model/              # Modèles : User, Recipe, Ingredient, Sale, etc.
│       │   ├── repository/         # Logique métier + accès BD
│       │   ├── adapters/           # Adapters ListView / RecyclerView
│       │   └── utils/              # Classes utilitaires (scan, validation, API…)
│       │
│       └── res/      

---


## Identifiant des utilisateurs de base

| Rôle          | Identifiant | Mot de passe par défaut | Description                      |
| ------------- | ----------- | ----------------------- | -------------------------------- |
| Administrator | admin       | admin-pwd               | Gestion des utilisateurs & base  |
| Chef          | chef        | chef-pwd                | Création et gestion des recettes |
| Waiter       | waiter     | waiter-pwd              | Serveur par defaut       |


---

## Scénario de validation du Livrable 4

Ce scénario permet de valider toutes les fonctionnalités exigées pour le rôle Vendeur dans l’application uTaste.

## 1. Connexion en tant que Waiter

- Lancer l’application.
- Ouvrir la page Login.
- Entrer les identifiants d’un utilisateur ayant le rôle Waiter.
- Accéder à la page d’accueil du Waiter, affichant :

     - View Recipes   
     - Sales Report  
     - Edit profile 
     - Logout

✔️ Validation : L’utilisateur accède uniquement aux options du rôle Waiter.

## 2. Consultation de la liste des recettes et de leur bilan calorique

Depuis le menu Waiter, sélectionner "View Recipes" et la liste complète des recettes s'affichera.
Chaque rectte de  la liste est composé d'un nom et de la note associée; En cliquant sur une recette, s'afficheront deux options: "see recipe details" et "record a sale"
Pour voir la rectte au complet, on clique sur "see recipe details" et la recette complète contenant l'image (si ajouté), les igrédients et les informations nutritionelles s'affiche.
✔️ Validation : Les informations nutritionnelles sont exactes et cohérentes avec la base de données.

Par contre pour donner une note à une recette et ajouter des commentaires d'un client,il faut cliquer sur"Record a sale".
✔️ Validation :
    - Un message de confirmation s’affiche.
    - La vente est correctement enregistrée dans SQLite (id recette, id vendeur, note, commentaire, date).

## 3. Enregistrement d’une vente
Le boutton "Sales report" permet d'afficher une page qui contient deux options: "Global sales summary" et "My sales summary".
- En cliquant sur "Global sales summary", on obtient une liste complète de toutes les recttes vendues ainsi que leurs notes (enregistrées par tous les vendeurs)
- En cliquant sur "My sales summary", le vendeur qui est connecté au moment de l'action voit la liste complète des recettes et des ventes  qu'il a enrégistré lui même.
✔️ Validation : Les statistiques affichées reflètent fidèlement le contenu de la base de donné.

## 5. Test de persistance

   - Fermer l’application.
   - La relancer.
   - Retourner dans Sales Report.
   - Vérifier que les ventes sont toujours présentes.

   ✔️ Validation : La persistance des données via SQLite fonctionne correctement.

## Résultat attendu

Si chaque étape fonctionne comme décrit, le livrable 4 est fonctionnel, complet et conforme aux exigences du rôle Vendeur.

---

##  Fonctionnalités actuelles de l’application

À la fin du livrable 4, l’application uTaste comprend les fonctionnalités suivantes :

- Système d’authentification permettant la connexion selon le rôle de l’utilisateur (Administrateur, Chef, Serveur).
- Espace Chef : création, édition et suppression de recettes.
- Espace Administrateur : gestion des comptes utilisateurs et des rôles.
- Base de données locale (SQLite) pour stocker les utilisateurs, les recettes et les informations du restaurant.
- Interface Android fluide avec navigation entre les différentes activités selon le rôle.
- Architecture orientée objet et structure du code modulaire pour faciliter la maintenance et les futures extensions.
Récupération des informations nutritionnelles de chaque ingrédient via OpenFoodFacts (à partir du code Bar).
- Affichage d’au moins 5 paramètres nutritionnels (ex. : carbohydrates, proteins, fats, fibers, salt).
- Calcul du bilan nutritionnel complet d’une recette
- Consultation de la liste complète des recettes par les vendeurs : affichage du nom, du total calorique et du bilan nutritionnel (glucides, lipides, protides).
- Enregistrement d’une vente : sélection d’une recette, attribution d’une note (1 à 5) et ajout d’une appréciation/commentaire.
- Sauvegarde persistante des ventes dans la base SQLite, incluant l’ID du serveur, l’ID de la recette, la note, le commentaire et la date
- Affichage du bilan des ventes : liste des recettes vendues, nombre total de ventes par recette et note moyenne calculée automatiquement
- Interface dédiée au rôle Serveur, incluant :

    - View Recipes
    - Record a Sale
    - Sales Report
    - Edit Profil
    - Logout

- Validation des champs lors de l’enregistrement d’une vente, avec messages d’erreur en cas de saisie incorrecte.

---

## Conclusion

Le livrable 4 complète entièrement le rôle Waiter en ajoutant la consultation du bilan calorique des recettes, l’enregistrement des ventes avec note et appréciation, ainsi que l’affichage du rapport complet des ventes. Ces fonctionnalités finalisent l’expérience utilisateur du serveur et achèvent le volet fonctionnel de l’application.

Avec cette étape, uTaste couvre désormais l’ensemble des exigences du projet et est pleinement prête pour la démonstration finale et la rédaction du rapport global.

© 2025 – Groupe 4 uTaste | Tous droits réservés.

---