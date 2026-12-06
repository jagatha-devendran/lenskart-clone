# Lenskart Clone — Backend API

Spring Boot 4.1.3 / Java 21 REST API powering the Lenskart Clone eyewear storefront. See the [root README](../README.md) for the full-stack overview, ER diagram, and endpoint reference.

---

## Module Overview

```text
com.lenskart.clone
├── catalog   → Categories, Products (Specification search/filter/sort/detail), Lens Packages
├── cart      → User Cart & Cart Items (variant + lens package pairing & server-side totals)
├── coupon    → Active coupons & percent/flat discount evaluation
├── order     → Transactional checkout, shipping snapshots, order history & cancellation
├── payment   → Supported payment methods (COD, FAKE_PREPAID) & verification
└── user      → Stateless HMAC-SHA256 JWT auth, SecurityConfig, Addresses, Wishlist
```

## Database Setup

1. Ensure MySQL 8.0+ is running locally.
2. Import the schema and seed catalog data:
   ```bash
   mysql -u root -p < seed/init.sql
   ```
3. Configure local properties:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
   Update `spring.datasource.username`, `spring.datasource.password`, and `app.jwt.secret` in `src/main/resources/application.properties`.

## Running & Testing

```bash
# Compile and run on http://localhost:8080
./mvnw spring-boot:run

# Run integration & context tests (requires configured MySQL database)
./mvnw test
```

## Additional Specs

* [Minimal Backend Spec](MINIMAL_SPEC.md) — Clean `/api/*` contract aligned with the implemented modules.
* [Extended Reference Spec](SPEC.md) — Extended domain & reference notes.
