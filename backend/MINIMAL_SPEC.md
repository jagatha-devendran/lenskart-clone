# Lenskart Clone — Minimal Backend Spec

**Goal:** A clean, minimal Spring Boot REST API for the eyewear shopping flow (**Register/Login → Browse/Search/Filter Catalog → Product Detail + Lens Package → Cart + Coupon → Address → Order + Payment → Wishlist**), directly aligned with your existing package structure (`user`, `catalog`, `cart`, `coupon`, `order`, `payment`) and `seed/seed_data.sql`.

---

## 1. What Was Simplified from `SPEC.md`

| Concern | Full `SPEC.md` | Minimal `MINIMAL_SPEC.md` |
|---|---|---|
| **Routes** | Real Lenskart `/v1`..`/v4`, `/v2/cygnus/...`, `/api/v4/get-assets-details` | Clean REST routes under `/api/*` grouped by your 6 modules |
| **Response Format** | Juno `{result, status, traceId}` + unwrapped cart hybrid | Plain JSON bodies everywhere; standard Spring/JSON errors `{status, error, message, timestamp}` |
| **Auth** | Anonymous `X-Session-Id` + Phone OTP + `X-Guest-Id` cart merge | Simple stateless JWT (`Authorization: Bearer <token>`) with email/phone + password |
| **Dropped Overhead** | Sessions, OTPs, guest carts, Cygnus overlays, AR asset service, reviews, product addons, prescriptions, pincode lookup, search trending | Dropped completely (`glbUrl` remains a nullable field on `Product` if needed later) |
| **Payments** | Juspay / Razorpay | Mock `COD` and `FAKE_PREPAID` (`POST /api/payments/verify`) |
| **Seed Compatibility** | 20+ tables | Uses all 8 seeded catalog tables from `seed/seed_data.sql` + 9 minimal user/order tables |

### Conventions
- **Auth Guard (`🔒`):** Requires `Authorization: Bearer <jwt>`. Public routes: `/api/auth/**`, `GET /api/categories/**`, `GET /api/products/**`, `GET /api/lens-packages/**`, `GET /api/coupons`.
- **Money:** `BigDecimal` / `DECIMAL(10,2)` in INR. Totals are always computed server-side from DB prices.
- **Error Shape:**
  ```json
  {
    "timestamp": "2026-12-05T13:20:00Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Lens package is required for frames"
  }
  ```

---

## 2. Module-to-Package Mapping

```text
com.lenskart.clone
├── user      → Auth (JWT signup/login/me), Addresses, Wishlist, SecurityConfig
├── catalog   → Categories, Products (list/filter/sort/search/detail), Lens Packages
├── cart      → User Cart & Cart Items (add/update qty/remove)
├── coupon    → Coupons (list/validate/apply to cart)
├── order     → Place Order (transactional stock decrement), Order History & Detail, Cancel
└── payment   → Payment method list & Fake Prepaid / COD confirmation
```

---

## 3. API Endpoints

### 3.1 `user` — Auth, Profile, Addresses & Wishlist

#### `POST /api/auth/signup`
Registers a user with email and/or phone + password (BCrypt hashed) and returns a JWT.
- **Request:**
  ```json
  {
    "name": "Jagadeva",
    "email": "jagadeva@example.com",
    "phone": "9876543210",
    "password": "secret123"
  }
  ```
- **Response `201`:**
  ```json
  {
    "token": "<jwt>",
    "user": { "id": 1, "name": "Jagadeva", "email": "jagadeva@example.com", "phone": "9876543210" }
  }
  ```

#### `POST /api/auth/login`
Authenticates using `identifier` (email or phone) + `password`.
- **Request:**
  ```json
  { "identifier": "jagadeva@example.com", "password": "secret123" }
  ```
- **Response `200`:** Same shape as `/api/auth/signup`.

