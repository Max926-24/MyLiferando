// Весь обмен с сервером. Адрес сервера можно поменять здесь.
export const BASE_URL = 'http://localhost:8080';

const TOKEN_KEY = 'token';

export function getToken() { return localStorage.getItem(TOKEN_KEY); }
export function setToken(t) { localStorage.setItem(TOKEN_KEY, t); }
export function clearToken() { localStorage.removeItem(TOKEN_KEY); }

// Из токена берём логин и роль (токен - это три части через точку, середина - JSON в base64).
export function currentUser() {
  const token = getToken();
  if (!token) return null;
  try {
    const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const payload = JSON.parse(decodeURIComponent(escape(atob(part))));
    if (payload.exp && payload.exp * 1000 < Date.now()) { clearToken(); return null; }
    return { username: payload.sub, role: payload.role };
  } catch (e) {
    clearToken();
    return null;
  }
}

// Ошибка сервера: сервер присылает текст, показываем его как есть.
export class ApiError extends Error {
  constructor(status, text) { super(text); this.status = status; }
}

async function request(method, path, body) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (getToken()) headers['Authorization'] = 'Bearer ' + getToken();
  const response = await fetch(BASE_URL + path, {
    method, headers, body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (response.status === 204) return null;
  const text = await response.text();
  if (!response.ok) {
    if (response.status === 401 && getToken()) { clearToken(); }
    const messages = {
      401: 'Нужно войти заново', 403: 'Нет прав на это действие',
    };
    throw new ApiError(response.status, text || messages[response.status] || 'Ошибка ' + response.status);
  }
  return text ? JSON.parse(text) : null;
}

export const api = {
  register: (username, password) => request('POST', '/auth/register', { username, password }),
  login: (username, password) => request('POST', '/auth/login', { username, password }),
  myClient: () => request('GET', '/clients/me'),
  myCourier: () => request('GET', '/couriers/me'),
  orders: () => request('GET', '/orders'),
  createOrder: (order) => request('POST', '/orders', order),
  cancel: (id) => request('PATCH', `/orders/${id}/cancel`),
  pickUp: (id) => request('PATCH', `/orders/${id}/pick-up`),
  deliver: (id) => request('PATCH', `/orders/${id}/deliver`),
  assign: (orderId, courierId) => request('PATCH', `/orders/${orderId}/assign/${courierId}`),
  couriers: () => request('GET', '/couriers'),
  createCourier: (data) => request('POST', '/couriers', data),
  updateCourier: (id, data) => request('PUT', `/couriers/${id}`, data),
  deleteCourier: (id) => request('DELETE', `/couriers/${id}`),
  clients: () => request('GET', '/clients'),
  createClient: (data) => request('POST', '/clients', data),
  updateClient: (id, data) => request('PUT', `/clients/${id}`, data),
  deleteClient: (id) => request('DELETE', `/clients/${id}`),
  createUser: (data) => request('POST', '/users', data),
  // каталог: работает и без входа
  catalogPartners: (type) => request('GET', '/catalog/partners' + (type ? `?type=${encodeURIComponent(type)}` : '')),
  catalogPartner: (id) => request('GET', `/catalog/partners/${id}`),
  catalogMenu: (id) => request('GET', `/catalog/partners/${id}/products`),
  deliveryInfo: () => request('GET', '/catalog/delivery'),
  // покупатель: оформить заказ из корзины
  checkout: (body) => request('POST', '/orders/checkout', body),
  startShift: (id) => request('PATCH', `/couriers/${id}/start-shift`),
  endShift: (id) => request('PATCH', `/couriers/${id}/end-shift`),
};
