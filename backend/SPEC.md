# Lenskart Local Clone — Concise API & Database Spec

**Goal:** A 1-to-1 local eyewear shopping clone (Browse → Filter/Sort → PDP + 3D/GLB Viewer → Lens Package → Cart + Voucher → Address → Checkout → Orders) using Lenskart's real endpoint paths, field names, and catalog data, stripped of enterprise overhead (Cloudflare, CleverTap, Redacto, Juspay, HTO, Ditto ML, Cygnus server-side rendering, Algolia).

---

## 1. Architecture & Scope

| Layer | Real Lenskart | Local Clone |
|---|---|---|
| **Routing & APIs** | Next.js + `api-gateway.juno.lenskart.com` (`/v1`..`/v4`) | Backend serves exact `/v1`..`/v4` JSON routes; frontend (Next.js/React/Vite) handles UI routes |
| **Auth** | Cookies (`clientV1`, `__cf_bm`) | `X-Session-Id` (anon), `X-Guest-Id` (guest cart), `Authorization: Bearer <token>` (logged in via Phone + dev-mode OTP) |
| **3D / GLB Try-On** | `glbUrl`, `scnZipUrl`, `bridge-arsdk-service`, `overlays` | **Kept** as product/asset fields (`glbUrl`, `scnZipUrl`, `originalGlbUrl`) + lightweight `/api/v4/get-assets-details` & `/v2/cygnus/.../overlays` endpoints so Three.js / `<model-viewer>` / 360° UI works 1:1 |
| **Search & Autosuggest** | Algolia (`CCONZUESNX`) + `/v2/products/search` | SQL `LIKE` / full-text search on `POST /v2/products/search` + `GET /v2/products/search/trending` |
| **Payments** | Juspay / UPI / Cards | `COD` and `FAKE_PREPAID` on `POST /v2/orderpayment` |
| **Dropped Noise** | `passutmdata`, CleverTap, Redacto consent, HTO, store slots, Ditto auth, Yeager chat | Optional 200 OK no-op stubs only if a copied frontend calls them |

### Conventions
- **Envelopes:**
  - **Standard (Juno):** `{"result": <data>, "status": 200, "traceId": "<16-hex>"}` (errors: `{"result": null, "status": 4xx, "error": {"code": "...", "message": "...", "field": "..."}, "traceId": "..."}`).
  - **Cart (`/v2/carts*`):** Returns cart JSON **unwrapped**; errors use Spring shape `{"timestamp": <epoch_ms>, "status": 404, "error": "Not Found", "message": "Cart not found", "path": "/v2/carts"}`.
- **Money:** Integer/decimal rupees (INR), computed server-side (`BigDecimal` / `DECIMAL(10,2)`). Never trust client totals.
- **Auth Guard (`🔒`):** Requires `Authorization: Bearer <token>`; guest endpoints accept `X-Guest-Id` (or `Authorization`).

---

## 2. Main API Endpoints (Request / Response / Sample JSON)

### 2.1 Sessions & Auth

#### `POST /v2/sessions`
Creates an anonymous session (also echoed via `X-Session-Id` response header).
- **Request:** empty body; optional headers `X-Api-Client`, `X-Country-Code`, `X-Accept-Language`, `X-Client-Org`.
- **Response `200`:**
```json
{
  "result": {
    "id": "0550fe1b-fa11-4948-8a75-7eae467c357f",
    "attrs": { "X-Country-Code": "IN", "X-Api-Client": "desktop", "X-Accept-Language": "en", "User-Agent": "Mozilla/5.0", "X-Client-Org": "lenskart" }
  },
  "status": 200,
  "traceId": "1e99af6504b5af29"
}
```

#### `GET /v2/sessions/validate`
Validates `X-Session-Id` (auto-creates a new session if missing/expired; adds `customerId` + `telephone` if logged in).

#### `POST /v2/customers/fetchAccountsInfo`
- **Request:** `{"telephone": "9876543210", "mobileUserOnly": true, "phoneCode": "+91"}`
- **Response `200`:** `{"result": {"isExistingCustomer": true, "hasPassword": false, "isMobileVerified": true}, "status": 200, "traceId": "..."}`

