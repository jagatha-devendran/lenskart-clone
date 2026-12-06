<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { router } from '../lib/router.svelte.js';
  import { store } from '../lib/store.svelte.js';
  import { formatInr, POWER_TYPE_META } from '../lib/format.js';
  import ProductImage from '../components/ProductImage.svelte';

  let coupons = $state([]);
  let couponInput = $state('');
  let busyId = $state(null);
  let couponBusy = $state(false);
  let couponError = $state('');

  const cart = $derived(store.cart);
  const items = $derived(cart?.items || []);

  onMount(async () => {
    try {
      coupons = await api.listCoupons();
    } catch {
      coupons = [];
    }
    if (store.isAuthenticated) {
      await store.refreshCart();
    }
  });

  $effect(() => {
    if (store.authReady && store.isAuthenticated && !cart) {
      store.refreshCart();
    }
  });

  async function updateQty(item, nextQty) {
    if (nextQty < 1 || nextQty > 10) return;
    busyId = item.id;
    try {
      const next = await api.updateCartItem(item.id, nextQty);
      store.setCart(next);
    } catch (err) {
      store.showToast(err.message || 'Could not update quantity', 'error');
    } finally {
      busyId = null;
    }
  }

  async function removeItem(itemId) {
    busyId = itemId;
    try {
      const next = await api.removeCartItem(itemId);
      store.setCart(next);
      store.showToast('Item removed from bag', 'info');
    } catch (err) {
      store.showToast(err.message || 'Could not remove item', 'error');
    } finally {
      busyId = null;
    }
  }

  async function clearAll() {
    try {
      const next = await api.clearCart();
      store.setCart(next);
      store.showToast('Cart cleared', 'info');
    } catch (err) {
      store.showToast(err.message || 'Could not clear cart', 'error');
    }
  }

  async function applyCouponCode(code) {
    const trimmed = (code || '').trim();
    if (!trimmed) return;
    couponBusy = true;
    couponError = '';
    try {
      const next = await api.applyCoupon(trimmed);
      store.setCart(next);
      couponInput = '';
      store.showToast(`Coupon ${trimmed.toUpperCase()} applied`, 'success');
    } catch (err) {
      couponError = err.message || 'Invalid coupon';
    } finally {
      couponBusy = false;
    }
  }

  async function removeCoupon() {
    couponBusy = true;
    couponError = '';
    try {
      const next = await api.removeCoupon();
      store.setCart(next);
      store.showToast('Coupon removed', 'info');
    } catch (err) {
      store.showToast(err.message || 'Could not remove coupon', 'error');
    } finally {
      couponBusy = false;
    }
  }
</script>

