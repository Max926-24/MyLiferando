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