#### `POST /v3/customers/sendOtp`
Generates a 6-digit OTP (5-min TTL, max 5 attempts). Dev mode returns `otp` in response.
- **Request:** `{"captcha": null, "phoneCode": "+91", "telephone": "9876543210"}`
- **Response `200`:**
```json
{
  "result": { "telephone": "9876543210", "phoneCode": "+91", "otp": "482913", "expiresInSeconds": 300, "newUser": false },
  "status": 200,
  "traceId": "6a1f0c93d2e45b78"
}
```

#### `POST /v2/customers/authenticate/mobile`
Verifies OTP (accepts `123456` in dev mode), creates customer if new, issues Bearer token, and **merges guest cart** if `X-Guest-Id` is sent.
- **Request:** `{"code": "482913", "phoneCode": "+91", "telephone": "9876543210"}`
- **Response `200`:**
```json
{
  "result": {
    "token": "8f14e45f-ceea-467a-9c1e-0d7b2b1c9a11",
    "expiresAt": "2026-12-31T07:23:06Z",
    "customer": { "id": 7, "telephone": "9876543210", "phoneCode": "+91", "name": "Lenskart Shopper", "email": null, "gender": null },
    "guestCartMerged": true,
    "cartItemCount": 2
  },
  "status": 200,
  "traceId": "d4c1b9a70f2e6381"
}
```

#### `GET /v2/customers/me` 🔒
Query flags: `?prescriptionRequired=true&checkBStatus=true`
- **Response `200`:**
```json
{
  "result": {
    "id": 7, "telephone": "9876543210", "phoneCode": "+91", "name": "Jagadeva",
    "email": null, "gender": "Male", "isWhatsappOptedIn": true, "isGoldMember": false,
    "walletBalance": 0, "prescriptions": [], "addresses": [], "createdAt": "2026-12-01T07:23:06Z"
  },
  "status": 200,
  "traceId": "b8e2c4a1f90d3765"
}
```

#### `GET /v2/customers/me/addresses/` 🔒 & `POST /v2/customers/me/addresses` 🔒
Accept both with and without trailing slash.
- **Response `200`:**
```json
{
  "result": [
    { "id": 12, "label": "HOME", "name": "Jagadeva R", "telephone": "9876543210", "line1": "12, Gandhi Street", "line2": "Near Bus Stand", "city": "Erode", "state": "Tamil Nadu", "pincode": "638012", "isDefault": true }
  ],
  "status": 200,
  "traceId": "e7b3d21a95c04f68"
}
```

---

### 2.2 Catalog, Listing (PLP), Filters, Sort & Search

#### `GET /v1/cms/category/{categoryId}`
- **Query:** `personaId=web&limit=20&offset=0&layout=5&sort=best_sellers` + any filter params (`gender_id=10529`, `frame_shape_id=11346,24178`, `brandname_id=10738`, `lenskart_price=1000.0`, `material_id=17005`, `country_of_origin_id=22927`, `frame_type=...`, `frame_colour=...`, `contact_disposable_type=...`).
  - Comma-separated values inside one param = `OR`; different params = `AND`. Use `EXISTS` for variant filters so products never duplicate.
