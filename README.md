# UniShop — application Web Java sans Spring

Application pédagogique de vente en ligne construite avec **Jakarta Servlets, JSP/JSTL, JDBC et MySQL**, sans Spring ni Spring Boot.

## Environnement recommandé
- JDK 17 ou supérieur
- Apache Tomcat 11.x (compatible Jakarta Servlet 6.1)
- Maven 3.9+
- MySQL 8.x

## Fonctionnalités
- Consultation du catalogue
- Recherche par nom ou catégorie
- Consultation d'un produit
- Passage d'une commande avec nom, e-mail et quantité
- Enregistrement transactionnel de la commande et de ses lignes
- Vérification et mise à jour du stock

## 1. Créer la base de données
Dans MySQL Workbench ou un client MySQL, exécuter le script `database/unishop_db.sql`.
Le script crée `unishop_db` et insère des produits de démonstration.

## 2. Configurer la connexion
Modifier `src/main/resources/db.properties` :

```properties
db.url=jdbc:mysql://localhost:3306/unishop_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=unishop_user
db.password=CHANGE_ME
```

Créer un utilisateur MySQL dédié (recommandé) et lui accorder les droits nécessaires sur `unishop_db`. Ne pas utiliser le compte administrateur root dans une installation réelle.

## 3. Construire le WAR
Depuis le dossier contenant `pom.xml` :

```bash
mvn clean package
```

Le fichier généré est `target/UniShop.war`.
La première construction nécessite une connexion Internet pour télécharger les dépendances Maven si elles ne sont pas déjà en cache.

## 4. Déployer sur Tomcat
Copier `target/UniShop.war` dans le dossier `webapps` de Tomcat, démarrer Tomcat, puis ouvrir :

`http://localhost:8080/UniShop/produits`

Sur Windows, Tomcat peut être démarré avec `bin\startup.bat`. Sur Linux/macOS, utiliser `bin/startup.sh`.

## URL de l'application
- `/produits` : catalogue
- `/recherche?q=portable` : recherche
- `/produit?id=1` : détail d'un produit
- `/commande?id=1` : formulaire de commande
- `POST /commande` : soumission de commande

## Structure
- `model/` : objets métier
- `dao/` : accès SQL avec JDBC
- `web/` : Servlets
- `WEB-INF/views/` : JSP non accessibles directement par URL
- `database/` : script de création et d'initialisation de la base

## Notes techniques
- Les Servlets utilisent les packages `jakarta.servlet.*` (Tomcat 10.1/11), pas les anciens `javax.servlet.*`.
- Les JSP utilisent JSTL 3 avec l'URI `jakarta.tags.core`.
- Les pages JSP ne contiennent pas de requêtes SQL.
- Pour une vraie boutique, ajouter l'authentification, la protection CSRF, la validation renforcée, la gestion des erreurs et un processus de paiement sécurisé. Cette application est un support pédagogique, pas une boutique prête pour la production.
-----------------------------------------------------------------------------
## Évaluation 1 — Déploiement de UniShop

### Environnement technique

- Java JDK 17.0.13 LTS
- IntelliJ IDEA
- Apache Maven 3.8.1
- Apache Tomcat 11.0.30
- MySQL 8.0.30
- MySQL Connector/J 9.4.0
- Git et GitHub

### Instructions d'installation

1. Cloner le dépôt et sélectionner la branche `evaluation-1-deploiement`.
2. Importer le script `database/unishop_db.sql` dans MySQL.
3. Créer un utilisateur MySQL dédié disposant des permissions nécessaires sur la base `unishop_db`.
4. Copier `src/main/resources/db.properties.example` vers `src/main/resources/db.properties`.
5. Renseigner les identifiants MySQL locaux.
6. Compiler le projet avec `mvn clean package` ou avec Maven intégré à IntelliJ.
7. Copier le fichier `target/UniShop.war` dans le dossier `webapps` de Tomcat.
8. Démarrer Tomcat.

### Accès à l'application

Dans notre environnement, Tomcat utilise le port 8081 en raison d'un conflit avec Oracle sur le port 8080.

Adresse : `http://localhost:8081/UniShop/produits`

### Fonctionnalités testées

- Affichage du catalogue.
- Recherche de produits.
- Consultation des détails d'un produit.
- Création d'une commande.
- Enregistrement des données dans MySQL.
- Calcul du montant total.
- Mise à jour automatique du stock.

### Difficultés rencontrées et solutions