<div class="cart-surface">
  <div class="container cart-wrap">
    {#if !store.isAuthenticated}
      <div class="empty-centered">
        <h1>Sign in to view your shopping cart</h1>
        <button type="button" class="btn btn-primary btn-pill" onclick={() => store.openAuthModal('login')}>
          Sign In
        </button>
      </div>
    {:else if items.length === 0}
      <!-- Exact Stitch Empty Cart State -->
      <div class="empty-centered">
        <h1>Your shopping cart is empty! !</h1>
        <button type="button" class="btn btn-primary btn-pill" onclick={() => router.goProducts({ categoryId: 7267 })}>
          Continue Shopping
        </button>
      </div>
    {:else}
      <div class="cart-head">
        <h1>Shopping Cart ({store.cartCount})</h1>
        <button type="button" class="clear-link" onclick={clearAll}>Clear Bag</button>
      </div>

      <div class="cart-grid">
        <div class="items-col">
          {#each items as item (item.id)}
            <div class="card cart-item">
              <button
                type="button"
                class="item-thumb"
                onclick={() => router.navigate(`/product/${item.productId}`)}
              >
                <ProductImage src={item.imageUrl} alt={item.title} className="cart-img" />
              </button>

              <div class="item-info">
                <div class="item-top">
                  <div>
                    <span class="item-brand">{item.brandName}</span>
                    <a
                      href={`/product/${item.productId}`}
                      class="item-title"
                      onclick={(e) => {
                        e.preventDefault();
                        router.navigate(`/product/${item.productId}`);
                      }}
                    >
                      {item.title}
                    </a>
                  </div>
                  <div class="item-price tabular-nums">
                    <strong>{formatInr(item.lineTotal)}</strong>
                    {#if Number(item.unitMrp) * item.quantity > Number(item.lineTotal)}
                      <span class="mrp">{formatInr(Number(item.unitMrp) * item.quantity)}</span>
                    {/if}
                  </div>
                </div>

                <div class="item-meta">
                  <span>{item.colour || 'Default'}</span>
                  {#if item.sizeLabel}
                    <span>&middot; {item.sizeLabel}</span>
                  {/if}
                </div>

                {#if item.lensPackageName}
                  <div class="lens-note">
                    <strong>Lens:</strong> {item.lensPackageName}
                    {#if item.powerType}
                      <span>({POWER_TYPE_META[item.powerType]?.label || item.powerType})</span>
                    {/if}
                    &mdash; {Number(item.lensPrice) === 0 ? 'Included' : `+ ${formatInr(item.lensPrice)}`}
                  </div>
                {/if}

                <div class="item-foot">
                  <div class="qty-box">
                    <button
                      type="button"
                      disabled={busyId === item.id || item.quantity <= 1}
                      onclick={() => updateQty(item, item.quantity - 1)}
                    >
                      -
                    </button>
                    <span class="tabular-nums">{item.quantity}</span>
                    <button
                      type="button"
                      disabled={busyId === item.id || item.quantity >= 10}
                      onclick={() => updateQty(item, item.quantity + 1)}
                    >
                      +
                    </button>
                  </div>

                  <button
                    type="button"
                    class="remove-btn"
                    disabled={busyId === item.id}
                    onclick={() => removeItem(item.id)}
                  >
                    Remove
                  </button>
                </div>
              </div>
            </div>
          {/each}
        </div>

        <aside class="summary-col">
          <!-- Coupons -->
          <div class="bill-panel">
            <h2>Apply Coupon</h2>
            {#if cart.couponCode}
              <div class="applied-coupon">
                <div>
                  <strong>{cart.couponCode}</strong>
                  <span>Saved {formatInr(cart.couponDiscount)}</span>
                </div>
                <button type="button" class="remove-coupon" disabled={couponBusy} onclick={removeCoupon}>
                  Remove
                </button>
              </div>
            {:else}
              <form
                class="coupon-form"
                onsubmit={(e) => {
                  e.preventDefault();
                  applyCouponCode(couponInput);
                }}
              >
                <input class="input" type="text" placeholder="Enter coupon code" bind:value={couponInput} />
                <button type="submit" class="btn btn-primary" disabled={couponBusy || !couponInput.trim()}>
                  Apply
                </button>
              </form>
            {/if}

            {#if couponError}
              <p class="err-msg">{couponError}</p>
            {/if}

            {#if coupons.length > 0 && !cart.couponCode}
              <div class="coupon-list">
                {#each coupons as c}
                  <div class="coupon-row">
                    <div>
                      <strong>{c.code}</strong>
                      <p>{c.description}</p>
                    </div>
                    <button type="button" class="apply-chip" disabled={couponBusy} onclick={() => applyCouponCode(c.code)}>
                      Apply
                    </button>
                  </div>
                {/each}
              </div>
            {/if}
          </div>

          <!-- Bill Details -->
          <div class="bill-panel">
            <h2>Bill Details</h2>
            <div class="bill-rows tabular-nums">
              <div><span>Total MRP</span><span>{formatInr(cart.mrpTotal)}</span></div>
              <div><span>Item Subtotal</span><span>{formatInr(cart.subtotal)}</span></div>
              {#if Number(cart.couponDiscount) > 0}
                <div class="green-row"><span>Coupon Discount ({cart.couponCode})</span><span>- {formatInr(cart.couponDiscount)}</span></div>
              {/if}
              <div><span>Delivery Fee</span><span class="green-row">{Number(cart.deliveryFee) === 0 ? 'FREE' : formatInr(cart.deliveryFee)}</span></div>
              <hr />
              <div class="total-row"><strong>Total payable</strong><strong>{formatInr(cart.payableAmount)}</strong></div>
            </div>

            <button
              type="button"
              class="btn btn-primary btn-pill checkout-btn"
              onclick={() => router.navigate('/checkout')}
            >
              <span>Proceed to Checkout</span>
              <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
            </button>
          </div>
        </aside>
      </div>
    {/if}
  </div>
</div>

<style>
  .cart-surface {
    background: var(--lk-surface-low);
    min-height: calc(100vh - 220px);
    padding: 36px 0 64px;
  }
  .empty-centered {
    min-height: 55vh;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    gap: 24px;
  }
  .empty-centered h1 {
    font-size: 16px;
    font-weight: 400;
    color: var(--lk-on-surface);
  }

  .cart-head {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    margin-bottom: 20px;
  }
  .cart-head h1 {
    font-family: var(--font-display);
    font-size: 28px;
    font-weight: 600;
  }
  .clear-link {
    border: none;
    background: none;
    color: var(--lk-error);
    font-size: 12px;
    font-weight: 700;
    text-transform: uppercase;
  }

  .cart-grid {
    display: grid;
    grid-template-columns: 7fr 5fr;
    gap: 32px;
    align-items: start;
  }
  .items-col {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .cart-item {
    display: grid;
    grid-template-columns: 128px 1fr;
    gap: 16px;
    padding: 16px;
    background: var(--lk-surface);
  }
  .item-thumb {
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface-low);
    height: 100px;
    padding: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .item-thumb :global(.cart-img) {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
  }
  .item-info {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  .item-top {
    display: flex;
    justify-content: space-between;
    gap: 12px;
  }
  .item-brand {
    display: block;
    font-size: 11px;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.4px;
    color: var(--lk-on-surface-variant);
  }
  .item-title {
    font-size: 15px;
    font-weight: 600;
  }
  .item-price {
    text-align: right;
    white-space: nowrap;
  }
  .item-price strong {
    display: block;
    font-size: 15px;
  }
  .item-price .mrp {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
    text-decoration: line-through;
  }
  .item-meta {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
    display: flex;
    gap: 6px;
  }
  .lens-note {
    background: var(--lk-surface-low);
    border: 1px solid var(--lk-outline-variant);
    padding: 6px 10px;
    font-size: 12px;
  }
  .item-foot {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 6px;
  }
  .qty-box {
    display: inline-flex;
    align-items: center;
    border: 1px solid var(--lk-outline);
  }
  .qty-box button {
    border: none;
    background: var(--lk-surface-low);
    width: 28px;
    height: 28px;
  }
  .qty-box span {
    width: 32px;
    text-align: center;
    font-size: 13px;
    font-weight: 700;
  }
  .remove-btn {
    border: none;
    background: none;
    font-size: 12px;
    color: var(--lk-on-surface-variant);
    text-decoration: underline;
  }
  .remove-btn:hover {
    color: var(--lk-error);
  }

  .summary-col {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .bill-panel {
    background: var(--lk-surface);
    border: 1px solid var(--lk-outline-variant);
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
  }
  .bill-panel h2 {
    font-size: 18px;
    font-weight: 700;
    margin-bottom: 14px;
  }
  .coupon-form {
    display: flex;
    gap: 8px;
  }
  .applied-coupon {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border: 1px solid var(--lk-secondary);
    padding: 10px 12px;
  }
  .applied-coupon strong {
    display: block;
  }
  .applied-coupon span {
    font-size: 12px;
    color: var(--lk-secondary);
  }
  .remove-coupon {
    border: none;
    background: none;
    color: var(--lk-error);
    font-size: 12px;
    font-weight: 700;
  }
  .err-msg {
    color: var(--lk-error);
    font-size: 12px;
    margin-top: 8px;
  }
  .coupon-list {
    margin-top: 12px;
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .coupon-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
    padding: 8px 10px;
    background: var(--lk-surface-low);
    border: 1px dashed var(--lk-outline);
  }
  .coupon-row strong {
    font-size: 12px;
  }
  .coupon-row p {
    font-size: 11px;
    color: var(--lk-on-surface-variant);
  }
  .apply-chip {
    border: 1px solid var(--lk-primary);
    background: var(--lk-surface);
    padding: 4px 10px;
    font-size: 11px;
    font-weight: 700;
    text-transform: uppercase;
  }

  .bill-rows {
    display: flex;
    flex-direction: column;
    gap: 10px;
    font-size: 13px;
    margin-bottom: 16px;
  }
  .bill-rows > div {
    display: flex;
    justify-content: space-between;
  }
  .green-row {
    color: var(--lk-secondary);
    font-weight: 600;
  }
  .bill-rows hr {
    border: none;
    border-top: 1px solid var(--lk-outline-variant);
  }
  .total-row {
    font-size: 15px;
  }
  .checkout-btn {
    width: 100%;
  }

  @media (max-width: 900px) {
    .cart-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