- **Response `200`:**
```json
{
  "result": {
    "categoryData": { "id": "7267", "title": "Eyeglasses", "totalCount": 145, "urlPath": "eyeglasses" },
    "productListData": [
      {
        "id": "217991",
        "widgetType": "TYPE_PRODUCT_CLARITY",
        "dataType": "TYPE_PRODUCT_CLARITY",
        "data": {
          "id": "217991",
          "brandName": "John Jacobs",
          "modelName": "John Jacobs JJ E14410 C5",
          "title": "John Jacobs JJ E14410 C5",
          "description": "Medium • Full Rim Round",
          "classification": "eyeglasses",
          "type": "Frame",
          "imageUrl": "https://static5.lenskart.com/media/catalog/product/...png",
          "imageUrls": ["https://static5.lenskart.com/..._1.png", "https://static5.lenskart.com/..._2.png"],
          "glbUrl": "https://static.lenskart.com/3d/217991/model.glb",
          "scnZipUrl": "",
          "originalGlbUrl": "https://static.lenskart.com/3d/217991/model.glb",
          "poweredTryOnImageUrl": "https://static5.lenskart.com/media/catalog/product/...png",
          "url": "/john-jacobs-jj-e14410-c5-eyeglasses.html",
          "qty": 12,
          "isPlano": true,
          "prices": [
            { "name": "Market Price", "price": 3499, "currencyCode": "INR" },
            { "name": "Lenskart Price", "price": 1899, "currencyCode": "INR" },
            { "name": "Sales Price", "price": 1899, "currencyCode": "INR" }
          ],
          "review": { "rating": 4.6, "ratingCount": "128" },
          "discount": { "label": "(46% OFF)", "textColor": "#2261D1" },
          "gradient": { "label": "Full Rim", "textColor": "#0A8367", "startColor": "#E6E6EC", "endColor": "#FEFEFF" },
          "colorOptions": [
            { "id": "217991", "colour": "Grey Transparent", "colourId": 0, "colourImage": "https://ds-static.lenskart.com/product_color_bubble_images/217991_bubble.png", "prices": [{ "name": "Sales Price", "price": 1899, "currencyCode": "INR" }] }
          ],
          "hashtagList": [
            { "name": "John Jacobs", "id": 10738, "property": "brandname_id" },
            { "name": "Full Rim", "id": 1, "property": "frame_type" }
          ],
          "powerTypes": ["zero_power", "single_vision", "progressive", "reading"],
          "offerName": "",
          "isCombo": false
        }
      }
    ],
    "pageCount": 8,
    "pageSize": 20,
    "pageData": { "offset": 0, "limit": 20, "hasMore": true }
  },
  "status": 200,
  "traceId": "f1a4c8d90b2e7653"
}
```

#### `GET /v3/products/filters/{categoryId}`
Accepts the same filter query params as the listing. Each facet group computes `noOfProducts = COUNT(DISTINCT product_id)` **excluding its own filter group** so shoppers can switch options inside the active group.
- **Response `200`:**
```json
{
  "result": {
    "noOfProducts": 145,
    "showOptionCount": true,
    "categoryInfo": { "id": "7267", "name": "Eyeglasses" },
    "filters": [
      {
        "id": "brandname_id",
        "name": "Brand",
        "type": "TYPE_FILTER_CHECKMARK",
        "multiSelect": true,
        "data": [{ "title": "Brands", "options": [{ "id": "10738", "title": "John Jacobs", "noOfProducts": 42, "selected": false }] }]
      },
      {
        "id": "lenskart_price",
        "name": "Price",
        "type": "TYPE_FILTER_CHECKMARK",
        "multiSelect": true,
        "data": [{ "title": "", "options": [{ "id": "99.0", "title": "₹0 - ₹249", "noOfProducts": 10, "selected": false }, { "id": "1000.0", "title": "Above ₹1000", "noOfProducts": 120, "selected": false }] }]
      }
    ]
  },
  "status": 200,
  "traceId": "7b2e9c14a8f0356d"
}
```

#### `GET /v2/products/sort/`
- **Response `200`:**
```json
{
  "result": {
    "sortOptions": [
      { "title": "Recommended (Default)", "plpTitle": "Recommended", "id": "relevance" },
      { "title": "Bestsellers", "plpTitle": "Bestsellers", "id": "best_sellers" },
      { "title": "New Arrivals", "plpTitle": "New Arrivals", "id": "created" },
      { "title": "Price: Low to High", "plpTitle": "Low to High", "id": "low_price" },
      { "title": "Price: High to Low", "plpTitle": "High to Low", "id": "high_price" }
    ]
  },
  "status": 200,
  "traceId": "18903ecc825b85ef"
}
```

