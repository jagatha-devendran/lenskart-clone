<script>
  import { store } from '../lib/store.svelte.js';
  import { router } from '../lib/router.svelte.js';
  import ProductCard from '../components/ProductCard.svelte';

  $effect(() => {
    if (store.authReady && store.isAuthenticated) {
      store.refreshWishlist();
    }
  });
</script>

<div class="wishlist-page container">
  <section class="wl-head">
    <div class="wl-title">
      <h1>Your Wishlist</h1>
      <span class="tabular-nums">&middot; {store.wishlistCount} items</span>
    </div>

    <button
      type="button"
      class="tryon-link"
      onclick={() => router.goProducts({ categoryId: 7267 })}
    >
      <span class="top">
        <span>3D Try-on</span>
        <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
      </span>
      <span class="sub">SETUP NOW</span>
    </button>
  </section>

  {#if !store.isAuthenticated}
    <div class="card empty-box">
      <h2>Sign in to view your saved frames</h2>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => store.openAuthModal('login')}>
        Sign In
      </button>
    </div>
  {:else if store.wishlistItems.length === 0}
    <div class="card empty-box">
      <h2>Your wishlist is empty</h2>
      <p>Tap the heart icon on any frame or contact lens to save it here.</p>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => router.goProducts({ categoryId: 7267 })}>
        Explore Eyeglasses
      </button>
    </div>
  {:else}
    <div class="wl-grid">
      {#each store.wishlistItems as product (product.id)}
        <ProductCard {product} />
      {/each}
    </div>
  {/if}
</div>

<style>
  .wishlist-page {
    padding-top: 24px;
    padding-bottom: 48px;
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
  .wl-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
  }
  .wl-title {
    display: flex;
    align-items: baseline;
    gap: 10px;
  }
  .wl-title h1 {
    font-size: 20px;
    font-weight: 700;
  }
  .wl-title span {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .tryon-link {
    border: none;
    background: none;
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    text-align: right;
  }
  .tryon-link .top {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    font-weight: 600;
  }
  .tryon-link .top .material-symbols-outlined {
    font-size: 16px;
  }
  .tryon-link .sub {
    font-size: 11px;
    font-weight: 500;
    color: var(--lk-on-surface-variant);
  }
  .empty-box {
    padding: 56px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }
  .wl-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }
  @media (max-width: 1024px) {
    .wl-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
  @media (max-width: 520px) {
    .wl-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
