# Bella Dolce — Dessert Store

A small **full-stack** demo store built with **Java**, **Spring Boot**, and **Thymeleaf**. Customers browse cannoli, brioche, and macarons, sign in with a **local account**, add items to a **session-backed cart**, review the order, and choose **PayPal** or **Stripe** at checkout (payment integrations are stubs that log amounts until you wire real APIs).

---

## Tech stack

| Layer | Technology |
|--------|------------|
| Runtime | Java **21** (`release` **21** in `pom.xml`; use JDK 21 or newer) |
| Framework | [Spring Boot 3.4.x](https://spring.io/projects/spring-boot) (Web MVC, Thymeleaf, Security, Data JPA, Actuator) |
| Database | **MySQL 8** at runtime; **H2** in-memory for tests only |
| UI | Server-rendered HTML (`templates/`), CSS, SVG images under `static/images/` |
| Build | Maven (`pom.xml`, `mvnw` wrapper) |
| Local DB | `docker-compose.yml` (MySQL in Docker) |
| Optional deploy | `Dockerfile`, Kubernetes manifests under `k8s/` |

---

## Features

- **Shop** (`GET /`): product grid, add-to-cart, **Login** modal (sign in + create account).
- **Auth**: email + password registration and form login (no Google OAuth in this branch).
- **Profile** (`GET /profile`): account details, edit name/phone, order history (linked from the signed-in name on the shop).
- **Cart**: stored in **HTTP session** (`Cart` in session attribute `cart`).
- **Order** (`GET /order`, authenticated): line items, totals, payment choice.
- **Checkout** (`POST /order/checkout`): resolves `paypal` or `stripe` via `PaymentService` beans, persists order to MySQL, clears the cart.

---

## Prerequisites

- **JDK 21+** (`java -version`).
- **Docker Desktop** (or Docker Engine + Compose) for local MySQL.
- Network on first Maven run to download dependencies.

---

## Run locally (recommended)

### 1. Start MySQL (Docker)

From the repository root:

```bash
docker compose up -d
```

This starts MySQL **8** in a container named `store-mysql`, creates database **`store`**, maps the server to host port **`3307`** (so it does not fight another MySQL on `3306`), and sets root password **`devpass`**. Data persists in the Docker volume `store-mysql-data`.

Wait ~20–30 seconds on first start while MySQL initializes.

### 2. Start the Spring Boot app

```bash
./mvnw spring-boot:run
```

### 3. Open the site in a browser

**Shop and UI:** [http://localhost:8080](http://localhost:8080)  
(`server.port` is **8080** in `application.properties`.)

Do **not** open `http://localhost:3307` in a browser — **3307** is the **MySQL** port only (not a web page).

Default JDBC settings match `docker-compose.yml` (see **Configuration**). Override with env vars if you use another database or password.

### Useful commands

```bash
./mvnw clean compile    # compile into target/classes
./mvnw test             # tests use in-memory H2 (no Docker MySQL required)
docker compose down     # stop MySQL (data kept in volume)
docker compose down -v  # stop and delete DB volume (wipes all MySQL data)
```

**IDE:** Run `com.yuhsuan.store.StoreApplication` with the project’s Maven classpath.

---

## Configuration

| Property / env | Purpose |
|----------------|--------|
| `server.port` | HTTP port for the **website** (default **8080**). |
| `spring.datasource.url` / `MYSQL_URL` | JDBC URL (default `jdbc:mysql://127.0.0.1:3307/store?...`). |
| `spring.datasource.username` / `MYSQL_USER` | DB user (default `root`). |
| `spring.datasource.password` / `MYSQL_PASSWORD` | DB password (default `devpass`, same as `docker-compose.yml`). |
| `spring.jpa.hibernate.ddl-auto` | `update` — Hibernate creates/updates tables from entities. |
| `store.paypal.client-id` | Reserved for a real PayPal client id (optional). |
| `store.stripe.secret-key` | Reserved for a real Stripe secret key (optional). |

Actuator health (including liveness/readiness paths used by `k8s/deployment.yaml`) is enabled in `application.properties`.

---

## Where data lives

| Data | Where |
|------|--------|
| Users, orders, order lines | **MySQL** (`store` database, tables such as `app_users`, `customer_orders`, …) — with Docker Compose, inside the container + persisted volume. |
| Shopping cart | **HTTP session** on the Spring Boot process (not in MySQL until checkout). |

Inspect users from the host:

```bash
docker exec -it store-mysql mysql -uroot -pdevpass store -e "SELECT id, email, full_name FROM app_users;"
```

---

## Project layout (main parts)

```
src/main/java/com/yuhsuan/store/
  StoreApplication.java       # Spring Boot entrypoint
  StoreController.java        # Shop, cart, order, checkout
  AuthController.java         # Login/register/profile
  CatalogService.java         # In-memory product list
  CheckoutService.java        # Orders + payment stubs
  PaymentService.java         # Interface
  PayPalPaymentService.java   # @Service("paypal")
  StripePaymentService.java   # @Service("stripe")
  account/                     # Security, AppUser, orders, JPA repositories
  domain/                      # Cart, CartLine, Product

src/main/resources/
  application.properties
  templates/shop.html, order.html, login.html, register.html, profile.html
  static/images/*.svg

src/test/resources/
  application.properties      # H2 in-memory for tests

docker-compose.yml            # Local MySQL
Dockerfile
k8s/
```

---

## Docker image (app only)

Build a runnable JAR image (MySQL is **not** inside this image; point the container at a real database in production):

```bash
docker build -t dessert-store:latest .
```

---

## Kubernetes (optional)

The app does **not** require Kubernetes for local development. Manifests under `k8s/` are for deploying to a cluster when you are ready.

```bash
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
```

Configure **MySQL** (or a managed service) via **Secrets** / env vars (`MYSQL_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`). Do not rely on `docker-compose.yml` from inside the cluster unless you run Compose there.

**Sessions and replicas:** the cart lives in **server memory per pod**. With more than one replica, use session affinity or externalize sessions (for example Redis) so the cart stays consistent.

---

## Payments (current behavior)

`PayPalPaymentService` and `StripePaymentService` implement `PaymentService` as beans named `paypal` and `stripe`. They **log** the charge amount. Replace with real SDK or REST calls when you integrate payments.

---

## License

No license file is included in this demo; add one if you publish or distribute the project.