#### `POST /v2/products/search` & `GET /v2/products/search/trending`
- **Search Request:** `{"query": "eyeglasses", "objectID": "eyeglasses", "page": 0, "page-size": 15, "sort": "", "filtersMap": {}, "searchType": ""}`
- **Search Response `200`:** `{"result": {"products": [<ProductCard>], "totalCount": 12, "page": 0, "pageSize": 15, "hasMore": false, "query": "eyeglasses"}, "status": 200, "traceId": "..."}`
- **Trending Response `200`:** `{"result": {"trendingSearches": [{"text": "eyeglasses", "url": "/eyeglasses/promotions/all-eyeglasses.html"}]}, "status": 200, "traceId": "..."}`

---

### 2.3 Product Detail (PDP), 3D/GLB Assets, Packages, Reviews & Similar

#### `GET /v2/products/product/{productId}` (PDP core payload)
Returns full product details, specs (`frameWidthMm`, `lensWidthMm`, `bridgeMm`, `templeMm`, `frameShape`, `frameType`, `frameMaterial`, `frameSizeLabel`), `imageUrls`, `colorOptions` (variants), and 3D assets (`glbUrl`, `scnZipUrl`, `originalGlbUrl`, `has3d`).

#### `POST /api/v4/get-assets-details` (3D / GLB Try-On Asset Lookup)
Matches Lenskart's `bridge-arsdk-service` contract for the 3D/AR frame viewer.
- **Request:** `{"sku_id": "217991"}`
- **Response `200`:**
```json
{
  "data": {
    "sku_id": "217991",
    "glb_url": "https://static.lenskart.com/3d/217991/model.glb",
    "scn_zip_url": "",
    "android_active": 1,
    "ios_active": 1,
    "web_active": 1
  },
  "message": "Success",
  "status": true
}
```

#### `GET /v2/cygnus/customers/images/products/images/overlays?product_id={id}`
Returns pre-generated try-on / 360° preview frame URLs if present (else `overlays: []`).

#### `GET /v3/products/product/{productId}/packages`
- **Query:** `?power_type=zero_power&frame_type=full_rim&is_express=false` (`power_type` ∈ `zero_power | single_vision | progressive | reading`; `frame_type` ∈ `full_rim | half_rim | rimless`). Returns `packages: []` for `contact_lens`.
- **Response `200`:**
```json
{
  "result": {
    "productId": "217991",
    "powerType": "zero_power",
    "frameType": "full_rim",
    "packages": [
      { "id": "59fc6701e4b0e569286ac018", "name": "1.59 Index Blue Cut", "powerType": "zero_power", "frameType": "full_rim", "price": 0, "mrp": 0, "isRecommended": true, "isFree": true, "description": "Included with the frame", "warrantyMonths": 12, "features": ["Anti-glare", "UV protection"] },
      { "id": "5a1c9e77e4b0e569286ac1f2", "name": "1.60 Index Blue Cut + Anti-Glare", "powerType": "single_vision", "frameType": "full_rim", "price": 1299, "mrp": 1999, "isRecommended": false, "isFree": false, "description": "Thinner lens for daily wear", "warrantyMonths": 12, "features": ["Anti-glare", "Scratch resistant", "UV protection"] }
    ],
    "stepper": { "title": "Frame + Lens", "isStepperEnabled": true },
    "isExpress": false
  },
  "status": 200,
  "traceId": "3b7d5e2a0c9184f6"
}
```

#### `GET /v2/products/product/{productId}/review?count=10&page=1`
- **Response `200`:** `{"result": {"productId": "217991", "averageRating": 4.6, "totalRating": 128, "count": 10, "page": 1, "ratings": [{"id": 9001, "rating": 5, "title": "Light and comfortable", "review": "No nose marks.", "author": "Priya S", "createdAt": "2026-11-14T09:12:00Z"}], "ratingDistribution": [{"rating": 5, "count": 80}]}, "status": 200, "traceId": "..."}`

