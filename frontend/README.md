# Lenskart Clone — Frontend Storefront

Svelte 5 + Vite 6 single-page storefront for the Lenskart Clone eyewear platform. See the [root README](../README.md) for full-stack architecture and backend setup.

---

## Key Features

* **Svelte 5 Runes State Management**: Reactive global auth, cart, and wishlist store (`src/lib/store.svelte.js`) backed by JWT persistence in `localStorage` (`lk_jwt_token`).
* **Catalog Discovery & Filtering**: Browse Eyeglasses, Sunglasses, and Contact Lenses with search, brand/frame/gender/price filters, sorting, and variant/lens package selection.
* **Complete Shopping Flow**: Auth modal, wishlist, cart with coupon application, address management, checkout (`COD` / `FAKE_PREPAID`), order history, and store locator pages.
* **Vite API Proxy**: Forwards `/api/*` requests during local development to the Spring Boot backend at `http://localhost:8080` (`vite.config.js`).

## Scripts

```bash
# Install dependencies
npm install

# Start Vite dev server on http://localhost:5173
npm run dev

# Build production bundle to dist/
npm run build

# Preview production build
npm run preview
```
