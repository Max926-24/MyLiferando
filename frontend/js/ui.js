// Небольшие помощники для страниц.
export function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

let timer;
export function showMessage(text, ok = false) {
  const box = document.getElementById('message');
  box.textContent = text;
  box.className = ok ? 'ok' : '';
  box.hidden = false;
  clearTimeout(timer);
  timer = setTimeout(() => { box.hidden = true; }, 4000);
}

export const STATUS_NAMES = {
  CREATED: 'Создан', ASSIGNED: 'Назначен курьер', PICKED_UP: 'Курьер забрал',
  DELIVERED: 'Доставлен', CANCELLED: 'Отменён',
};

export function formatDate(iso) {
  return iso ? new Date(iso).toLocaleString('ru-RU') : '';
}

export function statusBadge(status) {
  return `<span class="status ${esc(status)}">${esc(STATUS_NAMES[status] || status)}</span>`;
}

// ---------- формы ----------
// Поле описывается так: { name, label, type: 'text' | 'password' | 'select', options: [[значение, подпись]], required, maxlength }
export function fieldsHtml(fields, values = {}) {
  return fields.map((f) => {
    const value = values[f.name] ?? '';
    const input = f.type === 'select'
      ? `<select name="${f.name}" ${f.required ? 'required' : ''}>
          ${f.options.map(([v, t]) => `<option value="${esc(v)}" ${v === value ? 'selected' : ''}>${esc(t)}</option>`).join('')}
        </select>`
      : `<input name="${f.name}" type="${f.type || 'text'}" value="${esc(value)}"
          ${f.required ? 'required' : ''} ${f.maxlength ? `maxlength="${f.maxlength}"` : ''}>`;
    return `<label>${esc(f.label)}</label>${input}`;
  }).join('');
}

// Забирает значения формы; пустые необязательные поля не отправляем.
export function readForm(form) {
  const data = {};
  for (const [key, value] of new FormData(form)) {
    if (String(value).trim() !== '') data[key] = String(value).trim();
  }
  return data;
}

export const TRANSPORT_OPTIONS = [['FOOT', 'Пешком'], ['BIKE', 'Велосипед'], ['CAR', 'Автомобиль']];
export const CLIENT_TYPE_OPTIONS = [
  ['RESTAURANT', 'Ресторан'], ['SHOP', 'Магазин'], ['CAR_SERVICE', 'Автосервис'],
  ['DRUG_STORE', 'Аптека'], ['LIQUOR_STORE', 'Алкомаркет'], ['OTHER', 'Другое'],
];
export const LEGAL_TYPE_OPTIONS = [
  ['LEGAL_ENTITY', 'Юридическое лицо'], ['INDIVIDUAL_ENTREPRENEUR', 'Индивидуальный предприниматель'],
  ['INDIVIDUAL', 'Физическое лицо'],
];
export const ROLE_OPTIONS = [['CLIENT', 'Заведение'], ['COURIER', 'Курьер'], ['DISPATCHER', 'Диспетчер'], ['CUSTOMER', 'Покупатель']];
export const label = (options, value) => (options.find(([v]) => v === value) || [, value])[1];
