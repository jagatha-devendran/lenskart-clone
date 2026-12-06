<script>
  import { tick } from 'svelte';
  import { api } from '../lib/api.js';
  import { router } from '../lib/router.svelte.js';
  import ProductCard from '../components/ProductCard.svelte';

  const PAGE_SIZE = 20;

  let products = $state([]);
  let totalElements = $state(0);
  let totalPages = $state(0);
  let currentPage = $state(0);
  let loading = $state(true);
  let loadingMore = $state(false);
  let loadSentinel = $state(null);
  let filtersData = $state({ brands: [], priceBuckets: [], attributes: [] });
  let filterDrawerOpen = $state(false);
  let sortMenuOpen = $state(false);
  let tryOnActive = $state(false);
  let activeRequestId = 0;

  const FRAME_SHAPES = ['Cat Eye', 'Square', 'Round', 'Rectangle', 'Geometric', 'Clubmaster', 'Wayfarer'];
  const FRAME_TYPES = [
    { value: 'full_rim', label: 'Full Rim' },
    { value: 'half_rim', label: 'Half Rim' },
    { value: 'rimless', label: 'Rimless' }
  ];
  const SORT_OPTIONS = [
    { value: 'relevance', label: 'Recommended' },
    { value: 'best_sellers', label: 'Best Sellers' },
    { value: 'price_asc', label: 'Price: Low to High' },
    { value: 'price_desc', label: 'Price: High to Low' },
    { value: 'rating', label: 'Top Rated' }
  ];

  const categoryId = $derived(router.query.get('categoryId') || '');
  const q = $derived(router.query.get('q') || '');
  const brand = $derived(router.query.get('brand') || '');
  const frameType = $derived(router.query.get('frameType') || '');
  const frameShape = $derived(router.query.get('frameShape') || '');
  const minPrice = $derived(router.query.get('minPrice') || '');
  const maxPrice = $derived(router.query.get('maxPrice') || '');
  const sort = $derived(router.query.get('sort') || 'relevance');
  const hasMore = $derived(currentPage + 1 < totalPages);

  const categoryTitle = $derived(
    categoryId === '7267'
      ? 'All Eyeglasses'
      : categoryId === '4062'
        ? 'All Sunglasses'
        : categoryId === '3361'
          ? 'Contact Lenses'
          : q
            ? `Search: "${q}"`
            : 'All Eyewear'
  );

  const selectedBrands = $derived(brand ? brand.split(',').filter(Boolean) : []);
  const selectedShapes = $derived(frameShape ? frameShape.split(',').filter(Boolean) : []);
  const selectedFrameTypes = $derived(frameType ? frameType.split(',').filter(Boolean) : []);

  const appliedFilterCount = $derived(
    selectedBrands.length +
      selectedShapes.length +
      selectedFrameTypes.length +
      (minPrice || maxPrice ? 1 : 0) +
      (q ? 1 : 0)
  );

  const activeSortLabel = $derived(
    (SORT_OPTIONS.find((s) => s.value === sort)?.label || 'Recommended').toUpperCase()
  );

  function updateQuery(patch) {
    const next = {
      categoryId,
      q,
      brand,
      frameType,
      frameShape,
      minPrice,
      maxPrice,
      sort,
      ...patch
    };
    if (next.sort === 'relevance') delete next.sort;
    router.goProducts(next);
  }

  function buildListParams(pageIndex) {
    return {
      categoryId: categoryId || undefined,
      q: q || undefined,
      brand: brand || undefined,
      frameType: frameType || undefined,
      frameShape: frameShape || undefined,
      minPrice: minPrice || undefined,
      maxPrice: maxPrice || undefined,
      sort,
      page: pageIndex,
      size: PAGE_SIZE
    };
  }

  async function loadMoreProducts() {
    if (loading || loadingMore || !hasMore) return;
    const reqId = activeRequestId;
    const nextPage = currentPage + 1;
    loadingMore = true;
    try {
      const res = await api.listProducts(buildListParams(nextPage));
      if (reqId !== activeRequestId) return;
      const incoming = res?.content || [];
      if (incoming.length > 0) {
        const seen = new Set(products.map((item) => item.id));
        const uniqueIncoming = incoming.filter((item) => !seen.has(item.id));
        products = [...products, ...uniqueIncoming];
      }
      currentPage = nextPage;
      totalElements = res?.totalElements ?? totalElements;
      totalPages = res?.totalPages ?? totalPages;
    } catch {
      // Keep already-loaded products visible on transient failure
    } finally {
      if (reqId === activeRequestId) {
        loadingMore = false;
        await tick();
        checkSentinelNearViewport();
      }
    }
  }

  function checkSentinelNearViewport() {
    if (!loadSentinel || loading || loadingMore || !hasMore) return;
    const rect = loadSentinel.getBoundingClientRect();
    if (rect.top <= window.innerHeight + 320) {
      loadMoreProducts();
    }
  }

  function toggleCsv(currentList, value, key) {
    const exists = currentList.includes(value);
    const next = exists ? currentList.filter((v) => v !== value) : [...currentList, value];
    updateQuery({ [key]: next.join(',') });
  }

  function selectPriceBucket(bucket) {
    const sameMin = String(bucket.minPrice ?? '') === minPrice;
    const sameMax = String(bucket.maxPrice ?? '') === maxPrice;
    if (sameMin && sameMax) {
      updateQuery({ minPrice: '', maxPrice: '' });
    } else {
      updateQuery({
        minPrice: bucket.minPrice ?? '',
        maxPrice: bucket.maxPrice ?? ''
      });
    }
  }

  $effect(() => {
    const cid = categoryId ? Number(categoryId) : undefined;
    api.getFilters(cid)
      .then((res) => {
        filtersData = res || { brands: [], priceBuckets: [], attributes: [] };
      })
      .catch(() => {});
  });

  $effect(() => {
    const params = buildListParams(0);
    const reqId = ++activeRequestId;
    loading = true;
    loadingMore = false;
    currentPage = 0;
    totalPages = 0;
    products = [];

    api.listProducts(params)
      .then((res) => {
        if (reqId !== activeRequestId) return;
        products = res?.content || [];
        totalElements = res?.totalElements || 0;
        totalPages = res?.totalPages || 0;
      })
      .catch(() => {
        if (reqId !== activeRequestId) return;
        products = [];
        totalElements = 0;
        totalPages = 0;
      })
      .finally(() => {
        if (reqId === activeRequestId) {
          loading = false;
        }
      });
  });

  $effect(() => {
    const el = loadSentinel;
    if (!el || loading || !hasMore) return;

    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((entry) => entry.isIntersecting)) {
          loadMoreProducts();
        }
      },
      { rootMargin: '320px 0px' }
    );
    observer.observe(el);

    return () => observer.disconnect();
  });
