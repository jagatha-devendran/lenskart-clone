<script>
  import WishlistHeartIcon from '../components/WishlistHeartIcon.svelte';
  import { api } from '../lib/api.js';
  import { router } from '../lib/router.svelte.js';
  import { store } from '../lib/store.svelte.js';
  import {
    formatInr,
    formatFrameType,
    POWER_TYPE_META
  } from '../lib/format.js';
  import ProductImage from '../components/ProductImage.svelte';
  import ProductCard from '../components/ProductCard.svelte';

  let { productId } = $props();

  let product = $state(null);
  let similarProducts = $state([]);
  let loading = $state(true);
  let errorMsg = $state('');
  let activeImageIdx = $state(0);
  let selectedVariantId = $state(null);
  let selectedSize = $state('M');
  let quantity = $state(1);

  // Accordions
  let openAcc = $state({ delivery: false, details: false, reviews: false, faq: false });

  // Lens Package Drawer state
  let lensDrawerOpen = $state(false);
  let lensStep = $state(1);
  let selectedPowerType = $state('');
  let lensPackages = $state([]);
  let loadingPackages = $state(false);
  let selectedPackageId = $state('');
  let addingToCart = $state(false);

  const isFrame = $derived(
    product &&
      (product.classification === 'eyeglasses' || product.classification === 'sunglasses')
  );
  const selectedVariant = $derived(
    product?.variants?.find((v) => v.id === selectedVariantId) || product?.variants?.[0] || null
  );
  const activeImage = $derived(
    product?.images?.[activeImageIdx] || product?.imageUrl || ''
  );
  const displayPrice = $derived(selectedVariant?.price ?? product?.price ?? 0);
  const displayMrp = $derived(selectedVariant?.mrp ?? product?.mrp ?? 0);
  const saved = $derived(product ? store.isWishlisted(product.id) : false);
  const inStock = $derived((selectedVariant?.stock ?? 0) > 0);
  const selectedPackage = $derived(
    lensPackages.find((p) => p.id === selectedPackageId) || null
  );

  $effect(() => {
    const id = productId;
    if (!id) return;
    loading = true;
    errorMsg = '';
    activeImageIdx = 0;
    quantity = 1;
    lensDrawerOpen = false;

    api.getProduct(id)
      .then((res) => {
        product = res;
        selectedVariantId = res?.variants?.[0]?.id ?? null;
        selectedSize = res?.frameSizeLabel?.[0] || 'M';
        return api.listProducts({ categoryId: res.categoryId, sort: 'best_sellers', size: 5 });
      })
      .then((simRes) => {
        similarProducts = (simRes?.content || []).filter((p) => p.id !== Number(id)).slice(0, 4);
      })
      .catch((err) => {
        errorMsg = err.message || 'Product not found';
        product = null;
      })
      .finally(() => {
        loading = false;
      });
  });

  function openLensDrawer() {
    if (!product) return;
    lensDrawerOpen = true;
    lensStep = 1;
    selectedPowerType = '';
    selectedPackageId = '';
    lensPackages = [];
  }

  async function choosePowerType(powerType) {
    selectedPowerType = powerType;
    lensStep = 2;
    loadingPackages = true;
    selectedPackageId = '';
    try {
      let pkgs = await api.listLensPackages(product.frameType || 'full_rim', powerType);
      if (!pkgs || pkgs.length === 0) {
        pkgs = await api.listLensPackages(undefined, powerType);
      }
      lensPackages = pkgs || [];
      const rec = lensPackages.find((p) => p.isRecommended) || lensPackages[0];
      selectedPackageId = rec?.id || '';
    } catch (err) {
      store.showToast(err.message || 'Could not load lens packages', 'error');
      lensPackages = [];
    } finally {
      loadingPackages = false;
    }
  }

  async function submitAddToCart(lensPkgId = null) {
    if (!product || !selectedVariant) return;
    if (!store.isAuthenticated) {
      store.openAuthModal('login', () => submitAddToCart(lensPkgId));
      return;
    }

    addingToCart = true;
    try {
      const updatedCart = await api.addCartItem({
        productId: product.id,
        variantId: selectedVariant.id,
        lensPackageId: lensPkgId,
        quantity
      });
      store.setCart(updatedCart);
      lensDrawerOpen = false;
      store.showToast('Added to bag', 'success');
      router.navigate('/cart');
    } catch (err) {
      store.showToast(err.message || 'Failed to add item to cart', 'error');
    } finally {
      addingToCart = false;
    }
  }
