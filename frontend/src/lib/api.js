const TOKEN_KEY = 'lk_jwt_token';

export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY) || '';
}

export function setStoredToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

export class ApiError extends Error {
  constructor(status, message, data = null) {
    super(message || 'Request failed');
    this.status = status;
    this.data = data;
  }
}

async function request(path, options = {}) {
  const token = getStoredToken();
  const headers = {
    Accept: 'application/json',
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers
  };

  const res = await fetch(path, {
    ...options,
    headers,
    body: options.body ? JSON.stringify(options.body) : undefined
  });

  if (res.status === 204) {
    return null;
  }

  let data = null;
  const contentType = res.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    data = await res.json().catch(() => null);
  } else {
    const text = await res.text().catch(() => '');
    data = text ? { message: text } : null;
  }

  if (!res.ok) {
    const msg = data?.message || data?.error || `Error ${res.status}`;
    throw new ApiError(res.status, msg, data);
  }

  return data;
}

function buildQuery(params = {}) {
  const qs = new URLSearchParams();
  for (const [k, v] of Object.entries(params)) {
    if (v !== undefined && v !== null && v !== '') {
      qs.set(k, String(v));
    }
  }
  const str = qs.toString();
  return str ? `?${str}` : '';
}

export const api = {
  // Auth & User
  signup: (payload) => request('/api/auth/signup', { method: 'POST', body: payload }),
  login: (payload) => request('/api/auth/login', { method: 'POST', body: payload }),
  me: () => request('/api/users/me'),

  // Catalog
  listCategories: () => request('/api/categories'),
  listProducts: (params = {}) => request(`/api/products${buildQuery(params)}`),
  getFilters: (categoryId) => request(`/api/products/filters${buildQuery({ categoryId })}`),
  getProduct: (id) => request(`/api/products/${id}`),
  listLensPackages: (frameType, powerType) =>
    request(`/api/lens-packages${buildQuery({ frameType, powerType })}`),

  // Wishlist
  getWishlist: () => request('/api/wishlist'),
  addWishlist: (productId) => request(`/api/wishlist/${productId}`, { method: 'POST' }),
  removeWishlist: (productId) => request(`/api/wishlist/${productId}`, { method: 'DELETE' }),

  // Cart & Coupons
  getCart: () => request('/api/cart'),
  addCartItem: (payload) => request('/api/cart/items', { method: 'POST', body: payload }),
  updateCartItem: (cartItemId, quantity) =>
    request(`/api/cart/items/${cartItemId}`, { method: 'PUT', body: { quantity } }),
  removeCartItem: (cartItemId) => request(`/api/cart/items/${cartItemId}`, { method: 'DELETE' }),
  clearCart: () => request('/api/cart', { method: 'DELETE' }),

  listCoupons: () => request('/api/coupons'),
  applyCoupon: (code) => request('/api/cart/coupon', { method: 'POST', body: { code } }),
  removeCoupon: () => request('/api/cart/coupon', { method: 'DELETE' }),

  // Addresses
  listAddresses: () => request('/api/addresses'),
  createAddress: (payload) => request('/api/addresses', { method: 'POST', body: payload }),
  updateAddress: (id, payload) => request(`/api/addresses/${id}`, { method: 'PUT', body: payload }),
  deleteAddress: (id) => request(`/api/addresses/${id}`, { method: 'DELETE' }),

  // Orders & Payments
  listPaymentMethods: () => request('/api/payments/methods'),
  placeOrder: (payload) => request('/api/orders', { method: 'POST', body: payload }),
  verifyPayment: (orderId, success) =>
    request('/api/payments/verify', { method: 'POST', body: { orderId, success } }),
  listOrders: (page = 0, size = 10) => request(`/api/orders${buildQuery({ page, size })}`),
  getOrder: (orderId) => request(`/api/orders/${orderId}`),
  cancelOrder: (orderId) => request(`/api/orders/${orderId}/cancel`, { method: 'PUT' })
};
