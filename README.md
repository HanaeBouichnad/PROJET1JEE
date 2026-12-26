# Projet JEE : Application bancaire E-Bank en micro-services

Application bancaire basée sur une **architecture micro-services** (Spring Boot et Spring Cloud), avec un **chatbot intelligent** (Spring AI et MCP) et un **front Angular**.

Cette V2 étend le Projet 1 avec :

- un micro-service de **demandes de crédit**, avec deux canaux de dépôt : le **front Angular** et un **bot Telegram** qui passe par **MCP** ;
- la **publication d'événements Kafka** à chaque opération sur un compte, et un micro-service **Kafka Streams** qui calcule des statistiques en temps réel ;
- la **sécurité Keycloak** (connexion OIDC côté Angular, APIs protégées par OAuth2, rôles `CLIENT` et `CONSEILLER`) ;
- un **tableau de bord conseiller** (indicateurs des demandes et opérations en temps réel) ;
- une **configuration centralisée** (Config Service).

**Extension choisie** : le suivi des demandes de crédit via Telegram.

Réalisé par **Hanae Bouichnad**, dans le cadre du module JEE.

---

## Architecture

```
      Angular (:4200)                              Telegram (@EbankBot2003)
         |        |                                          |
         |        | 1. connexion OIDC                        |
         |        +--------------------> KEYCLOAK :8180      |
         |                               (realm ebank-realm) |
         | 2. REST + jeton JWT                               v
         v                                       +---------------------+
  +-----------------------+                      |  CHATBOT-SERVICE    | :8083
  |   GATEWAY-SERVICE     | :8888 -------------->|  agent IA, bot      |
  +-----------------------+                      |  Telegram           |
     |        |        |        |                |  MCP Client         |
     v        v        v        v                +---------------------+
 +--------+ +--------+ +--------+ +----------+             |
 |CUSTOMER| | BANK-  | | CREDIT-| |ANALYTICS-|             |  MCP
 |SERVICE | |ACCOUNT-| | SERVICE| | SERVICE  |             |  (cle X-Mcp-Key)
 | :8081  | |SERVICE | | :8084  | | :8085    |             |
 |        |<| :8082  | |        | | Kafka    |<------------+  customer, bank,
 |  MCP   | | MCP    | |  MCP   | | Streams  |                credit
 +--------+ +--------+ +--------+ +----------+
               |  Feign             ^
               |                    |
               | evenement par      |
               | operation          |
               v                    |
          +--------------------------+
          |  KAFKA :9092 (Docker)    |  topic operations-topic
          +--------------------------+

  Tous les services :  configuration  -> CONFIG-SERVICE    :9999 (dossier ebank-config)
                       inscription    -> DISCOVERY-SERVICE :8761 (Eureka)
                       jetons JWT     -> verifies aupres de KEYCLOAK
```

| Service | Port | Rôle |
|---|---|---|
| **discovery-service** | 8761 | Annuaire Eureka : chaque service s'y inscrit avec son nom |
| **config-service** | 9999 | Configuration centralisée : fichiers du dossier `ebank-config` (profil `native`) |
| **gateway-service** | 8888 | Point d'entrée unique, routage dynamique via Eureka, CORS |
| **customer-service** | 8081 | Gestion des clients, outils MCP |
| **bank-account-service** | 8082 | Gestion des comptes et des opérations, OpenFeign, Circuit Breaker, publication Kafka, outils MCP |
| **chatbot-service** | 8083 | Agent IA (Spring AI + Groq) : assistant du front Angular et bot Telegram, client MCP |
| **credit-service** | 8084 | Demandes de crédit, liaison des comptes Telegram, outils MCP |
| **analytics-service** | 8085 | Statistiques des opérations en temps réel (Kafka Streams) |
| **Keycloak** | 8180 | Authentification et rôles |
| **Kafka** | 9092 | Bus d'événements (Docker) |
| **angular-front** | 4200 | Interface web : client et conseiller |

