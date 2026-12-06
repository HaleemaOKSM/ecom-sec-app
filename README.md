# Keycloak – Partie 1 : Installation, configuration et authentification

Ce document résume les étapes réalisées lors de la première partie : installation de Keycloak, création d'un realm, d'un client, de rôles et d'utilisateurs, test de l'authentification avec Postman, puis personnalisation (OTP, politique de mot de passe, etc.).

---


## 1. Présentation de Keycloak

- Keycloak est un outil **open source** de gestion des identités et des accès (IAM).
- Il est développé avec **Quarkus** (framework Java concurrent de Spring pour les microservices, développé par JBoss/Red Hat) et une interface d'administration en **Angular**.
- Une nouvelle version sort environ tous les 3 à 6 mois. Pour un outil de sécurité, il est important de **mettre à jour régulièrement** car chaque mise à jour corrige souvent des failles.
- Versions rencontrées : 19 (il y a deux ans), 23 (démo), 26 (version actuelle).

Fonctionnalités principales vues :

| Fonctionnalité | Description |
|---|---|
| **Realm** | Territoire à sécuriser : ensemble d'applications, utilisateurs, rôles |
| **Client** | Une application (ex. un frontend) à sécuriser |
| **Rôles / Utilisateurs** | Gestion de l'identité et des droits |
| **Thèmes** | Personnalisation de la page d'authentification |
| **User Federation** | Délégation à un annuaire existant (LDAP, Active Directory) |
| **Identity Providers** | Authentification via GitHub, Google, Facebook, Twitter… |

---

## 2. Téléchargement et démarrage

1. Télécharger Keycloak depuis le site officiel (section *Downloads*).
2. Décompresser l'archive.
3. Démarrer en mode développement :

```bash
# Linux / macOS
bin/kc.sh start-dev

# Windows
bin\kc.bat start-dev
```
![img.png](img.png)
4. Accéder à la console : <http://localhost:8080>

---

## 3. Création du compte administrateur

- **Version 23** : au premier accès à la console d'administration, on crée l'administrateur depuis l'interface (ex. `admin` / `admin`).
- **Version 26** : le nom d'utilisateur et le mot de passe de l'administrateur doivent être fournis via des **variables d'environnement avant le démarrage** (`KC_BOOTSTRAP_ADMIN_USERNAME` et `KC_BOOTSTRAP_ADMIN_PASSWORD`).

![img_1.png](img_1.png)
![img_2.png](img_2.png)
---

## 4. Création du Realm

Un **Realm** est le « royaume » à sécuriser : il regroupe applications, utilisateurs, rôles, etc. C'est la première chose à créer pour chaque projet (ou ensemble de projets).

- Nom du realm créé : **`bdcc`**

![img_3.png](img_3.png)
![img_4.png](img_4.png)
---

## 5. Création du Client

Pour chaque application (ou frontend), on crée un **client**.

- **Client ID** : `app-client`
- Paramètres par défaut conservés.
- Point d'attention : **Web Origins** — si le domaine du frontend (ex. `http://localhost:4200`) n'est pas autorisé, on rencontrera des problèmes CORS. Ce paramètre sera défini plus tard lors de la sécurisation du frontend.

![img_5.png](img_5.png)
![img_6.png](img_6.png)
---

## 6. Création des rôles

Deux rôles créés :

- `USER`
- `ADMIN`

![img_7.png](img_7.png)
---

## 7. Création des utilisateurs

| Utilisateur | Email | Mot de passe | Temporaire |
|---|---|---|---|
| `user1` | user1@gmail.com | `1234` | Non |
| `user2` | user2@gmail.com | `1234` | Non |

