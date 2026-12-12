# FluxERP

Application de gestion de stock et de traçabilité opérationnelle composée d'un backend **Spring Boot** (API **GraphQL** et **Spring Data JPA**) et d'une interface de pilotage.

## Fonctionnalités principales

- **Pilotage & KPI (`dashboardOverview`)** : suivi global des articles, alertes de stock bas, volume en stock, activité récente et mouvements.
- **Catalogue & Recherche (`products` / `searchProducts` / `product`)** : filtrage par recherche textuelle et stock bas, consultation d'un article et création (`createProduct`).
- **Mouvements & Bons Multi-Lignes (`movements` / `recordMovement` / `recordMultiLineVoucher`)** : enregistrement des entrées, sorties et ajustements (`IN`, `OUT`, `ADJUSTMENT`), bons multi-lignes et génération d'un reçu (`VoucherReceipt`).
- **Lots & Traçabilité (`lotsByProduct` / FEFO)** : consultation des lots par produit et gestion des sorties selon la priorité d'expiration (FEFO).

## Architecture technique

- **Backend** : Java 21, Spring Boot, Spring GraphQL, Spring Data JPA, base de données relationnelle (MySQL).
- **Scalars GraphQL personnalisés** : `Instant` et `LocalDate` configurés dans `com.minierp.config.GraphQlScalarConfig`.
- **Schéma GraphQL** : `src/main/resources/graphql/schema.graphqls`.

## Démarrage rapide

### 1. Configurer la base de données
Vérifiez vos paramètres de connexion (URL JDBC, utilisateur, mot de passe) dans `src/main/resources/application.properties` (ou via variables d'environnement / un fichier `.env` non versionné).

### 2. Compiler et lancer le backend
Depuis la racine du projet :

```bash
mvn clean spring-boot:run