</script>

<div class="pdp-page container">
  {#if loading}
    <div class="pdp-skeleton">
      <div class="skeleton" style="height: 460px;"></div>
      <div class="skeleton" style="height: 460px;"></div>
    </div>
  {:else if errorMsg || !product}
    <div class="card error-card">
      <h1>Product Not Found</h1>
      <p>{errorMsg || 'This item is unavailable.'}</p>
      <button type="button" class="btn btn-primary btn-pill" onclick={() => router.goProducts({})}>
        Back to Catalog
      </button>
    </div>
  {:else}
    <!-- 2-Column Product Hero -->
    <section class="pdp-hero">
      <!-- Left 7 Cols: Studio Image Stage -->
      <div class="stage-col">
        <div class="studio-stage">
          <ProductImage
            src={activeImage}
            alt={product.title}
            classification={product.classification}
            className="stage-img"
          />
          <div class="stage-controls">
            <button
              type="button"
              class="stage-btn"
              onclick={() => store.showToast('3D Try-on preview coming soon', 'info')}
            >
              <span class="material-symbols-outlined" aria-hidden="true">face</span>
              <span>Try on</span>
            </button>
            <button
              type="button"
              class="stage-btn"
              onclick={() => {
                if (product.images?.length > 1) {
                  activeImageIdx = (activeImageIdx + 1) % product.images.length;
                }
              }}
            >
              <span class="material-symbols-outlined" aria-hidden="true">360</span>
              <span>360°</span>
            </button>
          </div>
        </div>

        {#if product.images?.length > 1}
          <div class="thumb-strip">
            {#each product.images as img, i}
              <button
                type="button"
                class="thumb-item"
                class:active={activeImageIdx === i}
                onclick={() => (activeImageIdx = i)}
              >
                <img src={img} alt={`${product.title} angle ${i + 1}`} />
              </button>
            {/each}
          </div>
        {/if}
      </div>

      <!-- Right 5 Cols: Details, Swatches, Size, Trust Strip, CTA -->
      <div class="info-col">
        <div class="title-block">
          <div class="title-top">
            <h1>{product.title}</h1>
            <button
              type="button"
              class="pdp-wish"
              class:saved={saved}
              aria-label={saved ? 'Remove from Wishlist' : 'Add to Wishlist'}
              onclick={() => store.toggleWishlist(product.id)}
            >
              <WishlistHeartIcon filled={saved} size={24} />
            </button>
          </div>
          <span class="micro-sub">
            {[
              product.brandName,
              product.frameColour,
              formatFrameType(product.frameType),
              product.frameShape,
              product.clDisposableType
            ]
              .filter(Boolean)
              .join(' · ')
              .toUpperCase()}
          </span>
        </div>

        <div class="price-block">
          <div class="price-line tabular-nums">
            <span class="sale">{formatInr(displayPrice)}</span>
            {#if Number(displayMrp) > Number(displayPrice)}
              <span class="mrp">{formatInr(displayMrp)}</span>
            {/if}
          </div>
          <span class="micro-sub">
            {isFrame ? 'WITH FREE BLU SCREEN LENSES' : product.clPackaging || 'INCLUSIVE OF ALL TAXES'}
          </span>
        </div>

        <!-- Variants / Color Thumbnails -->
        {#if product.variants?.length > 0}
          <div class="var-block">
            <span class="var-label">
              Color <strong>{selectedVariant?.colour || 'Default'}</strong>
            </span>
            <div class="color-thumbs">
              {#each product.variants as v}
                <button
                  type="button"
                  class="color-thumb"
                  class:active={selectedVariant?.id === v.id}
                  disabled={v.stock <= 0}
                  onclick={() => (selectedVariantId = v.id)}
                >
                  <span>{v.colour || 'Standard'}</span>
                </button>
              {/each}
            </div>
          </div>
        {/if}

        <!-- Frame Size -->
        {#if isFrame}
          <div class="var-block">
            <div class="size-head">
              <span class="var-label">Frame Size</span>
              <button
                type="button"
                class="size-guide"
                onclick={() => (openAcc.details = true)}
              >
                <span>Size Guide</span>
                <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
              </button>
            </div>
            <div class="size-btns">
              {#each ['S', 'M', 'L'] as sz}
                <button
                  type="button"
                  class="size-btn"
                  class:active={selectedSize === sz}
                  onclick={() => (selectedSize = sz)}
                >
                  {sz}
                </button>
              {/each}
            </div>
          </div>
        {/if}

        <!-- 3-Column Trust Strip -->
        <div class="trust-strip">
          <div>
            <span class="material-symbols-outlined" aria-hidden="true">sync</span>
            <span>14 days exchange</span>
          </div>
          <div>
            <span class="material-symbols-outlined" aria-hidden="true">check_circle</span>
            <span>Easy returns</span>
          </div>
          <div>
            <span class="material-symbols-outlined" aria-hidden="true">local_shipping</span>
            <span>365 days warranty</span>
          </div>
        </div>

        <!-- Primary CTA -->
        {#if isFrame}
          <button
            type="button"
            class="btn btn-primary cta-full"
            disabled={!inStock}
            onclick={openLensDrawer}
          >
            {inStock ? 'Select Lenses' : 'Out of Stock'}
          </button>
        {:else}
          <div class="cl-actions">
            <div class="qty-box">
              <button type="button" onclick={() => (quantity = Math.max(1, quantity - 1))}>-</button>
              <span class="tabular-nums">{quantity}</span>
              <button type="button" onclick={() => (quantity = Math.min(10, quantity + 1))}>+</button>
            </div>
            <button
              type="button"
              class="btn btn-primary cta-full"
              disabled={!inStock || addingToCart}
              onclick={() => submitAddToCart(null)}
            >
              {addingToCart ? 'Adding...' : inStock ? 'Add to Bag' : 'Out of Stock'}
            </button>
          </div>
        {/if}
      </div>
    </section>

    <!-- 4 Full-Width Editorial Accordions -->
    <section class="accordions" aria-label="Product information">
      <div class="acc-item">
        <button type="button" class="acc-trigger" onclick={() => (openAcc.delivery = !openAcc.delivery)}>
          <span>Delivery &amp; Services</span>
          <span class="material-symbols-outlined" aria-hidden="true">{openAcc.delivery ? 'remove' : 'add'}</span>
        </button>
        {#if openAcc.delivery}
          <div class="acc-body">
            Free standard delivery within 3–5 business days. Express pickup available at 2,500+ Lenskart stores.
          </div>
        {/if}
      </div>

      <div class="acc-item">
        <button type="button" class="acc-trigger" onclick={() => (openAcc.details = !openAcc.details)}>
          <span>Product Details</span>
          <span class="material-symbols-outlined" aria-hidden="true">{openAcc.details ? 'remove' : 'add'}</span>
        </button>
        {#if openAcc.details}
          <div class="acc-body">
            <p>{product.description || 'Precision-crafted eyewear engineered for everyday comfort.'}</p>
            <div class="mono-specs font-mono">
              <span>SKU: #{product.id}</span>
              {#if product.frameMaterial}<span>Material: {product.frameMaterial}</span>{/if}
              {#if product.frameShape}<span>Shape: {product.frameShape}</span>{/if}
              {#if product.frameSizeLabel}<span>Size: {product.frameSizeLabel}</span>{/if}
              {#if product.clUsage}<span>Usage: {product.clUsage}</span>{/if}
              {#if product.clPackaging}<span>Packaging: {product.clPackaging}</span>{/if}
            </div>
          </div>
        {/if}
      </div>

      <div class="acc-item">
        <button type="button" class="acc-trigger" onclick={() => (openAcc.reviews = !openAcc.reviews)}>
          <span class="rev-head">
            <span>Rating &amp; Reviews</span>
            {#if Number(product.rating) > 0}
              <span class="rating-box tabular-nums">&#9733; {Number(product.rating).toFixed(1)}</span>
            {/if}
          </span>
          <span class="material-symbols-outlined" aria-hidden="true">{openAcc.reviews ? 'remove' : 'add'}</span>
        </button>
        {#if openAcc.reviews}
          <div class="acc-body">
            Rated {Number(product.rating || 4.8).toFixed(1)} out of 5 across {product.ratingCount || 120} verified buyers for lightweight comfort and crisp finish.
          </div>
        {/if}
      </div>

      <div class="acc-item">
        <button type="button" class="acc-trigger" onclick={() => (openAcc.faq = !openAcc.faq)}>
          <span>FAQ&#39;s</span>
          <span class="material-symbols-outlined" aria-hidden="true">{openAcc.faq ? 'remove' : 'add'}</span>
        </button>
        {#if openAcc.faq}
          <div class="acc-body">
            {isFrame
              ? 'Supports zero-power blue-cut, single-vision, progressive, and reading lenses selectable before adding to bag.'
              : '100% authentic manufacturer-sealed contact lenses with 14-day unopened box exchange.'}
          </div>
        {/if}
      </div>
    </section>

    <!-- Similar Products -->
    {#if similarProducts.length > 0}
      <section class="similar-sec">
        <h2>Similar Products</h2>
        <div class="similar-grid">
          {#each similarProducts as sim (sim.id)}
            <ProductCard product={sim} />
          {/each}
        </div>
      </section>
    {/if}
  {/if}
</div>

<!-- Slide-over Lens Package Drawer -->
{#if lensDrawerOpen && product}
  <!-- svelte-ignore a11y_click_events_have_key_events -->
  <!-- svelte-ignore a11y_no_static_element_interactions -->
  <div class="drawer-backdrop" onclick={() => (lensDrawerOpen = false)}>
    <div class="drawer-panel" onclick={(e) => e.stopPropagation()}>
      <div class="drawer-head">
        <div>
          {#if lensStep === 2}
            <button type="button" class="back-step" onclick={() => (lensStep = 1)}>
              &larr; Change Power Type
            </button>
          {/if}
          <h2>{lensStep === 1 ? 'Select Lens Type' : 'Select Lens Package'}</h2>
        </div>
        <button type="button" class="close-drawer" aria-label="Close" onclick={() => (lensDrawerOpen = false)}>
          <span class="material-symbols-outlined" aria-hidden="true">close</span>
        </button>
      </div>

      <div class="drawer-body">
        {#if lensStep === 1}
          <p class="step-hint">Choose how you plan to use your {product.brandName} frame:</p>
          <div class="power-list">
            {#each product.powerTypes || ['zero_power', 'single_vision', 'progressive', 'reading'] as pt}
              {@const meta = POWER_TYPE_META[pt] || { label: pt, subtitle: '' }}
              <button type="button" class="power-card" onclick={() => choosePowerType(pt)}>
                <div>
                  <strong>{meta.label}</strong>
                  <span>{meta.subtitle}</span>
                </div>
                <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
              </button>
            {/each}
          </div>
        {:else}
          <div class="selected-pt-pill">
            Power Type: <strong>{POWER_TYPE_META[selectedPowerType]?.label || selectedPowerType}</strong>
          </div>

          {#if loadingPackages}
            <div class="pkg-list">
              <div class="skeleton" style="height: 110px;"></div>
              <div class="skeleton" style="height: 110px;"></div>
            </div>
          {:else if lensPackages.length === 0}
            <div class="card empty-pkg">No packages found for this selection.</div>
          {:else}
            <div class="pkg-list">
              {#each lensPackages as pkg}
                <button
                  type="button"
                  class="pkg-card"
                  class:selected={selectedPackageId === pkg.id}
                  onclick={() => (selectedPackageId = pkg.id)}
                >
                  <div class="pkg-top">
                    <div>
                      <h3>{pkg.name}</h3>
                      {#if pkg.isRecommended}
                        <span class="badge badge-emerald">Recommended</span>
                      {/if}
                    </div>
                    <div class="pkg-price tabular-nums">
                      {Number(pkg.price) === 0 ? 'FREE' : `+ ${formatInr(pkg.price)}`}
                    </div>
                  </div>
                  {#if pkg.description}
                    <p class="pkg-desc">{pkg.description}</p>
                  {/if}
                  {#if pkg.features?.length}
                    <ul class="pkg-feats">
                      {#each pkg.features as feat}
                        <li>&#10003; {feat}</li>
                      {/each}
                      {#if pkg.warrantyMonths}
                        <li>&#10003; {pkg.warrantyMonths} Months Warranty</li>
                      {/if}
                    </ul>
                  {/if}
                </button>
              {/each}
            </div>
          {/if}
        {/if}
      </div>

      {#if lensStep === 2 && selectedPackage}
        <div class="drawer-footer">
          <div class="total-preview tabular-nums">
            <span>Subtotal (Frame + Lens)</span>
            <strong>{formatInr(Number(displayPrice) + Number(selectedPackage.price))}</strong>
          </div>
          <button
            type="button"
            class="btn btn-primary cta-full"
            disabled={addingToCart}
            onclick={() => submitAddToCart(selectedPackage.id)}
          >
            {addingToCart ? 'Adding to Cart...' : 'Continue & Add to Cart'}
          </button>
        </div>
      {/if}
    </div>
  </div>
{/if}

<style>
  .pdp-page {
    padding-top: 24px;
    display: flex;
    flex-direction: column;
    gap: 48px;
  }
  .pdp-skeleton {
    display: grid;
    grid-template-columns: 7fr 5fr;
    gap: 48px;
  }
  .error-card {
    padding: 56px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }
  .error-card h1 {
    font-family: var(--font-display);
    font-size: 28px;
  }

  .pdp-hero {
    display: grid;
    grid-template-columns: 7fr 5fr;
    gap: 48px;
    align-items: start;
  }
  .studio-stage {
    position: relative;
    aspect-ratio: 4 / 3;
    background: var(--lk-surface-low);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 48px;
    overflow: hidden;
  }
  .studio-stage :global(.stage-img) {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }
  .stage-controls {
    position: absolute;
    bottom: 16px;
    left: 16px;
    display: flex;
    gap: 8px;
  }
  .stage-btn {
    border: 1px solid var(--lk-outline);
    background: var(--lk-surface);
    color: var(--lk-on-surface);
    padding: 6px 12px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
  }
  .stage-btn:hover {
    border-color: var(--lk-primary);
  }
  .stage-btn .material-symbols-outlined {
    font-size: 16px;
  }
  .thumb-strip {
    display: flex;
    gap: 10px;
    margin-top: 12px;
    overflow-x: auto;
  }
  .thumb-item {
    width: 80px;
    height: 58px;
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface-low);
    padding: 4px;
    flex-shrink: 0;
  }
  .thumb-item.active {
    border: 2px solid var(--lk-primary);
  }
  .thumb-item img {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }

  .info-col {
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
  .title-block {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  .title-top {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
  }
  .title-top h1 {
    font-family: var(--font-display);
    font-size: clamp(32px, 2.4vw, 42px);
    font-weight: 600;
    line-height: 1.18;
    letter-spacing: -0.03em;
    color: var(--lk-on-surface);
  }
  .pdp-wish {
    border: none;
    background: none;
    padding: 4px;
    color: var(--lk-on-surface-variant);
  }
  .pdp-wish.saved {
    color: var(--lk-error);
  }
  .micro-sub {
    font-size: 11px;
    font-weight: 500;
    letter-spacing: 0.6px;
    color: var(--lk-on-surface-variant);
  }

  .price-block {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }
  .price-line {
    display: flex;
    align-items: baseline;
    gap: 10px;
  }
  .price-line .sale {
    font-size: 32px;
    font-weight: 600;
    line-height: 40px;
    letter-spacing: -0.64px;
  }
  .price-line .mrp {
    font-size: 16px;
    line-height: 22px;
    color: var(--lk-on-surface-variant);
    text-decoration: line-through;
  }

  .var-block {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .var-label {
    font-size: 12px;
    color: var(--lk-on-surface);
  }
  .color-thumbs {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  .color-thumb {
    min-width: 72px;
    height: 40px;
    padding: 0 12px;
    background: var(--lk-surface-low);
    border: 1px solid var(--lk-outline-variant);
    font-size: 12px;
    color: var(--lk-on-surface);
  }
  .color-thumb.active {
    border: 2px solid var(--lk-primary);
    font-weight: 700;
  }
  .size-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .size-guide {
    border: none;
    background: none;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.4px;
    text-transform: uppercase;
    color: var(--lk-on-surface-variant);
  }
  .size-guide .material-symbols-outlined {
    font-size: 14px;
  }
  .size-btns {
    display: flex;
    gap: 8px;
  }
  .size-btn {
    width: 56px;
    height: 40px;
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface);
    color: var(--lk-on-surface-variant);
    font-size: 12px;
  }
  .size-btn.active {
    border-color: var(--lk-primary);
    color: var(--lk-on-surface);
    font-weight: 700;
  }

  .trust-strip {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    padding-top: 8px;
    text-align: center;
  }
  .trust-strip > div {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .trust-strip .material-symbols-outlined {
    font-size: 20px;
  }

  .cta-full {
    width: 100%;
    padding: 14px 24px;
    letter-spacing: 1px;
  }
  .cl-actions {
    display: flex;
    gap: 12px;
  }
  .qty-box {
    display: flex;
    align-items: center;
    border: 1px solid var(--lk-outline);
  }
  .qty-box button {
    border: none;
    background: var(--lk-surface-low);
    width: 38px;
    height: 100%;
    font-size: 16px;
  }
  .qty-box span {
    width: 36px;
    text-align: center;
    font-weight: 700;
  }

  /* Accordions */
  .accordions {
    border-top: 1px solid var(--lk-outline-variant);
  }
  .acc-item {
    border-bottom: 1px solid var(--lk-outline-variant);
    padding: 16px 0;
  }
  .acc-trigger {
    width: 100%;
    border: none;
    background: none;
    padding: 4px 0;
    display: flex;
    align-items: center;
    justify-content: space-between;
    text-align: left;
    font-family: var(--font-display);
    font-size: var(--fs-headline-md);
    font-weight: 600;
    line-height: var(--lh-headline-md);
    color: var(--lk-on-surface);
  }
  .rev-head {
    display: inline-flex;
    align-items: center;
    gap: 12px;
  }
  .rating-box {
    font-family: var(--font-body);
    font-size: 11px;
    font-weight: 600;
    border: 1px solid var(--lk-outline-variant);
    padding: 2px 8px;
  }
  .acc-body {
    padding-top: 12px;
    color: var(--lk-on-surface-variant);
    max-width: 68ch;
  }
  .mono-specs {
    display: flex;
    flex-wrap: wrap;
    gap: 10px 24px;
    margin-top: 10px;
    font-size: 12px;
    color: var(--lk-on-surface);
  }

  .similar-sec h2 {
    font-family: var(--font-display);
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 16px;
  }
  .similar-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }

  /* Slide-over Lens Package Drawer */
  .drawer-backdrop {
    position: fixed;
    inset: 0;
    z-index: 800;
    background: rgba(17, 17, 17, 0.55);
    display: flex;
    justify-content: flex-end;
  }
  .drawer-panel {
    width: 100%;
    max-width: 480px;
    height: 100%;
    background: var(--lk-surface);
    border-left: 1px solid var(--lk-outline-variant);
    display: flex;
    flex-direction: column;
  }
  .drawer-head {
    padding: 20px 24px;
    border-bottom: 1px solid var(--lk-outline-variant);
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .drawer-head h2 {
    font-family: var(--font-display);
    font-size: 24px;
    font-weight: 600;
  }
  .back-step {
    border: none;
    background: none;
    font-size: 12px;
    font-weight: 700;
    text-transform: uppercase;
    color: var(--lk-secondary);
    margin-bottom: 4px;
  }
  .close-drawer {
    border: none;
    background: none;
    padding: 4px;
    color: var(--lk-on-surface);
  }
  .drawer-body {
    flex: 1;
    overflow-y: auto;
    padding: 24px;
  }
  .step-hint {
    color: var(--lk-on-surface-variant);
    margin-bottom: 16px;
  }
  .power-list,
  .pkg-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .power-card {
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface);
    padding: 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    text-align: left;
  }
  .power-card:hover {
    border-color: var(--lk-primary);
    background: var(--lk-surface-low);
  }
  .power-card strong {
    display: block;
    font-size: 15px;
    margin-bottom: 2px;
  }
  .power-card span:last-child {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
  }
  .selected-pt-pill {
    background: var(--lk-surface-low);
    border: 1px solid var(--lk-outline-variant);
    padding: 8px 12px;
    font-size: 12px;
    margin-bottom: 14px;
  }
  .pkg-card {
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface);
    padding: 16px;
    text-align: left;
  }
  .pkg-card.selected {
    border: 2px solid var(--lk-primary);
    background: var(--lk-surface-low);
  }
  .pkg-top {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 6px;
  }
  .pkg-top h3 {
    font-size: 15px;
    font-weight: 700;
    margin-bottom: 4px;
  }
  .pkg-price {
    font-weight: 700;
    white-space: nowrap;
  }
  .pkg-desc {
    font-size: 12px;
    color: var(--lk-on-surface-variant);
    margin-bottom: 8px;
  }
  .pkg-feats {
    list-style: none;
    display: flex;
    flex-wrap: wrap;
    gap: 6px 14px;
    font-size: 12px;
    color: var(--lk-secondary);
    font-weight: 600;
  }
  .drawer-footer {
    border-top: 1px solid var(--lk-outline-variant);
    padding: 16px 24px;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .total-preview {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .total-preview strong {
    font-size: 18px;
  }

  @media (max-width: 960px) {
    .pdp-hero,
    .pdp-skeleton {
      grid-template-columns: 1fr;
    }
    .similar-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
  @media (max-width: 520px) {
    .similar-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
