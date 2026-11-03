# Coffeee — Coffee Shop Web Application

A Java 17 Servlet + JSP + MySQL web application for a specialty coffee shop, built on an MVC architecture with Flyway migrations, BCrypt authentication, CSRF protection, rate limiting, full shopping cart & checkout, table reservations, customer reviews, and an admin management portal.

## Features

- **Security & Reliability:**
  - BCrypt password hashing with automatic upgrade of legacy plaintext rows on login.
  - Synchronizer-token CSRF protection (`CsrfFilter`) across all state-changing forms and AJAX calls.
  - Login brute-force rate limiting (`LoginAttemptService`: 5 failures / 15 min lockout).
  - Role-based authorization (`AuthFilter`), security headers (`EncodingFilter`), custom `403`/`404`/`500` error pages, and `/health` DB connectivity endpoint.
- **Customer Experience:**
  - Interactive menu with search, category pills, stock availability badges, and AJAX Add-to-Cart.
  - Shopping cart, promo codes (`COFFEE10`, `WELCOME20`), 5% GST & delivery fee calculation, sandbox UPI/Card payment flow, printable order receipts, and pending order cancellation.
  - Table reservations with date/time validation and customer cancellation.
  - Customer profile updates, change password, and token-based forgot/reset password flow.
- **Admin Portal:**
  - Store overview with total revenue, order/reservation counts, and top-selling products.
  - Full product CRUD with stock toggle (`In Stock` / `Out of Stock`) and multipart image uploads (`/uploads/*`).
  - Order and reservation status filtering + pagination, user role management, and review moderation.
- **Migrations, CI & Docker:**
  - Flyway SQL migrations (`src/main/resources/db/migration/`) run automatically on startup.
  - Multi-stage non-root `Dockerfile` with `HEALTHCHECK` and `docker-compose.yml` (Tomcat 9 + MySQL 8.0), plus `.github/workflows/ci.yml` and `docker/nginx.conf.example`.

## Demo Accounts & Promo Codes

- **Admin:** `admin@coffeee.com` / `Admin@123`
- **Customer:** `customer@coffeee.com` / `Coffee@123`
- **Promo Codes:** `COFFEE10` (10% off min ₹150), `WELCOME20` (20% off min ₹300)

## Quick Start with Docker

```bash
docker compose up --build
```

Then open **http://localhost:8080/** (health endpoint: **http://localhost:8080/health**).

## Local Build & Tests

```bash
./mvnw test package
```
