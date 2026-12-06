# Lenskart Clone — Full-Stack Eyewear E-Commerce Platform

[![Java](https://img.shields.io/badge/Java-21-orange.svg?style=flat&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-brightgreen.svg?style=flat&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-Stateless%20JWT-blue.svg?style=flat&logo=springsecurity)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/MySQL-8.0-blue.svg?style=flat&logo=mysql)](https://www.mysql.com/)
[![Frontend](https://img.shields.io/badge/Svelte-5-ff3e00.svg?style=flat&logo=svelte)](https://svelte.dev/)
[![Build](https://img.shields.io/badge/Vite-6-646cff.svg?style=flat&logo=vite)](https://vite.dev/)

A full-stack eyewear e-commerce application engineered with a **Java 21 / Spring Boot 4** RESTful backend and a **Svelte 5 / Vite 6** storefront frontend, modeled after Lenskart's core shopping experience. It supports eyewear & contact lens discovery, dynamic multi-attribute catalog filtering, frame + lens package pairing, shopping cart and coupon evaluation, saved addresses, transactional order placement with stock reservation, and simulated payment verification.

> See also the module guides: [Backend README](backend/README.md) · [Frontend README](frontend/README.md)

---

## Architecture & Engineering Highlights

* **Stateless HMAC-SHA256 JWT Authentication**: Issues signed HS256 JWT tokens (`Authorization: Bearer <token>`) validated per request by `JwtAuthenticationFilter` using constant-time `MessageDigest.isEqual` signature checks and BCrypt password hashing.
* **Frame & Lens Package Domain Modeling**: Enforces eyewear domain rules in `CartService`—frames require a compatible `LensPackage` (`zero_power`, `single_vision`, `progressive`, `reading`) and add its price to the frame variant's price, whereas contact lenses disallow lens packages.
* **Transactional State & Atomic Variant Inventory (`@Transactional`)**: Order placement atomically decrements stock at the `ProductVariant` level (`decrementStock`) before creating `Order`, `OrderItem`, and `Payment` records and clearing the cart; order cancellation atomically restores variant stock (`incrementStock`).
* **Immutable Order & Shipping Snapshots**: Clones the selected `Address` (`ship_name`, `ship_phone`, `ship_line1`, `ship_line2`, `ship_city`, `ship_state`, `ship_pincode`) and item pricing/lens metadata (`OrderItem`) onto the order at checkout time so future profile or catalog edits never mutate historical orders.
* **Domain-Driven Modular Organization**: Backend code is structured across bounded contexts (`catalog`, `cart`, `coupon`, `order`, `payment`, `user`) with DTOs and records keeping persistence entities decoupled from API payloads.
* **Svelte 5 Runes Storefront**: Uses Svelte 5 `$state` / `$derived` reactivity, a lightweight client-side router, and a Vite `/api` dev proxy to `http://localhost:8080`.

---

## Domain Architecture & Entity Relationships

```mermaid
erDiagram
    BRAND ||--o{ PRODUCT : owns
    CATEGORY ||--o{ PRODUCT : classifies
    PRODUCT ||--o{ PRODUCT_VARIANT : has_variants
    PRODUCT ||--o{ PRODUCT_IMAGE : displays
    PRODUCT ||--o{ WISHLIST_ITEM : saved_in

    USER ||--o{ ADDRESS : manages
    USER ||--o{ WISHLIST_ITEM : saves
    USER ||--|| CART : owns
    USER ||--o{ ORDER : places

    CART ||--o{ CART_ITEM : contains
    PRODUCT ||--o{ CART_ITEM : references
    PRODUCT_VARIANT ||--o{ CART_ITEM : selects
    LENS_PACKAGE ||--o{ CART_ITEM : pairs_with

    ORDER ||--|{ ORDER_ITEM : consists_of
    ORDER ||--|| PAYMENT : settles_via
```

---

## Implemented API Reference

### 1. Authentication & User Profile (`/api/auth`, `/api/users`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/signup` | Public | Registers a new user (email and/or phone + BCrypt-hashed password) and returns a JWT. |
| `POST` | `/api/auth/login` | Public | Authenticates credentials (email or phone) and returns a JWT and user profile. |
| `GET` | `/api/users/me` | Authenticated | Returns the currently authenticated user's profile. |

### 2. Product Catalog, Filters & Lens Packages (`/api/categories`, `/api/products`, `/api/lens-packages`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/categories` | Public | Lists all eyewear, sunglasses, and contact lens categories. |
| `GET` | `/api/products` | Public | Paginated product search and filtering (`categoryId`, `categorySlug`, `q`, `brand`, `frameType`, `frameShape`, `gender`, `minPrice`, `maxPrice`, `onlyComplete`, `sort`, `page`, `size`). |
| `GET` | `/api/products/filters` | Public | Returns available brands, price buckets, and attribute filter options (optionally scoped by `categoryId`). |
| `GET` | `/api/products/{productId}` | Public | Detailed product view including gallery images, frame specs, variants with stock, and supported `powerTypes`. |
| `GET` | `/api/lens-packages` | Public | Lists lens packages with optional `frameType` and `powerType` filters. |

### 3. Shopping Cart (`/api/cart`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/cart` | Authenticated | Retrieves the user's cart with server-computed `mrpTotal`, `subtotal`, `couponDiscount`, `deliveryFee`, and `payableAmount`. |
| `POST` | `/api/cart/items` | Authenticated | Adds a product variant (and `lensPackageId` for frames) to the cart. |
| `PUT` | `/api/cart/items/{cartItemId}` | Authenticated | Updates item quantity (1–10) with stock validation. |
| `DELETE` | `/api/cart/items/{cartItemId}` | Authenticated | Removes a single item from the cart. |
| `DELETE` | `/api/cart` | Authenticated | Clears all items and any applied coupon from the cart. |

### 4. Coupons & Promotions (`/api/coupons`, `/api/cart/coupon`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/coupons` | Public | Lists active, non-expired promotional coupons with discount and minimum spend rules. |
| `POST` | `/api/cart/coupon` | Authenticated | Validates and applies a coupon code against the current cart subtotal. |
| `DELETE` | `/api/cart/coupon` | Authenticated | Removes the applied coupon from the user's cart. |

### 5. Wishlist (`/api/wishlist`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/wishlist` | Authenticated | Fetches all wishlisted products for the logged-in user. |
| `POST` | `/api/wishlist/{productId}` | Authenticated | Adds a product to the user's wishlist. |
| `DELETE` | `/api/wishlist/{productId}` | Authenticated | Removes a product from the wishlist. |

### 6. Address Book (`/api/addresses`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/addresses` | Authenticated | Lists all saved delivery addresses for the user. |
| `POST` | `/api/addresses` | Authenticated | Creates a new delivery address. |
| `PUT` | `/api/addresses/{id}` | Authenticated | Updates an existing address owned by the user. |
| `DELETE` | `/api/addresses/{id}` | Authenticated | Deletes a saved address by ID. |

### 7. Orders & Checkout (`/api/orders`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/orders` | Authenticated | Places an order from the cart using `COD` or `FAKE_PREPAID`, snapshots shipping & line items, decrements variant stock, and clears the cart. |
| `GET` | `/api/orders` | Authenticated | Returns paginated order history (`page`, `size`) for the user. |
| `GET` | `/api/orders/{orderId}` | Authenticated | Returns detailed order status, shipping snapshot, and line items. |
| `PUT` | `/api/orders/{orderId}/cancel` | Authenticated | Cancels an order and restores variant inventory atomically. |

### 8. Payments (`/api/payments`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/payments/methods` | Authenticated | Returns supported payment methods (`COD`, `FAKE_PREPAID`). |
| `POST` | `/api/payments/verify` | Authenticated | Verifies a `FAKE_PREPAID` payment (`orderId`, `success`), generates a transaction reference, and transitions the order to `CONFIRMED` / `PAID` (or `FAILED`). |

---

## Core Technical Decisions

### 1. Frame vs. Contact Lens Cart Validation
Unlike generic apparel catalogs, frames require selecting a compatible lens package (`zero_power`, `single_vision`, `progressive`, `reading`) while contact lenses do not. `CartService` enforces this server-side based on `product.classification` and computes `lineTotal = (variant.price + lensPackage.price) * quantity`.

### 2. Server-Side Pricing & Checkout Integrity
Cart subtotals, coupon discounts (`PERCENT` with optional `maxDiscount` cap or flat discount), and payable totals are always recomputed on the server from database records. `OrderService.placeOrder` re-validates coupon applicability and decrements `ProductVariant` stock conditionally inside a single `@Transactional` boundary to prevent overselling.

### 3. Simulated Payment State Machine
* **`COD` orders** are immediately initialized as `status = CONFIRMED` and `paymentStatus = COD_PENDING`.
* **`FAKE_PREPAID` orders** start as `status = PLACED` and `paymentStatus = PENDING`, then settle via `POST /api/payments/verify` into `CONFIRMED` / `PAID` (with a `FAKE-*` transaction reference) or `FAILED`.

---

## Tech Stack

| Layer | Technology | Description |
| :--- | :--- | :--- |
| **Language** | Java 21 | Modern LTS Java runtime using records and pattern matching |
| **Backend Framework** | Spring Boot 4.1.3 | Web MVC, REST APIs, and auto-configuration |
| **Security** | Spring Security + Custom HMAC-SHA256 JWT | Stateless Bearer authentication and BCrypt password encoding |
| **Persistence** | Spring Data JPA / Hibernate | Specification-based dynamic catalog queries and transactions |
| **Database** | MySQL 8.0+ | Relational schema and catalog seed data (`backend/seed/init.sql`) |
| **Build Tool (Backend)** | Apache Maven (via `mvnw`) | Dependency management, builds, and integration tests |
| **Frontend Framework** | Svelte 5 + Vite 6 | Reactive runes state management (`$state`, `$derived`) and SPA routing |

---

## Local Setup & Installation

### 1. Prerequisites
* **Java Development Kit (JDK) 21+**
* **MySQL 8.0+**
* **Node.js 20+** and **npm**
* **Apache Maven 3.8+** (or use the included `backend/mvnw` wrapper)

### 2. Initialize the MySQL Database
Run the combined schema and catalog seed script (`backend/seed/init.sql`), which creates the `lenskart_clone` database, all 17 tables, and seeded eyewear/contact lens/coupon data:
```bash
mysql -u root -p < backend/seed/init.sql
```

### 3. Configure Backend Properties
Copy the example properties file and update your local database credentials and JWT secret:
```bash
cp backend/src/main/resources/application.properties.example backend/src/main/resources/application.properties
```

Edit `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/lenskart_clone
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD

app.jwt.secret=${JWT_SECRET:replace-with-a-32-byte-or-longer-jwt-secret-key}
app.jwt.expiration-ms=86400000
```

> [!NOTE]
> `backend/src/main/resources/application.properties` is protected by `.gitignore` to prevent credential exposure. Never commit real database passwords or JWT secrets.

### 4. Run the Backend
```bash
cd backend
./mvnw spring-boot:run
```
The API server starts on `http://localhost:8080`.

To run the backend test suite:
```bash
cd backend
./mvnw test
```

### 5. Run the Frontend
In a separate terminal:
```bash
cd frontend
npm install
npm run dev
```
The Vite dev server starts on `http://localhost:5173` and proxies `/api/*` requests to `http://localhost:8080`.

---

## Project Structure

```text
lenskart-clone/
├── README.md
├── .gitignore
├── backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── seed/
│   │   ├── init.sql                        # Full MySQL schema + catalog & coupon seed data
│   │   └── seed_data.sql                   # Seed INSERT statements
│   └── src/
│       ├── main/
│       │   ├── java/com/lenskart/clone/
│       │   │   ├── CloneApplication.java   # Spring Boot entry point
│       │   │   ├── catalog/                # Categories, products, filters, lens packages
│       │   │   ├── cart/                   # Cart & cart item pricing/validation
│       │   │   ├── coupon/                 # Promotional coupons & cart discount rules
│       │   │   ├── order/                  # Order placement, history & cancellation
│       │   │   ├── payment/                # Payment methods & prepaid verification
│       │   │   └── user/                   # Auth, JWT, SecurityConfig, addresses, wishlist
│       │   └── resources/
│       │       └── application.properties.example
│       └── test/java/com/lenskart/clone/
│           ├── CloneApplicationTests.java
│           └── LenskartFlowIntegrationTest.java
└── frontend/
    ├── package.json
    ├── vite.config.js                      # Dev server (:5173) & /api proxy to :8080
    ├── index.html
    ├── public/                             # Static brand, hero, and product assets
    └── src/
        ├── App.svelte                      # App shell, routes, and toast notifications
        ├── app.css
        ├── main.js
        ├── lib/
        │   ├── api.js                      # Fetch wrapper & backend API client
        │   ├── format.js                   # Price/currency formatting helpers
        │   ├── router.svelte.js            # Client-side SPA router
        │   └── store.svelte.js             # Global reactive auth, cart & wishlist store
        ├── components/                     # Header, Footer, AuthModal, ProductCard, ProductImage
        └── pages/                          # Home, Products, ProductDetail, Cart, Checkout, Orders, Wishlist, Account, Stores
```
