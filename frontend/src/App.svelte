<script>
  import { onMount } from 'svelte';
  import { router } from './lib/router.svelte.js';
  import { store } from './lib/store.svelte.js';
  import Header from './components/Header.svelte';
  import Footer from './components/Footer.svelte';
  import AuthModal from './components/AuthModal.svelte';
  import HomePage from './pages/HomePage.svelte';
  import ProductsPage from './pages/ProductsPage.svelte';
  import ProductDetailPage from './pages/ProductDetailPage.svelte';
  import CartPage from './pages/CartPage.svelte';
  import CheckoutPage from './pages/CheckoutPage.svelte';
  import OrdersPage from './pages/OrdersPage.svelte';
  import WishlistPage from './pages/WishlistPage.svelte';
  import AccountPage from './pages/AccountPage.svelte';
  import StoresPage from './pages/StoresPage.svelte';

  onMount(() => {
    store.init();
  });

  const path = $derived(router.pathname);
  const productMatch = $derived(path.match(/^\/product\/(\d+)$/));
  const orderMatch = $derived(path.match(/^\/orders\/(\d+)$/));
</script>

<div class="app-shell">
  <Header />

  <main class="main-content">
    {#if path === '/' || path === ''}
      <HomePage />
    {:else if path === '/products'}
      <ProductsPage />
    {:else if productMatch}
      <ProductDetailPage productId={Number(productMatch[1])} />
    {:else if path === '/cart'}
      <CartPage />
    {:else if path === '/checkout'}
      <CheckoutPage />
    {:else if orderMatch}
      <OrdersPage orderId={Number(orderMatch[1])} />
    {:else if path === '/orders'}
      <OrdersPage />
    {:else if path === '/wishlist'}
      <WishlistPage />
    {:else if path === '/account'}
      <AccountPage />
    {:else if path === '/stores' || path === '/try-at-home'}
      <StoresPage />
    {:else}
      <div class="container not-found">
        <h1>404 &mdash; Page Not Found</h1>
        <p>The page you&apos;re looking for doesn&apos;t exist.</p>
        <button type="button" class="btn btn-primary btn-pill" onclick={() => router.navigate('/')}>
          Back to Home
        </button>
      </div>
    {/if}
  </main>

  <Footer />
  <AuthModal />

  {#if store.toast}
    <div class="toast {store.toast.type}" role="status">
      <span>{store.toast.message}</span>
      <button type="button" onclick={() => store.clearToast()}>&times;</button>
    </div>
  {/if}
</div>

<style>
  .app-shell {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
  }
  .main-content {
    flex: 1;
  }
  .not-found {
    padding: 72px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }
  .not-found h1 {
    font-family: var(--font-display);
  }
  .not-found p {
    color: var(--lk-on-surface-variant);
  }
  .toast {
    position: fixed;
    bottom: 24px;
    right: 24px;
    z-index: 1000;
    background: var(--lk-inverse-surface);
    color: var(--lk-inverse-on-surface);
    padding: 12px 18px;
    border: 1px solid var(--lk-dark-outline-variant);
    box-shadow: 0 18px 36px rgba(0, 0, 0, 0.22);
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 13px;
    font-weight: 600;
    max-width: 360px;
  }
  .toast.success {
    background: var(--lk-secondary);
    color: var(--lk-on-secondary);
  }
  .toast.error {
    background: var(--lk-error);
    color: var(--lk-on-primary);
  }
  .toast button {
    border: none;
    background: none;
    color: inherit;
    font-size: 18px;
    line-height: 1;
  }
</style>