#### `GET /api/users/me` 🔒
- **Response `200`:**
  ```json
  { "id": 1, "name": "Jagadeva", "email": "jagadeva@example.com", "phone": "9876543210" }
  ```

#### Addresses (`🔒`)
- `GET /api/addresses` → returns list of user's addresses (`default` first).
- `POST /api/addresses` → creates address (if `isDefault=true`, clears previous default for user).
- `PUT /api/addresses/{id}` → updates owned address (`404` if not found/not owned).
- `DELETE /api/addresses/{id}` → deletes owned address (`204 No Content`).
- **Address Payload:**
  ```json
  {
    "id": 1,
    "label": "HOME",
    "name": "Jagadeva R",
    "phone": "9876543210",
    "line1": "12, Gandhi Street",
    "line2": "Near Bus Stand",
    "city": "Erode",
    "state": "Tamil Nadu",
    "pincode": "638012",
    "isDefault": true
  }
  ```

#### Wishlist (`🔒`)
- `GET /api/wishlist` → returns `{ "count": 1, "items": [ <ProductSummary> ] }`
- `POST /api/wishlist/{productId}` → idempotently adds product to wishlist (`200`).
- `DELETE /api/wishlist/{productId}` → removes product from wishlist (`200`).

---

### 3.2 `catalog` — Categories, Products, Filters, Search & Lens Packages

#### `GET /api/categories`
Returns all categories from `categories` (plus product count if desired).
- **Response `200`:**
  ```json
  [
    { "id": 7267, "name": "Eyeglasses", "slug": "eyeglasses", "parentId": null },
    { "id": 34005, "name": "Eyeglasses Listing", "slug": "eyeglasses-listing", "parentId": 7267 },
    { "id": 4062, "name": "Sunglasses", "slug": "sunglasses", "parentId": null },
    { "id": 3361, "name": "Contact Lenses", "slug": "contact-lenses", "parentId": null }
  ]
  ```

#### `GET /api/products`
Unified listing, filter, sort, and search endpoint (replaces `/v1/cms/category/*`, `/v2/products/search`, `/v2/products/sort/`).
- **Query Params (all optional):**
  - `categoryId` (e.g. `7267`, `4062`, `3361`) or `categorySlug` (`eyeglasses`, `sunglasses`, `contact-lenses`)
  - `q` (search text matched against `title`, `modelName`, `brand.name`, `description`)
  - `brand` (comma-separated brand names or IDs)
  - `frameType` (`full_rim`, `half_rim`, `rimless`)
  - `frameShape` (`Round`, `Rectangle`, `Aviator`, etc.)
  - `gender` (`Men`, `Women`, `Unisex`, `Kids`)
  - `minPrice`, `maxPrice`
  - `onlyComplete` (`boolean`, default `false` — note: `seed_data.sql` has 19 `is_complete=true` contact lenses and 153 `is_complete=false` frames/sunglasses, 134 total with `image_url`)
  - `sort` (`relevance` | `best_sellers` | `price_asc` | `price_desc` | `rating`)
  - `page` (0-indexed, default `0`), `size` (default `20`)
- **Response `200`:**
  ```json
  {
    "content": [
      {
        "id": 38716,
        "brandName": "Acuvue",
        "categoryId": 3361,
        "title": "Acuvue Moist Daily Disposable with BC 8.5 10Hrs",
        "description": "30 lens/box",
        "classification": "contact_lens",
        "frameType": null,
        "frameShape": null,
        "frameSizeLabel": null,
        "gender": null,
        "mrp": 2250.00,
        "price": 1999.00,
        "rating": 4.85,
        "ratingCount": 637,
        "imageUrl": "https://static5.lenskart.com/...",
        "glbUrl": null,
        "inStock": true
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 172,
    "totalPages": 9
  }
  ```

