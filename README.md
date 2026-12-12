# Coffeee — Specialty Coffee Shop Web Application

A full-stack Java 17 MVC web application for managing a specialty coffee shop's storefront, online ordering, table reservations, customer reviews, and store administration. Built with Java Servlets (4.0), JSP + JSTL, MySQL 8.0, HikariCP, Flyway migrations, BCrypt authentication, CSRF protection, and Docker.

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Architecture & Request Flow](#architecture--request-flow)
3. [Project Structure](#project-structure)
4. [Features](#features)
5. [Database Schema & Migrations](#database-schema--migrations)
6. [Routes & Endpoints](#routes--endpoints)
7. [Environment Variables](#environment-variables)
8. [Demo Accounts & Promo Codes](#demo-accounts--promo-codes)
9. [Getting Started](#getting-started)
10. [Production Reverse Proxy (Nginx)](#production-reverse-proxy-nginx)
11. [Testing & Build Verification](#testing--build-verification)
12. [CI/CD Pipeline](#cicd-pipeline)

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 17 (`maven.compiler.source/target = 17`) |
| **Web Framework** | Java Servlet API 4.0.1, JSP 2.3.3, JSTL 1.2 |
| **Servlet Container** | Apache Tomcat 9 (`tomcat:9.0-jdk17-temurin`) |
| **Database** | MySQL 8.0 (`mysql-connector-j:8.4.0`) |
| **Connection Pooling** | HikariCP 5.1.0 |
| **Schema Migrations** | Flyway 10.21.0 (`flyway-core` + `flyway-mysql`) |
| **Security** | jBCrypt 0.4, Synchronizer-Token CSRF Filter, Role-Based Auth Filter, Login Rate Limiter |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (Fetch AJAX), Swiper 7, Font Awesome 5 |
| **Testing** | JUnit 5 (`5.11.3`), Mockito (`5.14.2`), H2 In-Memory DB (`2.3.232`, MySQL mode) |
| **Build & Packaging** | Maven Wrapper (`./mvnw`, Apache Maven 3.9.9) -> `target/coffeee.war` |
| **Containerization & CI** | Docker, Docker Compose, GitHub Actions |

---

## Architecture & Request Flow

All pages are routed through Servlets and rendered exclusively from protected views under `src/main/webapp/WEB-INF/views/` (preventing direct JSP access and eliminating raw SQL scriptlets).

```text
HTTP Request
  │
  ▼
[1] EncodingFilter (/*)         ── Forces UTF-8 & sets X-Content-Type-Options, X-Frame-Options, Referrer-Policy
  │
  ▼
[2] CsrfFilter (/*)             ── Generates per-session CSRF token; validates _csrf / X-CSRF-Token on POST/PUT/DELETE
  │
  ▼
[3] AuthFilter (/*)             ── Enforces Customer & Admin route access; injects cartCount for logged-in customers
  │
  ▼
[4] Servlet Controller          ── Validates inputs via ValidationUtil; delegates to DAOs
  │
  ▼
[5] DAO Layer (JDBC/HikariCP)   ── Parameterized PreparedStatements & try-with-resources via DatabaseConfig
  │
  ▼
[6] JSP + JSTL View             ── Escapes dynamic content via <c:out> under /WEB-INF/views/
```

---

## Project Structure

```text
coffeee/
├── .github/workflows/ci.yml              # GitHub Actions CI: tests, WAR build, Docker build
├── .mvn/wrapper/                         # Maven Wrapper configuration
├── docker/nginx.conf.example             # Sample HTTPS Nginx reverse-proxy configuration
├── src/
│   ├── main/
│   │   ├── java/com/coffeee/
│   │   │   ├── config/DatabaseConfig.java        # HikariCP pool + Flyway runner
│   │   │   ├── dao/                              # UserDAO, ProductDAO, CartDAO, OrderDAO,
│   │   │   │                                     # CouponDAO, ReservationDAO, ReviewDAO, PasswordResetDAO
│   │   │   ├── filter/                           # EncodingFilter, CsrfFilter, AuthFilter
│   │   │   ├── listener/AppContextListener.java  # Runs Flyway migrations on startup & closes pool on shutdown
│   │   │   ├── model/                            # User, Product, CartItem, Order, OrderItem,
│   │   │   │                                     # Coupon, Reservation, Review, TopProductStat
│   │   │   ├── servlet/                          # 23 Servlets covering public, customer, admin & health routes
│   │   │   └── util/                             # PasswordUtil, ValidationUtil, OrderPricingUtil,
│   │   │                                         # LoginAttemptService, ServletUtil
│   │   ├── resources/db/migration/
│   │   │   ├── V1__initial_schema.sql            # Core tables & initial seed data
│   │   │   └── V2__add_enhancements.sql          # Stock flags, order totals/coupons, reset tokens
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml                       # Filter ordering, HttpOnly cookies, 403/404/500 error pages
│   │       │   └── views/                        # Customer, Admin, Auth, Error JSPs & reusable fragments
│   │       ├── css/                              # style.css, login.css, register.css, swiper.css
│   │       ├── js/                               # script.js, cart.js (AJAX cart + menu filtering)
│   │       └── image/                            # Storefront & menu image assets
│   └── test/java/com/coffeee/                    # Unit & H2/Mockito integration tests
├── coffeee.sql                                   # Standalone MySQL 8.0 dump matching V1 + V2
├── docker-compose.yml                            # MySQL 8.0 + Tomcat 9 multi-container setup
├── Dockerfile                                    # Multi-stage non-root Tomcat 9 image with HEALTHCHECK
├── mvnw                                          # Maven Wrapper executable
└── pom.xml                                       # Maven project descriptor
```

---

## Features

### Public & Authentication
* **Storefront & Interactive Menu:** Hero showcase, About/Branches section with embedded map, live menu search, category filter pills (`All`, `Hot Coffee`, `Iced Coffee`, `Specialty`), product stock indicators, and customer review carousel.
* **Registration & Login:** Client + server validation (`ValidationUtil`), BCrypt password hashing (`jbcrypt`), automatic migration of legacy plaintext passwords to BCrypt upon successful login, and session regeneration on sign-in.
* **Brute-Force Protection:** `LoginAttemptService` tracks failed logins per `email|IP` and temporarily locks the account for **15 minutes** after **5 failed attempts**.
* **Password Recovery:** Token-based forgot/reset password flow (`/forgot-password` → `/reset-password`) backed by `password_reset_tokens` with 30-minute single-use tokens. (In non-production mode `APP_ENV != production`, a local demo reset link is shown on screen.)

### Customer Portal
* **Shopping Cart:** Add items asynchronously via AJAX (`cart.js` + `X-CSRF-Token`) with live header badge updates and toast notifications, update item quantities (1–50), remove items, or clear the cart. Out-of-stock items cannot be added or checked out.
* **Checkout, Coupons & Sandbox Payments:**
  * Promo code validation (`COFFEE10`, `WELCOME20`) with minimum order checks.
  * Server-side pricing calculation (`OrderPricingUtil`): **5% GST** tax + **₹30.00** delivery fee (waived when discounted subtotal is **₹250.00+**).
  * Payment options: `Cash on Delivery` (`Pending`), `UPI` (`Paid` + generated reference), and `Card` (`Paid` + generated reference).
  * Transactional order placement (`OrderDAO.placeOrderFromCart`) locks in database prices and atomically clears the cart.
* **Order History & Printable Receipts:** View itemized past orders, cancel `Pending` orders, and open a print-ready receipt (`/order-receipt?id=...`).
* **Table Reservations:** Book tables with future/today date validation, arrival-before-departure time checks, guest count bounds (1–20), personal reservation history, and pending cancellation.
* **Customer Reviews & Profile:** Submit/update 1–5 star reviews (upserted by email), update profile name/phone, and change password after verifying the current BCrypt password.

### Admin Portal
* **Store Analytics Dashboard:** Displays total non-cancelled revenue, total/pending order counts, menu item count, pending reservation count, and top-selling menu items (`TopProductStat`).
* **Product Catalog & Image Uploads:** Create, edit, and delete products; toggle `In Stock` / `Out of Stock` availability; select preset icons, specify external `http(s)://` URLs, or upload custom `PNG`/`JPG`/`WEBP` images (up to 2 MB) stored in `UPLOAD_DIR` and served via `/uploads/*`.
* **Order & Reservation Management:** Filter orders and reservations by status with server-side pagination (10 items per page) and update statuses (`Pending`, `Preparing`, `Completed`, `Cancelled` / `Confirmed`).
* **User Management & Review Moderation:** Search registered users, promote/demote roles (`Customer` ↔ `Admin`, preventing self-demotion), and delete inappropriate customer reviews.

### Security & Operations
* **CSRF Protection:** `CsrfFilter` enforces synchronizer tokens on all `POST`/`PUT`/`DELETE` requests (including `multipart/form-data` via `?_csrf=...` and AJAX via `X-CSRF-Token`).
* **XSS & Header Hardening:** All views escape user/DB strings with JSTL `<c:out>`; `EncodingFilter` sets `X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`, and `Referrer-Policy`. Session cookies are `HttpOnly`.
* **Custom Error Pages & Health Probe:** Branded `403`, `404`, and `500` views; `/health` runs `SELECT 1` and returns HTTP `200` (`{"status":"UP","database":"UP"}`) or `503`.

---

## Database Schema & Migrations

Flyway runs migrations automatically at application startup from `src/main/resources/db/migration/` (unless `SKIP_FLYWAY=true`). Because `baselineOnMigrate(true)` with `baselineVersion("2")` is configured, both empty databases and databases initialized from `coffeee.sql` work seamlessly.

| Table | Purpose |
| :--- | :--- |
| `register` | Customer and Admin user accounts (`Id`, `Name`, `Email` unique, `Phone`, `Password` BCrypt hash, `User` role) |
| `product` | Menu catalog (`product_id`, `product_name`, `description`, `price`, `category`, `image_url`, `is_available`) |
| `cart_items` | Per-user shopping cart items (`user_id`, `product_id`, `quantity`, unique `(user_id, product_id)`) |
| `orders` | Order header with server-computed `subtotal`, `tax_amount`, `delivery_fee`, `discount_amount`, `coupon_code`, `total_amount`, payment & status fields |
| `order_items` | Snapshot of purchased products, unit prices, and quantities per order |
| `coupons` | Promo codes (`code`, `discount_percent`, `min_order`, `active`) |
| `reservation` | Table bookings (`Date`, `ATime`, `DTime`, `Guests`, `Message`, `Status`) |
| `review` | Customer reviews (`name`, `email` unique, `review`, `star`) |
| `password_reset_tokens` | Single-use password reset tokens (`user_id`, `token`, `expires_at`, `used`) |

---

## Routes & Endpoints

| Access | URL Pattern(s) | Servlet | Purpose |
| :--- | :--- | :--- | :--- |
| **Public** | `/`, `/home`, `/index.jsp` | `HomeServlet` | Storefront, menu, and reviews |
| **Public** | `/about`, `/about.jsp` | `AboutServlet` | About us, branches, and map |
| **Public** | `/login`, `/Login.jsp` | `LoginServlet` | Sign in (with rate limiting) |
| **Public** | `/register`, `/Register.jsp` | `RegisterServlet` | Customer sign-up |
| **Public** | `/logout`, `/sessionend.jsp` | `LogoutServlet` | Session invalidation |
| **Public** | `/forgot-password`, `/reset-password` | `ForgotPasswordServlet`, `ResetPasswordServlet` | Password reset flow |
| **Public** | `/uploads/*` | `UploadedImageServlet` | Serves uploaded product images |
| **Public** | `/health` | `HealthServlet` | JSON DB health check |
| **Customer** | `/customer`, `/customer.jsp` | `CustomerServlet` | Customer storefront view |
| **Customer** | `/profile` | `ProfileServlet` | Update profile & change password |
| **Customer** | `/cart`, `/cart.jsp` | `CartServlet` | Cart CRUD + AJAX add |
| **Customer** | `/checkout`, `/checkout.jsp` | `CheckoutServlet` | Coupons, pricing & order placement |
| **Customer** | `/orders`, `/orders.jsp` | `OrderServlet` | Order history & cancel pending |
| **Customer** | `/order-receipt` | `OrderReceiptServlet` | Printable itemized receipt |
| **Customer** | `/reservations`, `/reserve_table.jsp` | `ReservationServlet` | Book & cancel table reservations |
| **Customer** | `/reviews`, `/product_review.jsp` | `ReviewServlet` | Submit/update customer review |
| **Admin** | `/admin`, `/admin.jsp` | `AdminDashboardServlet` | Revenue & store analytics |
| **Admin** | `/admin/products`, `/GetProductDetails.jsp`, `/GetId.jsp`, `/NewData.jsp` | `AdminProductServlet` | Product CRUD, stock toggle, uploads |
| **Admin** | `/admin/orders` | `AdminOrderServlet` | Filter, paginate & update orders |
| **Admin** | `/admin/reservations` | `AdminReservationServlet` | Filter, paginate & update bookings |
| **Admin** | `/admin/users` | `AdminUserServlet` | Search users & manage roles |
| **Admin** | `/admin/reviews` | `AdminReviewServlet` | Moderate/delete reviews |

---

## Environment Variables

| Variable | Default | Description |
| :--- | :--- | :--- |
| `DB_HOST` | `localhost` | MySQL server hostname |
| `DB_PORT` | `3306` | MySQL server port |
| `DB_NAME` | `coffeee` | MySQL database name |
| `DB_USER` | `root` | Database username |
| `DB_PASSWORD` | `""` (empty) | Database password (`coffeee_root_pass` in `docker-compose.yml`) |
| `UPLOAD_DIR` | `/tmp/coffeee-uploads` | Directory for uploaded product images (`/var/coffeee-uploads` in Docker) |
| `APP_ENV` | unset (`development` in Compose) | Set to `production` to hide demo password-reset links from the UI |
| `SKIP_FLYWAY` | unset | Set to `true` to skip automatic Flyway migration on startup |

---

## Demo Accounts & Promo Codes

Seeded automatically by `V1__initial_schema.sql` / `coffeee.sql`:

* **Admin Account:** `admin@coffeee.com` / `Admin@123`
* **Customer Account:** `customer@coffeee.com` / `Coffee@123`
* **Promo Codes:**
  * `COFFEE10` — 10% off on orders of ₹150.00 or more
  * `WELCOME20` — 20% off on orders of ₹300.00 or more

---

## Getting Started

### Option 1: Docker Compose (Recommended)

Requires Docker and Docker Compose:

```bash
docker compose up --build
```

Services started:
* **`db` (`mysql:8.0`)** on port `3306`, initialized with `coffeee.sql` and a persistent `mysql_data` volume.
* **`app` (`tomcat:9.0-jdk17-temurin`)** on port `8080`, running as a non-root `tomcat` user with persistent `uploads_data` volume and a `/health` check.

Once healthy, open:
* Application: `http://localhost:8080/`
* Health check: `http://localhost:8080/health`

### Option 2: Local Tomcat 9 + MySQL

Requires **JDK 17+** and **MySQL 8.0+**:

1. Create/initialize the database (or create an empty `coffeee` schema and let Flyway populate it):
   ```bash
   mysql -u root -p < coffeee.sql
   ```
2. Build the WAR with the bundled Maven Wrapper:
   ```bash
   ./mvnw -B clean test package
   ```
3. Export any non-default database credentials (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `UPLOAD_DIR`).
4. Deploy `target/coffeee.war` to Apache Tomcat 9 (`webapps/ROOT.war` for root context `/`, or `webapps/coffeee.war` for `/coffeee`).

---

## Production Reverse Proxy (Nginx)

A reference HTTPS configuration is provided in `docker/nginx.conf.example`. It terminates TLS on port `443`, redirects HTTP to HTTPS, increases `client_max_body_size` to `5M` for product image uploads, and forwards `X-Forwarded-Proto` headers to Tomcat on `127.0.0.1:8080`.

---

## Testing & Build Verification

Run the complete test suite and WAR packaging without needing an external MySQL instance (uses H2 in MySQL mode + Flyway + Mockito):

```bash
./mvnw -B clean test package
```

### Test Coverage

| Test Class | Tests | Scope |
| :--- | :---: | :--- |
| `DaoIntegrationTest` | 3 | Executes Flyway `V1` & `V2` against H2 (`MODE=MySQL`); tests auth, legacy password upgrade, profile/password reset, stock toggle, coupons, transactional orders, revenue/top-products, reservations, and review moderation |
| `SecurityAndServletTest` | 4 | Mockito tests for `CsrfFilter` token enforcement, `AuthFilter` role guards, `LoginServlet` 5-attempt lockout, and `CartServlet` stock check + AJAX response |
| `OrderPricingUtilTest` | 3 | Promo discount thresholds, 5% GST, and ₹250 free-delivery cutoff |
| `LoginAttemptServiceTest` | 1 | Rate-limiter failure counting, 15-minute lockout window, expiry, and reset on success |
| `PasswordUtilTest` | 3 | BCrypt hashing/verification, legacy plaintext compatibility, and null/empty guards |
| `ValidationUtilTest` | 3 | Email, 10-digit phone, price scale, future dates, times, and image path sanitization |

---

## CI/CD Pipeline

`.github/workflows/ci.yml` runs automatically on pushes and pull requests to `main`:
1. Sets up Temurin JDK 17 with Maven caching.
2. Runs `./mvnw -B test package`.
3. Builds the production Docker image (`docker build -t coffeee:ci .`).
