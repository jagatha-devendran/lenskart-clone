<script>
  import { api } from '../lib/api.js';
  import { router } from '../lib/router.svelte.js';
  import { store } from '../lib/store.svelte.js';
  import { formatInr, formatDate } from '../lib/format.js';
  import ProductImage from '../components/ProductImage.svelte';

  let { orderId = null } = $props();

  let orders = $state([]);
  let detail = $state(null);
  let loading = $state(true);
  let busy = $state(false);
  let page = $state(0);
  let totalPages = $state(0);

  async function loadOrders() {
    if (!store.isAuthenticated) {
      loading = false;
      return;
    }
    loading = true;
    try {
      if (orderId) {
        detail = await api.getOrder(orderId);
      } else {
        detail = null;
        const res = await api.listOrders(page, 10);
        orders = res?.content || [];
        totalPages = res?.totalPages || 0;
      }
    } catch (err) {
      store.showToast(err.message || 'Failed to load orders', 'error');
    } finally {
      loading = false;
    }
  }

  $effect(() => {
    orderId;
    page;
    if (store.authReady) {
      loadOrders();
    }
  });

  async function handleCancel(id) {
    busy = true;
    try {
      const updated = await api.cancelOrder(id);
      if (detail?.id === id) detail = updated;
      orders = orders.map((o) => (o.id === id ? updated : o));
      store.showToast('Order cancelled & stock restored', 'info');
    } catch (err) {
      store.showToast(err.message || 'Could not cancel order', 'error');
    } finally {
      busy = false;
    }
  }

  async function handleVerifyPayment(id, success) {
    busy = true;
    try {
      await api.verifyPayment(id, success);
      await loadOrders();
      store.showToast(success ? 'Payment verified & order confirmed!' : 'Payment marked failed', success ? 'success' : 'error');
    } catch (err) {
      store.showToast(err.message || 'Payment verification failed', 'error');
    } finally {
      busy = false;
    }
  }
</script>

