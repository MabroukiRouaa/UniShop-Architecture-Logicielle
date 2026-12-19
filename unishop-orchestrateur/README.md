# Évaluation 3 — Architecture SOA : orchestration BPMN 2.0 de UniShop

## Principe
UniShop (WAR sur Tomcat, port 8081) est le **fournisseur de services** : son API REST (évaluation 2) est le contrat.
Ce projet est l'**orchestrateur** (Spring Boot + Camunda 7.24 embarqué, port 8082). Il ne contient aucune logique métier
de stock ou de commande : il enchaîne les appels REST selon le processus BPMN `passerCommande`.

    Client / Tasklist ──► Orchestrateur Camunda (8082) ──HTTP/JSON──► UniShop (8081) ──► MySQL

## Processus `passerCommande`
Démarrage (nom, e-mail, produitId, quantité) → **Service Task** « Consulter le produit » (GET /api/produits/{id})
→ passerelle « Stock suffisant ? » → passerelle « Montant > 1000 TND ? » → **User Task** « Valider la commande »
→ **Service Task** « Créer la commande » (POST /api/commandes) → Fin.
Erreurs métier gérées par des événements frontière : 404 produit introuvable, 409 conflit de stock.
Les Service Tasks sont asynchrones (`asyncBefore`) : si UniShop est arrêté, la tâche échoue après 3 tentatives et Camunda crée un **incident** visible dans Cockpit.

## Prérequis
JDK 17, Maven 3.9+ (ou Maven d'IntelliJ), UniShop démarré sur http://localhost:8081/UniShop avec MySQL.

## Lancer
    mvn spring-boot:run
Interfaces : http://localhost:8082/ (admin / admin) → Cockpit, Tasklist.
Le processus est déployé automatiquement au démarrage. Démarrer une instance : Tasklist → « Start process » → Passer une commande.

## Démarrer par l'API REST de Camunda (PowerShell)
    $b = '{"variables":{"nom":{"value":"Client BPMN","type":"String"},"email":{"value":"bpmn@example.com","type":"String"},"produitId":{"value":2,"type":"Long"},"quantite":{"value":1,"type":"Long"}}}'
    Invoke-RestMethod -Method Post -Uri http://localhost:8082/engine-rest/process-definition/key/passerCommande/start -ContentType "application/json" -Body $b

## Scénarios de test
| # | Données | Résultat attendu |
|---|---------|------------------|
| 1 | produit 2, quantité 1 (49,90 TND) | Fin « Commande créée », stock −1 en SQL |
| 2 | produit 2, quantité 99999 | Fin « stock insuffisant » (aucun appel POST) |
| 3 | produit 999 | Fin « produit introuvable » (événement d'erreur 404) |
| 4 | produit 1, quantité 1 (1899 TND) | User Task « Valider » → approuver → commande créée |
| 5 | idem, refus du responsable | Fin « refusée par le responsable », stock inchangé |
| 6 | UniShop arrêté | Incident dans Cockpit |

Vérification SQL : `SELECT * FROM commande ORDER BY id DESC LIMIT 3; SELECT id, nom, stock FROM produit;`

## Git
    git checkout -b evaluation-3-soa-bpmn
    git add unishop-orchestrateur
    git commit -m "Evaluation 3 - Orchestration BPMN 2.0 de UniShop (SOA)"
    git push -u origin evaluation-3-soa-bpmn

## Notes
Camunda 7 Community Edition est en fin de vie (dernière version 7.24, oct. 2025) ; Camunda 8 en est le successeur.
Les montants sont transportés en `Double` dans les variables du processus (simplification pédagogique).