#### `GET /api/products/filters`
Optional query: `?categoryId=3361`. Returns available filter groups from `filter_options`, `price_buckets`, and distinct brands/frame attributes in the category.
- **Response `200`:**
  ```json
  {
    "brands": [{ "id": 1, "name": "Acuvue" }],
    "priceBuckets": [{ "id": "99.0", "label": "₹0 - ₹249", "minPrice": 0, "maxPrice": 249 }],
    "attributes": [
      {
        "filterId": "contact_packaging",
        "options": [{ "optionId": "30 Lens per Box", "title": "30 Lens", "matchValue": "30 Lens" }]
      }
    ]
  }
  ```

#### `GET /api/products/{productId}`
Returns full PDP payload: product fields, `images[]`, `variants[]` (from `product_variants`), and `powerTypes` (derived from `classification` — `["zero_power","single_vision","progressive","reading"]` for frames, `[]` for contact lenses).
- **Response `200`:**
  ```json
  {
    "id": 38716,
    "brandName": "Acuvue",
    "categoryId": 3361,
    "title": "Acuvue Moist Daily Disposable with BC 8.5 10Hrs",
    "description": "30 lens/box",
    "classification": "contact_lens",
    "type": "Contact Lens-Cylindrical",
    "frameShape": null,
    "frameType": null,
    "frameMaterial": null,
    "frameColour": null,
    "frameSizeLabel": null,
    "gender": null,
    "isPlano": false,
    "mrp": 2250.00,
    "price": 1999.00,
    "rating": 4.85,
    "ratingCount": 637,
    "imageUrl": "https://static5.lenskart.com/...",
    "glbUrl": null,
    "clUsage": "Continuous Usage: 10 Hrs",
    "clDisposableType": "Daily Disposable",
    "clPackaging": "30 Lens per Box",
    "images": ["https://static5.lenskart.com/..."],
    "variants": [
      { "id": 1, "sku": "38716", "colour": "Default", "sizeLabel": "Medium", "stock": 188, "mrp": 2250.00, "price": 1999.00 }
    ],
    "powerTypes": []
  }
  ```

#### `GET /api/lens-packages`
Query params: `?frameType=full_rim&powerType=single_vision` (both optional).
- **Response `200`:**
  ```json
  [
    {
      "id": "59fc6701e4b0e569286ac018",
      "name": "1.59 Index Blue Cut (Zero Power)",
      "powerType": "zero_power",
      "frameType": "full_rim",
      "price": 0.00,
      "mrp": 0.00,
      "description": "Included with the frame",
      "warrantyMonths": 12,
      "features": ["Anti-glare", "UV protection"],
      "isRecommended": true
    }
  ]
  ```

---

### 3.3 `cart` — Shopping Cart (`🔒`)

All cart mutations return the recalculated `CartResponse`.

- `GET /api/cart` → returns user's cart (creates an empty cart lazily or returns empty items).
- `POST /api/cart/items` → adds or increments item (`qty` capped `1..10`, checked against `variant.stock`).
  - **Request:**
    ```json
    {
      "productId": 131015,
      "variantId": 20,
      "lensPackageId": "59fc6701e4b0e569286ac018",
      "quantity": 1
    }
    ```
    - Frames (`eyeglasses` / `sunglasses`) require a valid `lensPackageId` (`400` if missing).
    - `contact_lens` / `contact_lens_solution` omit `lensPackageId` (`null`).
- `PUT /api/cart/items/{cartItemId}` → `{ "quantity": 2 }` (`1..10`, checked against `variant.stock`).
- `DELETE /api/cart/items/{cartItemId}` → removes line item.
- `DELETE /api/cart` → clears cart.
- **Cart Response `200`:**
  ```json
  {
    "cartId": 1,
    "items": [
      {
        "id": 10,
        "productId": 131015,
        "variantId": 20,
        "title": "Lenskart Product 131015",
        "brandName": "Lenskart",
        "imageUrl": "...",
        "colour": "Default",
        "sizeLabel": "Medium",
        "lensPackageId": "59fc6701e4b0e569286ac018",
        "lensPackageName": "1.59 Index Blue Cut (Zero Power)",
        "powerType": "zero_power",
        "quantity": 1,
        "unitMrp": 3000.00,
        "unitPrice": 1899.00,
        "lensPrice": 0.00,
        "lineTotal": 1899.00
      }
    ],
    "couponCode": "LENS10",
    "mrpTotal": 3000.00,
    "subtotal": 1899.00,
    "couponDiscount": 189.90,
    "deliveryFee": 0.00,
    "payableAmount": 1709.10,
    "itemCount": 1
  }
  ```