### Les deux chemins de dépôt d'une demande de crédit

| Étape | Canal Angular | Canal Telegram |
|---|---|---|
| Identité | session Keycloak (jeton JWT, rôle `CLIENT`) | compte Telegram **lié** à l'identité E-Bank, avec un code à usage unique généré depuis la session Angular |
| Saisie | formulaire montant + durée | conversation avec l'agent IA, qui collecte montant + durée |
| Confirmation | récapitulatif, puis bouton **Confirmer** | récapitulatif, puis réponse **oui** (vérifiée par le code, pas par le modèle) |
| Appel | `POST /credits` via la Gateway, avec le jeton | outil MCP `createCreditFromTelegram`, avec la clé `X-Mcp-Key` |
| Résultat | référence `CR-XXXXXXXX`, statut **En attente** | même référence, même statut |

Les deux canaux arrivent dans **le même micro-service** (`credit-service`), qui applique les mêmes validations et rattache la demande à l'identité vérifiée. Toutes les demandes apparaissent donc dans l'espace Angular du client et dans les indicateurs du conseiller.

---

## Technologies

- **Java 17**, **Spring Boot 4**, **Spring Cloud**
- **Spring Web**, **Spring Data JPA**, **H2**, **Lombok**
- **Eureka** (Discovery Service), **Spring Cloud Gateway**, **Spring Cloud Config**
- **OpenFeign** (communication entre services), **Resilience4J** (Circuit Breaker)
- **Spring Security OAuth2 Resource Server**, **Keycloak**
- **Spring Cloud Stream**, **Kafka**, **Kafka Streams**, **Docker**
- **Spring AI** avec **Groq** (modèle `qwen/qwen3.8-27b`, API compatible OpenAI), **MCP** (Model Context Protocol)
- **Telegram Bots**
- **Springdoc OpenAPI** (Swagger UI)
- **Angular**, **keycloak-angular**, **Bootstrap**, **Bootstrap Icons**, **ngx-markdown**

---

## Organisation de chaque micro-service

Chaque service métier suit une architecture en couches :

```
controllers   -> endpoints REST
services      -> logique métier (+ outils MCP avec @McpTool)
repositories  -> accès aux données (Spring Data JPA)
entities      -> tables de la base H2
enums         -> statuts et types (CreditStatus, Channel, OperationType)
dtos          -> données échangées avec le client (Request / Response)
mappers       -> conversion Entité <-> DTO
security      -> SecurityConfig, JwtAuthConverter, McpKeyFilter
events        -> événements Kafka (bank-account-service, analytics-service)
feign         -> client OpenFeign (bank-account-service)
```

---

## 1. Customer-Service

Tous les clients :

<a href="screenShots/customerScreens/1-showCustomers.png"><img src="screenShots/customerScreens/1-showCustomers.png" alt="Liste des clients" width="350"></a>

Un client par son id :

<a href="screenShots/customerScreens/2-showCustomer.png"><img src="screenShots/customerScreens/2-showCustomer.png" alt="Client par id" width="350"></a>

---

## 2. Bank-Account-Service

Tous les comptes (Swagger UI) :

<a href="screenShots/bankAccountScreens/1-showBankAccounts.png"><img src="screenShots/bankAccountScreens/1-showBankAccounts.png" alt="Liste des comptes" width="600"></a>

Un compte par son id :

<a href="screenShots/bankAccountScreens/2-showBankAccount.png"><img src="screenShots/bankAccountScreens/2-showBankAccount.png" alt="Compte par id" width="600"></a>

### Communication entre services avec OpenFeign

Bank-Account-Service appelle Customer-Service pour récupérer les informations du propriétaire du compte :

<a href="screenShots/bankAccountScreens/3-openFeign.png"><img src="screenShots/bankAccountScreens/3-openFeign.png" alt="OpenFeign" width="600"></a>

### Circuit Breaker (Resilience4J)

