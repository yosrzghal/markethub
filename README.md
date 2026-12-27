# MarketHub — place de marché (microservices événementiels)

Projet d'architecture logicielle, sujet 8. Java 17, Spring Boot 3.5, Spring Cloud Gateway, RabbitMQ, MySQL.

| Projet | Port | Rôle |
|---|---|---|
| catalog-service | 8081 | vendeurs et produits (base `markethub_catalog`) |
| order-service | 8082 | commandes multi-vendeurs (base `markethub_orders`) |
| inventory-service | 8083 | stocks et réservations (base `markethub_inventory`) |
| payout-service | 8084 | commissions et reversements (base `markethub_payout`) |
| gateway-service | 8080 | point d'entrée unique |

Les services ne s'appellent pas entre eux : ils échangent des événements par RabbitMQ (exchange `market.events`).

```
catalog   --ProductPublished--> inventory, order
order     --OrderPlaced-------> inventory
inventory --StockReserved / StockRejected--> order
order     --OrderConfirmed----> payout
payout    --PayoutScheduled
```

## Mise en route
Prérequis : Docker Desktop. Les ports 8080, 5672 et 15672 doivent être libres.

1. Ouvrir un terminal à la racine du projet (là où se trouve `docker-compose.yml`).
2. Lancer : `docker compose up -d --build` (le premier build dure plusieurs minutes).
3. Vérifier : `docker compose ps`.
4. Tester avec `tests.http` (tout passe par http://localhost:8080).
5. Swagger : http://localhost:8080/swagger-ui.html, puis choisir le service dans **Select a definition**.
6. Console RabbitMQ : http://localhost:15672 (`guest` / `guest`).

Les bases et leurs comptes sont créés par `docker/mysql/init.sql` au premier démarrage.
Pour repartir de zéro (**efface les données**) : `docker compose down -v`.

## Quatre scénarios de démonstration

| Scénario | Action | Résultat attendu |
|---|---|---|
| Flux nominal | vendeur, produit, commande | `PENDING` puis `CONFIRMED`, stock diminué |
| Panne du consommateur | `docker compose stop inventory-service`, 5 commandes, puis `docker compose start inventory-service` | messages en attente dans `inventory.order-placed`, puis traités |
| Message en échec | `MARKETHUB_DEMO_POISON_CUSTOMER=poison` sur inventory-service, commande du client `poison` | 3 tentatives, puis `inventory.order-placed.dlq` |
| Doublon | publier deux fois le même `eventId` | effet appliqué une seule fois |

## Règles de gestion
- Une commande est réservée en tout ou rien ; le stock n'est jamais négatif.
- Commission de 10 % sur chaque ligne vendue.
- Reversement le lundi à 03:00, ou à la main : `POST /api/payouts/run`.

## Limites connues
- Avis des clients (UC6) non implémentés : service prévu, hors du chemin d'achat.
- Index de recherche (OpenSearch) non implémenté : recherche par préfixe en base.
- Pas de sécurité (JWT, TLS).
- Pas de transactional outbox : un événement peut être perdu si RabbitMQ tombe après le commit.