---

### 3.4 `coupon` — Coupons

- `GET /api/coupons` → lists active, non-expired coupons.
- `POST /api/cart/coupon` 🔒 → `{ "code": "LENS10" }` → validates coupon (`active`, not expired, `subtotal >= minOrderValue`), attaches to cart, returns updated `CartResponse` (`422` if invalid).
- `DELETE /api/cart/coupon` 🔒 → removes coupon from cart, returns updated `CartResponse`.

---

### 3.5 `order` & `payment` — Checkout, Orders & Mock Payment (`🔒`)

#### `GET /api/payments/methods` 🔒
- **Response `200`:** `["COD", "FAKE_PREPAID"]`

#### `POST /api/orders` 🔒
Transactional order creation:
1. Validate non-empty cart and owned `addressId`.
2. Recompute totals (`subtotal`, `couponDiscount`, `deliveryFee`, `payableAmount`) server-side.
3. Atomically decrement stock on each `product_variants` row (`UPDATE product_variants SET stock = stock - ? WHERE id = ? AND stock >= ?`; fail with `409 Conflict` if insufficient stock).
4. Snapshot `order_items` and shipping address onto `orders`.
5. Set `paymentStatus = "PENDING"` (for `FAKE_PREPAID`) or `"COD_PENDING"` (for `COD`), and `orderStatus = "PLACED"` (or `"CONFIRMED"` for `COD`).
6. Clear `cart_items` and cart `coupon_code`.
- **Request:**
  ```json
  { "addressId": 1, "paymentMethod": "COD" }
  ```
- **Response `201`:**
  ```json
  {
    "id": 1,
    "orderNumber": "LK-100001",
    "status": "PLACED",
    "paymentMethod": "COD",
    "paymentStatus": "COD_PENDING",
    "mrpTotal": 3000.00,
    "subtotal": 1899.00,
    "couponCode": "LENS10",
    "couponDiscount": 189.90,
    "deliveryFee": 0.00,
    "payableAmount": 1709.10,
    "shippingAddress": { "name": "Jagadeva R", "phone": "9876543210", "line1": "12, Gandhi Street", "city": "Erode", "state": "Tamil Nadu", "pincode": "638012" },
    "items": [ ... ],
    "placedAt": "2026-12-05T13:20:00Z"
  }
  ```

#### `POST /api/payments/verify` 🔒
Simulates prepaid payment completion for `FAKE_PREPAID` orders.
- **Request:** `{ "orderId": 1, "success": true }`
- **Response `200`:** `{ "orderId": 1, "orderNumber": "LK-100001", "paymentStatus": "PAID", "orderStatus": "CONFIRMED" }` (if `success=false`, sets `paymentStatus = "FAILED"`).

#### `GET /api/orders` 🔒
Returns paginated order list for the logged-in user (newest first).

#### `GET /api/orders/{orderId}` 🔒
Returns single order detail (owner-checked).

#### `PUT /api/orders/{orderId}/cancel` 🔒
Cancels `PLACED` / `CONFIRMED` order and restores `product_variants.stock`.

---

## 4. Database Schema (MySQL — Compatible with `seed/seed_data.sql`)

### 4.1 Seeded Catalog Tables (Exact Match to `seed/seed_data.sql`)

Load `seed/seed_data.sql` directly after creating these 8 tables:

