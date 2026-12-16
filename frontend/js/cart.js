// Корзина покупателя. Хранится в браузере (localStorage), на сервер уходит только при оформлении.
// Правило: одна корзина — одно заведение.
// Цены здесь только для показа: настоящую сумму считает сервер по своему меню.

const CART_KEY = 'cart';

// { partnerId, partnerName, items: { [productId]: { name, price, quantity } } } или null
export function getCart() {
  try { return JSON.parse(localStorage.getItem(CART_KEY)); } catch (e) { return null; }
}

function saveCart(cart) {
  if (!cart || !Object.keys(cart.items).length) localStorage.removeItem(CART_KEY);
  else localStorage.setItem(CART_KEY, JSON.stringify(cart));
}

export function clearCart() { localStorage.removeItem(CART_KEY); }

// Добавить товар. Если в корзине другое заведение, спрашиваем, очистить ли её.
// Возвращает false, если покупатель отказался.
export function addToCart(partner, product) {
  let cart = getCart();
  if (cart && cart.partnerId !== partner.id) {
    const ok = confirm(`В корзине товары из «${cart.partnerName}». В одном заказе можно заказать только из одного заведения.\n\nОчистить корзину и добавить этот товар?`);
    if (!ok) return false;
    cart = null;
  }
  if (!cart) cart = { partnerId: partner.id, partnerName: partner.name, items: {} };
  const line = cart.items[product.id];
  if (line) line.quantity = Math.min(line.quantity + 1, 99);
  else cart.items[product.id] = { name: product.name, price: Number(product.price), quantity: 1 };
  saveCart(cart);
  return true;
}

// Изменить количество на delta (+1 или -1); 0 штук — строка убирается
export function changeQuantity(productId, delta) {
  const cart = getCart();
  if (!cart || !cart.items[productId]) return;
  const line = cart.items[productId];
  line.quantity = Math.min(line.quantity + delta, 99);
  if (line.quantity <= 0) delete cart.items[productId];
  saveCart(cart);
}

export function cartCount() {
  const cart = getCart();
  return cart ? Object.values(cart.items).reduce((sum, l) => sum + l.quantity, 0) : 0;
}

export function cartItemsTotal(cart) {
  return Object.values(cart.items).reduce((sum, l) => sum + l.price * l.quantity, 0);
}

// Тело запроса POST /orders/checkout: только номера товаров и количество
export function checkoutBody(cart, form) {
  return {
    clientId: cart.partnerId,
    items: Object.entries(cart.items).map(([productId, l]) => ({ productId: Number(productId), quantity: l.quantity })),
    ...form,
  };
}