#### `GET /v2/products/{productId}/similar-products?page=0&page-size=30` & `GET /v2/products/product/addon/{productId}`
- **Similar Response `200`:** `{"result": {"products": [<ProductCard>], "page": 0, "pageSize": 30, "hasMore": false, "totalCount": 12}, "status": 200, "traceId": "..."}`
- **Addon Response `200`:** `{"result": {"addons": [{"id": "90012", "title": "Anti-slip nose pads", "price": 199, "mrp": 299, "imageUrl": "..."}], "isDiscountedStepper": true}, "status": 200, "traceId": "..."}`

---

### 2.4 Wishlist, Cart, Vouchers & Checkout

#### `GET /v2/products/wishlist?attributes=true` 🔒 & `POST /v2/products/wishlist` 🔒 & `DELETE /v2/products/wishlist/{productId}` 🔒
- **POST Request:** `{"productId": 217991}`
- **Response `200`:** `{"result": {"numberOfProducts": 1, "productIds": [217991], "productList": [<ProductCard>]}, "status": 200, "traceId": "..."}`

#### Cart Routes (Guest via `X-Guest-Id` or Logged-in; **Unwrapped** JSON)
- `GET /v2/carts?applyWallet=false&autoApplySC=false` → returns full cart (`404` if no cart row exists yet).
- `POST /v2/carts` → add to bag:
  - Frame: `{"productId": "217991", "variantId": 1, "powerType": "zero_power", "packageId": "59fc6701e4b0e569286ac018", "isScApplied": false}` (returns `400 PACKAGE_REQUIRED` if frame has no package).
  - Contact lens: `{"productId": "118538"}`.
- `PUT /v2/carts/items/{itemId}?count=3&autoApplySC=true` → sets absolute count (`1..10`, checked against `variant.stock`).
- `DELETE /v2/carts/items/{itemId}?count=1&autoApplySC=true` → decrements by `count`, deletes row at `0`.
- `POST /v2/carts/giftVoucher/{code}` → applies voucher (`422` if unknown/expired/below `min_order_value`).
- `DELETE /v2/carts/giftVoucher/{code}` → removes voucher.
- **Cart Response `200` (all cart mutations return this):**
```json
{
  "cartId": 41,
  "currencyCode": "INR",
  "cartItems": [
    {
      "id": 8896202210, "itemId": 8896202210, "productId": "217991",
      "itemModel": "John Jacobs JJ E14410 C5", "itemSku": "JJ-E14410-C5",
      "itemBrandName": "John Jacobs", "itemName": "John Jacobs JJ E14410 C5",
      "itemClassification": "eyeglasses",
      "itemImg": "https://static5.lenskart.com/media/catalog/product/...png",
      "itemUrl": "/john-jacobs-jj-e14410-c5-eyeglasses.html",
      "itemQty": 1, "itemFrameSize": "Medium", "itemFrameColor": "Grey Transparent",
      "itemLensType": "1.59 Index Blue Cut", "itemLensCategory": "zero_power",
      "itemPriceObj": { "itemPrice": 1899, "currencyCode": "INR" },
      "itemCatalogPrice": [
        { "name": "Market Price", "value": 3499 },
        { "name": "Lenskart Price", "value": 1899 },
        { "name": "Sales Price", "value": 1899 }
      ],
      "itemDiscountedPrice": 1899, "itemSubTotalPrice": 1899,
      "itemPowerRequired": false
    }
  ],
  "cartSubTotal": 1899,
  "cartTotal": [
    { "type": "mrp", "amount": 3499 },
    { "type": "discount", "amount": 1600 },
    { "type": "subtotal", "amount": 1899 },
    { "type": "delivery", "amount": 0 },
    { "type": "giftVoucher", "amount": 0 },
    { "type": "total", "amount": 1899 }
  ],
  "payableAmount": 1899,
  "giftVoucher": null,
  "applyWallet": false,
  "autoApplySC": true,
  "itemCount": 1,
  "checkoutReady": true,
  "messages": []
}
```

