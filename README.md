# GoRide : Application de Covoiturage

Une application Web de covoiturage qui connecte les conducteurs et les passagers qui souhaitent se rendre à la même destination.
Les utilisateurs peuvent créer des annonces pour des trajets qu'ils comptent faire, rechercher les trajets disponibles, et se joindrent à 
un trajet d'une manière simple et conviviale.

## Nom d'équipe

Équipe Jupiter 

## Description

Ce projet est une application de Web de covoiturage simple et accessible à tous ayant pour but d'offrir des modules de réservations, d'authentification,  de recherche et de création d'annonces aux utilisateurs souhaitant avoir accès à des services de covoiturage économique et fiable.

## Fonctionnalité

L'application offre les fonctionnalités déjà implémentées suivantes:
    - Rechercher un trajet
    - Poster une annonce
    - Réserver un trajet
    - Afficher les réservations acceptées ou refusées
    - Afficher les annonces
    - Afficher les détails de la réservation

## Technologie 

    - Frontend: Angular
    - Backend: Spring Boot
    - Outil de compilation: Apache Maven
    - Base de donnée: SQLite

## Installation et exécution
Pour avoir accès à l'application localement il suffit  de cloner le répertoire sur dans une dossier locale. Dans le terminal du dossier, lancez les commandes suivantes:

```
cd nom-du-répertoire
git clone https://gitlab.info.uqam.ca/ndione.fatou_rassoul/covoiturage.git

```
## Mise en place du backend
 
Pour la mise en place du backend, à la racine du projet, lancez les commandes suivantes dans le terminal:

```
cd backend 
mvn clean install
mvn spring-boot:run
```
Le backend démarrera à l'adresse suivante `http://localhost:8080`

## Mise en place du frontend

Pour la mise en place du frontend, à la racine du projet, lancez les commandes suivantes dans le terminal:
```
cd frontend
npm install
ng serve
```
Le frontend démarrera à l'adresse suivante `http://localhost:4200`

## Tests et exécution

Pour l'exécution des tests dans le frontend, vous devez lancer la commande `npm test`. 
Pour l'exécution des tests dans le backend, vous devez lancer la commande `mvn test`.


## Guide d'utilisation

Un conducteur ayant accès à l'application peut publier des annonces, voir la liste de ses annonces, voir les réservations et
accepter ou refuser une demande de réservation.

Un passager a la possibilité de recherches des trajets, sélectionner une annonce, réserver une place et il peut aussi consulter le 
statut de sa réservation (en attente, refusée ou acceptée).



