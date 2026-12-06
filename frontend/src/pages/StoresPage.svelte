<script>
  import { store } from '../lib/store.svelte.js';

  let pincode = $state('');
  let storeSearchResult = $state('');

  function findStores(e) {
    e.preventDefault();
    const q = pincode.trim() || 'your area';
    storeSearchResult = `Showing 14 Lenskart Experience Stores near ${q}. Walk in for a free 12-step robotic eye test!`;
  }
</script>

<div class="stores-page container">
  <!-- Store Locator Section -->
  <section class="split-sec">
    <div class="copy-col">
      <span class="badge badge-emerald self-start">2500 + Stores</span>
      <h1>Visit us in store</h1>
      <p class="lead">
        Explore, try on and find your perfect pair with expert help from certified optometrists.
      </p>

      <form class="pin-form" onsubmit={findStores}>
        <input
          class="input"
          type="text"
          placeholder="Enter city or pincode (e.g. 560001)"
          bind:value={pincode}
        />
        <button type="submit" class="btn btn-primary">Find Stores</button>
      </form>

      {#if storeSearchResult}
        <div class="store-msg">{storeSearchResult}</div>
      {/if}

      <div class="perks-row">
        <div>
          <span class="material-symbols-outlined" aria-hidden="true">visibility</span>
          <strong>Free Eye Test</strong>
          <span>Done by Professionals</span>
        </div>
        <div>
          <span class="material-symbols-outlined" aria-hidden="true">eyeglasses</span>
          <strong>Free Lens Swap</strong>
          <span>Any power or frame</span>
        </div>
        <div>
          <span class="material-symbols-outlined" aria-hidden="true">build</span>
          <strong>Repair &amp; Fixes</strong>
          <span>For all frames</span>
        </div>
      </div>
    </div>

    <div class="media-col">
      <div class="media-box">
        <img src="/stitch-assets/store_front_hero.jpg" alt="Lenskart Storefront" />
      </div>
    </div>
  </section>

  <hr class="sec-rule" />

  <!-- At Home Services Section -->
  <section class="split-sec">
    <div class="media-col order-media">
      <div class="media-box">
        <img src="/stitch-assets/home_eye_test.jpg" alt="At Home Eye Checkup" />
      </div>
    </div>

    <div class="copy-col">
      <span class="try-label">Try @ Home</span>
      <h2>At Home Services</h2>
      <p class="lead">
        Book a 12-step eye checkup with portable equipment and try 150+ frames from your couch.
      </p>

      <div class="perks-row bordered">
        <div>
          <span class="material-symbols-outlined" aria-hidden="true">fact_check</span>
          <strong>12 Steps Checkup</strong>
        </div>
        <div>
          <span class="material-symbols-outlined" aria-hidden="true">biotech</span>
          <strong>Latest Equipment</strong>
        </div>
        <div>
          <span class="material-symbols-outlined" aria-hidden="true">eyeglasses</span>
          <strong>150+ Frames</strong>
        </div>
      </div>

      <button
        type="button"
        class="btn btn-primary self-start"
        onclick={() => store.showToast('Home Eye-Test request noted! Our optometrist team will contact you.', 'success')}
      >
        Book Appointment
      </button>
    </div>
  </section>
</div>

<style>
  .stores-page {
    padding-top: var(--section-gap);
    padding-bottom: var(--section-gap);
    display: flex;
    flex-direction: column;
    gap: var(--section-gap);
  }
  .split-sec {
    display: grid;
    grid-template-columns: 5fr 7fr;
    gap: 48px;
    align-items: center;
  }
  .copy-col {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .self-start {
    align-self: flex-start;
  }
  .copy-col h1 {
    font-family: var(--font-display);
    font-size: 56px;
    font-weight: 700;
    line-height: 62px;
    letter-spacing: -0.5px;
  }
  .copy-col h2 {
    font-family: var(--font-display);
    font-size: 32px;
    font-weight: 600;
    line-height: 38px;
  }
  .lead {
    font-size: 16px;
    line-height: 24px;
    color: var(--lk-on-surface-variant);
    max-width: 44ch;
  }
  .try-label {
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    color: var(--lk-secondary);
  }
  .pin-form {
    display: flex;
    gap: 8px;
    padding-top: 8px;
  }
  .pin-form .btn {
    white-space: nowrap;
  }
  .store-msg {
    background: var(--lk-surface-low);
    border-left: 3px solid var(--lk-secondary);
    padding: 10px 14px;
    font-size: 13px;
  }
  .perks-row {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    padding-top: 16px;
    border-top: 1px solid var(--lk-outline-variant);
  }
  .perks-row.bordered {
    padding: 16px 0;
    border-bottom: 1px solid var(--lk-outline-variant);
  }
  .perks-row > div {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }
  .perks-row strong {
    font-size: 12px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 0.4px;
  }
  .perks-row span:last-child {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .media-box {
    aspect-ratio: 16 / 10;
    background: var(--lk-surface-low);
    border: 1px solid var(--lk-outline-variant);
    overflow: hidden;
  }
  .media-box img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .sec-rule {
    border: none;
    border-top: 1px solid var(--lk-outline-variant);
  }

  @media (max-width: 960px) {
    .split-sec {
      grid-template-columns: 1fr;
    }
    .copy-col h1 {
      font-size: 36px;
      line-height: 42px;
    }
    .order-media {
      order: 2;
    }
  }
</style>