#### Checkout, Pincode & Orders
- `GET /v2/utility/checkpincode/{pincode}` → `{"result": {"pincode": "622003", "city": "Pudukkottai", "state": "Tamil Nadu", "isServiceable": true, "deliveryDays": 4, "expectedDeliveryDate": "2026-12-09", "codAvailable": true}, "status": 200}`
- `POST /v2/carts/validateCart` → re-checks stock, prices, and voucher min order value.
- `POST /v2/carts/shippingAddress` 🔒 → `{"addressId": 12}` → validates ownership & pincode serviceability.
- `GET /v4/payment-methods` 🔒 → returns `COD` and `FAKE_PREPAID`.
- `POST /v2/orderpayment` 🔒 → transactional order creation (`idempotencyKey`, atomic `UPDATE product_variants SET stock = stock - ? WHERE id = ? AND stock >= ?`, snapshot `order_items`, delete cart):
  - **Request:** `{"addressId": 12, "paymentMethod": "COD", "giftVoucherCode": "BLUFRIDAY", "idempotencyKey": "c1f4b0e2-..."}`
  - **Response `200`:** `{"result": {"orderNumber": "LK-8F3K2Q", "status": "PLACED", "placedAt": "...", "expectedDeliveryDate": "2026-12-09", "paymentMethod": "COD", "items": [...], "totals": {"mrpTotal": 3499, "itemsTotal": 1899, "discount": 1600, "giftVoucherDiscount": 0, "deliveryFee": 0, "payableAmount": 1899}, "deliveryAddress": {...}}, "status": 200}`
- `GET /v4/orders/aggregator/inventory?page=0&page-size=10` 🔒 → paginated order history.

---

## 3. Database Schema (Core Tables)

Stock and variant pricing live on `product_variants` (not `products`). `products.price` caches the lowest in-stock variant price for fast PLP sorting/filtering.