```sql
CREATE TABLE brands (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE categories (
  id BIGINT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  slug VARCHAR(120) NOT NULL,
  parent_id BIGINT NULL,
  page_type VARCHAR(20) NOT NULL DEFAULT 'cat'
);

CREATE TABLE products (
  id BIGINT PRIMARY KEY,
  brand_id BIGINT NOT NULL REFERENCES brands(id),
  category_id BIGINT NOT NULL REFERENCES categories(id),
  model_name VARCHAR(200) NOT NULL,
  title VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  classification VARCHAR(40) NOT NULL,
  type VARCHAR(80),
  frame_shape VARCHAR(40),
  frame_type VARCHAR(40),
  frame_material VARCHAR(60),
  frame_colour VARCHAR(60),
  frame_size_label VARCHAR(20),
  gender VARCHAR(20),
  is_plano BOOLEAN NOT NULL DEFAULT FALSE,
  purchase_count INT NOT NULL DEFAULT 0,
  mrp DECIMAL(10,2) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  rating DECIMAL(3,2) NOT NULL DEFAULT 0,
  rating_count INT NOT NULL DEFAULT 0,
  image_url VARCHAR(700) NOT NULL,
  url VARCHAR(400) NOT NULL,
  glb_url VARCHAR(700),
  scn_zip_url VARCHAR(700),
  original_glb_url VARCHAR(700),
  powered_tryon_image_url VARCHAR(700),
  cl_usage VARCHAR(120),
  cl_disposable_type VARCHAR(80),
  cl_packaging VARCHAR(80),
  offer_name VARCHAR(40),
  is_complete BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product_variants (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  sku VARCHAR(40),
  colour VARCHAR(60),
  colour_code VARCHAR(20),
  colour_id BIGINT,
  colour_image_url VARCHAR(700),
  size_label VARCHAR(20),
  frame_width_mm SMALLINT,
  lens_width_mm SMALLINT,
  bridge_mm SMALLINT,
  temple_mm SMALLINT,
  stock INT NOT NULL DEFAULT 10 CHECK (stock >= 0),
  mrp DECIMAL(10,2) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  position SMALLINT NOT NULL DEFAULT 0
);

CREATE TABLE product_images (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  image_url VARCHAR(700) NOT NULL,
  position SMALLINT NOT NULL DEFAULT 0
);

CREATE TABLE lens_packages (
  id VARCHAR(40) PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  power_type VARCHAR(30) NOT NULL,
  frame_type VARCHAR(30) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  mrp DECIMAL(10,2) NOT NULL,
  description VARCHAR(300),
  warranty_months SMALLINT NOT NULL DEFAULT 12,
  features_json JSON,
  is_recommended BOOLEAN NOT NULL DEFAULT FALSE,
  position SMALLINT NOT NULL DEFAULT 0
);

CREATE TABLE filter_options (
  filter_id VARCHAR(60) NOT NULL,
  option_id VARCHAR(60) NOT NULL,
  title VARCHAR(120) NOT NULL,
  match_value VARCHAR(120) NOT NULL,
  category_id BIGINT NULL,
  filter_type VARCHAR(40) NOT NULL DEFAULT 'TYPE_FILTER_CHECKMARK',
  image_url VARCHAR(700),
  position SMALLINT NOT NULL DEFAULT 0,
  PRIMARY KEY (filter_id, option_id)
);

CREATE TABLE price_buckets (
  id VARCHAR(20) PRIMARY KEY,
  label VARCHAR(40) NOT NULL,
  min_price DECIMAL(10,2) NOT NULL,
  max_price DECIMAL(10,2) NULL,
  position SMALLINT NOT NULL DEFAULT 0
);
```

### 4.2 Minimal Application Tables (`user`, `cart`, `coupon`, `order`, `payment`)