Quand Customer-Service est arrêté, Bank-Account-Service ne plante pas : la méthode de secours (fallback) renvoie un client par défaut.

<a href="screenShots/bankAccountScreens/4-resilience4j.png"><img src="screenShots/bankAccountScreens/4-resilience4j.png" alt="Circuit Breaker" width="600"></a>

### Opérations sur les comptes

Un versement (`CREDIT`) ou un retrait (`DEBIT`) met à jour le solde et enregistre l'opération. Un retrait supérieur au solde est refusé :

<a href="screenShots/creditScreens/7-operations.png"><img src="screenShots/creditScreens/7-operations.png" alt="Opérations" width="600"></a>

<a href="screenShots/creditScreens/6-solde-insuffisant.png"><img src="screenShots/creditScreens/6-solde-insuffisant.png" alt="Solde insuffisant" width="600"></a>

---

## 3. Discovery Service (Eureka)

Les services inscrits dans l'annuaire :

<a href="screenShots/creditScreens/1-eureka.png"><img src="screenShots/creditScreens/1-eureka.png" alt="Eureka" width="600"></a>

---

## 4. Gateway

Les routes sont générées à partir d'Eureka, avec le nom du service dans l'URL (`http://localhost:8888/NOM-DU-SERVICE/...`).

Routage vers `credit-service` :

<a href="screenShots/creditScreens/5-gateway.png"><img src="screenShots/creditScreens/5-gateway.png" alt="Gateway credit-service" width="600"></a>

Routage vers le chatbot :

<a href="screenShots/gatewayScreens/3-gatewayChatbot1.png"><img src="screenShots/gatewayScreens/3-gatewayChatbot1.png" alt="Gateway dynamique vers le chatbot 1" width="600"></a>

<a href="screenShots/gatewayScreens/4-gatewayChatbot2.png"><img src="screenShots/gatewayScreens/4-gatewayChatbot2.png" alt="Gateway dynamique vers le chatbot 2" width="600"></a>

Les routes statiques du Projet 1 vers les clients et les comptes :

<a href="screenShots/gatewayScreens/1-gatewayCustomers.png"><img src="screenShots/gatewayScreens/1-gatewayCustomers.png" alt="Gateway clients" width="350"></a>

<a href="screenShots/gatewayScreens/2-gatewayBankAccounts.png"><img src="screenShots/gatewayScreens/2-gatewayBankAccounts.png" alt="Gateway comptes" width="600"></a>

La Gateway autorise aussi les appels du front Angular grâce à une configuration **CORS** globale (`globalcors`), maintenant fournie par le Config Service (`ebank-config/gateway-service.yml`).

---

## 5. Config Service

Chaque service ne garde localement que son nom, son port et l'adresse du Config Service :

```properties
spring.application.name=credit-service
server.port=8084
spring.config.import=optional:configserver:http://localhost:9999
```

Le reste est dans le dossier **`ebank-config`** :

| Fichier | Contenu |
|---|---|
| `application.properties` | commun à tous : Eureka, Keycloak, messages d'erreur, clé MCP |
| `customer-service.properties` | base H2, serveur MCP |
| `bank-account-service.properties` | base H2, serveur MCP, Kafka |
| `credit-service.properties` | base H2, serveur MCP |
| `analytics-service.properties` | Kafka Streams |
| `chatbot-service.properties` | Groq, clients MCP, Telegram |
| `gateway-service.yml` | CORS |

Configuration envoyée à `credit-service` (fichier propre + fichier commun) :

<a href="screenShots/configScreens/1-config-credit-service.png"><img src="screenShots/configScreens/1-config-credit-service.png" alt="Configuration credit-service" width="600"></a>

Au démarrage, le service récupère sa configuration :

<a href="screenShots/configScreens/2-credit-fetching-config.png"><img src="screenShots/configScreens/2-credit-fetching-config.png" alt="credit-service récupère sa configuration" width="600"></a>