```sql
CREATE TABLE brands (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE categories (
  id BIGINT PRIMARY KEY,              -- e.g. 7267 (Eyeglasses), 4062 (Sunglasses), 3361 (Contact Lenses)
  name VARCHAR(120) NOT NULL,
  slug VARCHAR(120) NOT NULL,
  parent_id BIGINT NULL,
  page_type VARCHAR(20) NOT NULL DEFAULT 'cat'
);

CREATE TABLE products (
  id BIGINT PRIMARY KEY,              -- Lenskart productId (e.g. 217991, 118538)
  brand_id BIGINT NOT NULL REFERENCES brands(id),
  category_id BIGINT NOT NULL REFERENCES categories(id),
  model_name VARCHAR(200) NOT NULL,
  title VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  classification VARCHAR(40) NOT NULL, -- eyeglasses | sunglasses | contact_lens
  type VARCHAR(80),                    -- Frame | Contact Lens-Spherical
  frame_shape VARCHAR(40),
  frame_type VARCHAR(40),              -- full_rim | half_rim | rimless
  frame_material VARCHAR(60),
  frame_colour VARCHAR(60),
  frame_size_label VARCHAR(20),        -- Small | Medium | Large | Extra Large
  gender VARCHAR(20),                  -- Men | Women | Unisex | Kids
  is_plano BOOLEAN NOT NULL DEFAULT FALSE,
  purchase_count INT NOT NULL DEFAULT 0,
  mrp DECIMAL(10,2) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  rating DECIMAL(3,2) NOT NULL DEFAULT 0,
  rating_count INT NOT NULL DEFAULT 0,
  image_url VARCHAR(700) NOT NULL,
  url VARCHAR(400) NOT NULL,
  glb_url VARCHAR(700),                -- 3D GLB model URL for Three.js / model-viewer
  scn_zip_url VARCHAR(700),            -- Optional Apple/AR scene archive
  original_glb_url VARCHAR(700),
  powered_tryon_image_url VARCHAR(700),
  cl_usage VARCHAR(120),               -- Contact lens specific attributes
  cl_disposable_type VARCHAR(80),
  cl_packaging VARCHAR(80),
  offer_name VARCHAR(40),
  is_complete BOOLEAN NOT NULL DEFAULT TRUE, -- FALSE for partial image-only stubs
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
  power_type VARCHAR(30) NOT NULL,     -- zero_power | single_vision | progressive | reading
  frame_type VARCHAR(30) NOT NULL,     -- full_rim | half_rim | rimless | any
  price DECIMAL(10,2) NOT NULL,
  mrp DECIMAL(10,2) NOT NULL,
  description VARCHAR(300),
  warranty_months SMALLINT NOT NULL DEFAULT 12,
  features_json JSON,
  is_recommended BOOLEAN NOT NULL DEFAULT FALSE,
  position SMALLINT NOT NULL DEFAULT 0
);

CREATE TABLE reviews (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  rating DECIMAL(2,1) NOT NULL,
  title VARCHAR(200),
  body VARCHAR(2000),
  author VARCHAR(80) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product_addons (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  addon_product_id BIGINT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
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
  id VARCHAR(20) PRIMARY KEY,          -- '99.0', '299.0', '507.0', '759.0', '1000.0'
  label VARCHAR(40) NOT NULL,
  min_price DECIMAL(10,2) NOT NULL,
  max_price DECIMAL(10,2) NULL,
  position SMALLINT NOT NULL DEFAULT 0
);

CREATE TABLE customers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  telephone VARCHAR(15) NOT NULL,
  phone_code VARCHAR(5) NOT NULL DEFAULT '+91',
  name VARCHAR(100),
  email VARCHAR(150),
  gender VARCHAR(20),
  is_whatsapp_opted_in BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (phone_code, telephone)
);

CREATE TABLE sessions (
  id CHAR(36) PRIMARY KEY,
  customer_id BIGINT NULL REFERENCES customers(id) ON DELETE CASCADE,
  guest_id VARCHAR(64) NULL,
  attrs_json JSON,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at TIMESTAMP NOT NULL
);

CREATE TABLE user_tokens (
  token CHAR(36) PRIMARY KEY,
  customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at TIMESTAMP NOT NULL
);

CREATE TABLE addresses (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
  label VARCHAR(20) NOT NULL DEFAULT 'HOME',
  name VARCHAR(100) NOT NULL,
  telephone VARCHAR(15) NOT NULL,
  line1 VARCHAR(255) NOT NULL,
  line2 VARCHAR(255),
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  pincode VARCHAR(6) NOT NULL,
  is_default BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE prescriptions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
  right_sphere DECIMAL(4,2), right_cylinder DECIMAL(4,2), right_axis SMALLINT,
  left_sphere DECIMAL(4,2), left_cylinder DECIMAL(4,2), left_axis SMALLINT,
  pupillary_distance DECIMAL(4,2),
  source VARCHAR(20) NOT NULL DEFAULT 'MANUAL'
);

CREATE TABLE wishlist_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (customer_id, product_id)
);

CREATE TABLE carts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  owner_key VARCHAR(80) NOT NULL UNIQUE, -- 'c:<customerId>' or 'g:<guestId>'
  customer_id BIGINT NULL,
  guest_id VARCHAR(64) NULL,
  apply_wallet BOOLEAN NOT NULL DEFAULT FALSE,
  auto_apply_sc BOOLEAN NOT NULL DEFAULT TRUE,
  gift_voucher_code VARCHAR(40) NULL,
  shipping_address_id BIGINT NULL
);

CREATE TABLE cart_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,   -- public itemId
  cart_id BIGINT NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
  product_id BIGINT NOT NULL REFERENCES products(id),
  variant_id BIGINT NOT NULL REFERENCES product_variants(id),
  lens_package_id VARCHAR(40) NULL REFERENCES lens_packages(id),
  power_type VARCHAR(30) NULL,
  prescription_id BIGINT NULL REFERENCES prescriptions(id),
  count INT NOT NULL DEFAULT 1 CHECK (count BETWEEN 1 AND 10),
  price_when_added DECIMAL(10,2) NOT NULL,
  UNIQUE (cart_id, product_id, variant_id, lens_package_id)
);

CREATE TABLE gift_vouchers (
  code VARCHAR(40) PRIMARY KEY,
  description VARCHAR(200) NOT NULL,
  balance DECIMAL(10,2) NOT NULL,
  min_order_value DECIMAL(10,2) NOT NULL DEFAULT 0,
  max_discount DECIMAL(10,2) NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  expires_at TIMESTAMP NULL
);

CREATE TABLE pincodes (
  pincode VARCHAR(6) PRIMARY KEY,
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  serviceable BOOLEAN NOT NULL DEFAULT TRUE,
  delivery_days INT NOT NULL DEFAULT 4,
  cod_available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_number VARCHAR(24) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL REFERENCES customers(id),
  status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
  items_total DECIMAL(10,2) NOT NULL,
  mrp_total DECIMAL(10,2) NOT NULL,
  discount_total DECIMAL(10,2) NOT NULL DEFAULT 0,
  gift_voucher_code VARCHAR(40),
  gift_voucher_discount DECIMAL(10,2) NOT NULL DEFAULT 0,
  delivery_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
  payable_amount DECIMAL(10,2) NOT NULL,
  payment_method VARCHAR(20) NOT NULL,
  ship_name VARCHAR(100) NOT NULL,
  ship_telephone VARCHAR(15) NOT NULL,
  ship_line1 VARCHAR(255) NOT NULL,
  ship_line2 VARCHAR(255),
  ship_city VARCHAR(100) NOT NULL,
  ship_state VARCHAR(100) NOT NULL,
  ship_pincode VARCHAR(6) NOT NULL,
  expected_delivery_date DATE,
  idempotency_key VARCHAR(64),
  placed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (customer_id, idempotency_key)
);

CREATE TABLE order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  product_id BIGINT NOT NULL,
  title VARCHAR(255) NOT NULL,
  brand_name VARCHAR(120) NOT NULL,
  image_url VARCHAR(700),
  frame_size VARCHAR(20),
  lens_package_name VARCHAR(120),
  power_type VARCHAR(30),
  count INT NOT NULL,
  unit_mrp DECIMAL(10,2) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  line_total DECIMAL(10,2) NOT NULL
);

CREATE TABLE search_terms (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  term VARCHAR(120) NOT NULL UNIQUE,
  category_id BIGINT,
  popularity INT NOT NULL DEFAULT 0
);
```

