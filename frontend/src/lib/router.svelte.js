function parseLocation() {
  return {
    pathname: window.location.pathname || '/',
    search: window.location.search || ''
  };
}

let current = $state(parseLocation());

if (typeof window !== 'undefined') {
  window.addEventListener('popstate', () => {
    current = parseLocation();
  });
}

export const router = {
  get pathname() {
    return current.pathname;
  },
  get search() {
    return current.search;
  },
  get query() {
    return new URLSearchParams(current.search);
  },
  navigate(to, { replace = false } = {}) {
    if (typeof window === 'undefined') return;
    const url = new URL(to, window.location.origin);
    const next = url.pathname + url.search;
    if (replace) {
      window.history.replaceState({}, '', next);
    } else {
      window.history.pushState({}, '', next);
    }
    current = parseLocation();
    window.scrollTo({ top: 0, behavior: 'instant' });
  },
  goProducts(params = {}) {
    const qs = new URLSearchParams();
    for (const [k, v] of Object.entries(params)) {
      if (v !== undefined && v !== null && v !== '') {
        qs.set(k, String(v));
      }
    }
    const queryStr = qs.toString();
    this.navigate(`/products${queryStr ? `?${queryStr}` : ''}`);
  }
};