<a href="screenShots/configScreens/3-chatbot-fetching-config.png"><img src="screenShots/configScreens/3-chatbot-fetching-config.png" alt="chatbot-service récupère sa configuration" width="600"></a>

Configuration de la Gateway :

<a href="screenShots/configScreens/4-gateway-config.png"><img src="screenShots/configScreens/4-gateway-config.png" alt="Configuration gateway" width="600"></a>

---

## 6. Sécurité avec Keycloak

Le realm **`ebank-realm`** contient le client public **`ebank-angular`** (PKCE), les rôles **`CLIENT`** et **`CONSEILLER`**, et les utilisateurs de démonstration.

<a href="screenShots/keycloakScreens/1-client.png"><img src="screenShots/keycloakScreens/1-client.png" alt="Client Keycloak" width="600"></a>

<a href="screenShots/keycloakScreens/2-roles.png"><img src="screenShots/keycloakScreens/2-roles.png" alt="Rôles" width="600"></a>

<a href="screenShots/keycloakScreens/3-users.png"><img src="screenShots/keycloakScreens/3-users.png" alt="Utilisateurs" width="600"></a>

Obtention d'un jeton (`keycloak.http`) :

<a href="screenShots/keycloakScreens/4-token.png"><img src="screenShots/keycloakScreens/4-token.png" alt="Jeton" width="600"></a>

Chaque micro-service est un **resource server** : il vérifie le jeton et lit les rôles dans `realm_access.roles` (`JwtAuthConverter`). Les droits sont contrôlés côté serveur avec `@PreAuthorize`.

| Rôle | Droits |
|---|---|
| `CLIENT` | déposer une demande, consulter **uniquement ses propres** demandes, lier son compte Telegram |
| `CONSEILLER` | consulter et traiter toutes les demandes, tableau de bord, comptes, clients, assistant IA |

Sans jeton : `401`

<a href="screenShots/keycloakScreens/5-sans-token-401.png"><img src="screenShots/keycloakScreens/5-sans-token-401.png" alt="Sans jeton" width="600"></a>

Un client consulte la demande d'un autre client : `403`

<a href="screenShots/keycloakScreens/6-autre-client-403.png"><img src="screenShots/keycloakScreens/6-autre-client-403.png" alt="Autre client" width="600"></a>

Un client essaie de prendre une décision : `403`

<a href="screenShots/keycloakScreens/7-client-decision-403.png"><img src="screenShots/keycloakScreens/7-client-decision-403.png" alt="Client décision" width="600"></a>

Un client essaie d'accéder au tableau de bord : `403`

<a href="screenShots/keycloakScreens/9-client-dashboard-403.png"><img src="screenShots/keycloakScreens/9-client-dashboard-403.png" alt="Client tableau de bord" width="600"></a>

Le jeton est propagé par OpenFeign (`FeignTokenInterceptor`) quand Bank-Account-Service appelle Customer-Service :

<a href="screenShots/keycloakScreens/8-feign-token.png"><img src="screenShots/keycloakScreens/8-feign-token.png" alt="Jeton propagé par Feign" width="600"></a>

### Protection des endpoints MCP

Les endpoints `/mcp` sont appelés de service à service par le chatbot, sans utilisateur connecté. Ils sont protégés par une **clé partagée** : le chatbot l'envoie dans l'en-tête `X-Mcp-Key`, et un filtre (`McpKeyFilter`) refuse tout appel sans la bonne clé.

<a href="screenShots/customerScreens/3-mcp-sans-cle-401.png"><img src="screenShots/customerScreens/3-mcp-sans-cle-401.png" alt="MCP sans clé" width="600"></a>

---

## 7. Credit-Service