- Pour définir le mot de passe : onglet **Credentials → Set password**.
- Par défaut, le mot de passe est *temporaire* (l'utilisateur doit le changer à la première connexion). Ici, l'option est **désactivée** pour faciliter les tests avec Postman.

![img_8.png](img_8.png)
![img_9.png](img_9.png)
![img_10.png](img_10.png)
![img_11.png](img_11.png)
---

## 8. Affectation des rôles aux utilisateurs

Dans l'onglet **Role mapping** de chaque utilisateur :

- `user1` → rôle `USER`
![img_13.png](img_13.png)

- `user2` → rôles `USER` et `ADMIN`
![img_12.png](img_12.png)

---

## 9. Test de l'authentification avec Postman

### Récupération de l'URL du Token Endpoint

*Realm settings → OpenID Endpoint Configuration* : ce lien (`.well-known/openid-configuration`) renvoie un JSON listant tous les endpoints, dont le `token_endpoint`.

```
http://localhost:8080/realms/ecom-app-realm/.well-known/openid-configuration
```
![img_14.png](img_14.png)
### Requête `POST`

**Headers**

| Clé | Valeur |
|---|---|
| `Content-Type` | `application/x-www-form-urlencoded` |

**Body** (`x-www-form-urlencoded`)

| Clé | Valeur |
|---|---|
| `grant_type` | `password` |
| `username` | `user1` |
| `password` | `1234` |
| `client_id` | `app-test` |

![img_15.png](img_15.png)

La réponse contient :

- `access_token` : expire par défaut après **300 secondes (5 min)**
- `refresh_token` : expire par défaut après **1800 secondes (30 min)**

Ces durées sont configurables dans Keycloak.

---

## 10. Analyse des tokens JWT

En collant le token sur <https://jwt.io> on peut en voir le contenu :

- **Access token** : signé avec **RSA**. Contient la date d'expiration (`exp`), `jti`, l'audience (`aud`), `sub` (identifiant de l'utilisateur), `realm_access` (rôles), ainsi que `given_name`, `family_name`, `email`, etc.
- **Refresh token** : signé avec **HMAC**. Il ne sert qu'à renouveler les tokens : il ne contient ni rôles ni informations utilisateur, seulement l'identifiant et la date d'expiration.

![img_16.png](img_16.png)
> 💡 Cas d'usage : une application mobile envoie le formulaire (username/mot de passe), reçoit le token, le stocke, puis l'utilise pour accéder au backend.

---

## 11. Authentification avec Refresh Token

On remplace `grant_type=password` par `grant_type=refresh_token` : plus besoin de username/mot de passe.

| Clé | Valeur |
|---|---|
| `grant_type` | `refresh_token` |
| `client_id` | `app-test` |
| `refresh_token` | *(valeur du refresh token)* |

Keycloak renvoie un **nouvel access token** et un **nouveau refresh token**.

![img_17.png](img_17.png)
---

## 12. Authentification avec Client Credentials

Utile pour l'authentification **entre services backend**.

### Configuration dans Keycloak

*Clients → app-test → Settings → Capability config / Authentication flow* :

- Activer **Client authentication**
- Activer **Service account roles**
- Enregistrer, puis récupérer le **Client secret** dans l'onglet **Credentials**

![img_18.png](img_18.png)
### Requête Postman

| Clé | Valeur |
|---|---|
| `grant_type` | `client_credentials` |
| `client_id` | `app-test` |
| `client_secret` | *(secret copié)* |


> ⚠️ Une fois **Client authentication** activée, l'authentification par `password` nécessite aussi l'envoi du `client_secret`, sinon la requête est refusée (*non autorisé*).

![img_19.png](img_19.png)
---

# Part 2 : Sécuriser une architecture micro-service Spring / Angular avec Keycloak

## 1. Backend Spring Boot (`inventory-service`)

### 1er test
![img_20.png](img_20.png)

## 2. Frontend Angular

### Navbar
![img_21.png](img_21.png)

### 1er test (navbar + components)
![img_22.png](img_22.png)
![img_23.png](img_23.png)

### Liste des produits
![img_24.png](img_24.png)

## 3. Keycloak

### Test avec authentification Keycloak
![img_25.png](img_25.png)

### Test de l'endpoint `/auth`
![img_26.png](img_26.png)

### Test du `JwtAuthConverter`
![img_27.png](img_27.png)

## 4. Angular + Keycloak

### Test de l'intégration
![img_28.png](img_28.png)
![img_29.png](img_29.png)

### Login
![img_30.png](img_30.png)

### Modification des paramètres de login dans Keycloak
![img_31.png](img_31.png)
![img_32.png](img_32.png)
![img_33.png](img_33.png)
# Part 3 : order-service + communication sécurisée entre microservices

Création d'un second microservice `order-service` (port 8088), sécurisé avec OAuth2 Resource Server (JWT Keycloak). Il communique avec `inventory-service` via **OpenFeign**, en propageant le JWT de l'utilisateur grâce à un `RequestInterceptor`.

## 1. Test de la base de données (h2-console)
![img_34.png](img_34.png)

## 2. Endpoint `GET /api/orders`
![img_35.png](img_35.png)

## 3. Liste des commandes dans Angular
![img_36.png](img_36.png)

## 4. Ajout du bouton Details
![img_37.png](img_37.png)

## 5. Détails d'une commande
![img_38.png](img_38.png)