<script>
  import { router } from '../lib/router.svelte.js';
  import { store } from '../lib/store.svelte.js';
  import WishlistHeartIcon from './WishlistHeartIcon.svelte';

  let activeMenu = $state(null);
  let eyewearTab = $state('buying-for');
  let clTab = $state('lenses');
  let searchOpen = $state(false);
  let searchInput = $state('');
  let accountOpen = $state(false);

  $effect(() => {
    const q = router.query.get('q');
    if (router.pathname === '/products' && q !== null) {
      searchInput = q;
    }
  });

  function openMenu(key) {
    if (activeMenu !== key) {
      eyewearTab = 'buying-for';
      clTab = 'lenses';
    }
    activeMenu = key;
  }

  function goNav(params) {
    activeMenu = null;
    searchOpen = false;
    router.goProducts(params);
  }

  function goRoute(path) {
    activeMenu = null;
    searchOpen = false;
    accountOpen = false;
    router.navigate(path);
  }

  function submitSearch(e) {
    e.preventDefault();
    goNav({ q: searchInput.trim() });
  }

  const currentCat = $derived(router.query.get('categoryId') || '');
  const currentPath = $derived(router.pathname);

  const egShapes = [
    { label: 'Square', value: 'Square', img: '/stitch-assets/frame_hustlr_black.jpg' },
    { label: 'Rectangle', value: 'Rectangle', img: '/stitch-assets/frame_vincent_navy.jpg' },
    { label: 'Round', value: 'Round', img: '/stitch-assets/frame_women_lilac_metal.jpg' },
    { label: 'Cat Eye', value: 'Cat Eye', img: '/stitch-assets/frame_women_rose_cateye.jpg' },
    { label: 'Aviator', value: 'Round', img: '/stitch-assets/frame_metal_aviator.jpg' },
    { label: 'Geometric', value: 'Geometric', img: '/stitch-assets/frame_air_pop_crystal.jpg' },
    { label: 'Clubmaster', value: 'Clubmaster', img: '/stitch-assets/frame_rose_gold_browline.jpg' }
  ];

  const sgShapes = [
    { label: 'Square', value: 'Square', img: '/stitch-assets/frame_studio_dark_knight.jpg' },
    { label: 'Rectangle', value: 'Rectangle', img: '/stitch-assets/frame_vincent_navy.jpg' },
    { label: 'Aviator', value: 'Round', img: '/stitch-assets/frame_metal_aviator.jpg' },
    { label: 'Cat Eye', value: 'Cat Eye', img: '/stitch-assets/frame_women_rose_cateye.jpg' },
    { label: 'Geometric', value: 'Geometric', img: '/stitch-assets/frame_air_pop_crystal.jpg' },
    { label: 'Round', value: 'Round', img: '/stitch-assets/frame_women_lilac_metal.jpg' },
    { label: 'Clubmaster', value: 'Clubmaster', img: '/stitch-assets/frame_rose_gold_browline.jpg' }
  ];

  const egBrands = [
    { label: 'Lenskart Hustlr', img: '/stitch-assets/frame_hustlr_black.jpg' },
    { label: 'Vincent Chase', img: '/stitch-assets/frame_vincent_navy.jpg' },
    { label: 'John Jacobs', img: '/stitch-assets/frame_john_jacobs_tortoise.jpg' },
    { label: 'Lenskart Air', img: '/stitch-assets/frame_air_pop_crystal.jpg' },
    { label: 'OWNDAYS', img: '/stitch-assets/frame_studio_dark_knight.jpg' },
    { label: 'Fossil', img: '/stitch-assets/frame_metal_aviator.jpg' }
  ];
</script>

