<script>
  import { onMount } from 'svelte';
  import { api } from '../lib/api.js';
  import { router } from '../lib/router.svelte.js';
  import ProductCard from '../components/ProductCard.svelte';

  let trending = $state([]);
  let loading = $state(true);

  onMount(async () => {
    try {
      const res = await api.listProducts({ sort: 'best_sellers', size: 8 });
      trending = res?.content || [];
    } catch {
      trending = [];
    } finally {
      loading = false;
    }
  });
</script>

<div class="home">
  <!-- Editorial Hero: "Frame your story." -->
  <section class="hero-band">
    <div class="container hero-stage">
      <img
        src="/stitch-assets/home_hero_story.jpg"
        alt="Models wearing Lenskart eyewear"
        class="hero-bg"
      />
      <div class="hero-scrim"></div>

      <div class="hero-copy">
        <h1>
          <span>Frame</span>
          <span>your <em>story.</em></span>
        </h1>
        <p>
          Precision-crafted silhouettes designed for everyday clarity, effortless comfort, and distinct personal style.
        </p>
        <div class="hero-ctas">
          <a
            href="/products?categoryId=7267"
            class="hero-btn"
            onclick={(e) => {
              e.preventDefault();
              router.goProducts({ categoryId: 7267 });
            }}
          >
            <span>Explore Eyeglasses</span>
            <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
          </a>
          <a
            href="/products?categoryId=4062"
            class="hero-link"
            onclick={(e) => {
              e.preventDefault();
              router.goProducts({ categoryId: 4062 });
            }}
          >
            <span>Shop Sunglasses</span>
            <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
          </a>
        </div>
      </div>
    </div>
  </section>

  <!-- Shop by Category: Men / Women / Kids -->
  <section class="container section-block">
    <div class="section-head">
      <h2>Shop by Category</h2>
      <a
        href="/products"
        class="view-all"
        onclick={(e) => {
          e.preventDefault();
          router.goProducts({});
        }}
      >
        <span>View All</span>
        <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
      </a>
    </div>

    <div class="cat-grid">
      <a
        href="/products?categoryId=7267"
        class="cat-card"
        onclick={(e) => {
          e.preventDefault();
          router.goProducts({ categoryId: 7267 });
        }}
      >
        <div class="cat-img">
          <img src="/stitch-assets/menu_men.jpg" alt="Men Eyewear" />
        </div>
        <div class="cat-foot">
          <span>Men</span>
          <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
        </div>
      </a>

      <a
        href="/products?categoryId=7267&frameShape=Cat+Eye"
        class="cat-card"
        onclick={(e) => {
          e.preventDefault();
          router.goProducts({ categoryId: 7267, frameShape: 'Cat Eye' });
        }}
      >
        <div class="cat-img">
          <img src="/stitch-assets/menu_women.jpg" alt="Women Eyewear" />
        </div>
        <div class="cat-foot">
          <span>Women</span>
          <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
        </div>
      </a>

      <a
        href="/products?categoryId=7267&q=Kids"
        class="cat-card"
        onclick={(e) => {
          e.preventDefault();
          router.goProducts({ categoryId: 7267, q: 'Kids' });
        }}
      >
        <div class="cat-img">
          <img src="/stitch-assets/menu_kids.jpg" alt="Kids Eyewear" />
        </div>
        <div class="cat-foot">
          <span>Kids</span>
          <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
        </div>
      </a>
    </div>
  </section>

  <!-- Trending Collections 4-Column Strip -->
  <section class="container section-block flush-top">
    <div class="section-head">
      <h2>Trending Collections</h2>
      <span class="sub-brands">Hustlr &middot; John Jacobs &middot; Vincent Chase</span>
    </div>

    {#if loading}
      <div class="products-grid">
        {#each Array(4) as _}
          <div class="skeleton" style="height: 290px;"></div>
        {/each}
      </div>
    {:else}
      <div class="products-grid">
        {#each trending as product (product.id)}
          <ProductCard {product} />
        {/each}
      </div>
    {/if}
  </section>

  <!-- Omnichannel Services Split: Stores & Try @ Home -->
  <section class="container section-block flush-top">
    <div class="omni-grid">
      <div class="omni-card">
        <img src="/stitch-assets/store_front_hero.jpg" alt="Lenskart flagship store" class="omni-bg" />
        <div class="omni-scrim"></div>
        <div class="omni-copy">
          <span class="badge badge-emerald">2500 + Stores</span>
          <h3>Visit us in store</h3>
          <p>Free eye test, free lens replacement, and frame repairs.</p>
          <a
            href="/stores"
            class="omni-link"
            onclick={(e) => {
              e.preventDefault();
              router.navigate('/stores');
            }}
          >
            <span>Find Stores</span>
            <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
          </a>
        </div>
      </div>

      <div class="omni-card">
        <img src="/stitch-assets/home_eye_test.jpg" alt="At home eye checkup service" class="omni-bg" />
        <div class="omni-scrim"></div>
        <div class="omni-copy">
          <span class="badge badge-white">Try @ Home</span>
          <h3>At Home Services</h3>
          <p>12-step eye checkup and 150+ frames brought to your doorstep.</p>
          <a
            href="/stores"
            class="omni-link"
            onclick={(e) => {
              e.preventDefault();
              router.navigate('/stores');
            }}
          >
            <span>Book Appointment</span>
            <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
          </a>
        </div>
      </div>
    </div>
  </section>
</div>

<style>
  .hero-band {
    position: relative;
    background: var(--lk-inverse-surface);
    color: var(--lk-inverse-on-surface);
    overflow: hidden;
  }
  .hero-stage {
    position: relative;
    min-height: 520px;
    display: flex;
    align-items: center;
  }
  .hero-bg {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: center;
  }
  .hero-scrim {
    position: absolute;
    inset: 0;
    background: linear-gradient(to right, #141313, rgba(20, 19, 19, 0.75) 55%, transparent);
  }
  .hero-copy {
    position: relative;
    z-index: 2;
    max-width: 560px;
    padding: 48px 0;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .hero-copy h1 {
    font-family: var(--font-display);
    font-size: 56px;
    font-weight: 700;
    line-height: 62px;
    letter-spacing: -0.5px;
    color: var(--lk-inverse-on-surface);
  }
  .hero-copy h1 span {
    display: block;
  }
  .hero-copy h1 em {
    font-style: italic;
  }
  .hero-copy p {
    font-size: var(--fs-body-lg);
    line-height: var(--lh-body-lg);
    color: var(--lk-dark-muted);
    max-width: 48ch;
  }
  .hero-ctas {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 24px;
    padding-top: 8px;
  }
  .hero-btn {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    background: var(--lk-surface);
    color: var(--lk-on-surface);
    padding: 12px 24px;
    font-size: var(--fs-label-lg);
    font-weight: 700;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    transition: background-color 120ms ease-out;
  }
  .hero-btn:hover {
    background: var(--lk-surface-low);
  }
  .hero-link {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    border-bottom: 1px solid var(--lk-inverse-on-surface);
    padding-bottom: 4px;
    font-size: var(--fs-label-lg);
    font-weight: 700;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    color: var(--lk-inverse-on-surface);
  }
  .hero-link:hover {
    opacity: 0.78;
  }

  .section-block {
    padding-top: var(--section-gap);
    padding-bottom: var(--section-gap);
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
  .section-block.flush-top {
    padding-top: 0;
  }
  .section-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
  }
  .section-head h2 {
    font-family: var(--font-display);
    font-size: var(--fs-headline-lg);
    font-weight: 600;
    line-height: var(--lh-headline-lg);
    letter-spacing: -0.25px;
    color: var(--lk-on-surface);
  }
  .view-all {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    border-bottom: 1px solid var(--lk-primary);
    padding-bottom: 2px;
    font-size: var(--fs-label-lg);
    font-weight: 700;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    color: var(--lk-on-surface);
  }
  .sub-brands {
    font-size: var(--fs-body-sm);
    color: var(--lk-on-surface-variant);
  }

  .cat-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
  }
  .cat-card {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .cat-img {
    aspect-ratio: 1 / 1;
    background: var(--lk-surface-low);
    overflow: hidden;
  }
  .cat-img img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 200ms var(--ease-state);
  }
  .cat-card:hover .cat-img img {
    transform: scale(1.05);
  }
  .cat-foot {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 4px;
  }
  .cat-foot span:first-child {
    font-size: 13px;
    font-weight: 700;
    letter-spacing: 0.6px;
    text-transform: uppercase;
    color: var(--lk-on-surface);
  }
  .cat-foot .material-symbols-outlined {
    font-size: 18px;
    color: var(--lk-on-surface-variant);
  }
  .cat-card:hover .cat-foot .material-symbols-outlined {
    color: var(--lk-on-surface);
  }

  .products-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    align-items: stretch;
  }

  .omni-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  .omni-card {
    position: relative;
    min-height: 340px;
    background: var(--lk-inverse-surface);
    color: var(--lk-inverse-on-surface);
    overflow: hidden;
    display: flex;
    align-items: flex-end;
  }
  .omni-bg {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .omni-scrim {
    position: absolute;
    inset: 0;
    background: linear-gradient(to top, #141313, rgba(20, 19, 19, 0.65) 55%, transparent);
  }
  .omni-copy {
    position: relative;
    z-index: 2;
    padding: 24px;
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .badge-white {
    align-self: flex-start;
    background: var(--lk-surface);
    color: var(--lk-on-surface);
  }
  .omni-copy .badge {
    align-self: flex-start;
  }
  .omni-copy h3 {
    font-family: var(--font-display);
    font-size: var(--fs-headline-md);
    font-weight: 600;
    line-height: var(--lh-headline-md);
    letter-spacing: -0.15px;
    color: var(--lk-inverse-on-surface);
  }
  .omni-copy p {
    font-size: var(--fs-body-md);
    color: var(--lk-dark-muted);
  }
  .omni-link {
    align-self: flex-start;
    margin-top: 4px;
    border-bottom: 1px solid var(--lk-inverse-on-surface);
    padding-bottom: 2px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    font-weight: 700;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    color: var(--lk-inverse-on-surface);
  }

  @media (max-width: 1024px) {
    .products-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
  @media (max-width: 768px) {
    .hero-copy h1 {
      font-size: 36px;
      line-height: 42px;
    }
    .cat-grid,
    .omni-grid {
      grid-template-columns: 1fr;
    }
  }
  @media (max-width: 520px) {
    .products-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
