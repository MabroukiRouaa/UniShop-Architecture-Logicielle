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