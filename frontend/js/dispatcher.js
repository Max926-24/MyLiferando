// Страница диспетчера: вкладки «Заказы», «Курьеры», «Заведения», «Пользователи».
import { api } from './api.js';
import {
  esc, showMessage, fieldsHtml, readForm, label,
  TRANSPORT_OPTIONS, CLIENT_TYPE_OPTIONS, LEGAL_TYPE_OPTIONS, ROLE_OPTIONS,
} from './ui.js';

const TABS = [['orders', 'Заказы'], ['couriers', 'Курьеры'], ['clients', 'Заведения'], ['users', 'Пользователи']];
let currentTab = 'orders';
let editingId = null; // какую запись сейчас изменяем (null - создаём новую)
let saveHandler = null; // что делает форма при нажатии «Создать» или «Сохранить»

const COURIER_FIELDS = [
  { name: 'name', label: 'Имя', required: true, maxlength: 255 },
  { name: 'phone', label: 'Телефон', required: true, maxlength: 20 },
  { name: 'transport', label: 'Транспорт', type: 'select', options: TRANSPORT_OPTIONS, required: true },
];
const CLIENT_FIELDS = [
  { name: 'name', label: 'Название', required: true, maxlength: 255 },
  { name: 'address', label: 'Адрес', required: true, maxlength: 255 },
  { name: 'email', label: 'Электронная почта', type: 'email', required: true, maxlength: 255 },
  { name: 'phone', label: 'Телефон', required: true, maxlength: 20 },
  { name: 'clientType', label: 'Тип заведения', type: 'select', options: CLIENT_TYPE_OPTIONS, required: true },
  { name: 'legalType', label: 'Правовая форма', type: 'select', options: LEGAL_TYPE_OPTIONS, required: true },
  { name: 'inn', label: 'ИНН (10 или 12 цифр, можно пусто)' },
];
const LOGIN_FIELD = (text) => ({ name: 'username', label: text, required: true, maxlength: 255 });
const USER_FIELDS = [
  LOGIN_FIELD('Логин нового пользователя'),
  { name: 'password', label: 'Пароль (от 10 до 30 символов)', type: 'password', required: true, maxlength: 30 },
  { name: 'role', label: 'Роль', type: 'select', options: ROLE_OPTIONS, required: true },
];

export async function renderDispatcher(ctx) {
  const { app, onActions, rerender } = ctx;
  const tabs = `<div class="tabs">${TABS.map(([id, text]) =>
    `<button class="${id === currentTab ? '' : 'secondary'}" data-tab="${id}">${text}</button>`).join('')}</div>`;

  let body = '';
  const handlers = {};
  if (currentTab === 'orders') body = await ordersTab(ctx, handlers);
  else if (currentTab === 'couriers') body = await couriersTab(handlers);
  else if (currentTab === 'clients') body = await clientsTab(handlers);
  else body = usersTab();
  app.innerHTML = tabs + body;

  // Переключение вкладок.
  app.querySelectorAll('button[data-tab]').forEach((b) => {
    b.onclick = () => { currentTab = b.dataset.tab; editingId = null; rerender(); };
  });
  handlers.edit = (b) => { editingId = Number(b.dataset.id); };
  handlers.cancelEdit = () => { editingId = null; };
  onActions(handlers);

  // Общая форма создания/изменения.
  const form = document.getElementById('entity-form');
  if (form) form.onsubmit = async (e) => {
    e.preventDefault();
    try {
      await saveHandler(readForm(form));
      showMessage('Сохранено', true);
      editingId = null;
      rerender();
    } catch (err) { showMessage(err.message); }
  };
}

// Форма: заголовок, поля, кнопки. save запоминаем, чтобы форма вызвала нужный запрос.
function formCard(title, fields, values, save) {
  saveHandler = save;
  return `<div class="card"><h2>${esc(title)}</h2>
    <form id="entity-form">${fieldsHtml(fields, values)}
      <button>${editingId ? 'Сохранить' : 'Создать'}</button>
      ${editingId ? '<button type="button" class="secondary" data-action="cancelEdit">Отмена</button>' : ''}
    </form></div>`;
}

const btn = (action, id, text, cls = '') =>
  `<button class="${cls}" data-action="${action}" data-id="${id}">${text}</button>`;

