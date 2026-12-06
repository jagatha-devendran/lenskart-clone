<script>
  import { api } from '../lib/api.js';
  import { store } from '../lib/store.svelte.js';

  let mode = $state('login');
  let identifier = $state('');
  let firstName = $state('');
  let lastName = $state('');
  let email = $state('');
  let phone = $state('');
  let password = $state('');
  let loading = $state(false);
  let errorMsg = $state('');

  $effect(() => {
    if (store.authModal.open) {
      mode = store.authModal.mode || 'login';
      errorMsg = '';
    }
  });

  async function handleSubmit(e) {
    e.preventDefault();
    errorMsg = '';
    loading = true;
    try {
      if (mode === 'login') {
        const res = await api.login({ identifier, password });
        await store.handleAuthSuccess(res);
        store.showToast(`Welcome back, ${res.user.name}!`, 'success');
      } else {
        const fullName = [firstName.trim(), lastName.trim()].filter(Boolean).join(' ');
        const res = await api.signup({ name: fullName, email, phone, password });
        await store.handleAuthSuccess(res);
        store.showToast(`Welcome to Lenskart, ${res.user.name}!`, 'success');
      }
    } catch (err) {
      errorMsg = err.message || 'Authentication failed';
    } finally {
      loading = false;
    }
  }
</script>

{#if store.authModal.open}
  <!-- svelte-ignore a11y_click_events_have_key_events -->
  <!-- svelte-ignore a11y_no_static_element_interactions -->
  <div class="modal-backdrop" onclick={() => store.closeAuthModal()}>
    <div class="modal-box" role="dialog" aria-modal="true" aria-labelledby="auth-dialog-title" tabindex="-1" onclick={(e) => e.stopPropagation()}>
      {#if mode === 'login'}
        <div class="banner-wrap">
          <img src="/stitch-assets/auth_couple_banner.jpg" alt="Smiling couple wearing eyeglasses" />
          <button type="button" class="close-circle" aria-label="Close dialog" onclick={() => store.closeAuthModal()}>
            <span class="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <form class="form-body" onsubmit={handleSubmit}>
          <h2 id="auth-dialog-title">Sign In</h2>

          {#if errorMsg}
            <div class="error-text" role="alert">{errorMsg}</div>
          {/if}

          <input
            class="input"
            type="text"
            placeholder="Mobile / Email"
            bind:value={identifier}
            required
          />
          <input
            class="input"
            type="password"
            placeholder="Password"
            bind:value={password}
            required
          />

          <p class="legal-note">
            By signing in, you agree to the <a href="#terms" onclick={(e) => e.preventDefault()}>Terms of Service</a> &amp; <a href="#privacy" onclick={(e) => e.preventDefault()}>Privacy Policy</a>
          </p>

          <label class="whatsapp-row">
            <input type="checkbox" checked />
            <span>Get updates on WhatsApp</span>
            <span class="material-symbols-outlined wa-icon" aria-hidden="true">chat</span>
          </label>

          <button type="submit" class="btn btn-primary submit-btn" disabled={loading}>
            {loading ? 'Please wait...' : 'Sign In'}
          </button>

          <div class="switch-row">
            <span>New member?</span>
            <button
              type="button"
              class="switch-link"
              onclick={() => {
                mode = 'signup';
                errorMsg = '';
              }}
            >
              <span>Create an Account</span>
              <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
            </button>
          </div>
        </form>
      {:else}
        <div class="signup-head">
          <h2 id="auth-dialog-title">Create an Account</h2>
          <button type="button" class="close-plain" aria-label="Close dialog" onclick={() => store.closeAuthModal()}>
            <span class="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        <form class="form-body" onsubmit={handleSubmit}>
          {#if errorMsg}
            <div class="error-text" role="alert">{errorMsg}</div>
          {/if}

          <input class="input" type="text" placeholder="First Name*" bind:value={firstName} required />
          <input class="input" type="text" placeholder="Last Name" bind:value={lastName} />
          <div class="phone-group">
            <span>+91</span>
            <input type="tel" placeholder="Mobile*" bind:value={phone} />
          </div>
          <input class="input" type="email" placeholder="Email*" bind:value={email} />
          <input class="input" type="password" placeholder="Password*" bind:value={password} required />

          <button type="submit" class="btn btn-primary submit-btn" disabled={loading}>
            {loading ? 'Creating...' : 'Create an Account'}
          </button>

          <p class="switch-center">
            Have an account?
            <button
              type="button"
              class="inline-link"
              onclick={() => {
                mode = 'login';
                errorMsg = '';
              }}
            >
              Sign In
            </button>
          </p>
        </form>
      {/if}
    </div>
  </div>
{/if}

<style>
  .modal-backdrop {
    position: fixed;
    inset: 0;
    z-index: 900;
    background: rgba(17, 17, 17, 0.6);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 16px;
  }
  .modal-box {
    width: 100%;
    max-width: 448px;
    background: var(--lk-surface);
    color: var(--lk-on-surface);
    border: 1px solid var(--lk-outline-variant);
    box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  }
  .banner-wrap {
    position: relative;
    height: 176px;
    width: 100%;
    overflow: hidden;
  }
  .banner-wrap img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .close-circle {
    position: absolute;
    top: 12px;
    right: 12px;
    border: none;
    border-radius: 9999px;
    background: rgba(17, 17, 17, 0.65);
    color: var(--lk-on-primary);
    padding: 6px;
    display: grid;
    place-items: center;
  }
  .signup-head {
    padding: 24px 24px 0;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .signup-head h2,
  .form-body h2 {
    font-size: 20px;
    font-weight: 700;
    line-height: 26px;
    color: var(--lk-on-surface);
  }
  .close-plain {
    border: none;
    background: none;
    color: var(--lk-on-surface-variant);
    padding: 4px;
  }
  .form-body {
    padding: 24px;
    display: flex;
    flex-direction: column;
    gap: 14px;
  }
  .error-text {
    color: var(--lk-error);
    font-size: 12px;
    font-weight: 600;
  }
  .legal-note {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .legal-note a {
    text-decoration: underline;
    color: var(--lk-on-surface);
  }
  .whatsapp-row {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    cursor: pointer;
  }
  .whatsapp-row input {
    accent-color: var(--lk-primary);
  }
  .wa-icon {
    font-size: 16px;
    color: var(--lk-secondary);
  }
  .phone-group {
    display: flex;
    border: 1px solid var(--lk-outline);
  }
  .phone-group span {
    padding: 10px 12px;
    background: var(--lk-surface-low);
    border-right: 1px solid var(--lk-outline);
    font-size: 14px;
  }
  .phone-group input {
    flex: 1;
    border: none;
    padding: 10px 12px;
    outline: none;
  }
  .submit-btn {
    width: 100%;
  }
  .switch-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 4px;
    font-size: 14px;
    color: var(--lk-on-surface-variant);
  }
  .switch-link {
    border: none;
    border-bottom: 1px solid var(--lk-primary);
    background: none;
    padding-bottom: 2px;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    font-weight: 700;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    color: var(--lk-on-surface);
  }
  .switch-center {
    text-align: center;
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .inline-link {
    border: none;
    background: none;
    text-decoration: underline;
    font-weight: 600;
    color: var(--lk-on-surface);
    margin-left: 4px;
  }
</style>