<!-- svelte-ignore a11y_no_static_element_interactions -->
<header id="site-header" class="site-header" onmouseleave={() => (activeMenu = null)}>
  <div class="container header-inner">
    <div class="header-left">
      <a
        href="/"
        aria-label="Lenskart Home"
        class="brand-logo"
        onclick={(e) => {
          e.preventDefault();
          goRoute('/');
        }}
      >
        <img src="/har-assets/logo.svg" alt="Lenskart" class="brand-logo-img" />
      </a>

      <nav aria-label="Primary" class="primary-nav">
        <button
          type="button"
          class="nav-trigger"
          class:active={activeMenu === 'eyeglasses' || (currentPath === '/products' && currentCat === '7267')}
          onmouseenter={() => openMenu('eyeglasses')}
          onclick={() => openMenu('eyeglasses')}
        >
          Eyeglasses
        </button>
        <button
          type="button"
          class="nav-trigger"
          class:active={activeMenu === 'sunglasses' || (currentPath === '/products' && currentCat === '4062')}
          onmouseenter={() => openMenu('sunglasses')}
          onclick={() => openMenu('sunglasses')}
        >
          Sunglasses
        </button>
        <button
          type="button"
          class="nav-trigger"
          class:active={activeMenu === 'contact-lenses' || (currentPath === '/products' && currentCat === '3361')}
          onmouseenter={() => openMenu('contact-lenses')}
          onclick={() => openMenu('contact-lenses')}
        >
          Contact Lenses
        </button>
        <button
          type="button"
          class="nav-trigger"
          class:active={activeMenu === 'stores' || currentPath === '/stores'}
          onmouseenter={() => openMenu('stores')}
          onclick={() => openMenu('stores')}
        >
          Stores
        </button>
        <button
          type="button"
          class="nav-trigger"
          class:active={activeMenu === 'try-at-home' || currentPath === '/try-at-home'}
          onmouseenter={() => openMenu('try-at-home')}
          onclick={() => openMenu('try-at-home')}
        >
          Try @ Home
        </button>
      </nav>
    </div>

    <div class="header-right">
      <button type="button" id="open-search-btn" class="search-trigger" onclick={() => { activeMenu = null; searchOpen = true; }}>
        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <circle cx="11" cy="11" r="7" />
          <path d="M20 20L16.2 16.2" />
        </svg>
        <span>Search</span>
      </button>

      <button
        type="button"
        aria-label="Wishlist"
        class="icon-btn"
        onclick={() => {
          if (store.isAuthenticated) goRoute('/wishlist');
          else store.openAuthModal('login', () => goRoute('/wishlist'));
        }}
      >
        <WishlistHeartIcon allowFillWhenSaved={false} size={26} />
        {#if store.wishlistCount > 0}
          <span class="count-dot tabular-nums">{store.wishlistCount}</span>
        {/if}
      </button>

      <button type="button" aria-label="Shopping Cart" class="icon-btn" onclick={() => goRoute('/cart')}>
        <svg xmlns="http://www.w3.org/2000/svg" width="26" height="26" viewBox="0 0 28 28" fill="none" aria-hidden="true">
          <path d="M20.5625 20.125H9.97172C9.56189 20.1249 9.16508 19.981 8.85047 19.7184C8.53586 19.4558 8.32341 19.091 8.25016 18.6878L5.32984 2.625H2.625" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
          <path d="M10.0625 24.5C11.2706 24.5 12.25 23.5206 12.25 22.3125C12.25 21.1044 11.2706 20.125 10.0625 20.125C8.85438 20.125 7.875 21.1044 7.875 22.3125C7.875 23.5206 8.85438 24.5 10.0625 24.5Z" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
          <path d="M20.5625 24.5C21.7706 24.5 22.75 23.5206 22.75 22.3125C22.75 21.1044 21.7706 20.125 20.5625 20.125C19.3544 20.125 18.375 21.1044 18.375 22.3125C18.375 23.5206 19.3544 24.5 20.5625 24.5Z" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
          <path d="M7.71641 15.75H21.4484C21.8583 15.7499 22.2551 15.606 22.5697 15.3434C22.8843 15.0808 23.0967 14.716 23.17 14.3128L24.5 7H6.125" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        {#if store.cartCount > 0}
          <span class="count-dot tabular-nums">{store.cartCount}</span>
        {/if}
      </button>

      <div class="account-wrap">
        <button
          type="button"
          id="open-auth-btn"
          aria-label="Sign In or Account"
          class="icon-btn"
          onclick={() => {
            if (store.isAuthenticated) {
              accountOpen = !accountOpen;
            } else {
              store.openAuthModal('login');
            }
          }}
        >
          <svg xmlns="http://www.w3.org/2000/svg" width="26" height="26" viewBox="0 0 28 28" fill="none" aria-hidden="true">
            <path d="M14 17.5C17.866 17.5 21 14.366 21 10.5C21 6.63401 17.866 3.5 14 3.5C10.134 3.5 7 6.63401 7 10.5C7 14.366 10.134 17.5 14 17.5Z" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
            <path d="M3.5 23.625C5.61859 19.9642 9.46641 17.5 14 17.5C18.5336 17.5 22.3814 19.9642 24.5 23.625" stroke="currentColor" stroke-width="1.25" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </button>

        {#if store.isAuthenticated && accountOpen}
          <div class="account-dropdown" role="menu" tabindex="-1" onmouseleave={() => (accountOpen = false)}>
            <div class="acct-head">
              <span class="material-symbols-outlined" aria-hidden="true">person</span>
              <strong>{store.user.name}</strong>
            </div>
            <nav aria-label="Account" class="acct-links">
              <button type="button" onclick={() => goRoute('/orders')}>
                <span>My Orders</span>
                <span class="material-symbols-outlined chev" aria-hidden="true">chevron_right</span>
              </button>
              <button type="button" onclick={() => goRoute('/wishlist')}>
                <span>My Wishlist</span>
                <span class="material-symbols-outlined chev" aria-hidden="true">chevron_right</span>
              </button>
              <button type="button" onclick={() => goRoute('/account')}>
                <span>Account Information</span>
                <span class="material-symbols-outlined chev" aria-hidden="true">chevron_right</span>
              </button>
              <button type="button" onclick={() => goRoute('/account')}>
                <span>Address Book</span>
                <span class="material-symbols-outlined chev" aria-hidden="true">chevron_right</span>
              </button>
              <button
                type="button"
                class="logout-item"
                onclick={() => {
                  accountOpen = false;
                  store.logout();
                  goRoute('/');
                }}
              >
                Logout
              </button>
            </nav>
          </div>
        {/if}
      </div>
    </div>
  </div>

  <!-- Lenskart Desktop V2 Transparent Black Mega-Menu Overlay -->
  {#if activeMenu}
    <div id="mega-menu-backdrop" class="mega-backdrop">
      <div class="mega-shell">
        <div class="mega-close-row">
          <button type="button" id="close-mega-menu-btn" aria-label="Close navigation menu" class="mega-close" onclick={() => (activeMenu = null)}>
            <span class="material-symbols-outlined" aria-hidden="true">close</span>
          </button>
        </div>

        {#if activeMenu === 'eyeglasses' || activeMenu === 'sunglasses'}
          {@const catId = activeMenu === 'sunglasses' ? 4062 : 7267}
          {@const shapesList = activeMenu === 'sunglasses' ? sgShapes : egShapes}
          <div class="mega-layout">
            <div class="mega-tabs">
              <button
                type="button"
                class:selected={eyewearTab === 'buying-for'}
                onmouseenter={() => (eyewearTab = 'buying-for')}
                onclick={() => (eyewearTab = 'buying-for')}
              >
                <span>Buying for</span>
                <span class="tab-line"></span>
              </button>
              <button
                type="button"
                class:selected={eyewearTab === 'by-shape'}
                onmouseenter={() => (eyewearTab = 'by-shape')}
                onclick={() => (eyewearTab = 'by-shape')}
              >
                <span>By Shape</span>
                <span class="tab-line"></span>
              </button>
              <button
                type="button"
                class:selected={eyewearTab === 'by-brand'}
                onmouseenter={() => (eyewearTab = 'by-brand')}
                onclick={() => (eyewearTab = 'by-brand')}
              >
                <span>By Brand</span>
                <span class="tab-line"></span>
              </button>
              <button
                type="button"
                class:selected={eyewearTab === 'special'}
                onmouseenter={() => (eyewearTab = 'special')}
                onclick={() => (eyewearTab = 'special')}
              >
                <span>{activeMenu === 'sunglasses' ? 'Powered Sunglasses' : 'Special Powers'}</span>
                <span class="tab-line"></span>
              </button>
            </div>

            <div class="mega-right">
              {#if eyewearTab === 'buying-for'}
                <div class="mega-section">
                  <h2 class="mega-sec-title">
                    {activeMenu === 'sunglasses' ? 'Sunglasses For' : 'Eyeglasses For'}
                  </h2>
                  <div class="mega-cards-row">
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: catId })}>
                      <div class="lk-mega-img photo"><img src="/stitch-assets/menu_men.jpg" alt="Men Eyewear" /></div>
                      <span class="lk-mega-label">
                        <span>Men</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: catId })}>
                      <div class="lk-mega-img photo"><img src="/stitch-assets/menu_women.jpg" alt="Women Eyewear" /></div>
                      <span class="lk-mega-label">
                        <span>Women</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: catId, q: 'Kids' })}>
                      <div class="lk-mega-img photo"><img src="/stitch-assets/menu_kids.jpg" alt="Kids Eyewear" /></div>
                      <span class="lk-mega-label">
                        <span>Kids</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                  </div>
                </div>
              {:else if eyewearTab === 'by-shape'}
                <div class="mega-section">
                  <h2 class="mega-sec-title">Shop By Shape</h2>
                  <div class="mega-cards-row">
                    {#each shapesList as shape}
                      <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: catId, frameShape: shape.value })}>
                        <div class="lk-mega-img studio"><img src={shape.img} alt={shape.label} /></div>
                        <span class="lk-mega-label">
                          <span>{shape.label}</span>
                          <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                        </span>
                      </button>
                    {/each}
                  </div>
                </div>
              {:else if eyewearTab === 'by-brand'}
                <div class="mega-section">
                  <h2 class="mega-sec-title">House of Brands</h2>
                  <div class="mega-cards-row">
                    {#each egBrands as b}
                      <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: catId, brand: b.label })}>
                        <div class="lk-mega-img studio"><img src={b.img} alt={b.label} /></div>
                        <span class="lk-mega-label">
                          <span>{b.label}</span>
                          <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                        </span>
                      </button>
                    {/each}
                  </div>
                </div>
              {:else}
                <div class="mega-section">
                  <h2 class="mega-sec-title">
                    {activeMenu === 'sunglasses' ? 'Powered Sunglasses' : 'Special Powers & Frame Types'}
                  </h2>
                  <div class="mega-spec-row">
                    <button type="button" class="lk-spec-tile" onclick={() => goNav({ categoryId: catId, frameType: 'full_rim' })}>
                      <strong>{activeMenu === 'sunglasses' ? 'Single Vision Powered' : 'Blue Cut Lenses'}</strong>
                      <span>{activeMenu === 'sunglasses' ? 'Prescription UV400 tinted lenses' : 'Screen & digital protection'}</span>
                    </button>
                    <button type="button" class="lk-spec-tile" onclick={() => goNav({ categoryId: catId, frameType: 'half_rim' })}>
                      <strong>{activeMenu === 'sunglasses' ? 'Polarized Powered' : 'Progressive'}</strong>
                      <span>{activeMenu === 'sunglasses' ? 'Glare-free outdoor clarity' : 'Seamless multifocal vision'}</span>
                    </button>
                    <button type="button" class="lk-spec-tile" onclick={() => goNav({ categoryId: catId, frameType: 'rimless' })}>
                      <strong>Rimless &amp; Reading</strong>
                      <span>Featherlight everyday precision</span>
                    </button>
                  </div>
                </div>
              {/if}
            </div>
          </div>
        {:else if activeMenu === 'contact-lenses'}
          <div class="mega-layout">
            <div class="mega-tabs">
              <button
                type="button"
                class:selected={clTab === 'lenses'}
                onmouseenter={() => (clTab = 'lenses')}
                onclick={() => (clTab = 'lenses')}
              >
                <span>Contact Lenses</span>
                <span class="tab-line"></span>
              </button>
              <button
                type="button"
                class:selected={clTab === 'solutions'}
                onmouseenter={() => (clTab = 'solutions')}
                onclick={() => (clTab = 'solutions')}
              >
                <span>Solution / Accessories</span>
                <span class="tab-line"></span>
              </button>
            </div>

            <div class="mega-right">
              {#if clTab === 'lenses'}
                <div class="mega-section">
                  <h2 class="mega-sec-title">Clear Contacts <span>/ Starting from ₹319</span></h2>
                  <div class="mega-cards-row">
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361 })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_aqualens_24h.jpg" alt="Distance Power" /></div>
                      <span class="lk-mega-label">
                        <span>Distance Power</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361, q: 'Toric' })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_soflens_59.jpg" alt="Toric/Cylindrical" /></div>
                      <span class="lk-mega-label">
                        <span>Toric/Cylindrical</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361, brand: 'Acuvue' })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_acuvue_moist.jpg" alt="Multi-Focal" /></div>
                      <span class="lk-mega-label">
                        <span>Multi-Focal</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361 })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_air_optix.jpg" alt="All Powers" /></div>
                      <span class="lk-mega-label">
                        <span>All Powers</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                  </div>
                </div>

                <div class="mega-section">
                  <h2 class="mega-sec-title">Colour Contacts <span>/ Starting from ₹189</span></h2>
                  <div class="mega-cards-row">
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361, brand: 'Alcon Freshlook' })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_aqualens_24h.jpg" alt="Zero Power" /></div>
                      <span class="lk-mega-label">
                        <span>Zero Power</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361, brand: 'Bausch & Lomb' })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_acuvue_moist.jpg" alt="With Power" /></div>
                      <span class="lk-mega-label">
                        <span>With Power</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                    <button type="button" class="lk-mega-card" onclick={() => goNav({ categoryId: 3361, brand: 'Aqualens' })}>
                      <div class="lk-mega-img studio"><img src="/stitch-assets/lens_air_optix.jpg" alt="Colour Combos" /></div>
                      <span class="lk-mega-label">
                        <span>Colour Combos</span>
                        <span class="material-symbols-outlined arrow-ic" aria-hidden="true">arrow_forward</span>
                      </span>
                    </button>
                  </div>
                </div>
              {:else}
                <div class="mega-section">
                  <h2 class="mega-sec-title">Solutions &amp; Care</h2>
                  <div class="mega-spec-row">
                    <button type="button" class="lk-spec-tile" onclick={() => goNav({ categoryId: 3361, q: 'Solution' })}>
                      <strong>Lens Solution</strong>
                      <span>Multipurpose disinfecting bottles</span>
                    </button>
                    <button type="button" class="lk-spec-tile" onclick={() => goNav({ categoryId: 3361 })}>
                      <strong>Cases &amp; Eye Drops</strong>
                      <span>Hydrating drops &amp; travel kits</span>
                    </button>
                  </div>
                </div>
              {/if}
            </div>
          </div>
        {:else if activeMenu === 'stores'}
          <div class="mega-stores-layout">
            <div class="stores-left">
              <div class="stores-copy">
                <h2>Visit us in store</h2>
                <span class="stores-badge">2500 + Stores</span>
                <p>Explore, try on and find your perfect pair with expert help.</p>
              </div>
              <button type="button" class="mega-underline-cta" onclick={() => goRoute('/stores')}>
                <span>Find Stores</span>
                <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
              </button>
            </div>
            <div class="stores-right">
              <h3>Find Us Near You</h3>
              <button type="button" class="stores-visual" onclick={() => goRoute('/stores')}>
                <img src="/stitch-assets/store_front_hero.jpg" alt="Lenskart Storefront" />
                <div class="stores-perks-overlay">
                  <div>
                    <span class="material-symbols-outlined" aria-hidden="true">visibility</span>
                    <strong>Free Eye Test</strong>
                    <span>Done by Professionals</span>
                  </div>
                  <div>
                    <span class="material-symbols-outlined" aria-hidden="true">eyeglasses</span>
                    <strong>Free Lens Replacement</strong>
                    <span>For any power or frame</span>
                  </div>
                  <div>
                    <span class="material-symbols-outlined" aria-hidden="true">build</span>
                    <strong>Repair &amp; Fixes</strong>
                    <span>For all frames</span>
                  </div>
                </div>
              </button>
            </div>
          </div>
        {:else if activeMenu === 'try-at-home'}
          <div class="mega-stores-layout">
            <div class="stores-left">
              <div class="stores-copy">
                <h2>At Home Services</h2>
                <p>12-step eye checkup and 150+ frames brought to your doorstep.</p>
              </div>
              <button type="button" class="mega-underline-cta" onclick={() => goRoute('/stores')}>
                <span>Book Appointment</span>
                <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
              </button>
            </div>
            <div class="stores-right">
              <h3>Home Eye-Test &amp; Trial</h3>
              <button type="button" class="stores-visual" onclick={() => goRoute('/stores')}>
                <img src="/stitch-assets/home_eye_test.jpg" alt="At Home Eye Checkup" />
                <div class="stores-perks-overlay">
                  <div>
                    <span class="material-symbols-outlined" aria-hidden="true">fact_check</span>
                    <strong>12 Steps Eye Checkup</strong>
                    <span>Certified optometrists</span>
                  </div>
                  <div>
                    <span class="material-symbols-outlined" aria-hidden="true">biotech</span>
                    <strong>Latest Equipment</strong>
                    <span>Portable clinical precision</span>
                  </div>
                  <div>
                    <span class="material-symbols-outlined" aria-hidden="true">eyeglasses</span>
                    <strong>Try 150+ Frames</strong>
                    <span>In the comfort of home</span>
                  </div>
                </div>
              </button>
            </div>
          </div>
        {/if}
      </div>
    </div>
  {/if}
