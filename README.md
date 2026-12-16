# MoyaDostavka (МояДоставка)

[Русская версия](README.ru.md)

Backend for a food and goods delivery platform for the Russian market. Partner businesses (restaurants, shops, pharmacies and others) receive orders, a dispatcher assigns couriers, and couriers pick up orders and deliver them to the recipient.

> **Status:** in development. Done: REST API, services with order-status rules, error handling, database migrations, JWT authentication, roles and access control to own and others' data, Swagger documentation, CORS, service tests and access-rule tests, partner menus and a public catalog, customer self-registration, customer orders from a cart with server-side totals, a simple website. Next: partner accepts orders, online payments (see [Roadmap](#roadmap)).

## Tech stack

- Java 17
- Spring Boot 4 (Web MVC, Data JPA, Validation, Security)
- JWT (jjwt) for token-based authentication
- MapStruct for entity ↔ DTO mapping
- PostgreSQL 16 in Docker
- Flyway for database migrations
- Maven (via the `mvnw` wrapper, no local Maven install needed)

## Getting started

Requirements: **Java 17+** and **Docker**.

1. Clone the repository:
   ```bash
   git clone https://github.com/Max926-24/MyLiferando.git
   cd MyLiferando
   ```
2. Start the database:
   ```bash
   docker compose up -d
   ```
   PostgreSQL runs on port **5433** (database `myliferando`, user and password `postgres`).
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   The app starts at http://localhost:8080. On first start, Flyway creates the tables from the migrations in `src/main/resources/db/migration`.
4. Run the tests (the database must be running):
   ```bash
   ./mvnw test
   ```

Recreate the database from scratch (all data will be lost):
```bash
docker compose down -v && docker compose up -d
```

## Authentication and roles

Almost every request requires a **JWT token**:

1. Log in once: `POST /auth/login` with body `{"username": "...", "password": "..."}`. The response contains `{"token": "..."}`.
2. Send the header `Authorization: Bearer <token>` with every following request.

A token is valid for 60 minutes (`jwt.expiration-minutes` in `application.yml`). The signing key is `jwt.secret` in the same file; it is a development value and must be kept outside the code in production. Passwords are stored only as BCrypt hashes.

No token or an invalid token returns `401`. A valid token with the wrong role returns `403`.

| Role | Who | Permissions |
|---|---|---|
| `DISPATCHER` | dispatcher | creates staff, partners and couriers, assigns couriers to orders, creates and cancels any order, sees all orders |
| `COURIER` | courier | starts and ends own shift, picks up and delivers orders assigned to them, sees only those |
| `CLIENT` | partner business | manages its own menu, creates and cancels orders of its own business, sees only those |
| `CUSTOMER` | customer | registers on their own, orders from the catalog (one cart = one partner), sees and cancels own orders |

The catalog (`/catalog/**`) is public: anyone can browse partners and menus without logging in.

### Where users come from

- **The first dispatcher** is created by migration `V5__add_first_dispatcher.sql`: username `admin`, the password is in a comment in that file. Development data only; change the password on a real server.
- **Self-registration** is possible only as `CUSTOMER`: `POST /auth/register`. The role is not part of the request; if sent, it is ignored.
- **Partners, couriers and dispatchers** are created by a dispatcher: `POST /users`.

### User vs. profile

A user (`users`) is only a login, password and role. A partner (`client`) and a courier (`courier`) are separate records linked to a user on creation (the dispatcher passes `username` in the request). This link is how the system tells own data from others'.

Typical flow for a new courier:

1. The dispatcher creates a user with role `COURIER` — `POST /users`.
2. The dispatcher creates the courier with that username — `POST /couriers`.
3. The courier logs in and starts a shift.

Partners follow the same flow: user with role `CLIENT`, then `POST /clients`.

## API

### Users

| Request | Allowed for | Description |
|---|---|---|
| `POST /auth/register` | anyone, no login | register as a customer (role `CUSTOMER`) |
| `POST /auth/login` | anyone, no login | exchange username and password for a token |
| `POST /users` | `DISPATCHER` | create a user with any role |
| `GET /users/me` | any logged-in user | who am I: id, username, role |

Password length: 10 to 30 characters.

### Partners and couriers

| Request | Allowed for | Description |
|---|---|---|
| `POST /clients` | `DISPATCHER` | create a partner and link it to a user |
| `GET /clients` | `DISPATCHER` | list partners |
| `GET /clients/{id}` | `DISPATCHER` | get one partner |
| `GET /clients/me` | `CLIENT` | my business |
| `PUT /clients/{id}` | `DISPATCHER` | update a partner (email and INN must be unique) |
| `DELETE /clients/{id}` | `DISPATCHER` | delete a partner; `409` if it has orders |
| `POST /couriers` | `DISPATCHER` | create a courier and link it to a user |
| `GET /couriers` | `DISPATCHER` | list couriers |
| `GET /couriers/{id}` | `DISPATCHER` | get one courier |
| `GET /couriers/me` | `COURIER` | my courier profile |
| `PUT /couriers/{id}` | `DISPATCHER` | update a courier (phone must be unique) |
| `DELETE /couriers/{id}` | `DISPATCHER` | delete a courier; `409` if they have orders |
| `PATCH /couriers/{id}/start-shift` | `COURIER`, self only | start shift |
| `PATCH /couriers/{id}/end-shift` | `COURIER`, self only | end shift |

