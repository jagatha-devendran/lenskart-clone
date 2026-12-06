import { api, getStoredToken, setStoredToken } from './api.js';

let user = $state(null);
let authReady = $state(false);
let cart = $state(null);
let wishlistIds = $state(new Set());
let wishlistItems = $state([]);
let categories = $state([]);
let toast = $state(null);
let authModal = $state({ open: false, mode: 'login', onSuccess: null });
let toastTimer = null;

export const store = {
  get user() {
    return user;
  },
  get isAuthenticated() {
    return !!user;
  },
  get authReady() {
    return authReady;
  },
  get cart() {
    return cart;
  },
  get cartCount() {
    return cart?.itemCount || 0;
  },
  get wishlistIds() {
    return wishlistIds;
  },
  get wishlistItems() {
    return wishlistItems;
  },
  get wishlistCount() {
    return wishlistItems.length;
  },
  get categories() {
    return categories;
  },
  get toast() {
    return toast;
  },
  get authModal() {
    return authModal;
  },

  showToast(message, type = 'info') {
    toast = { message, type, id: Date.now() };
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      toast = null;
    }, 3200);
  },

  clearToast() {
    toast = null;
  },

  openAuthModal(mode = 'login', onSuccess = null) {
    authModal = { open: true, mode, onSuccess };
  },

  closeAuthModal() {
    authModal = { open: false, mode: 'login', onSuccess: null };
  },

  async init() {
    try {
      categories = await api.listCategories();
    } catch {
      categories = [];
    }

    const token = getStoredToken();
    if (token) {
      try {
        user = await api.me();
        await Promise.all([this.refreshCart(), this.refreshWishlist()]);
      } catch {
        setStoredToken('');
        user = null;
      }
    }
    authReady = true;
  },

  async handleAuthSuccess(authResponse) {
    setStoredToken(authResponse.token);
    user = authResponse.user;
    await Promise.all([this.refreshCart(), this.refreshWishlist()]);
    const cb = authModal.onSuccess;
    this.closeAuthModal();
    if (typeof cb === 'function') {
      cb();
    }
  },

  logout() {
    setStoredToken('');
    user = null;
    cart = null;
    wishlistIds = new Set();
    wishlistItems = [];
    this.showToast('Signed out successfully', 'info');
  },

  async refreshCart() {
    if (!user) {
      cart = null;
      return null;
    }
    try {
      cart = await api.getCart();
    } catch {
      cart = null;
    }
    return cart;
  },

  setCart(nextCart) {
    cart = nextCart;
  },

  async refreshWishlist() {
    if (!user) {
      wishlistIds = new Set();
      wishlistItems = [];
      return;
    }
    try {
      const res = await api.getWishlist();
      wishlistItems = res?.items || [];
      wishlistIds = new Set(wishlistItems.map((i) => i.id));
    } catch {
      wishlistItems = [];
      wishlistIds = new Set();
    }
  },

  isWishlisted(productId) {
    return wishlistIds.has(productId);
  },

  async toggleWishlist(productId) {
    if (!user) {
      this.openAuthModal('login', () => this.toggleWishlist(productId));
      return;
    }
    try {
      const wasSaved = wishlistIds.has(productId);
      const res = wasSaved
        ? await api.removeWishlist(productId)
        : await api.addWishlist(productId);
      wishlistItems = res?.items || [];
      wishlistIds = new Set(wishlistItems.map((i) => i.id));
      this.showToast(wasSaved ? 'Removed from wishlist' : 'Saved to wishlist', 'success');
    } catch (err) {
      this.showToast(err.message || 'Could not update wishlist', 'error');
    }
  }
};
