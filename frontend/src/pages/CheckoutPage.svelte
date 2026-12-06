<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { router } from '../lib/router.svelte.js';
  import { store } from '../lib/store.svelte.js';
  import { formatInr } from '../lib/format.js';

  let addresses = $state([]);
  let paymentMethods = $state(['COD', 'FAKE_PREPAID']);
  let selectedAddressId = $state(null);
  let selectedMethod = $state('COD');
  let loading = $state(true);
  let placing = $state(false);
  let showAddForm = $state(false);
  let errorMsg = $state('');

  // Simulated Prepaid Payment Modal
  let pendingOrder = $state(null);
  let verifying = $state(false);

  let addrForm = $state({
    label: 'HOME',
    name: '',
    phone: '',
    line1: '',
    line2: '',
    city: '',
    state: '',
    pincode: '',
    isDefault: true
  });

  const cart = $derived(store.cart);

  onMount(async () => {
    if (!store.isAuthenticated) {
      loading = false;
      return;
    }
    await loadData();
  });

  async function loadData() {
    loading = true;
    try {
      const [addrs, methods] = await Promise.all([
        api.listAddresses(),
        api.listPaymentMethods(),
        store.refreshCart()
      ]);
      addresses = addrs || [];
      paymentMethods = methods?.length ? methods : ['COD', 'FAKE_PREPAID'];
      const def = addresses.find((a) => a.isDefault) || addresses[0];
      selectedAddressId = def?.id ?? null;
      if (addresses.length === 0) showAddForm = true;
    } catch (err) {
      errorMsg = err.message || 'Failed to load checkout data';
    } finally {
      loading = false;
    }
  }

  async function saveNewAddress(e) {
    e.preventDefault();
    errorMsg = '';
    try {
      const created = await api.createAddress(addrForm);
      addresses = await api.listAddresses();
      selectedAddressId = created.id;
      showAddForm = false;
      addrForm = {
        label: 'HOME',
        name: '',
        phone: '',
        line1: '',
        line2: '',
        city: '',
        state: '',
        pincode: '',
        isDefault: false
      };
      store.showToast('Address saved', 'success');
    } catch (err) {
      errorMsg = err.message || 'Could not save address';
    }
  }

  async function submitOrder() {
    if (!selectedAddressId) {
      errorMsg = 'Please select or save a delivery address';
      return;
    }
    placing = true;
    errorMsg = '';
    try {
      const order = await api.placeOrder({
        addressId: selectedAddressId,
        paymentMethod: selectedMethod
      });
      await store.refreshCart();
      if (selectedMethod === 'FAKE_PREPAID') {
        pendingOrder = order;
      } else {
        store.showToast(`Order ${order.orderNumber} confirmed!`, 'success');
        router.navigate(`/orders/${order.id}`);
      }
    } catch (err) {
      errorMsg = err.message || 'Could not place order';
    } finally {
      placing = false;
    }
  }

  async function completeFakePayment(success) {
    if (!pendingOrder) return;
    verifying = true;
    try {
      const res = await api.verifyPayment(pendingOrder.id, success);
      const id = pendingOrder.id;
      pendingOrder = null;
      if (res.paymentStatus === 'PAID') {
        store.showToast(`Payment successful! Order ${res.orderNumber} confirmed.`, 'success');
      } else {
        store.showToast('Payment failed. You can retry from your order page.', 'error');
      }
      router.navigate(`/orders/${id}`);
    } catch (err) {
      store.showToast(err.message || 'Verification failed', 'error');
    } finally {
      verifying = false;
    }
  }
</script>