async function ordersTab(ctx, handlers) {
  const [orders, couriers] = await Promise.all([api.orders(), api.couriers()]);
  const free = couriers.filter((c) => c.status === 'AVAILABLE');
  const assignForm = (o) => {
    if (o.status !== 'CREATED') return '';
    if (!free.length) return '<small>Нет свободных курьеров</small>';
    return `<select id="courier-${o.id}">
        ${free.map((c) => `<option value="${c.id}">${esc(c.name)}</option>`).join('')}
      </select>${btn('assign', o.id, 'Назначить')}`;
  };
  handlers.assign = (b) => api.assign(b.dataset.id, document.getElementById('courier-' + b.dataset.id).value);
  handlers.cancel = (b) => api.cancel(b.dataset.id);
  return `<div class="card"><h2>Все заказы</h2>
    ${ctx.ordersTable(orders, (o) => assignForm(o) +
      (['CREATED', 'ASSIGNED'].includes(o.status) ? btn('cancel', o.id, 'Отменить', 'danger') : ''))}
  </div>`;
}

async function couriersTab(handlers) {
  const couriers = await api.couriers();
  const editing = couriers.find((c) => c.id === editingId);
  const rows = couriers.map((c) => `<tr>
      <td>${c.id}</td><td>${esc(c.name)}</td><td>${esc(c.phone)}</td>
      <td>${esc(label(TRANSPORT_OPTIONS, c.transport))}</td><td>${esc(c.status)}</td>
      <td>${btn('edit', c.id, 'Изменить', 'secondary')}${btn('delete', c.id, 'Удалить', 'danger')}</td></tr>`).join('');
  handlers.delete = async (b) => {
    if (!confirm('Удалить курьера? Это нельзя отменить.')) return;
    await api.deleteCourier(b.dataset.id);
    showMessage('Курьер удалён', true);
  };
  // При создании курьера нужен логин уже существующего пользователя с ролью COURIER.
  const fields = editing ? COURIER_FIELDS : [...COURIER_FIELDS, LOGIN_FIELD('Логин курьера (пользователь с ролью «Курьер» уже должен быть создан)')];
  const save = editing ? (data) => api.updateCourier(editingId, data) : (data) => api.createCourier(data);
  return formCard(editing ? `Изменить курьера №${editing.id}` : 'Новый курьер', fields, editing || {}, save) +
    `<div class="card"><h2>Курьеры</h2><table>
      <tr><th>№</th><th>Имя</th><th>Телефон</th><th>Транспорт</th><th>Статус</th><th></th></tr>${rows}</table></div>`;
}

async function clientsTab(handlers) {
  const clients = await api.clients();
  const editing = clients.find((c) => c.id === editingId);
  const rows = clients.map((c) => `<tr>
      <td>${c.id}</td><td>${esc(c.name)}</td><td>${esc(c.address)}</td>
      <td>${esc(c.email)}<br><small>${esc(c.phone)}</small></td>
      <td>${esc(label(CLIENT_TYPE_OPTIONS, c.clientType))}</td>
      <td>${btn('edit', c.id, 'Изменить', 'secondary')}${btn('delete', c.id, 'Удалить', 'danger')}</td></tr>`).join('');
  handlers.delete = async (b) => {
    if (!confirm('Удалить заведение? Это нельзя отменить.')) return;
    await api.deleteClient(b.dataset.id);
    showMessage('Заведение удалено', true);
  };
  const fields = editing ? CLIENT_FIELDS : [...CLIENT_FIELDS, LOGIN_FIELD('Логин заведения (пользователь с ролью «Заведение» уже должен быть создан)')];
  const save = editing ? (data) => api.updateClient(editingId, data) : (data) => api.createClient(data);
  return formCard(editing ? `Изменить заведение №${editing.id}` : 'Новое заведение', fields, editing || {}, save) +
    `<div class="card"><h2>Заведения</h2><table>
      <tr><th>№</th><th>Название</th><th>Адрес</th><th>Контакты</th><th>Тип</th><th></th></tr>${rows}</table></div>`;
}

function usersTab() {
  editingId = null;
  return formCard('Новый пользователь', USER_FIELDS, {}, (data) => api.createUser(data)) +
    '<div class="card"><p>Сначала создаётся пользователь (логин, пароль, роль), потом для него создаётся курьер или заведение на соответствующей вкладке. Список пользователей сервер пока не отдаёт.</p></div>';
}