### Orders

| Request | Allowed for | Description |
|---|---|---|
| `POST /orders` | `CLIENT` for own business, `DISPATCHER` for any | create a delivery order (no items) |
| `POST /orders/checkout` | `CUSTOMER` | order from the cart; the server takes prices from the menu and calculates totals |
| `GET /orders` | any role | dispatcher sees all, partner sees own, courier sees assigned, customer sees own (newest first) |
| `GET /orders/{id}` | any role, own orders only; `DISPATCHER` any | get one order |
| `PATCH /orders/{orderId}/assign/{courierId}` | `DISPATCHER` | assign a courier |
| `PATCH /orders/{id}/pick-up` | `COURIER`, assigned only | pick up the order |
| `PATCH /orders/{id}/deliver` | `COURIER`, assigned only | deliver the order |
| `PATCH /orders/{id}/cancel` | `CLIENT` own, `CUSTOMER` own while `CREATED`, `DISPATCHER` any | cancel the order |

### Partner menu

| Request | Allowed for | Description |
|---|---|---|
| `GET /products` | `CLIENT` | my menu, including unavailable items |
| `POST /products` | `CLIENT` | add an item to my menu |
| `PUT /products/{id}` | `CLIENT`, own items only | update an item (price, availability, ...); `403` for another partner's item |
| `DELETE /products/{id}` | `CLIENT`, own items only | delete an item; `409` if it was ever ordered (hide it with `available: false` instead) |

The partner is taken from the token, never from the request. If `available` is omitted, a new item is available and an update keeps the current value.

### Catalog (public, no login)

| Request | Description |
|---|---|
| `GET /catalog/partners` | partners sorted by name; optional filter `?type=RESTAURANT` (or `SHOP`, `DRUG_STORE`, ...) |
| `GET /catalog/partners/{id}` | one partner |
| `GET /catalog/partners/{id}/products` | the partner's menu: available items only, sorted by category and name |
| `GET /catalog/delivery` | delivery fee, e.g. `{"deliveryFee": 199.00}` (`delivery.fee` in `application.yml`) |

Catalog rules:

- a partner is listed only if it has at least one available item; otherwise the catalog answers `404` for it;
- customers see only name, type and address of a partner, never email, phone, INN or legal form;
- `LIQUOR_STORE` partners are hidden: in Russia alcohol generally may not be sold for delivery. The rule lives in one place, `ClientType`.

### Checkout rules

Request body of `POST /orders/checkout`:

```json
{
  "clientId": 4,
  "items": [{"productId": 1, "quantity": 2}, {"productId": 7, "quantity": 1}],
  "deliveryAddress": "Moscow, Tverskaya 7, apt. 12",
  "recipientName": "Anna",
  "recipientPhone": "+79161234567",
  "comment": "Intercom 12"
}
```

- one order = one partner: a product of another partner returns `400`;
- the customer sends only product ids and quantities; name and price are copied from the menu at order time, so later price changes do not affect old orders;
- the same product in two lines is merged; quantity 1 to 99, at most 50 lines;
- an out-of-stock product returns `409`, a partner missing from the catalog returns `404`;
- `itemsTotal` = sum of price × quantity, `total` = `itemsTotal` + `deliveryFee`, all calculated on the server.

### Response codes

| Code | When |
|---|---|
| `200`, `201` | success; `201` on creation |
| `400` | request validation failed, or the request makes no sense (e.g. products of two partners in one cart) |
| `401` | missing or invalid credentials / token |
| `403` | logged in, but not allowed: wrong role or someone else's data |
| `404` | record not found |
| `409` | conflict: record already exists or action not possible in the current status |

## API documentation (Swagger)

While the app is running, all endpoints are described at http://localhost:8080/swagger-ui.html; the machine-readable spec is at http://localhost:8080/v3/api-docs.

To try requests:

1. Open `POST /auth/login`, click "Try it out", enter username and password, "Execute", copy `token` from the response.
2. Click **Authorize** at the top of the page, paste the token (without the word `Bearer`), "Authorize".
3. All requests on the page are now sent with the token.

The Swagger page itself is public; the endpoints still require a token. In production it is usually closed.

## CORS

Browsers may call the API only from origins listed in `cors.allowed-origins` in `application.yml` (by default local ports 3000, 5173 and 4200). Add the production site's address to this list.

