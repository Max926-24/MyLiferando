// Страница покупателя: вкладки «Каталог», «Корзина», «Мои заказы».
import { api } from './api.js';
import { esc, showMessage, statusBadge, formatDate, readForm } from './ui.js';
import { renderCatalog, formatPrice } from './catalog.js';
import {
  getCart, clearCart, addToCart, changeQuantity, cartCount, cartItemsTotal, checkoutBody,
} from './cart.js';

let tab = 'catalog';

export async function renderCustomer(app, fail) {
  const tabs = [['catalog', 'Каталог'], ['cart', `Корзина (${cartCount()})`], ['orders', 'Мои заказы']];
  app.innerHTML = `
    <div class="tabs">
      ${tabs.map(([key, text]) => `<button class="${key === tab ? '' : 'secondary'}" data-tab="${key}">${esc(text)}</button>`).join('')}
    </div>
    <div id="tab-body"></div>`;
  app.querySelectorAll('[data-tab]').forEach((b) => {
    b.onclick = () => { tab = b.dataset.tab; renderCustomer(app, fail); };
  });
  const body = document.getElementById('tab-body');
  if (tab === 'catalog') await renderCatalog(body, fail, { onAdd: (partner, product) => add(app, fail, partner, product) });
  else if (tab === 'cart') await renderCart(app, body, fail);
  else await renderOrders(app, body, fail);
}

// Добавили товар: обновляем только счётчик на вкладке «Корзина», меню остаётся открытым
function add(app, fail, partner, product) {
  if (!addToCart(partner, product)) return;
  const cartTab = app.querySelector('[data-tab="cart"]');
  if (cartTab) cartTab.textContent = `Корзина (${cartCount()})`;
  showMessage(`«${product.name}» в корзине`, true);
}

// ---------- корзина и оформление ----------
async function renderCart(app, body, fail) {
  const cart = getCart();
  if (!cart) {
    body.innerHTML = '<div class="card"><h2>Корзина</h2><p>Корзина пуста. Выберите товары в каталоге.</p></div>';
    return;
  }
  const { deliveryFee } = await api.deliveryInfo();
  const itemsTotal = cartItemsTotal(cart);
  const rows = Object.entries(cart.items).map(([id, l]) => `
    <tr>
      <td>${esc(l.name)}</td>
      <td class="qty">
        <button class="secondary" data-minus="${id}">−</button>
        <b>${l.quantity}</b>
        <button class="secondary" data-plus="${id}">+</button>
      </td>
      <td class="price">${formatPrice(l.price * l.quantity)}</td>
    </tr>`).join('');
  body.innerHTML = `
    <div class="card">
      <h2>Корзина: ${esc(cart.partnerName)}</h2>
      <table>${rows}
        <tr><td>Товары</td><td></td><td class="price">${formatPrice(itemsTotal)}</td></tr>
        <tr><td>Доставка</td><td></td><td class="price">${formatPrice(deliveryFee)}</td></tr>
        <tr><td><b>Итого</b></td><td></td><td class="price">${formatPrice(itemsTotal + Number(deliveryFee))}</td></tr>
      </table>
      <button class="danger" id="cart-clear">Очистить корзину</button>
    </div>
    <div class="card">
      <h2>Куда везти</h2>
      <form id="checkout-form">
        <label>Адрес доставки</label><input name="deliveryAddress" required maxlength="255">
        <label>Имя получателя</label><input name="recipientName" required maxlength="255">
        <label>Телефон получателя</label><input name="recipientPhone" required maxlength="20">
        <label>Комментарий (необязательно)</label><input name="comment" maxlength="255">
        <button>Оформить заказ</button>
      </form>
      <p><small>Оплата появится на следующих шагах. Итоговую сумму считает сервер по ценам меню.</small></p>
    </div>`;
  const rerender = () => renderCustomer(app, fail);
  body.querySelectorAll('[data-plus]').forEach((b) => { b.onclick = () => { changeQuantity(b.dataset.plus, 1); rerender(); }; });
  body.querySelectorAll('[data-minus]').forEach((b) => { b.onclick = () => { changeQuantity(b.dataset.minus, -1); rerender(); }; });
  document.getElementById('cart-clear').onclick = () => { clearCart(); rerender(); };
  document.getElementById('checkout-form').onsubmit = async (e) => {
    e.preventDefault();
    try {
      const order = await api.checkout(checkoutBody(cart, readForm(e.target)));
      clearCart();
      showMessage(`Заказ №${order.id} оформлен. Итого ${formatPrice(order.total)}`, true);
      tab = 'orders';
      rerender();
    } catch (err) { fail(err); }
  };
}

// ---------- мои заказы ----------
async function renderOrders(app, body, fail) {
  const orders = await api.orders();
  if (!orders.length) {
    body.innerHTML = '<div class="card"><h2>Мои заказы</h2><p>Заказов пока нет.</p></div>';
    return;
  }
  body.innerHTML = orders.map((o) => `
    <div class="card">
      <h2>Заказ №${o.id} · ${esc(o.clientName)}</h2>
      <p>${statusBadge(o.status)} <small>${formatDate(o.createdAt)}</small></p>
      <table>
        ${o.items.map((i) => `<tr><td>${esc(i.productName)} × ${i.quantity}</td><td class="price">${formatPrice(i.lineTotal)}</td></tr>`).join('')}
        <tr><td>Доставка</td><td class="price">${formatPrice(o.deliveryFee)}</td></tr>
        <tr><td><b>Итого</b></td><td class="price">${formatPrice(o.total)}</td></tr>
      </table>
      <p><small>${esc(o.deliveryAddress)} · ${esc(o.recipientName)}, ${esc(o.recipientPhone)}${o.description ? ' · ' + esc(o.description) : ''}</small></p>
      ${o.courierName ? `<p><small>Курьер: ${esc(o.courierName)}</small></p>` : ''}
      ${o.status === 'CREATED' ? `<button class="danger" data-cancel="${o.id}">Отменить</button>` : ''}
    </div>`).join('');
  body.querySelectorAll('[data-cancel]').forEach((b) => {
    b.onclick = async () => {
      try {
        await api.cancel(b.dataset.cancel);
        showMessage('Заказ отменён', true);
        renderCustomer(app, fail);
      } catch (err) { fail(err); }
    };
  });
}