</script>

<div class="plp-shell">
  <!-- Sticky Lenskart Desktop V2 PLP Toolbar -->
  <section class="plp-toolbar">
    <div class="title-block">
      <div class="title-line">
        <h1>{categoryTitle}</h1>
        <span class="items-count tabular-nums">{totalElements} Items</span>
      </div>
      <nav aria-label="Breadcrumb" class="breadcrumb">
        <a href="/" onclick={(e) => { e.preventDefault(); router.navigate('/'); }}>Eyewear</a>
        <span aria-hidden="true">/</span>
        <span data-current="true">{categoryTitle}</span>
      </nav>
    </div>

    <div class="toolbar-controls">
      <div class="tryon-wrap">
        <button
          type="button"
          class="tryon-toggle"
          class:active={tryOnActive}
          aria-pressed={tryOnActive}
          aria-label="Toggle 3D Try-on"
          onclick={() => (tryOnActive = !tryOnActive)}
        >
          <span class="tryon-knob"></span>
        </button>
        <div class="ctrl-meta">
          <span class="ctrl-label">3D Try-on</span>
          <span class="ctrl-sub">{tryOnActive ? 'ACTIVE' : 'INACTIVE'}</span>
        </div>
      </div>

      <div class="sort-wrap">
        <button type="button" class="ctrl-btn" onclick={() => (sortMenuOpen = !sortMenuOpen)}>
          <span class="ctrl-label-row">
            <span>Sort by</span>
            <span class="material-symbols-outlined" aria-hidden="true">expand_more</span>
          </span>
          <span class="ctrl-sub">{activeSortLabel}</span>
        </button>

        {#if sortMenuOpen}
          <div class="sort-dropdown" role="menu" tabindex="-1" onmouseleave={() => (sortMenuOpen = false)}>
            {#each SORT_OPTIONS as opt}
              <button
                type="button"
                class:selected={sort === opt.value}
                onclick={() => {
                  sortMenuOpen = false;
                  updateQuery({ sort: opt.value });
                }}
              >
                <span>{opt.label}</span>
                {#if sort === opt.value}
                  <span class="material-symbols-outlined chk-ic" aria-hidden="true">check</span>
                {/if}
              </button>
            {/each}
          </div>
        {/if}
      </div>

      <button type="button" class="ctrl-btn" onclick={() => (filterDrawerOpen = true)}>
        <span class="ctrl-label-row">
          <span>Filters</span>
          <span class="material-symbols-outlined" aria-hidden="true">chevron_right</span>
        </span>
        <span class="ctrl-sub" class:applied={appliedFilterCount > 0}>
          {appliedFilterCount > 0 ? `${appliedFilterCount} APPLIED` : 'ALL'}
        </span>
      </button>
    </div>
  </section>

  <!-- Active Filter Chips aligned with PLP padding -->
  {#if appliedFilterCount > 0 || categoryId}
    <div class="active-chips">
      {#if q}
        <button type="button" class="chip" onclick={() => updateQuery({ q: '' })}>
          Search: {q} &times;
        </button>
      {/if}
      {#each selectedShapes as s}
        <button type="button" class="chip" onclick={() => toggleCsv(selectedShapes, s, 'frameShape')}>
          {s} &times;
        </button>
      {/each}
      {#each selectedFrameTypes as ft}
        <button type="button" class="chip" onclick={() => toggleCsv(selectedFrameTypes, ft, 'frameType')}>
          {ft.replace('_', ' ')} &times;
        </button>
      {/each}
      {#each selectedBrands as b}
        <button type="button" class="chip" onclick={() => toggleCsv(selectedBrands, b, 'brand')}>
          {b} &times;
        </button>
      {/each}
      {#if minPrice || maxPrice}
        <button type="button" class="chip" onclick={() => updateQuery({ minPrice: '', maxPrice: '' })}>
          ₹{minPrice || 0} – {maxPrice ? `₹${maxPrice}` : 'Above'} &times;
        </button>
      {/if}
      {#if appliedFilterCount > 0}
        <button type="button" class="chip clear-all" onclick={() => router.goProducts({ categoryId })}>
          Clear Filters
        </button>
      {/if}
    </div>
  {/if}

  <!-- 4-Column Product Grid -->
  {#if loading}
    <div class="plp-grid">
      {#each Array(8) as _}
        <div class="skeleton" style="height: 320px;"></div>
      {/each}
    </div>
  {:else if products.length === 0}
    <div class="empty-wrap">
      <div class="empty-state card">
        <h2>No frames match your filters</h2>
        <p>Try clearing one or more filters or search with another keyword.</p>
        <button type="button" class="btn btn-primary btn-pill" onclick={() => router.goProducts({})}>
          View All Eyewear
        </button>
      </div>
    </div>
  {:else}
    <section class="plp-grid" aria-label="Product catalog">
      {#each products as product (product.id)}
        <ProductCard {product} />
      {/each}
    </section>

    {#if hasMore || loadingMore}
      <div class="infinite-sentinel" bind:this={loadSentinel} aria-live="polite">
        {#if loadingMore}
          <div class="plp-grid loading-more-grid" aria-label="Loading more products">
            {#each Array(4) as _}
              <div class="skeleton" style="height: 320px;"></div>
            {/each}
          </div>
        {/if}
      </div>
    {/if}
  {/if}
</div>

<!-- Slide-Over Filters Drawer -->
{#if filterDrawerOpen}
  <!-- svelte-ignore a11y_click_events_have_key_events -->
  <!-- svelte-ignore a11y_no_static_element_interactions -->
  <div class="drawer-backdrop" onclick={() => (filterDrawerOpen = false)}>
    <!-- svelte-ignore a11y_no_noninteractive_element_interactions -->
    <aside class="drawer-panel" aria-label="Filters" onclick={(e) => e.stopPropagation()}>
      <div class="drawer-head">
        <h2>Filters</h2>
        <button type="button" aria-label="Close filters" onclick={() => (filterDrawerOpen = false)}>
          <span class="material-symbols-outlined" aria-hidden="true">close</span>
        </button>
      </div>

      <div class="drawer-body">
        <div class="filter-group">
          <h3>Category</h3>
          <div class="option-list">
            <label><input type="radio" name="cat" checked={!categoryId} onchange={() => updateQuery({ categoryId: '' })} /> All Categories</label>
            <label><input type="radio" name="cat" checked={categoryId === '7267'} onchange={() => updateQuery({ categoryId: '7267' })} /> Eyeglasses</label>
            <label><input type="radio" name="cat" checked={categoryId === '4062'} onchange={() => updateQuery({ categoryId: '4062' })} /> Sunglasses</label>
            <label><input type="radio" name="cat" checked={categoryId === '3361'} onchange={() => updateQuery({ categoryId: '3361', frameShape: '', frameType: '' })} /> Contact Lenses</label>
          </div>
        </div>

        {#if categoryId !== '3361'}
          <div class="filter-group">
            <h3>Frame Shape</h3>
            <div class="option-list">
              {#each FRAME_SHAPES as shape}
                <label>
                  <input
                    type="checkbox"
                    checked={selectedShapes.includes(shape)}
                    onchange={() => toggleCsv(selectedShapes, shape, 'frameShape')}
                  />
                  <span>{shape}</span>
                </label>
              {/each}
            </div>
          </div>

          <div class="filter-group">
            <h3>Frame Type</h3>
            <div class="option-list">
              {#each FRAME_TYPES as ft}
                <label>
                  <input
                    type="checkbox"
                    checked={selectedFrameTypes.includes(ft.value)}
                    onchange={() => toggleCsv(selectedFrameTypes, ft.value, 'frameType')}
                  />
                  <span>{ft.label}</span>
                </label>
              {/each}
            </div>
          </div>
        {/if}

        {#if filtersData.priceBuckets?.length}
          <div class="filter-group">
            <h3>Price</h3>
            <div class="option-list">
              {#each filtersData.priceBuckets as pb}
                {@const checked = String(pb.minPrice ?? '') === minPrice && String(pb.maxPrice ?? '') === maxPrice}
                <label>
                  <input type="checkbox" {checked} onchange={() => selectPriceBucket(pb)} />
                  <span>{pb.label}</span>
                </label>
              {/each}
            </div>
          </div>
        {/if}

        {#if filtersData.brands?.length}
          <div class="filter-group">
            <h3>Brands</h3>
            <div class="option-list">
              {#each filtersData.brands as b}
                <label>
                  <input
                    type="checkbox"
                    checked={selectedBrands.includes(b.name)}
                    onchange={() => toggleCsv(selectedBrands, b.name, 'brand')}
                  />
                  <span>{b.name}</span>
                </label>
              {/each}
            </div>
          </div>
        {/if}
      </div>

      <div class="drawer-foot">
        <button
          type="button"
          class="btn btn-outline"
          onclick={() => {
            router.goProducts({});
            filterDrawerOpen = false;
          }}
        >
          Reset
        </button>
        <button type="button" class="btn btn-primary" onclick={() => (filterDrawerOpen = false)}>
          Show {totalElements} Items
        </button>
      </div>
    </aside>
  </div>
{/if}

<style>
  .plp-shell {
    --plp-pad: var(--page-inline-pad);
    display: flex;
    width: 100%;
    max-width: var(--page-max-width);
    margin: 0 auto;
    flex-direction: column;
    background: var(--lk-surface);
  }

  .plp-toolbar {
    position: sticky;
    top: 80px;
    z-index: 20;
    display: flex;
    min-height: 128px;
    align-items: center;
    justify-content: space-between;
    gap: 32px;
    padding: 24px var(--plp-pad);
    border-bottom: 1px solid #f5f5f5;
    background: var(--lk-surface);
    flex-wrap: wrap;
  }
  .title-block {
    display: flex;
    min-width: 0;
    flex-direction: column;
    gap: 8px;
  }
  .title-line {
    display: flex;
    align-items: baseline;
    gap: 12px;
  }
  .title-line h1 {
    margin: 0;
    font-family: var(--font-display);
    font-size: clamp(36px, 2.8vw, 48px);
    font-weight: 600;
    line-height: 1.167;
    letter-spacing: -0.04em;
    color: var(--lk-on-surface);
  }
  .items-count {
    font-size: 14px;
    font-weight: 400;
    line-height: 20px;
    letter-spacing: -0.02em;
    color: #9e9e9e;
    white-space: nowrap;
  }
  .breadcrumb {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    line-height: 18px;
    letter-spacing: -0.02em;
    color: #9e9e9e;
  }
  .breadcrumb a:hover,
  .breadcrumb [data-current='true'] {
    color: #666666;
  }

  .toolbar-controls {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: flex-end;
    gap: 32px;
    padding: 4px 0;
    flex-wrap: wrap;
  }
  .tryon-wrap {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  .tryon-toggle {
    position: relative;
    width: 48px;
    height: 34px;
    flex-shrink: 0;
    border: 1.5px solid #333333;
    border-radius: 1px;
    background: var(--lk-surface);
    padding: 0;
    transition: background-color 180ms ease;
  }
  .tryon-toggle.active {
    background: #333333;
  }
  .tryon-knob {
    position: absolute;
    top: 5.5px;
    left: 6px;
    display: block;
    width: 15px;
    height: 20px;
    background: #333333;
    transition: transform 220ms cubic-bezier(0.22, 1, 0.36, 1), background-color 180ms ease;
  }
  .tryon-toggle.active .tryon-knob {
    transform: translateX(19px);
    background: #ffffff;
  }

  .sort-wrap {
    position: relative;
  }
  .ctrl-btn {
    border: none;
    background: none;
    padding: 0;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 2px;
    text-align: left;
  }
  .ctrl-meta {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }
  .ctrl-label,
  .ctrl-label-row {
    font-size: 20px;
    font-weight: 400;
    line-height: 28px;
    letter-spacing: -0.02em;
    font-feature-settings: 'case' on;
    color: #333333;
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }
  .ctrl-label-row .material-symbols-outlined {
    font-size: 20px;
  }
  .ctrl-sub {
    font-size: 14px;
    font-weight: 400;
    line-height: 16px;
    letter-spacing: 0.04em;
    text-transform: uppercase;
    color: #666666;
  }
  .ctrl-sub.applied {
    color: var(--lk-secondary);
    font-weight: 600;
  }

  .sort-dropdown {
    position: absolute;
    right: 0;
    top: calc(100% + 8px);
    width: 200px;
    padding: 20px;
    background: #ffffff;
    border: 0.5px solid #f5f5f5;
    border-radius: 1px;
    box-shadow: 0 4px 16px rgba(0, 0, 66, 0.08);
    z-index: 300;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  .sort-dropdown button {
    display: flex;
    width: 100%;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 0 0 12px;
    border: 0;
    border-bottom: 1px solid var(--lk-outline-variant);
    background: #ffffff;
    color: #333333;
    font-size: 16px;
    font-weight: 400;
    line-height: 22px;
    letter-spacing: -0.32px;
    text-align: left;
  }
  .sort-dropdown button:last-child {
    padding-bottom: 0;
    border-bottom: 0;
  }
  .sort-dropdown button.selected {
    font-weight: 600;
  }
  .sort-dropdown button:hover {
    color: #080808;
  }
  .chk-ic {
    font-size: 18px;
  }

  .active-chips {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    padding: 20px var(--plp-pad) 0;
  }
  .chip {
    border: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface-low);
    color: var(--lk-on-surface);
    padding: 6px 14px;
    font-size: 13px;
    font-weight: 600;
  }
  .chip:hover {
    border-color: var(--lk-primary);
  }
  .chip.clear-all {
    background: transparent;
    border-color: var(--lk-outline);
  }

  .plp-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 12px;
    padding: 40px var(--plp-pad);
    align-items: stretch;
  }

  .empty-wrap {
    padding: 36px var(--plp-pad);
  }
  .empty-state {
    padding: 64px 24px;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
  }
  .empty-state h2 {
    font-family: var(--font-display);
    font-size: 28px;
  }
  .empty-state p {
    color: var(--lk-on-surface-variant);
    margin-bottom: 6px;
  }

  .infinite-sentinel {
    min-height: 24px;
    width: 100%;
  }
  .loading-more-grid {
    padding-top: 0;
  }

  /* Slide-Over Filter Drawer */
  .drawer-backdrop {
    position: fixed;
    inset: 0;
    z-index: 800;
    background: rgba(8, 8, 8, 0.55);
    display: flex;
    justify-content: flex-end;
  }
  .drawer-panel {
    width: 100%;
    max-width: 380px;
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
    font-size: 22px;
    font-weight: 700;
  }
  .drawer-head button {
    border: none;
    background: none;
    color: var(--lk-on-surface-variant);
    padding: 4px;
  }
  .drawer-body {
    flex: 1;
    overflow-y: auto;
    padding: 20px 24px;
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  .filter-group h3 {
    font-size: 13px;
    font-weight: 700;
    letter-spacing: 0.5px;
    text-transform: uppercase;
    color: var(--lk-on-surface-variant);
    margin-bottom: 10px;
  }
  .option-list {
    display: flex;
    flex-direction: column;
    gap: 9px;
  }
  .option-list label {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    cursor: pointer;
  }
  .option-list input {
    accent-color: var(--lk-primary);
  }
  .drawer-foot {
    padding: 16px 24px;
    border-top: 1px solid var(--lk-outline-variant);
    display: grid;
    grid-template-columns: 1fr 1.5fr;
    gap: 10px;
  }

  @media (max-width: 1279px) {
    .plp-grid {
      grid-template-columns: repeat(3, minmax(0, 1fr));
    }
  }
  @media (max-width: 900px) {
    .plp-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
  @media (max-width: 560px) {
    .plp-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