---

## 4. Real Data Dump & DB Population Workflow

### Why the single 344 MB HAR missed most frames
Chrome DevTools evicts older response bodies once its network memory buffer fills up. In `www.lenskart.com.har`, only the tail of the session kept response bodies (`entry 4488` `/contact-lenses` HTML `__NEXT_DATA__` with 19 complete contact-lens products + 10 filter groups, plus 11 JSON responses), while earlier eyeglasses/sunglasses `v1/cms/category/*` and `packages` responses kept only URLs/headers (plus 368 product image URLs and 75 `get-assets-details` SKUs).

### How to dump complete real product data cleanly
1. **Per-page HAR exports (no buffer eviction):** In Chrome DevTools → Network tab, check **Preserve log** off, filter to **`Fetch/XHR` + `Doc`**, visit one category or product page at a time (e.g., `/eyeglasses.html`, `/sunglasses.html`, a frame PDP, `/contact-lenses`), click **Export HAR (with content)**, and save into a `captures/` folder (`eyeglasses.har`, `sunglasses.har`, `pdp_217991.har`).
2. **Or save `__NEXT_DATA__` directly:** On any loaded page in DevTools Console:
   ```js
   copy(JSON.parse(document.getElementById('__NEXT_DATA__').textContent))
   ```
   and paste into `captures/<page>.json`.
3. **Run the extractor & DB populator:**
   ```bash
   python3 tools/extract_seed.py www.lenskart.com.har seed/
   # Or pass multiple captures/folders:
   python3 tools/extract_seed.py captures/ seed/
   ```
   This produces:
   - `seed/products.json` (with `glbUrl`, `scnZipUrl`, `imageUrls`, `colorOptions`, `hashtagList`, `prices`, `review`)
   - `seed/filters.json`, `seed/packages.json`, `seed/categories.json`
   - `seed/seed_data.sql` (idempotent SQL inserts ready to load into MySQL/Postgres).
