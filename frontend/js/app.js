import { api, currentUser, setToken, clearToken, ApiError } from './api.js';
import { esc, showMessage, statusBadge, formatDate } from './ui.js';

const app = document.getElementById('app');
const userbox = document.getElementById('userbox');
const ROLE_NAMES = { CLIENT: 'заведение', COURIER: 'курьер', DISPATCHER: 'диспетчер' };

// Если сервер сказал "нужно войти" - возвращаемся на страницу входа.
function fail(error) {
  showMessage(error.message || 'Ошибка');
  if (error instanceof ApiError && error.status === 401) render();
}

async function render() {
  const user = currentUser();
  userbox.innerHTML = '';
  if (!user) { renderLogin(); return; }
  userbox.innerHTML = `${esc(user.username)} (${esc(ROLE_NAMES[user.role] || user.role)})
    <button id="logout">Выйти</button>`;
  document.getElementById('logout').onclick = () => { clearToken(); render(); };
  try {
    if (user.role === 'CLIENT') await renderClient();
    else if (user.role === 'COURIER') await renderCourier();
    else if (user.role === 'DISPATCHER') await renderDispatcher();
    else app.innerHTML = '<div class="card">Для этой роли страницы пока нет.</div>';
  } catch (e) {
    if (e instanceof ApiError && e.status === 401) { render(); return; }
    // Страницу показать не удалось (например, у пользователя нет заведения): объясняем прямо на странице.
    app.innerHTML = `<div class="card"><h2>Не удалось открыть страницу</h2><p>${esc(e.message)}</p></div>`;
  }
}

// ---------- вход ----------
function renderLogin() {
  app.innerHTML = `
    <div class="card">
      <h2>Вход</h2>
      <form id="login-form">
        <label>Логин</label><input name="username" required autocomplete="username">
        <label>Пароль</label><input name="password" type="password" required autocomplete="current-password">
        <button>Войти</button>
      </form>
    </div>`;
  document.getElementById('login-form').onsubmit = async (e) => {
    e.preventDefault();
    const f = new FormData(e.target);
    try {
      const result = await api.login(f.get('username'), f.get('password'));
      setToken(result.token);
      render();
    } catch (err) { showMessage(err.message); }
  };
}

// ---------- таблица заказов ----------
// actions(order) возвращает html кнопок для строки.
function ordersTable(orders, actions) {
  if (!orders.length) return '<p>Заказов пока нет.</p>';
  const rows = orders.slice().sort((a, b) => b.id - a.id).map((o) => `
    <tr>
      <td>${o.id}</td>
      <td>${statusBadge(o.status)}</td>
      <td>${esc(o.clientName)}</td>
      <td>${esc(o.deliveryAddress)}<br><small>${esc(o.recipientName)}, ${esc(o.recipientPhone)}</small></td>
      <td>${esc(o.description)}</td>
      <td>${esc(o.courierName || '—')}</td>
      <td>${formatDate(o.createdAt)}</td>
      <td>${actions(o)}</td>
    </tr>`).join('');
  return `<table>
    <tr><th>№</th><th>Статус</th><th>Заведение</th><th>Куда</th><th>Описание</th><th>Курьер</th><th>Создан</th><th></th></tr>
    ${rows}</table>`;
}

// Кнопки с data-action срабатывают по клику на всей странице.
function onActions(handlers) {
  app.onclick = async (e) => {
    const button = e.target.closest('button[data-action]');
    if (!button) return;
    const handler = handlers[button.dataset.action];
    if (!handler) return;
    try { await handler(button); await render(); } catch (err) { fail(err); }
  };
}

const btn = (action, id, text, cls = '') =>
  `<button class="${cls}" data-action="${action}" data-id="${id}">${text}</button>`;

// ---------- заведение ----------
async function renderClient() {
  const [me, orders] = await Promise.all([api.myClient(), api.orders()]);
  app.innerHTML = `
    <div class="card">
      <h2>Новый заказ</h2>
      <form id="order-form">
        <label>Описание (что везём)</label><input name="description" maxlength="255">
        <label>Адрес доставки</label><input name="deliveryAddress" required maxlength="255">
        <label>Имя получателя</label><input name="recipientName" required maxlength="255">
        <label>Телефон получателя</label><input name="recipientPhone" required maxlength="20">
        <button>Оформить заказ</button>
      </form>
    </div>
    <div class="card"><h2>Мои заказы (${esc(me.name)})</h2>
      ${ordersTable(orders, (o) =>
        ['CREATED', 'ASSIGNED'].includes(o.status) ? btn('cancel', o.id, 'Отменить', 'danger') : '')}
    </div>`;
  document.getElementById('order-form').onsubmit = async (e) => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    try {
      await api.createOrder({ ...f, clientId: me.id });
      showMessage('Заказ оформлен', true);
      render();
    } catch (err) { fail(err); }
  };
  onActions({ cancel: (b) => api.cancel(b.dataset.id) });
}

// ---------- курьер ----------
async function renderCourier() {
  const [me, orders] = await Promise.all([api.myCourier(), api.orders()]);
  const shift = me.status === 'OFF_DUTY'
    ? btn('start', me.id, 'Начать смену')
    : (me.status === 'AVAILABLE' ? btn('end', me.id, 'Закончить смену', 'secondary') : '<small>Закончить смену можно после доставки</small>');
  app.innerHTML = `
    <div class="card">
      <h2>${esc(me.name)}</h2>
      <p>Транспорт: ${esc(me.transport)}. Статус: <b>${esc(me.status)}</b></p>
      ${shift}
    </div>
    <div class="card"><h2>Мои заказы</h2>
      ${ordersTable(orders, (o) =>
        o.status === 'ASSIGNED' ? btn('pickup', o.id, 'Забрал')
        : o.status === 'PICKED_UP' ? btn('deliver', o.id, 'Доставил') : '')}
    </div>`;
  onActions({
    start: (b) => api.startShift(b.dataset.id),
    end: (b) => api.endShift(b.dataset.id),
    pickup: (b) => api.pickUp(b.dataset.id),
    deliver: (b) => api.deliver(b.dataset.id),
  });
}

// ---------- диспетчер ----------
async function renderDispatcher() {
  const [orders, couriers] = await Promise.all([api.orders(), api.couriers()]);
  const free = couriers.filter((c) => c.status === 'AVAILABLE');
  const assignForm = (o) => {
    if (o.status !== 'CREATED') return '';
    if (!free.length) return '<small>Нет свободных курьеров</small>';
    return `<select id="courier-${o.id}">
        ${free.map((c) => `<option value="${c.id}">${esc(c.name)}</option>`).join('')}
      </select>${btn('assign', o.id, 'Назначить')}`;
  };
  const rows = couriers.map((c) =>
    `<tr><td>${c.id}</td><td>${esc(c.name)}</td><td>${esc(c.phone)}</td><td>${esc(c.transport)}</td><td>${esc(c.status)}</td></tr>`).join('');
  app.innerHTML = `
    <div class="card"><h2>Все заказы</h2>
      ${ordersTable(orders, (o) => assignForm(o) +
        (['CREATED', 'ASSIGNED'].includes(o.status) ? btn('cancel', o.id, 'Отменить', 'danger') : ''))}
    </div>
    <div class="card"><h2>Курьеры</h2>
      <table><tr><th>№</th><th>Имя</th><th>Телефон</th><th>Транспорт</th><th>Статус</th></tr>${rows}</table>
    </div>`;
  onActions({
    assign: (b) => api.assign(b.dataset.id, document.getElementById('courier-' + b.dataset.id).value),
    cancel: (b) => api.cancel(b.dataset.id),
  });
}

render();