<div class="checkout-page container">
  <!-- 4-Step Stitch Stepper -->
  <nav aria-label="Checkout progress" class="stepper">
    <span>Login/Signup</span>
    <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
    <span class="current">Shipping Address</span>
    <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
    <span>Payment</span>
    <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
    <span>Summary</span>
  </nav>

  {#if !store.isAuthenticated}
    <div class="card center-box">
      <h1>Please sign in to continue checkout</h1>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => store.openAuthModal('login', loadData)}>
        Sign In
      </button>
    </div>
  {:else if loading}
    <div class="skeleton" style="height: 360px;"></div>
  {:else if !cart?.items?.length && !pendingOrder}
    <div class="card center-box">
      <h1>Your cart is empty</h1>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => router.goProducts({ categoryId: 7267 })}>
        Continue Shopping
      </button>
    </div>
  {:else}
    {#if errorMsg}
      <div class="err-banner" role="alert">{errorMsg}</div>
    {/if}

    <div class="checkout-grid">
      <!-- Left 7 Cols: Address & Payment -->
      <div class="left-col">
        <div class="head-line">
          <button type="button" class="back-btn" aria-label="Back to cart" onclick={() => router.navigate('/cart')}>
            <span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>
          </button>
          <h1>Save address</h1>
          {#if addresses.length > 0}
            <button type="button" class="toggle-addr" onclick={() => (showAddForm = !showAddForm)}>
              {showAddForm ? 'Cancel' : '+ New Address'}
            </button>
          {/if}
        </div>

        {#if addresses.length > 0}
          <div class="addr-list">
            {#each addresses as addr (addr.id)}
              <label class="addr-card" class:selected={selectedAddressId === addr.id}>
                <input
                  type="radio"
                  name="address"
                  checked={selectedAddressId === addr.id}
                  onchange={() => (selectedAddressId = addr.id)}
                />
                <div>
                  <div class="addr-title">
                    <span class="badge badge-muted">{addr.label}</span>
                    <strong>{addr.name}</strong>
                    <span class="tabular-nums">{addr.phone}</span>
                  </div>
                  <p>
                    {addr.line1}{addr.line2 ? `, ${addr.line2}` : ''}, {addr.city}, {addr.state} - {addr.pincode}
                  </p>
                </div>
              </label>
            {/each}
          </div>
        {/if}

        {#if showAddForm}
          <form class="addr-form" onsubmit={saveNewAddress}>
            <div class="grid-2">
              <input class="input input-rounded" placeholder="Full Name *" bind:value={addrForm.name} required />
              <div class="phone-wrap">
                <span>+91</span>
                <input type="tel" placeholder="Phone (10 digits) *" bind:value={addrForm.phone} required />
              </div>
            </div>
            <div class="grid-2">
              <input class="input input-rounded" placeholder="Address Line 1 *" bind:value={addrForm.line1} required />
              <input class="input input-rounded" placeholder="Address Line 2 (Optional)" bind:value={addrForm.line2} />
            </div>
            <div class="grid-3">
              <input class="input input-rounded" placeholder="City *" bind:value={addrForm.city} required />
              <input class="input input-rounded" placeholder="State *" bind:value={addrForm.state} required />
              <input class="input input-rounded" placeholder="Pincode *" maxlength="6" bind:value={addrForm.pincode} required />
            </div>

            <div class="save-as-block">
              <span>Save as*</span>
              <div class="chip-row">
                {#each [
                  { val: 'HOME', icon: 'home', label: 'Home' },
                  { val: 'WORK', icon: 'work', label: 'Work' },
                  { val: 'OTHER', icon: 'location_on', label: 'Other' }
                ] as ch}
                  <button
                    type="button"
                    class="save-chip"
                    class:active={addrForm.label === ch.val}
                    onclick={() => (addrForm.label = ch.val)}
                  >
                    <span class="material-symbols-outlined" aria-hidden="true">{ch.icon}</span>
                    <span>{ch.label}</span>
                  </button>
                {/each}
              </div>
            </div>

            <button type="submit" class="btn btn-primary self-start">Save Address</button>
          </form>
        {/if}

        <div class="pay-section">
          <h2>Payment Method</h2>
          <div class="pay-methods">
            {#each paymentMethods as m}
              <label class="pay-card" class:selected={selectedMethod === m}>
                <input
                  type="radio"
                  name="paymentMethod"
                  value={m}
                  checked={selectedMethod === m}
                  onchange={() => (selectedMethod = m)}
                />
                <div>
                  <strong>{m === 'COD' ? 'Cash on Delivery (COD)' : 'Online Prepaid (UPI / Card Mock)'}</strong>
                  <span>
                    {m === 'COD'
                      ? 'Pay in cash or UPI when your eyewear arrives'
                      : 'Instant simulated prepaid payment confirmation'}
                  </span>
                </div>
              </label>
            {/each}
          </div>
        </div>
      </div>

      <!-- Right 5 Cols: Bill Details -->
      <aside class="right-col">
        <h2>Bill Details</h2>

        <div class="bill-card tabular-nums">
          <div><span>Item Subtotal ({cart?.itemCount || 0} items)</span><span>{formatInr(cart?.subtotal)}</span></div>
          {#if Number(cart?.couponDiscount) > 0}
            <div class="green-txt"><span>Coupon ({cart.couponCode})</span><span>- {formatInr(cart.couponDiscount)}</span></div>
          {/if}
          <div><span>Delivery</span><span class="green-txt">FREE</span></div>
          <div class="total-line"><strong>Total payable</strong><strong>{formatInr(cart?.payableAmount)}</strong></div>
        </div>

        <label class="terms-row">
          <input type="checkbox" checked />
          <span>
            By continuing, I agree to the <a href="#terms" onclick={(e) => e.preventDefault()}>Terms of use</a> &amp; <a href="#privacy" onclick={(e) => e.preventDefault()}>Privacy Policy</a>
          </span>
        </label>

        <button
          type="button"
          class="btn btn-primary btn-pill proceed-btn"
          disabled={placing || !selectedAddressId}
          onclick={submitOrder}
        >
          <span>{placing ? 'Placing Order...' : selectedMethod === 'COD' ? 'Place COD Order' : 'Proceed to Pay'}</span>
          <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
        </button>
      </aside>
    </div>
  {/if}
</div>

<!-- Simulated Prepaid Payment Modal -->
{#if pendingOrder}
  <div class="pay-backdrop">
    <div class="pay-modal card">
      <span class="badge badge-dark">MOCK PAYMENT GATEWAY</span>
      <h2>Complete Payment for {pendingOrder.orderNumber}</h2>
      <p class="pay-amt tabular-nums">{formatInr(pendingOrder.payableAmount)}</p>
      <p class="pay-note">Simulate a prepaid payment outcome for this order:</p>
      <div class="pay-actions">
        <button
          type="button"
          class="btn btn-primary"
          disabled={verifying}
          onclick={() => completeFakePayment(true)}
        >
          {verifying ? 'Verifying...' : 'Simulate Payment Success'}
        </button>
        <button
          type="button"
          class="btn btn-danger-outline"
          disabled={verifying}
          onclick={() => completeFakePayment(false)}
        >
          Simulate Failure
        </button>
      </div>
    </div>
  </div>
{/if}

<style>
  .checkout-page {
    padding-top: 24px;
    padding-bottom: 48px;
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
  .stepper {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .stepper .material-symbols-outlined {
    font-size: 14px;
  }
  .stepper .current {
    font-weight: 700;
    color: var(--lk-on-surface);
  }
  .center-box {
    padding: 56px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 14px;
  }
  .err-banner {
    background: var(--lk-error-container);
    color: var(--lk-error);
    padding: 12px 16px;
    font-size: 13px;
    font-weight: 600;
  }

  .checkout-grid {
    display: grid;
    grid-template-columns: 7fr 5fr;
    gap: 48px;
    align-items: start;
  }
  .left-col {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  .head-line {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .head-line h1 {
    font-size: 20px;
    font-weight: 700;
  }
  .back-btn {
    border: none;
    background: none;
    padding: 4px;
    color: var(--lk-on-surface);
  }
  .toggle-addr {
    margin-left: auto;
    border: none;
    background: none;
    font-size: 12px;
    font-weight: 700;
    text-transform: uppercase;
    text-decoration: underline;
  }

  .addr-list,
  .pay-methods {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  .addr-card,
  .pay-card {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    border: 1px solid var(--lk-outline-variant);
    border-radius: 8px;
    padding: 14px;
    cursor: pointer;
  }
  .addr-card.selected,
  .pay-card.selected {
    border-color: var(--lk-primary);
    background: var(--lk-surface-low);
  }
  .addr-card input,
  .pay-card input {
    accent-color: var(--lk-secondary);
    margin-top: 3px;
  }
  .addr-title {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 4px;
  }
  .addr-card p,
  .pay-card span {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
    display: block;
  }
  .pay-card strong {
    display: block;
    margin-bottom: 2px;
  }

  .addr-form {
    display: flex;
    flex-direction: column;
    gap: 14px;
    padding: 16px;
    border: 1px solid var(--lk-outline-variant);
    border-radius: 8px;
  }
  .grid-2 {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }
  .grid-3 {
    display: grid;
    grid-template-columns: 1fr 1fr 1fr;
    gap: 12px;
  }
  .phone-wrap {
    display: flex;
    align-items: center;
    border: 1px solid var(--lk-outline-variant);
    border-radius: 8px;
    padding: 0 12px;
  }
  .phone-wrap span {
    padding-right: 8px;
    font-size: 14px;
  }
  .phone-wrap input {
    border: none;
    outline: none;
    padding: 10px 0;
    width: 100%;
  }
  .save-as-block {
    display: flex;
    flex-direction: column;
    gap: 8px;
    font-size: 12px;
    font-weight: 600;
  }
  .chip-row {
    display: flex;
    gap: 8px;
  }
  .save-chip {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 8px 16px;
    border-radius: 9999px;
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface);
    color: var(--lk-on-surface-variant);
    font-size: 12px;
    font-weight: 600;
  }
  .save-chip.active {
    border-color: var(--lk-primary);
    color: var(--lk-on-surface);
  }
  .save-chip .material-symbols-outlined {
    font-size: 16px;
  }
  .self-start {
    align-self: flex-start;
  }

  .pay-section h2,
  .right-col h2 {
    font-size: 20px;
    font-weight: 700;
    margin-bottom: 12px;
  }
  .right-col {
    display: flex;
    flex-direction: column;
    gap: 16px;
    max-width: 440px;
  }
  .bill-card {
    background: var(--lk-surface);
    border: 1px solid var(--lk-outline-variant);
    border-radius: 8px;
    padding: 16px;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
    display: flex;
    flex-direction: column;
    gap: 10px;
    font-size: 13px;
  }
  .bill-card > div {
    display: flex;
    justify-content: space-between;
  }
  .green-txt {
    color: var(--lk-secondary);
    font-weight: 600;
  }
  .total-line {
    font-size: 14px;
    padding-top: 6px;
    border-top: 1px solid var(--lk-outline-variant);
  }
  .terms-row {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .terms-row input {
    accent-color: var(--lk-secondary);
    margin-top: 2px;
  }
  .terms-row a {
    color: var(--lk-secondary);
    font-weight: 600;
  }
  .proceed-btn {
    width: 100%;
  }

  .pay-backdrop {
    position: fixed;
    inset: 0;
    z-index: 950;
    background: rgba(17, 17, 17, 0.65);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 16px;
  }
  .pay-modal {
    width: 100%;
    max-width: 420px;
    padding: 28px;
    text-align: center;
  }
  .pay-modal h2 {
    font-family: var(--font-display);
    font-size: 22px;
    margin: 12px 0 6px;
  }
  .pay-amt {
    font-size: 28px;
    font-weight: 700;
    margin-bottom: 10px;
  }
  .pay-note {
    font-size: 13px;
    color: var(--lk-on-surface-variant);
    margin-bottom: 18px;
  }
  .pay-actions {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  @media (max-width: 900px) {
    .checkout-grid,
    .grid-2,
    .grid-3 {
      grid-template-columns: 1fr;
    }
    .right-col {
      max-width: none;
    }
  }
</style>