## Data model

```
Client (partner) 1 ──── * Product
Client (partner) 1 ──── * Order * ──── 0..1 Courier
Order            1 ──── * OrderItem * ──── 1 Product
Order            * ──── 0..1 User (customer)
Client, Courier    ──── 0..1 User (login)
```

### User

| Field | Description |
|---|---|
| `username` | login, unique |
| `password` | BCrypt hash, never returned by the API |
| `role` | `CLIENT`, `COURIER`, `DISPATCHER` or `CUSTOMER` |

### Client — partner business

| Field | Description |
|---|---|
| `name` | name |
| `address` | pickup address |
| `email` | unique |
| `phone` | up to 20 characters |
| `clientType` | business type: restaurant, shop, car service, pharmacy, liquor store, other |
| `legalType` | legal form: company, sole proprietor (IP), individual |
| `inn` | Russian taxpayer number (INN), unique: 10 digits for companies, 12 for sole proprietors, optional for individuals |
| `user` | the user who logs in on behalf of the partner |

### Courier

| Field | Description |
|---|---|
| `name` | name |
| `phone` | unique |
| `transport` | on foot, bicycle, car |
| `status` | off shift, available, delivering |
| `user` | the user the courier logs in with |

### Order

| Field | Description |
|---|---|
| `client` | sender (required) |
| `courier` | who delivers it (empty until assigned) |
| `description` | what is delivered, or the customer's comment (optional) |
| `customer` | the customer who ordered (empty for orders created by a partner) |
| `items` | order lines (customer orders only) |
| `itemsTotal`, `deliveryFee`, `total` | sums in rubles, calculated by the server (customer orders only) |
| `deliveryAddress`, `recipientName`, `recipientPhone` | where and to whom |
| `status` | `CREATED`, `ASSIGNED`, `PICKED_UP`, `DELIVERED`, `CANCELLED` |
| `createdAt`, `deliveredAt` | timestamps, set by the system |

### Product — menu item of a partner

| Field | Description |
|---|---|
| `client` | the partner it belongs to (required) |
| `category` | menu section, e.g. "Pizza", "Drinks" (optional) |
| `name` | name |
| `description` | ingredients, weight, volume (optional, up to 1000 characters) |
| `price` | price in rubles, `NUMERIC(10,2)`, not negative |
| `available` | `false` = out of stock: hidden from the catalog but not deleted |

### OrderItem — order line

| Field | Description |
|---|---|
| `order` | the order |
| `product` | the menu item (a product that was ordered can no longer be deleted) |
| `productName`, `price` | copied from the menu at order time |
| `quantity` | 1 to 99 |

## Order lifecycle

```
CREATED ──► ASSIGNED ──► PICKED_UP ──► DELIVERED
   │            │            │
   └────────────┴────────────┴──► CANCELLED
```

| Action | Order | Courier |
|---|---|---|
| courier starts shift | — | `OFF_DUTY` → `AVAILABLE` |
| courier assigned to order | `CREATED` → `ASSIGNED` | `AVAILABLE` → `BUSY` |
| courier picks up order | `ASSIGNED` → `PICKED_UP` | — |
| order delivered | `PICKED_UP` → `DELIVERED` | `BUSY` → `AVAILABLE` |
| order cancelled | any except `DELIVERED` → `CANCELLED` (customer: only `CREATED`) | `BUSY` → `AVAILABLE` |
| courier ends shift | — | `AVAILABLE` → `OFF_DUTY` |

A courier carries at most one order at a time.

## Website

A simple website in plain JavaScript lives in the `frontend` folder: login, customer registration, catalog (also without login), cart and checkout, "my orders" for customers, pages for partners, couriers and dispatchers. How to run it: [frontend/README.md](frontend/README.md) (in Russian).

## Roadmap

1. **Roles:** ~~`CUSTOMER`~~ — done; `ADMIN` with a migration for the first admin.
2. **Catalog:** ~~`Product`, partners manage their own menu, public list of partners and menus~~ — done. Later: opening hours, pause, minimum order value.
3. **Customer orders:** ~~`OrderItem` with price at order time, totals (items, delivery fee) calculated on the server~~ — done. Later: platform fee, partner payout, commission in `application.yml`.
4. **Order lifecycle:** `CREATED → AWAITING_PAYMENT → PAID → ACCEPTED → ASSIGNED → PICKED_UP → DELIVERED`, plus `CANCELLED` and `REFUNDED`.
5. **Payments:** `Payment` entity and a `PaymentProvider` interface (create payment, refund, webhook). A fake provider first, then a Russian marketplace payment service (YooKassa or T-Bank Multi-settlements) that splits each payment between the partner and the platform.
6. **Role-based views:** separate response DTOs per role; dispatchers see no money fields, admins see everything.
7. **Admin statistics:** revenue, commissions and order counts, per partner and period.
