<script>
  import ProductImage from './ProductImage.svelte';
  import { router } from '../lib/router.svelte.js';
  import { store } from '../lib/store.svelte.js';
  import { formatInr } from '../lib/format.js';

  let { product } = $props();

  const saved = $derived(store.isWishlisted(product.id));
</script>

<article class="product-card">
  <button
    type="button"
    class="wishlist-btn"
    class:active={saved}
    aria-label={saved ? 'Remove from wishlist' : 'Save to wishlist'}
    onclick={() => store.toggleWishlist(product.id)}
  >
    <span class="material-symbols-outlined heart-ic" class:filled={saved} aria-hidden="true">
      favorite
    </span>
  </button>

  <a
    href={`/product/${product.id}`}
    class="card-link"
    onclick={(e) => {
      e.preventDefault();
      router.navigate(`/product/${product.id}`);
    }}
  >
    <div class="thumb-box">
      <ProductImage
        src={product.imageUrl}
        alt={product.title}
        classification={product.classification}
        className="thumb-img"
      />
      {#if !product.inStock}
        <span class="oos-tag">OUT OF STOCK</span>
      {/if}

      <div class="hover-bar" aria-hidden="true">
        <span>Quick View</span>
        <span class="material-symbols-outlined">arrow_forward</span>
      </div>
    </div>

    <div class="card-footer">
      <div class="meta-left">
        <h3 class="title" title={product.title}>{product.title}</h3>
        <div class="price-row tabular-nums">
          <span class="price">{formatInr(product.price)}</span>
          {#if Number(product.mrp) > Number(product.price)}
            <s class="mrp">{formatInr(product.mrp)}</s>
          {/if}
        </div>
      </div>

      <div class="swatches" aria-hidden="true">
        <span class="swatch s-dark"></span>
        <span class="swatch s-slate"></span>
        {#if product.classification === 'eyeglasses' || product.classification === 'sunglasses'}
          <span class="swatch s-emerald"></span>
        {/if}
      </div>
    </div>
  </a>
</article>

<style>
  .product-card {
    position: relative;
    overflow: hidden;
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    border: 0.5px solid var(--lk-outline-variant);
    border-radius: 2px;
    background: var(--lk-surface-card);
    transition: border-color 140ms ease-out;
  }
  .product-card:hover {
    border-color: var(--lk-primary);
  }
  .card-link {
    display: flex;
    width: 100%;
    min-width: 0;
    flex: 1;
    flex-direction: column;
  }
  .wishlist-btn {
    position: absolute;
    top: 12px;
    right: 12px;
    z-index: 3;
    width: 34px;
    height: 34px;
    border: none;
    background: rgba(255, 255, 255, 0.85);
    border-radius: 9999px;
    color: var(--lk-on-surface-variant);
    display: grid;
    place-items: center;
    transition: color 120ms ease-out, background-color 120ms ease-out;
  }
  .wishlist-btn:hover,
  .wishlist-btn.active {
    color: var(--lk-error);
    background: #ffffff;
  }
  .heart-ic {
    font-size: 20px;
  }

  .thumb-box {
    position: relative;
    aspect-ratio: 4 / 3;
    width: 100%;
    background: var(--lk-surface-card);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    overflow: hidden;
  }
  .thumb-box :global(.thumb-img) {
    width: 100%;
    height: 100%;
    object-fit: contain;
    transition: transform 250ms ease;
  }
  .product-card:hover .thumb-box :global(.thumb-img) {
    transform: scale(1.04);
  }
  .oos-tag {
    position: absolute;
    bottom: 10px;
    left: 10px;
    background: var(--lk-primary);
    color: var(--lk-on-primary);
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 0.4px;
    padding: 3px 8px;
  }
  .hover-bar {
    position: absolute;
    inset: auto 0 0 0;
    padding: 10px 16px;
    background: rgba(255, 255, 255, 0.84);
    backdrop-filter: blur(6px);
    border-top: 0.5px solid var(--lk-outline-variant);
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    font-size: 14px;
    font-weight: 500;
    color: var(--lk-on-surface);
    opacity: 0;
    transform: translateY(100%);
    transition: transform 220ms ease, opacity 220ms ease;
  }
  .hover-bar .material-symbols-outlined {
    font-size: 17px;
  }
  .product-card:hover .hover-bar {
    opacity: 1;
    transform: translateY(0);
  }

  .card-footer {
    box-sizing: border-box;
    width: 100%;
    border-top: 0.5px solid var(--lk-outline-variant);
    background: #ffffff;
    padding: 16px 20px;
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
    margin-top: auto;
  }
  .meta-left {
    display: flex;
    min-width: 0;
    flex: 1;
    flex-direction: column;
    align-items: flex-start;
    gap: 2px;
  }
  .title {
    margin: 0;
    width: 100%;
    overflow: hidden;
    color: #666666;
    font-size: 20px;
    font-weight: 400;
    line-height: 28px;
    letter-spacing: -0.4px;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
  .price-row {
    display: flex;
    align-items: baseline;
    gap: 6px;
  }
  .price {
    color: #080808;
    font-size: 20px;
    font-weight: 600;
    line-height: 28px;
    letter-spacing: -0.4px;
  }
  .mrp {
    color: #9e9e9e;
    font-size: 13px;
    font-weight: 500;
    line-height: 18px;
  }

  .swatches {
    display: flex;
    align-items: center;
    gap: 4px;
    flex-shrink: 0;
    padding-top: 6px;
  }
  .swatch {
    width: 13px;
    height: 13px;
    border-radius: 9999px;
    border: 1px solid var(--lk-outline-variant);
  }
  .s-dark {
    background: #111111;
  }
  .s-slate {
    background: #8c8c9a;
  }
  .s-emerald {
    background: #0a8367;
  }
</style>
