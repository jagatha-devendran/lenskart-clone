<script>
  import { router } from '../lib/router.svelte.js';
</script>

<footer class="lk-footer">
  <div class="container footer-inner">
    <div class="footer-cols">
      <div>
        <h3>Shop</h3>
        <ul>
          <li><button type="button" onclick={() => router.goProducts({ categoryId: 7267 })}>Eyeglasses</button></li>
          <li><button type="button" onclick={() => router.goProducts({ categoryId: 4062 })}>Sunglasses</button></li>
          <li><button type="button" onclick={() => router.goProducts({ categoryId: 3361 })}>Contact Lenses</button></li>
          <li><button type="button" onclick={() => router.goProducts({ categoryId: 7267, frameType: 'rimless' })}>Special Powers</button></li>
          <li><button type="button" onclick={() => router.navigate('/stores')}>Store Locator</button></li>
          <li><button type="button" onclick={() => router.navigate('/stores')}>Try @ Home</button></li>
          <li><button type="button" onclick={() => router.navigate('/cart')}>Lenskart Coupons</button></li>
        </ul>
      </div>

      <div>
        <h3>International</h3>
        <ul>
          <li><button type="button" onclick={() => router.goProducts({ categoryId: 7267 })}>Singapore</button></li>
          <li><button type="button" onclick={() => router.goProducts({ categoryId: 4062 })}>UAE</button></li>
        </ul>
      </div>

      <div>
        <h3>Help</h3>
        <ul>
          <li><button type="button" onclick={() => router.navigate('/orders')}>Track Your Order</button></li>
          <li><button type="button" onclick={() => router.navigate('/wishlist')}>Saved Wishlist</button></li>
          <li><button type="button" onclick={() => router.navigate('/account')}>Address Book</button></li>
          <li><button type="button" onclick={() => router.navigate('/cart')}>Shopping Cart</button></li>
          <li><button type="button" onclick={() => router.navigate('/stores')}>Buying Guide</button></li>
        </ul>
      </div>

      <div>
        <h3>Company</h3>
        <ul>
          <li><button type="button" onclick={() => router.goProducts({ brand: 'John Jacobs' })}>John Jacobs</button></li>
          <li><button type="button" onclick={() => router.goProducts({ brand: 'Vincent Chase' })}>Vincent Chase</button></li>
          <li><button type="button" onclick={() => router.goProducts({ brand: 'Lenskart Air' })}>Lenskart Air</button></li>
          <li><button type="button" onclick={() => router.goProducts({ brand: 'OWNDAYS' })}>OWNDAYS</button></li>
        </ul>
      </div>

      <div>
        <h3>Legal</h3>
        <ul>
          <li><span>Terms &amp; Conditions</span></li>
          <li><span>Privacy Policy</span></li>
          <li><span>Disclaimer</span></li>
          <li><span>Cookie Settings</span></li>
        </ul>
      </div>
    </div>

    <hr class="footer-rule" />

    <div class="footer-bottom">
      <div class="brand-sig">
        <span>Do More.</span>
        <span class="italic">Be More.</span>
      </div>

      <div class="app-social">
        <div class="app-row">
          <span class="dl-label">Download the app</span>
          <a href="#play" onclick={(e) => e.preventDefault()} class="app-pill">Google Play</a>
          <a href="#appstore" onclick={(e) => e.preventDefault()} class="app-pill">App Store</a>
        </div>
        <div class="social-row">
          <a href="#instagram" aria-label="Instagram" onclick={(e) => e.preventDefault()}>
            <span class="material-symbols-outlined" aria-hidden="true">photo_camera</span>
          </a>
          <a href="#youtube" aria-label="YouTube" onclick={(e) => e.preventDefault()}>
            <span class="material-symbols-outlined" aria-hidden="true">play_circle</span>
          </a>
          <a href="#social" aria-label="Social" onclick={(e) => e.preventDefault()}>
            <span class="material-symbols-outlined" aria-hidden="true">public</span>
          </a>
        </div>
      </div>
    </div>
  </div>
</footer>

<style>
  .lk-footer {
    background: #000000;
    color: #cccccc;
    margin-top: var(--section-gap);
  }
  .footer-inner {
    padding-top: clamp(40px, 4.63vw, 80px);
    padding-bottom: clamp(40px, 4.63vw, 80px);
    display: flex;
    flex-direction: column;
    gap: clamp(48px, 5.1vw, 80px);
  }
  .footer-cols {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-start;
    gap: clamp(40px, 7vw, 120px);
  }
  .footer-cols h3 {
    font-size: 16px;
    font-weight: 600;
    line-height: 22px;
    letter-spacing: -0.32px;
    text-transform: uppercase;
    color: #cccccc;
    margin-bottom: 24px;
  }
  .footer-cols ul {
    list-style: none;
    display: flex;
    flex-direction: column;
    gap: 14px;
  }
  .footer-cols li button,
  .footer-cols li span {
    border: none;
    background: none;
    color: #cccccc;
    font-size: 16px;
    line-height: 22px;
    letter-spacing: -0.32px;
    padding: 0;
    text-align: left;
    white-space: nowrap;
  }
  .footer-cols li button:hover {
    color: #ffffff;
  }
  .footer-rule {
    border: none;
    height: 1px;
    background-color: #ffffff;
  }
  .footer-bottom {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 24px;
  }
  .brand-sig {
    font-family: var(--font-display);
    font-size: clamp(38px, 3.8vw, 60px);
    font-weight: 700;
    line-height: 1;
    letter-spacing: -0.5px;
    color: #ffffff;
  }
  .brand-sig span {
    display: block;
  }
  .brand-sig .italic {
    font-style: italic;
  }
  .app-social {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 14px;
  }
  .app-row {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
  }
  .dl-label {
    font-size: 14px;
    color: #cccccc;
  }
  .app-pill {
    border: 1px solid #9e9e9e;
    padding: 6px 14px;
    border-radius: 4px;
    font-size: 14px;
    font-weight: 600;
    color: #ffffff;
  }
  .app-pill:hover {
    border-color: #ffffff;
  }
  .social-row {
    display: flex;
    align-items: center;
    gap: 18px;
    color: #ffffff;
  }
  .social-row a:hover {
    opacity: 0.72;
  }

  @media (max-width: 820px) {
    .footer-cols {
      gap: 32px 48px;
    }
    .footer-bottom {
      flex-direction: column;
      align-items: flex-start;
    }
    .app-social {
      align-items: flex-start;
    }
  }
</style>