</header>

<!-- Full-Screen Dark Editorial Search Overlay -->
{#if searchOpen}
  <div class="search-overlay" role="dialog" aria-modal="true" aria-label="Search Lenskart">
    <div class="container search-inner">
      <div class="search-head">
        <h2>Search Lenskart</h2>
        <button type="button" aria-label="Close search" class="mega-close" onclick={() => (searchOpen = false)}>
          <span class="material-symbols-outlined" aria-hidden="true">close</span>
        </button>
      </div>

      <form class="search-input-line" onsubmit={submitSearch}>
        <input
          type="search"
          placeholder="Looking for a product, brand, or category?"
          bind:value={searchInput}
        />
        <button type="submit" aria-label="Submit search">
          <span class="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
        </button>
      </form>

      <div class="search-suggestions">
        <span class="sugg-label">Trending Searches</span>
        {#each [
          { label: 'Hustlr Collection', params: { brand: 'Lenskart Hustlr' } },
          { label: 'John Jacobs Eyeglasses', params: { brand: 'John Jacobs' } },
          { label: 'Vincent Chase Cat Eye', params: { brand: 'Vincent Chase', frameShape: 'Cat Eye' } },
          { label: 'Spherical Contact Lenses', params: { categoryId: 3361 } }
        ] as item}
          <button type="button" class="sugg-row" onclick={() => goNav(item.params)}>
            <span class="material-symbols-outlined" aria-hidden="true">search</span>
            <span>{item.label}</span>
          </button>
        {/each}
      </div>
    </div>
  </div>
{/if}