<div class="orders-page container">
  {#if !store.isAuthenticated}
    <div class="card center-box">
      <h1>Sign in to view your orders</h1>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => store.openAuthModal('login', loadOrders)}>
        Sign In
      </button>
    </div>
  {:else if loading}
    <div class="skeleton" style="height: 300px;"></div>
  {:else if orderId && detail}
    <button type="button" class="back-link" onclick={() => router.navigate('/orders')}>
      &larr; Back to All Orders
    </button>

    <div class="card detail-card">
      <div class="detail-head">
        <div>
          <span class="eyebrow">ORDER SUMMARY</span>
          <h1 class="font-mono">{detail.orderNumber}</h1>
          <p class="date">Placed on {formatDate(detail.placedAt)}</p>
        </div>
        <div class="badges">
          <span class="badge badge-dark">{detail.status}</span>
          <span class="badge badge-emerald">{detail.paymentMethod} &bull; {detail.paymentStatus}</span>
        </div>
      </div>

      <div class="detail-items">
        {#each detail.items as item}
          <div class="d-item">
            <div class="d-img">
              <ProductImage src={item.imageUrl} alt={item.title} className="order-thumb" />
            </div>
            <div class="d-info">
              <strong>{item.brandName}</strong>
              <p>{item.title}</p>
              {#if item.lensPackageName}
                <small>Lens: {item.lensPackageName}</small>
              {/if}
              <small>Qty: {item.quantity}</small>
            </div>
            <div class="d-price tabular-nums">{formatInr(item.lineTotal)}</div>
          </div>
        {/each}
      </div>

      <div class="detail-bottom">
        <div class="ship-box">
          <h2>Shipping Address</h2>
          <p><strong>{detail.shippingAddress?.name}</strong> ({detail.shippingAddress?.phone})</p>
          <p>
            {detail.shippingAddress?.line1}
            {detail.shippingAddress?.line2 ? `, ${detail.shippingAddress.line2}` : ''}
          </p>
          <p>{detail.shippingAddress?.city}, {detail.shippingAddress?.state} - {detail.shippingAddress?.pincode}</p>
        </div>

        <div class="bill-box tabular-nums">
          <div><span>Subtotal</span><span>{formatInr(detail.subtotal)}</span></div>
          {#if Number(detail.couponDiscount) > 0}
            <div><span>Coupon ({detail.couponCode})</span><span>- {formatInr(detail.couponDiscount)}</span></div>
          {/if}
          <div><span>Delivery</span><span>{Number(detail.deliveryFee) === 0 ? 'FREE' : formatInr(detail.deliveryFee)}</span></div>
          <div class="grand"><strong>Total</strong><strong>{formatInr(detail.payableAmount)}</strong></div>
        </div>
      </div>

      <div class="detail-actions">
        {#if detail.status !== 'CANCELLED' && detail.paymentMethod === 'FAKE_PREPAID' && detail.paymentStatus !== 'PAID'}
          <button
            type="button"
            class="btn btn-primary"
            disabled={busy}
            onclick={() => handleVerifyPayment(detail.id, true)}
          >
            Complete Mock Prepaid Payment
          </button>
        {/if}
        {#if detail.status !== 'CANCELLED'}
          <button
            type="button"
            class="btn btn-danger-outline"
            disabled={busy}
            onclick={() => handleCancel(detail.id)}
          >
            Cancel Order
          </button>
        {/if}
      </div>
    </div>
  {:else}
    <h1 class="page-title">My Orders</h1>

    {#if orders.length === 0}
      <div class="card center-box">
        <h2>You haven&apos;t placed any orders yet</h2>
        <button type="button" class="btn btn-primary btn-pill" onclick={() => router.goProducts({ categoryId: 7267 })}>
          Continue Shopping
        </button>
      </div>
    {:else}
      <div class="orders-list">
        {#each orders as ord (ord.id)}
          <div class="card order-row">
            <div class="order-top">
              <div>
                <strong class="font-mono">{ord.orderNumber}</strong>
                <span class="date">&middot; {formatDate(ord.placedAt)}</span>
              </div>
              <div class="badges">
                <span class="badge badge-dark">{ord.status}</span>
                <span class="badge badge-emerald">{ord.paymentMethod} ({ord.paymentStatus})</span>
              </div>
            </div>

            <div class="order-mid">
              <div class="order-items-preview">
                {#each ord.items.slice(0, 3) as item}
                  <span>{item.title} &times; {item.quantity}</span>
                {/each}
                {#if ord.items.length > 3}
                  <span>+{ord.items.length - 3} more</span>
                {/if}
              </div>
              <div class="order-total tabular-nums">
                <strong>{formatInr(ord.payableAmount)}</strong>
                <button
                  type="button"
                  class="btn btn-outline"
                  onclick={() => router.navigate(`/orders/${ord.id}`)}
                >
                  View Details
                </button>
              </div>
            </div>
          </div>
        {/each}
      </div>

      {#if totalPages > 1}
        <div class="pagination">
          <button type="button" class="btn btn-outline" disabled={page <= 0} onclick={() => page--}>
            Previous
          </button>
          <span class="tabular-nums">Page {page + 1} of {totalPages}</span>
          <button type="button" class="btn btn-outline" disabled={page + 1 >= totalPages} onclick={() => page++}>
            Next
          </button>
        </div>
      {/if}
    {/if}
  {/if}
</div>

<style>
  .orders-page {
    padding-top: 24px;
    padding-bottom: 48px;
  }
  .page-title {
    font-family: var(--font-display);
    font-size: 32px;
    font-weight: 600;
    margin-bottom: 20px;
  }
  .center-box {
    padding: 56px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 14px;
  }
  .back-link {
    border: none;
    background: none;
    font-size: 13px;
    font-weight: 700;
    text-transform: uppercase;
    margin-bottom: 14px;
  }
  .detail-card {
    padding: 24px;
  }
  .detail-head {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 12px;
    padding-bottom: 16px;
    border-bottom: 1px solid var(--lk-outline-variant);
    margin-bottom: 20px;
  }
  .eyebrow {
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 0.5px;
    color: var(--lk-secondary);
  }
  .detail-head h1 {
    font-size: 22px;
    margin: 4px 0;
  }
  .date {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .badges {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  }
  .detail-items {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-bottom: 20px;
  }
  .d-item {
    display: grid;
    grid-template-columns: 88px 1fr auto;
    gap: 14px;
    align-items: center;
    padding: 12px;
    border: 1px solid var(--lk-outline-variant);
  }
  .d-img {
    height: 64px;
    background: var(--lk-surface-low);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 4px;
  }
  .d-img :global(.order-thumb) {
    max-width: 100%;
    max-height: 100%;
    object-fit: contain;
  }
  .d-info strong {
    font-size: 11px;
    text-transform: uppercase;
    color: var(--lk-on-surface-variant);
  }
  .d-info p {
    font-weight: 600;
  }
  .d-info small {
    display: block;
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .d-price {
    font-weight: 700;
  }
  .detail-bottom {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 24px;
    padding-top: 16px;
    border-top: 1px solid var(--lk-outline-variant);
  }
  .ship-box h2 {
    font-size: 14px;
    font-weight: 700;
    margin-bottom: 6px;
  }
  .ship-box p {
    font-size: 13px;
    color: var(--lk-on-surface-variant);
  }
  .bill-box {
    display: flex;
    flex-direction: column;
    gap: 8px;
    font-size: 13px;
  }
  .bill-box > div {
    display: flex;
    justify-content: space-between;
  }
  .bill-box .grand {
    font-size: 15px;
    padding-top: 8px;
    border-top: 1px solid var(--lk-outline-variant);
  }
  .detail-actions {
    display: flex;
    gap: 12px;
    justify-content: flex-end;
    margin-top: 20px;
  }

  .orders-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .order-row {
    padding: 18px;
  }
  .order-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--lk-outline-variant);
    margin-bottom: 12px;
  }
  .order-mid {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
  }
  .order-items-preview {
    display: flex;
    flex-direction: column;
    gap: 4px;
    font-size: 13px;
  }
  .order-total {
    display: flex;
    align-items: center;
    gap: 14px;
  }
  .order-total strong {
    font-size: 16px;
  }
  .pagination {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 14px;
    margin-top: 20px;
  }

  @media (max-width: 720px) {
    .detail-bottom,
    .order-mid {
      grid-template-columns: 1fr;
      flex-direction: column;
      align-items: flex-start;
    }
  }
</style>
