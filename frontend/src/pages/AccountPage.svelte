<script>
  import { api } from '../lib/api.js';
  import { store } from '../lib/store.svelte.js';
  import { router } from '../lib/router.svelte.js';

  let addresses = $state([]);
  let loading = $state(true);
  let editingId = $state(null);
  let formOpen = $state(false);

  let form = $state({
    label: 'HOME',
    name: '',
    phone: '',
    line1: '',
    line2: '',
    city: '',
    state: '',
    pincode: '',
    isDefault: false
  });

  async function loadAddresses() {
    if (!store.isAuthenticated) {
      loading = false;
      return;
    }
    loading = true;
    try {
      addresses = await api.listAddresses();
    } catch {
      addresses = [];
    } finally {
      loading = false;
    }
  }

  $effect(() => {
    if (store.authReady) {
      loadAddresses();
    }
  });

  function startNew() {
    editingId = null;
    form = {
      label: 'HOME',
      name: store.user?.name || '',
      phone: store.user?.phone || '',
      line1: '',
      line2: '',
      city: '',
      state: '',
      pincode: '',
      isDefault: addresses.length === 0
    };
    formOpen = true;
  }

  function startEdit(addr) {
    editingId = addr.id;
    form = { ...addr };
    formOpen = true;
  }

  async function saveAddress(e) {
    e.preventDefault();
    try {
      if (editingId) {
        await api.updateAddress(editingId, form);
        store.showToast('Address updated', 'success');
      } else {
        await api.createAddress(form);
        store.showToast('Address added', 'success');
      }
      formOpen = false;
      await loadAddresses();
    } catch (err) {
      store.showToast(err.message || 'Could not save address', 'error');
    }
  }

  async function removeAddress(id) {
    try {
      await api.deleteAddress(id);
      store.showToast('Address deleted', 'info');
      await loadAddresses();
    } catch (err) {
      store.showToast(err.message || 'Could not delete address', 'error');
    }
  }
</script>

