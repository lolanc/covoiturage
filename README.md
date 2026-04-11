# GoRide : Application de Covoiturage

Une application Web de covoiturage qui connecte les conducteurs et les passagers qui souhaitent se rendre à la même destination.
Les utilisateurs peuvent créer des annonces pour des trajets qu'ils comptent faire, rechercher les trajets disponibles, et se joindrent à un trajet d'une manière simple et conviviale.

## Nom d'équipe

Équipe Jupiter

## Description

Ce projet est une application Web de covoiturage simple et accessible à tous ayant pour but d'offrir des modules de réservations, d'authentification, de recherche et de création d'annonces aux utilisateurs souhaitant avoir accès à des services de covoiturage économique et fiable.

## Fonctionnalité

L'application offre les fonctionnalités/features déjà implémentées suivantes:

- Créer un compte
- Se connecter
- Se déconnecter
- Rechercher un trajet
- Poster une annonce
- Réserver une place
- Accepter ou refuser un trajet
- Modifier une annonce avant les 72h
- Afficher les réservations en attentes/acceptées
- Afficher la liste des annonces du conducteur
- Annuler une réservation
- Afficher la politique d'annulation
- Afficher l'historique des trajets
- Évaluer un conducteur/passager
- Afficher la politique de confidentialité
- Afficher le profil
- Modifier le profil
- Envoyer un message
- Réinitialiser le mot de passe

## Technologie

    - Frontend: Angular
    - Backend : Spring Boot
    - Outil de compilation : Apache Maven
    - Outils de test : JUnit, Mockito
    - Base de données : SQLite

## Prérequis

Avant de commencer, assurez-vous d'avoir installé les outils suivants sur votre machine :

- **Java JDK** (Version 21 ou supérieure recommandée) : [Télécharger ici](https://www.oracle.com/java/technologies/downloads/)
- **Node.js** (Version 20.x LTS ou supérieure recommandée) : [Télécharger ici](https://nodejs.org/)
- **Angular CLI** : Installable via npm avec la commande `npm install -g @angular/cli`

## Installation et exécution

Pour avoir accès à l'application localement, il suffit de cloner le répertoire dans un dossier local. Dans le terminal, lancez les commandes suivantes:

```
cd nom-du-dossier
git clone https://gitlab.info.uqam.ca/ndione.fatou_rassoul/covoiturage.git

```

## Mise en place du backend

Pour la mise en place du backend, à la racine du projet, lancez les commandes suivantes dans le terminal:

```
cd backend
chmod +x mvnw # Si nécessaire (Mac/Linux)
./mvnw clean install
./mvnw spring-boot:run
```

Le backend démarrera à l'adresse suivante `http://localhost:8080`

## Mise en place du frontend

Pour la mise en place du frontend, à la racine du projet, lancez les commandes suivantes dans le terminal:

```
cd frontend
npm install
ng serve
```

Le frontend démarrera à l'adresse suivante [http://localhost:4200](http://localhost:4200)

La nouvelle adresse s'affichera dans votre terminal.

## Tests et exécution

Pour l'exécution des tests dans le frontend, vous devez lancer la commande `npm test`.
Pour l'exécution des tests dans le backend, vous devez lancer la commande `mvn test`.

## Guide d'utilisation

L’application propose différentes fonctionnalités selon le rôle de l’utilisateur.

### Conducteur

Le conducteur peut publier et gérer ses annonces, consulter les réservations associées et traiter les demandes (acceptation ou refus). Il peut modifier ses annonces jusqu’à 72 heures avant le départ, consulter les politiques d’annulation, gérer son profil et accéder à l’historique de ses trajets. Il peut également évaluer ses passagers après un trajet et communiquer avec eux via la messagerie intégrée.

### Passager

Le passager peut rechercher des trajets, consulter les annonces disponibles et réserver une place. Il peut suivre le statut de ses réservations, annuler une réservation, consulter son historique de trajets, évaluer les conducteurs après un trajet et échanger avec eux via la messagerie lorsque la réservation est acceptée.

### Visiteur (non authentifié)

Un utilisateur non connecté peut rechercher des trajets, créer un compte, se connecter et réinitialiser son mot de passe. Il peut également consulter la politique de confidentialité de l’application.