<style>
  .site-header {
    position: sticky;
    top: 0;
    z-index: 400;
    background: var(--lk-surface);
    border-bottom: 1px solid var(--lk-outline-variant);
  }
  .header-inner {
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 28px;
  }
  .header-left {
    display: flex;
    align-items: center;
    gap: 32px;
  }
  .brand-logo {
    display: flex;
    align-items: center;
    flex-shrink: 0;
  }
  .brand-logo-img {
    height: 44px;
    width: auto;
  }
  .primary-nav {
    display: flex;
    align-items: center;
    gap: 28px;
  }
  .nav-trigger {
    border: none;
    background: none;
    padding: 8px 0;
    font-size: var(--fs-title-md);
    line-height: var(--lh-title-md);
    font-weight: 400;
    letter-spacing: -0.02em;
    color: var(--lk-on-surface-variant);
    border-bottom: 2px solid transparent;
    transition: color 120ms ease-out, border-color 120ms ease-out;
    white-space: nowrap;
  }
  .nav-trigger:hover,
  .nav-trigger.active {
    color: var(--lk-on-surface);
  }
  .nav-trigger.active {
    border-bottom-color: var(--lk-primary);
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 18px;
  }
  .search-trigger {
    display: flex;
    align-items: center;
    gap: 8px;
    border: none;
    border-bottom: 1px solid var(--lk-outline);
    background: transparent;
    padding: 0 0 6px;
    width: 210px;
    text-align: left;
    color: var(--lk-on-surface-variant);
    font-size: var(--fs-body-md);
    line-height: var(--lh-body-md);
    transition: border-color 120ms ease-out;
  }
  .search-trigger:hover {
    border-bottom-color: var(--lk-primary);
    color: var(--lk-on-surface);
  }
  .icon-btn {
    position: relative;
    border: none;
    background: none;
    padding: 6px;
    color: var(--lk-on-surface);
    display: grid;
    place-items: center;
  }
  .icon-btn:hover {
    opacity: 0.72;
  }
  .count-dot {
    position: absolute;
    top: -2px;
    right: -2px;
    width: 20px;
    height: 20px;
    border-radius: 9999px;
    background: var(--lk-primary);
    color: var(--lk-on-primary);
    font-size: var(--fs-label-sm);
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .account-wrap {
    position: relative;
  }
  .account-dropdown {
    position: absolute;
    right: 0;
    top: 48px;
    width: 290px;
    background: var(--lk-surface);
    border: 1px solid var(--lk-outline-variant);
    box-shadow: 0 20px 44px rgba(0, 0, 0, 0.14);
    z-index: 500;
  }
  .acct-head {
    padding: 14px 16px;
    border-bottom: 1px solid var(--lk-outline-variant);
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: var(--fs-title-sm);
    color: var(--lk-on-surface);
  }
  .acct-links {
    display: flex;
    flex-direction: column;
  }
  .acct-links button {
    border: none;
    border-bottom: 1px solid var(--lk-outline-variant);
    background: var(--lk-surface);
    padding: 12px 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    text-align: left;
    font-size: var(--fs-body-sm);
    color: var(--lk-on-surface);
  }
  .acct-links button:last-child {
    border-bottom: none;
  }
  .acct-links button:hover {
    background: var(--lk-surface-low);
  }
  .acct-links .chev {
    font-size: 18px;
    color: var(--lk-on-surface-variant);
  }
  .acct-links .logout-item {
    color: var(--lk-error);
    font-weight: 600;
  }

  /* Lenskart Desktop V2 Transparent Black Mega Menu Overlay */
  .mega-backdrop {
    position: fixed;
    inset: 0;
    top: 80px;
    z-index: 1100;
    overflow-y: auto;
    overscroll-behavior: contain;
    background-color: rgba(8, 8, 8, 0.8);
    backdrop-filter: blur(6px);
    -webkit-backdrop-filter: blur(6px);
    color: #ffffff;
  }
  .mega-shell {
    width: 100%;
    max-width: var(--page-max-width);
    margin: 0 auto;
    padding: 20px clamp(24px, 4.63vw, 80px) 64px;
  }
  .mega-close-row {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 12px;
  }
  .mega-close {
    border: none;
    background: none;
    color: #ffffff;
    width: 40px;
    height: 40px;
    display: grid;
    place-items: center;
  }
  .mega-layout {
    display: flex;
    align-items: flex-start;
    gap: clamp(24px, 7vw, 120px);
  }
  .mega-tabs {
    display: flex;
    flex-direction: column;
    gap: 20px;
    width: clamp(220px, 26vw, 340px);
    flex-shrink: 0;
    padding-top: 12px;
  }
  .mega-tabs button {
    display: flex;
    flex-direction: column;
    gap: 18px;
    width: 100%;
    padding: 0;
    border: none;
    background: none;
    text-align: left;
  }
  .mega-tabs button > span:first-child {
    display: block;
    font-family: var(--font-display);
    font-weight: 600;
    font-size: clamp(24px, 2.08vw, 36px);
    line-height: 1.33;
    letter-spacing: -1.2px;
    color: #9e9e9e;
    transition: color 150ms ease, padding-left 150ms ease;
  }
  .mega-tabs button:hover > span:first-child,
  .mega-tabs button.selected > span:first-child {
    color: #ffffff;
  }
  .mega-tabs button.selected > span:first-child {
    padding-left: 12px;
  }
  .tab-line {
    display: block;
    width: 100%;
    height: 1px;
    background-color: rgba(255, 255, 255, 0.24);
  }
  .mega-tabs button.selected .tab-line {
    height: 1.5px;
    background-color: #ffffff;
  }

  .mega-right {
    flex: 1 0 0;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 48px;
  }
  .mega-section {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  .mega-sec-title {
    font-weight: 600;
    font-size: clamp(16px, 1.39vw, 24px);
    line-height: 1.17;
    letter-spacing: 2.4px;
    text-transform: uppercase;
    color: #ffffff;
  }
  .mega-sec-title span {
    font-weight: 400;
    color: #cccccc;
    letter-spacing: 0.96px;
  }
  .mega-cards-row {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-start;
    gap: 20px;
  }
  .lk-mega-card {
    border: none;
    background: none;
    padding: 0;
    display: flex;
    flex-direction: column;
    gap: 14px;
    width: min(236px, 100%);
    min-width: 0;
    text-align: left;
  }
  .lk-mega-img {
    position: relative;
    width: 100%;
    aspect-ratio: 1 / 1;
    overflow: hidden;
    box-shadow: 0 0 4px rgba(0, 0, 66, 0.1);
  }
  .lk-mega-img::after {
    content: '';
    position: absolute;
    inset: 0;
    border: 1px solid transparent;
    pointer-events: none;
    transition: border-color 150ms ease;
  }
  .lk-mega-card:hover .lk-mega-img::after {
    border-color: #ffffff;
  }
  .lk-mega-img.photo img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 200ms var(--ease-state);
  }
  .lk-mega-img.studio {
    background: var(--lk-surface-low);
    padding: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .lk-mega-img.studio img {
    width: 100%;
    height: 100%;
    object-fit: contain;
    transition: transform 200ms var(--ease-state);
  }
  .lk-mega-card:hover img {
    transform: scale(1.04);
  }
  .lk-mega-label {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
    font-size: 16px;
    line-height: 20px;
    letter-spacing: 0.64px;
    text-transform: uppercase;
    color: #ffffff;
  }
  .lk-mega-label .arrow-ic {
    font-size: 20px;
    opacity: 0;
    transform: translateX(-4px);
    transition: opacity 150ms ease, transform 150ms ease;
  }
  .lk-mega-card:hover .arrow-ic {
    opacity: 1;
    transform: translateX(0);
  }

  .mega-spec-row {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
  }
  .lk-spec-tile {
    width: min(260px, 100%);
    padding: 20px;
    border: 1px solid rgba(255, 255, 255, 0.24);
    background: rgba(255, 255, 255, 0.08);
    text-align: left;
    display: flex;
    flex-direction: column;
    gap: 6px;
    color: #ffffff;
  }
  .lk-spec-tile:hover {
    border-color: #ffffff;
  }
  .lk-spec-tile strong {
    font-family: var(--font-display);
    font-size: 22px;
  }
  .lk-spec-tile span {
    font-size: 14px;
    color: #cccccc;
  }

  /* Stores & Try @ Home Transparent Black Panel */
  .mega-stores-layout {
    display: flex;
    align-items: stretch;
    justify-content: space-between;
    gap: clamp(24px, 6vw, 96px);
  }
  .stores-left {
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    width: clamp(240px, 28vw, 380px);
    flex-shrink: 0;
    gap: 28px;
  }
  .stores-copy {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  .stores-copy h2 {
    font-family: var(--font-display);
    font-weight: 500;
    font-size: clamp(36px, 3.3vw, 56px);
    line-height: 1.125;
    letter-spacing: -2px;
    color: #ffffff;
  }
  .stores-badge {
    align-self: flex-start;
    padding: 6px 12px;
    background: #0a8367;
    color: #ffffff;
    font-size: 16px;
    font-weight: 600;
    letter-spacing: 1.8px;
    text-transform: uppercase;
  }
  .stores-copy p {
    font-size: clamp(18px, 1.39vw, 22px);
    line-height: 1.35;
    color: #cccccc;
  }
  .mega-underline-cta {
    align-self: flex-start;
    border: none;
    border-bottom: 1px solid #ffffff;
    background: none;
    color: #ffffff;
    padding-bottom: 6px;
    display: inline-flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    font-weight: 700;
    letter-spacing: 0.6px;
    text-transform: uppercase;
  }
  .stores-right {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .stores-right h3 {
    font-size: 18px;
    font-weight: 600;
    letter-spacing: 1.8px;
    text-transform: uppercase;
    color: #ffffff;
  }
  .stores-visual {
    position: relative;
    border: 1px solid rgba(255, 255, 255, 0.2);
    padding: 0;
    background: none;
    width: 100%;
    height: 360px;
    overflow: hidden;
  }
  .stores-visual img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .stores-perks-overlay {
    position: absolute;
    inset: auto 0 0 0;
    background: linear-gradient(to top, rgba(8, 8, 8, 0.92), rgba(8, 8, 8, 0.55) 70%, transparent);
    padding: 28px 24px 20px;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    color: #ffffff;
  }
  .stores-perks-overlay > div {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 4px;
  }
  .stores-perks-overlay strong {
    font-size: 14px;
    font-weight: 700;
    letter-spacing: 1.2px;
    text-transform: uppercase;
  }
  .stores-perks-overlay span:last-child {
    font-size: 13px;
    color: #cccccc;
  }

  /* Search Overlay */
  .search-overlay {
    position: fixed;
    inset: 0;
    z-index: 1200;
    background-color: rgba(8, 8, 8, 0.85);
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
    color: #ffffff;
    overflow-y: auto;
  }
  .search-inner {
    padding-top: 48px;
    padding-bottom: 48px;
    display: flex;
    flex-direction: column;
    gap: 28px;
  }
  .search-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .search-head h2 {
    font-family: var(--font-display);
    font-size: clamp(32px, 3vw, 48px);
    font-weight: 500;
  }
  .search-input-line {
    display: flex;
    align-items: center;
    gap: 12px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.4);
    padding-bottom: 12px;
  }
  .search-input-line input {
    flex: 1;
    border: none;
    background: transparent;
    color: #ffffff;
    font-size: 22px;
    font-weight: 400;
    outline: none;
  }
  .search-input-line input::placeholder {
    color: #9e9e9e;
  }
  .search-input-line button {
    border: none;
    background: none;
    color: #ffffff;
    padding: 4px;
  }
  .search-suggestions {
    display: flex;
    flex-direction: column;
  }
  .sugg-label {
    font-size: 13px;
    font-weight: 600;
    letter-spacing: 0.8px;
    text-transform: uppercase;
    color: #9e9e9e;
    margin-bottom: 8px;
  }
  .sugg-row {
    border: none;
    border-bottom: 1px solid rgba(255, 255, 255, 0.18);
    background: none;
    color: #ffffff;
    padding: 14px 0;
    display: flex;
    align-items: center;
    gap: 12px;
    text-align: left;
    font-size: 16px;
  }
  .sugg-row:hover {
    opacity: 0.78;
  }

  @media (max-width: 960px) {
    .primary-nav {
      display: none;
    }
    .search-trigger {
      width: auto;
      border-bottom: none;
    }
    .search-trigger span:last-child {
      display: none;
    }
    .mega-layout,
    .mega-stores-layout {
      flex-direction: column;
    }
    .mega-tabs,
    .stores-left {
      width: 100%;
    }
    .lk-mega-card {
      width: 46%;
    }
  }
</style>
