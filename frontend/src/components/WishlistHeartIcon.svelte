<script>
  /** Lenskart Desktop V2 wishlist heart SVG (modules 53184 outline & 69004 filled). */
  let { filled = false, size = 28, allowFillWhenSaved = true } = $props();
</script>

{#if filled && allowFillWhenSaved}
  <svg
    xmlns="http://www.w3.org/2000/svg"
    width={size}
    height={Math.round((size * 12) / 14)}
    viewBox="0 0 14 12"
    fill="none"
    aria-hidden="true"
  >
    <path
      d="M9.40741 0C11.7556 0 13.3333 2.235 13.3333 4.32C13.3333 8.5425 6.78518 12 6.66667 12C6.54815 12 0 8.5425 0 4.32C0 2.235 1.57778 0 3.92593 0C5.27407 0 6.15556 0.6825 6.66667 1.2825C7.17778 0.6825 8.05926 0 9.40741 0Z"
      fill="#FF5E48"
    />
  </svg>
{:else}
  <svg
    xmlns="http://www.w3.org/2000/svg"
    width={size}
    height={size}
    viewBox="0 0 28 28"
    fill="none"
    aria-hidden="true"
  >
    <path
      d="M14 24.5C14 24.5 2.625 18.375 2.625 11.1562C2.625 9.58982 3.24726 8.08754 4.3549 6.9799C5.46254 5.87226 6.96482 5.25 8.53125 5.25C11.002 5.25 13.1184 6.59641 14 8.75C14.8816 6.59641 16.998 5.25 19.4688 5.25C21.0352 5.25 22.5375 5.87226 23.6451 6.9799C24.7527 8.08754 25.375 9.58982 25.375 11.1562C25.375 18.375 14 24.5 14 24.5Z"
      stroke="currentColor"
      stroke-width="1.25"
      stroke-linecap="round"
      stroke-linejoin="round"
    />
  </svg>
{/if}
