<script>
  let { src = '', alt = 'Lenskart eyewear', className = '', classification = 'eyeglasses' } = $props();
  let failed = $state(false);

  $effect(() => {
    src;
    failed = false;
  });

  const showImg = $derived(Boolean(src && src.trim() && !failed));
</script>

{#if showImg}
  <img
    {src}
    {alt}
    class={className}
    loading="lazy"
    onerror={() => (failed = true)}
  />
{:else}
  <div class="fallback-wrap {className}" aria-label={alt}>
    {#if classification === 'contact_lens' || classification === 'contact_lens_solution'}
      <svg viewBox="0 0 160 90" class="fallback-svg" fill="none">
        <circle cx="56" cy="45" r="24" stroke="#111111" stroke-width="2.2" fill="#FFFFFF" />
        <circle cx="56" cy="45" r="12" stroke="#006C46" stroke-width="1.8" />
        <circle cx="104" cy="45" r="24" stroke="#111111" stroke-width="2.2" fill="#FFFFFF" />
        <circle cx="104" cy="45" r="12" stroke="#006C46" stroke-width="1.8" />
      </svg>
    {:else}
      <svg viewBox="0 0 200 80" class="fallback-svg" fill="none">
        <rect x="18" y="20" width="66" height="42" rx="14" stroke="#111111" stroke-width="3" fill="#FFFFFF" />
        <rect x="116" y="20" width="66" height="42" rx="14" stroke="#111111" stroke-width="3" fill="#FFFFFF" />
        <path d="M84 36C92 30 108 30 116 36" stroke="#111111" stroke-width="3" stroke-linecap="round" />
        <path d="M18 33L6 29M182 33L194 29" stroke="#111111" stroke-width="3" stroke-linecap="round" />
      </svg>
    {/if}
    <span>{alt}</span>
  </div>
{/if}

<style>
  .fallback-wrap {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 16px;
    background: var(--lk-surface-low);
    color: var(--lk-on-surface-variant);
    text-align: center;
  }
  .fallback-svg {
    width: 64%;
    max-width: 140px;
    opacity: 0.72;
  }
  .fallback-wrap span {
    font-size: 11px;
    line-height: 14px;
    max-width: 90%;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
</style>