<div class="account-page container">
  {#if !store.isAuthenticated}
    <div class="card center-box">
      <h1>Sign in to manage your Lenskart account</h1>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => store.openAuthModal('login', loadAddresses)}>
        Sign In
      </button>
    </div>
  {:else}
    <div class="account-grid">
      <section class="card profile-card">
        <div class="avatar-lg">{store.user.name.slice(0, 1).toUpperCase()}</div>
        <h1>{store.user.name}</h1>
        {#if store.user.email}<p>{store.user.email}</p>{/if}
        {#if store.user.phone}<p class="tabular-nums">{store.user.phone}</p>{/if}
        <div class="profile-links">
          <button type="button" class="btn btn-outline" onclick={() => router.navigate('/orders')}>My Orders</button>
          <button type="button" class="btn btn-outline" onclick={() => router.navigate('/wishlist')}>My Wishlist</button>
          <button type="button" class="btn btn-danger-outline" onclick={() => { store.logout(); router.navigate('/'); }}>Logout</button>
        </div>
      </section>

      <section class="card addr-section">
        <div class="sec-head">
          <h2>Address Book</h2>
          <button type="button" class="btn btn-primary" onclick={startNew}>+ Add Address</button>
        </div>

        {#if formOpen}
          <form class="addr-form" onsubmit={saveAddress}>
            <h3>{editingId ? 'Edit Address' : 'New Address'}</h3>
            <div class="grid-2">
              <input class="input" placeholder="Full Name *" bind:value={form.name} required />
              <input class="input" placeholder="Phone *" bind:value={form.phone} required />
            </div>
            <input class="input" placeholder="Address Line 1 *" bind:value={form.line1} required />
            <input class="input" placeholder="Address Line 2 (Optional)" bind:value={form.line2} />
            <div class="grid-3">
              <input class="input" placeholder="City *" bind:value={form.city} required />
              <input class="input" placeholder="State *" bind:value={form.state} required />
              <input class="input" placeholder="Pincode *" maxlength="6" bind:value={form.pincode} required />
            </div>
            <div class="form-row">
              <select class="input label-sel" bind:value={form.label}>
                <option value="HOME">HOME</option>
                <option value="WORK">WORK</option>
                <option value="OTHER">OTHER</option>
              </select>
              <label class="default-chk">
                <input type="checkbox" bind:checked={form.isDefault} />
                <span>Set as default</span>
              </label>
              <div class="btns">
                <button type="button" class="btn btn-ghost" onclick={() => (formOpen = false)}>Cancel</button>
                <button type="submit" class="btn btn-primary">Save</button>
              </div>
            </div>
          </form>
        {/if}

        {#if loading}
          <div class="skeleton" style="height: 120px;"></div>
        {:else if addresses.length === 0}
          <p class="muted">No saved addresses yet.</p>
        {:else}
          <div class="addr-cards">
            {#each addresses as addr (addr.id)}
              <div class="addr-item">
                <div>
                  <div class="badges">
                    <span class="badge badge-muted">{addr.label}</span>
                    {#if addr.isDefault}
                      <span class="badge badge-emerald">Default</span>
                    {/if}
                  </div>
                  <strong>{addr.name} &bull; {addr.phone}</strong>
                  <p>
                    {addr.line1}{addr.line2 ? `, ${addr.line2}` : ''}, {addr.city}, {addr.state} - {addr.pincode}
                  </p>
                </div>
                <div class="item-btns">
                  <button type="button" class="btn btn-outline" onclick={() => startEdit(addr)}>Edit</button>
                  <button type="button" class="btn btn-danger-outline" onclick={() => removeAddress(addr.id)}>Delete</button>
                </div>
              </div>
            {/each}
          </div>
        {/if}
      </section>
    </div>
  {/if}
</div>

<style>
  .account-page {
    padding-top: 24px;
    padding-bottom: 48px;
  }
  .center-box {
    padding: 56px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 14px;
  }
  .account-grid {
    display: grid;
    grid-template-columns: 300px 1fr;
    gap: 24px;
    align-items: start;
  }
  .profile-card {
    padding: 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
  }
  .avatar-lg {
    width: 60px;
    height: 60px;
    border-radius: 9999px;
    background: var(--lk-primary);
    color: var(--lk-on-primary);
    font-family: var(--font-display);
    font-size: 26px;
    font-weight: 700;
    display: grid;
    place-items: center;
    margin-bottom: 6px;
  }
  .profile-card h1 {
    font-family: var(--font-display);
    font-size: 22px;
  }
  .profile-card p {
    font-size: 13px;
    color: var(--lk-on-surface-variant);
  }
  .profile-links {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-top: 14px;
  }
  .addr-section {
    padding: 24px;
  }
  .sec-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }
  .sec-head h2 {
    font-family: var(--font-display);
    font-size: 24px;
    font-weight: 600;
  }
  .addr-form {
    background: var(--lk-surface-low);
    border: 1px solid var(--lk-outline-variant);
    padding: 16px;
    margin-bottom: 18px;
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  .grid-2 {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }
  .grid-3 {
    display: grid;
    grid-template-columns: 1fr 1fr 1fr;
    gap: 10px;
  }
  .form-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 10px;
  }
  .label-sel {
    max-width: 120px;
  }
  .default-chk {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
  }
  .btns {
    display: flex;
    gap: 8px;
  }
  .addr-cards {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .addr-item {
    border: 1px solid var(--lk-outline-variant);
    padding: 16px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 14px;
  }
  .badges {
    display: flex;
    gap: 6px;
    margin-bottom: 6px;
  }
  .addr-item strong {
    display: block;
    margin-bottom: 3px;
  }
  .addr-item p {
    font-size: 13px;
    color: var(--lk-on-surface-variant);
  }
  .item-btns {
    display: flex;
    gap: 8px;
  }
  .muted {
    color: var(--lk-on-surface-variant);
  }
  @media (max-width: 820px) {
    .account-grid,
    .grid-2,
    .grid-3 {
      grid-template-columns: 1fr;
    }
    .addr-item {
      flex-direction: column;
      align-items: flex-start;
    }
  }
</style>