- Conflit entre les versions de Java : configuration du JDK 17.
- Maven indisponible dans PowerShell : utilisation de Maven intégré à IntelliJ.
- Authentification MySQL : configuration d'un utilisateur dédié.
- Conflit du port 8080 : configuration de Tomcat sur le port 8081.
- Erreur HTTP 500 : reconstruction du fichier WAR avec Maven.
- Erreur de compilation Java : correction de l'expression régulière de validation des adresses e-mail.

### Résultat

L'application UniShop a été déployée avec succès. Les tests fonctionnels et les vérifications SQL confirment son fonctionnement.

# Évaluation 2 — Refactoring et API REST

## Objectif

Faire évoluer l'application UniShop afin d'améliorer
sa modularité, sa maintenabilité et la séparation
des responsabilités, puis exposer ses fonctionnalités
métier à travers une API REST.

## Technologies utilisées

- Java 17
- Jakarta Servlets
- JSP / JSTL
- Apache Tomcat 11
- Maven
- MySQL 8
- JDBC
- Jackson JSON
- Postman
- Git et GitHub
- IntelliJ IDEA

## Architecture logicielle

L'application repose sur une architecture monolithique
organisée en couches :

Présentation Web / API REST
|
v
Couche Service
|
v
Couche DAO
|
v
MySQL

## Organisation des packages

- web : contrôleurs de l'interface JSP.
- rest : exposition des endpoints REST.
- service : règles métier et transactions.
- dao : accès aux données avec JDBC.
- model : modèles métier.
- dto : objets de transfert de données.
- exception : exceptions métier.
- util : configuration de la connexion MySQL.

## Améliorations apportées

- Introduction d'une couche Service.
- Séparation des responsabilités.
- Réduction du couplage entre les couches.
- Centralisation des validations métier.
- Conservation des transactions SQL.
- Verrouillage du stock avec SELECT FOR UPDATE.
- Gestion du commit et du rollback.
- Utilisation des DTO.
- Sérialisation et désérialisation JSON avec Jackson.
- Gestion des erreurs HTTP.

## URL de base

http://localhost:8081/UniShop

## Endpoints REST

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | /api/produits | Lister les produits |
| GET | /api/produits/{id} | Consulter un produit |
| GET | /api/produits?q=souris | Rechercher un produit |
| GET | /api/commandes | Lister les commandes |
| GET | /api/commandes/{id} | Consulter une commande |
| POST | /api/commandes | Créer une commande |

## Exemple de création d'une commande

POST /api/commandes

Content-Type: application/json

```json
{
    "nom": "Client Test",
    "email": "test@example.com",
    "produitId": 2,
    "quantite": 1
}
```

Exemple de réponse : HTTP 201 Created

```json
{
    "commandeId": 7,
    "message": "Commande enregistrée avec succès."
}
```

## Codes HTTP

- 200 : consultation réussie.
- 201 : création réussie.
- 400 : données invalides.
- 404 : ressource inexistante.
- 409 : stock insuffisant.
- 405 : méthode non autorisée.
- 415 : format de requête non supporté.
- 500 : erreur interne du serveur.

## Tests réalisés avec Postman

| Scénario | HTTP obtenu | Résultat |
|----------|-------------|----------|
| Création d'une commande | 201 | Réussi |
| Quantité invalide | 400 | Réussi |
| E-mail invalide | 400 | Réussi |
| Produit inexistant | 404 | Réussi |
| Stock insuffisant | 409 | Réussi |
| Liste des commandes | 200 | Réussi |
| Consultation d'une commande | 200 | Réussi |
| Commande inexistante | 404 | Réussi |
| Identifiant alphabétique | 400 | Réussi |
| Identifiant nul | 400 | Réussi |
| Non-régression POST | 201 | Réussi |

## Difficultés rencontrées

Une NullPointerException provoquait une erreur HTTP 500
lorsqu'un produit inexistant était demandé.

La correction consiste à vérifier l'existence du produit
avant d'accéder à son stock et à retourner une exception
métier correspondant au code HTTP 404.

## Limites actuelles

L'application est destinée à un usage pédagogique local.
L'authentification et le contrôle d'accès aux commandes
restent à mettre en place avant un déploiement public.

## Conclusion

Le refactoring a permis d'améliorer la structure du code
tout en conservant les fonctionnalités existantes.

L'API REST constitue une base pour la prochaine évolution
vers une architecture SOA avec orchestration BPMN.