```sql
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) UNIQUE,
  phone VARCHAR(15) UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE addresses (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  label VARCHAR(20) NOT NULL DEFAULT 'HOME',
  name VARCHAR(100) NOT NULL,
  phone VARCHAR(15) NOT NULL,
  line1 VARCHAR(255) NOT NULL,
  line2 VARCHAR(255),
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  pincode VARCHAR(6) NOT NULL,
  is_default BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE wishlist_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (user_id, product_id)
);

CREATE TABLE coupons (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(40) NOT NULL UNIQUE,
  description VARCHAR(200) NOT NULL,
  discount_type VARCHAR(20) NOT NULL, -- PERCENT | FLAT
  discount_value DECIMAL(10,2) NOT NULL,
  min_order_value DECIMAL(10,2) NOT NULL DEFAULT 0,
  max_discount DECIMAL(10,2) NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  expires_at TIMESTAMP NULL
);

CREATE TABLE carts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
  coupon_code VARCHAR(40) NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cart_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cart_id BIGINT NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
  product_id BIGINT NOT NULL REFERENCES products(id),
  variant_id BIGINT NOT NULL REFERENCES product_variants(id),
  lens_package_id VARCHAR(40) NULL REFERENCES lens_packages(id),
  quantity INT NOT NULL DEFAULT 1 CHECK (quantity BETWEEN 1 AND 10),
  UNIQUE (cart_id, product_id, variant_id, lens_package_id)
);

CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_number VARCHAR(24) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL REFERENCES users(id),
  status VARCHAR(20) NOT NULL DEFAULT 'PLACED',        -- PLACED | CONFIRMED | CANCELLED
  payment_method VARCHAR(20) NOT NULL,                 -- COD | FAKE_PREPAID
  payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  mrp_total DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  coupon_code VARCHAR(40),
  coupon_discount DECIMAL(10,2) NOT NULL DEFAULT 0,
  delivery_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
  payable_amount DECIMAL(10,2) NOT NULL,
  ship_name VARCHAR(100) NOT NULL,
  ship_phone VARCHAR(15) NOT NULL,
  ship_line1 VARCHAR(255) NOT NULL,
  ship_line2 VARCHAR(255),
  ship_city VARCHAR(100) NOT NULL,
  ship_state VARCHAR(100) NOT NULL,
  ship_pincode VARCHAR(6) NOT NULL,
  placed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  product_id BIGINT NOT NULL,
  variant_id BIGINT NOT NULL,
  title VARCHAR(255) NOT NULL,
  brand_name VARCHAR(120) NOT NULL,
  image_url VARCHAR(700),
  lens_package_name VARCHAR(120),
  power_type VARCHAR(30),
  quantity INT NOT NULL,
  unit_mrp DECIMAL(10,2) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  line_total DECIMAL(10,2) NOT NULL
);

CREATE TABLE payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id) ON DELETE CASCADE,
  method VARCHAR(20) NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status VARCHAR(20) NOT NULL,                         -- COD_PENDING | PENDING | PAID | FAILED
  transaction_ref VARCHAR(64),
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 5. Notes on `seed/` Data

- `seed/seed_data.sql` is MySQL-formatted (`SET NAMES utf8mb4`, `ON DUPLICATE KEY UPDATE`, `INSERT IGNORE`) and inserts:
  - `categories`: 4 rows (`7267` Eyeglasses, `34005` Eyeglasses Listing, `4062` Sunglasses, `3361` Contact Lenses)
  - `brands`: 15 rows
  - `products`: 172 rows (`129` eyeglasses, `21` sunglasses, `18` contact_lens, `4` contact_lens_solution; `134` with `image_url`, `19` with `is_complete=1`)
  - `product_variants`: 172 rows (one default variant per product with stock & price)
  - `product_images`: 228 rows
  - `lens_packages`: 9 rows across `full_rim`, `half_rim`, `rimless`
  - `filter_options`: 65 rows (for category `3361`)
  - `price_buckets`: 5 rows
- Remember to add a couple of sample rows to `coupons` (e.g. `LENS10`, `FLAT200`) when initializing the database.