Une demande contient une **référence** (`CR-XXXXXXXX`), le client (nom d'utilisateur Keycloak), le montant, la durée, le **canal** (`ANGULAR` ou `TELEGRAM`), le **statut** (`PENDING`, `ACCEPTED`, `REJECTED`), le motif de décision et les dates de dépôt et de décision.

| Méthode | Endpoint | Rôle | Description |
|---|---|---|---|
| `POST` | `/credits` | `CLIENT` | déposer une demande |
| `GET` | `/credits/mine` | `CLIENT` | mes demandes |
| `GET` | `/credits/{reference}` | `CLIENT` (la sienne) ou `CONSEILLER` | détail |
| `GET` | `/credits` | `CONSEILLER` | toutes les demandes |
| `PUT` | `/credits/{reference}/accept` | `CONSEILLER` | accepter, avec motif |
| `PUT` | `/credits/{reference}/reject` | `CONSEILLER` | refuser, avec motif |
| `GET` | `/credits/stats?from=&to=` | `CONSEILLER` | indicateurs du tableau de bord |
| `POST` | `/telegram/link-code` | `CLIENT` | générer un code de liaison (6 chiffres, valable 10 min) |
| `GET` | `/telegram/status` | `CLIENT` | compte Telegram lié ou non |

Outils MCP : `linkTelegramAccount`, `createCreditFromTelegram`, `getTelegramCredits`.

Dépôt d'une demande :

<a href="screenShots/creditScreens/2-depot.png"><img src="screenShots/creditScreens/2-depot.png" alt="Dépôt" width="600"></a>

Acceptation par le conseiller, avec un motif :

<a href="screenShots/creditScreens/3-acceptation.png"><img src="screenShots/creditScreens/3-acceptation.png" alt="Acceptation" width="600"></a>

La décision est conservée : une demande déjà traitée ne peut plus être modifiée (`409`) :

<a href="screenShots/creditScreens/4-decision-conservee.png"><img src="screenShots/creditScreens/4-decision-conservee.png" alt="Décision conservée" width="600"></a>

---

## 8. Kafka et Analytics-Service

Après chaque opération réussie, Bank-Account-Service publie un événement sur le topic **`operations-topic`** (`StreamBridge`). Un retrait refusé ne publie rien.

Kafka tourne dans Docker :

<a href="screenShots/kafkaScreens/1-docker-kafka.png"><img src="screenShots/kafkaScreens/1-docker-kafka.png" alt="Kafka Docker" width="600"></a>

Événements reçus sur le topic :

<a href="screenShots/kafkaScreens/2-topic-operations.png"><img src="screenShots/kafkaScreens/2-topic-operations.png" alt="Topic operations" width="600"></a>

Analytics-Service consomme ces événements avec **Kafka Streams** et calcule, pour chaque compte et chaque fenêtre d'une minute, le **nombre d'opérations** et le **cumul des débits et des crédits** :

<a href="screenShots/kafkaScreens/3-analytics-stats.png"><img src="screenShots/kafkaScreens/3-analytics-stats.png" alt="Statistiques" width="600"></a>

---

## 9. Chatbot IA (Spring AI + MCP)

Les micro-services exposent leurs fonctionnalités comme **outils MCP** (`@McpTool`). Le chatbot les découvre et **le modèle choisit lui-même** l'outil à appeler selon la question.

Le modèle est servi par **Groq**, qui expose une API compatible OpenAI : Spring AI utilise donc le même client OpenAI, avec une autre `base-url`. Deux endpoints sont disponibles :

- `/chat` : la réponse complète en une seule fois ;
- `/chatStream` : la réponse envoyée morceau par morceau (`Flux<String>`).

Question générale (sans outil) :

<a href="screenShots/chatbotScreens/1-chatbot.png"><img src="screenShots/chatbotScreens/1-chatbot.png" alt="Question générale" width="600"></a>

Mémoire de la conversation :

<a href="screenShots/chatbotScreens/2-chatbotMemoire.png"><img src="screenShots/chatbotScreens/2-chatbotMemoire.png" alt="Mémoire" width="600"></a>

Liste des clients :

<a href="screenShots/chatbotScreens/3-chatbotCustomers.png"><img src="screenShots/chatbotScreens/3-chatbotCustomers.png" alt="Clients" width="600"></a>

Un client :

<a href="screenShots/chatbotScreens/4-chatbotCustomerId.png"><img src="screenShots/chatbotScreens/4-chatbotCustomerId.png" alt="Client 1" width="600"></a>

Tous les comptes :

<a href="screenShots/chatbotScreens/5-chatbotBankAccounts.png"><img src="screenShots/chatbotScreens/5-chatbotBankAccounts.png" alt="Comptes" width="600"></a>

Détails d'un compte, avec son propriétaire :

<a href="screenShots/chatbotScreens/6-chatbotBankAccountId.png"><img src="screenShots/chatbotScreens/6-chatbotBankAccountId.png" alt="Détails compte" width="600"></a>

Comptes d'un client sous forme de tableau :

<a href="screenShots/chatbotScreens/7-chatbotCustomerBankAccounts.png"><img src="screenShots/chatbotScreens/7-chatbotCustomerBankAccounts.png" alt="Tableau" width="600"></a>

### Bot Telegram

<a href="screenShots/chatbotScreens/8-chatbotTelegram.png"><img src="screenShots/chatbotScreens/8-chatbotTelegram.png" alt="Telegram" width="600"></a>

### Dépôt d'une demande de crédit via Telegram

Le bot Telegram a son propre agent (`TelegramAgent`), séparé de l'assistant Angular, avec deux outils : `prepareCreditRequest` et `getMyCreditRequests`. Il passe par le client MCP de `credit-service`.

1. Le client génère un code dans son espace Angular, puis l'envoie au bot : `/lier CODE`. Le compte Telegram est alors lié à son identité E-Bank.

<a href="screenShots/chatbotScreens/10-telegram-liaison.png"><img src="screenShots/chatbotScreens/10-telegram-liaison.png" alt="Liaison Telegram" width="600"></a>

2. Le bot collecte le montant et la durée, affiche un récapitulatif et attend une confirmation explicite. La réponse **oui** est vérifiée par le code (et non par le modèle), puis l'outil MCP `createCreditFromTelegram` crée la demande et le bot renvoie la référence.

<a href="screenShots/chatbotScreens/11-telegram-depot.png"><img src="screenShots/chatbotScreens/11-telegram-depot.png" alt="Dépôt Telegram" width="600"></a>

3. Si le client répond **non** ou ne répond pas (la demande préparée expire après 10 minutes), **aucune demande n'est créée**.

<a href="screenShots/chatbotScreens/12-telegram-annulation.png"><img src="screenShots/chatbotScreens/12-telegram-annulation.png" alt="Annulation" width="600"></a>

### Extension : suivi des demandes via Telegram

Le client envoie « mes demandes » : l'outil MCP `getTelegramCredits` renvoie **uniquement** les demandes de l'identité liée à ce compte Telegram (référence, montant, durée, statut, motif).

<a href="screenShots/chatbotScreens/13-telegram-suivi.png"><img src="screenShots/chatbotScreens/13-telegram-suivi.png" alt="Suivi Telegram" width="600"></a>

---

## 10. Front Angular

Le front appelle les micro-services **à travers la Gateway** (`http://localhost:8888/NOM-DU-SERVICE/...`). Chaque page gère les états de la requête (succès / erreur), et un **intercepteur HTTP** affiche un indicateur de chargement pendant les appels.

### Connexion Keycloak

L'application redirige vers Keycloak à l'ouverture. Le jeton est ensuite ajouté automatiquement aux appels vers la Gateway (`includeBearerTokenInterceptor`), et les routes sont protégées par rôle (`createAuthGuard`).

<a href="screenShots/angularScreens/7-login-keycloak.png"><img src="screenShots/angularScreens/7-login-keycloak.png" alt="Connexion Keycloak" width="600"></a>

### Espace client : Mes demandes

Récapitulatif avant confirmation :

<a href="screenShots/angularScreens/10-recapitulatif.png"><img src="screenShots/angularScreens/10-recapitulatif.png" alt="Récapitulatif" width="600"></a>

Référence de la demande déposée :

<a href="screenShots/angularScreens/11-reference.png"><img src="screenShots/angularScreens/11-reference.png" alt="Référence" width="600"></a>

Un autre client (`client2`) ne voit pas les demandes de `client1` :

<a href="screenShots/angularScreens/12-client2-vide.png"><img src="screenShots/angularScreens/12-client2-vide.png" alt="client2" width="600"></a>

Liaison du compte Telegram (code à usage unique, puis badge **Compte lié**) :

<a href="screenShots/angularScreens/17-code-liaison-telegram.png"><img src="screenShots/angularScreens/17-code-liaison-telegram.png" alt="Code de liaison" width="600"></a>

<a href="screenShots/angularScreens/18-compte-lie.png"><img src="screenShots/angularScreens/18-compte-lie.png" alt="Compte lié" width="600"></a>

La demande déposée via Telegram apparaît dans l'espace Angular du client :

<a href="screenShots/angularScreens/19-demande-telegram.png"><img src="screenShots/angularScreens/19-demande-telegram.png" alt="Demande Telegram" width="600"></a>

### Espace conseiller

Comptes et clients :

<a href="screenShots/angularScreens/8-conseiller-comptes.png"><img src="screenShots/angularScreens/8-conseiller-comptes.png" alt="Comptes" width="600"></a>

<a href="screenShots/angularScreens/9-conseiller-clients.png"><img src="screenShots/angularScreens/9-conseiller-clients.png" alt="Clients" width="600"></a>

Toutes les demandes, avec leur canal, et leur traitement (accepter ou refuser avec un motif obligatoire) :

<a href="screenShots/angularScreens/13-conseiller-demandes.png"><img src="screenShots/angularScreens/13-conseiller-demandes.png" alt="Demandes" width="600"></a>

### Tableau de bord conseiller

Nombre de demandes en attente, acceptées et refusées, et **délai moyen** entre le dépôt et la décision. Les deux canaux alimentent les mêmes indicateurs.

<a href="screenShots/angularScreens/14-dashboard.png"><img src="screenShots/angularScreens/14-dashboard.png" alt="Tableau de bord" width="600"></a>

Filtre sur la période de dépôt :

<a href="screenShots/angularScreens/15-dashboard-filtre.png"><img src="screenShots/angularScreens/15-dashboard-filtre.png" alt="Filtre" width="600"></a>

Opérations en temps réel (statistiques d'Analytics-Service, rafraîchies toutes les 3 secondes) :

<a href="screenShots/angularScreens/16-operations-temps-reel.png"><img src="screenShots/angularScreens/16-operations-temps-reel.png" alt="Opérations en temps réel" width="600"></a>

### Assistant IA

La réponse du chatbot s'affiche **en streaming** (au fur et à mesure qu'elle est générée) et est mise en forme avec **ngx-markdown** (tableaux, listes, gras).

<a href="screenShots/angularScreens/3-bot1.png"><img src="screenShots/angularScreens/3-bot1.png" alt="Assistant IA 1" width="600"></a>

<a href="screenShots/angularScreens/4-bot2.png"><img src="screenShots/angularScreens/4-bot2.png" alt="Assistant IA 2" width="600"></a>

Ajout d'un compte bancaire au client 1 depuis le chatbot (outil MCP), avant et après :

<a href="screenShots/angularScreens/5-bot-avant-ajout-compteBancaire-client1.png"><img src="screenShots/angularScreens/5-bot-avant-ajout-compteBancaire-client1.png" alt="Avant ajout" width="600"></a>

<a href="screenShots/angularScreens/6-bot-apres-ajout-compteBancaire-client1.png"><img src="screenShots/angularScreens/6-bot-apres-ajout-compteBancaire-client1.png" alt="Après ajout" width="600"></a>

L'assistant continue de fonctionner avec la protection des endpoints MCP (le chatbot envoie la clé) :

<a href="screenShots/chatbotScreens/14-assistant-avec-cle.png"><img src="screenShots/chatbotScreens/14-assistant-avec-cle.png" alt="Assistant avec clé" width="600"></a>

---

## Lancer le projet

### Prérequis

JDK 17, Maven, Node.js et Angular CLI, Docker Desktop, Keycloak 26.

### Variables d'environnement

Les clés ne sont pas dans le code. Avant de lancer `chatbot-service`, définir :

| Variable | Description |
|---|---|
| `GROQ_API_KEY` | clé de l'API Groq (https://console.groq.com) |
| `TELEGRAM_BOT_TOKEN` | token du bot Telegram (BotFather) |
| `MCP_INTERNAL_KEY` | facultative : clé partagée des endpoints MCP (par défaut `ebank-mcp-dev-key`) |

### Keycloak

```
cd keycloak-26.8.2\bin
kc.bat start-dev --http-port=8180
```

Dans la console d'administration (http://localhost:8180), créer :

1. le realm **`ebank-realm`** ;
2. le client **`ebank-angular`** : public, *Standard flow* et *Direct access grants*, PKCE `S256`, *Valid redirect URIs* `http://localhost:4200/*`, *Web origins* `http://localhost:4200` ;
3. les rôles de realm **`CLIENT`** et **`CONSEILLER`** ;
4. les utilisateurs ci-dessous, avec leur mot de passe (non temporaire) et leur rôle.

### Comptes de démonstration

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `client1` | `1212` | `CLIENT` |
| `client2` | `1212` | `CLIENT` |
| `conseiller1` | `1212` | `CONSEILLER` |

Les bases H2 sont en mémoire : au démarrage, chaque client reçoit trois demandes de démonstration (une acceptée, une refusée, une en attente).

### Ordre de démarrage

1. Kafka : `docker compose up -d`
2. `discovery-service`
3. `config-service`
4. Keycloak
5. `customer-service`, `bank-account-service`, `credit-service`, `analytics-service`
6. `gateway-service`
7. `angular-front` :

```
cd angular-front
npm install --legacy-peer-deps
ng serve
```

8. `chatbot-service` en dernier (il se connecte aux serveurs MCP au démarrage)

### URLs utiles

| URL | Description |
|---|---|
| http://localhost:4200 | Front Angular |
| http://localhost:8761 | Tableau de bord Eureka |
| http://localhost:9999/credit-service/default | Configuration de credit-service |
| http://localhost:8180 | Console Keycloak |
| http://localhost:8888/CREDIT-SERVICE/credits/mine | Mes demandes via la Gateway (jeton requis) |
| http://localhost:8083/swagger-ui.html | Swagger du chatbot |

### Fichiers de test

| Fichier | Contenu |
|---|---|
| `keycloak.http` | jetons de `client1`, `client2` et `conseiller1` |
| `credit-service/credits.http` | dépôt, décisions, contrôles d'accès (401, 403, 409, 400), statistiques, MCP |
| `bank-account-service/operations.http` | versement, retrait, solde insuffisant, MCP sans clé |
| `analytics-service/analytics.http` | statistiques des opérations |

---

## Scénario de démonstration

1. **`client1`** dépose une demande depuis Angular et reçoit une référence.
2. **`client1`** lie son compte Telegram (`/lier CODE`), puis dépose une demande via le bot, avec confirmation explicite.
3. **`conseiller1`** voit les deux demandes, et traite celle déposée via Telegram avec un motif.
4. Le **tableau de bord** et le statut côté client (Angular et Telegram) sont mis à jour.
5. L'API refuse qu'un autre client consulte la demande (`403`), qu'un client accède au tableau de bord (`403`) ou prenne une décision (`403`).
6. Un dépôt Telegram interrompu (réponse **non**) ne crée aucune demande.
7. Extension : « mes demandes » dans Telegram affiche les demandes du client et leur statut.