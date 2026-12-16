// Каталог: список заведений и меню одного заведения.
// Сервер отдаёт каталог без входа, поэтому страница работает и для гостя.
// Покупателю (options.onAdd задан) у товаров видна кнопка «В корзину».
import { api } from './api.js';
import { esc, CLIENT_TYPE_OPTIONS, label } from './ui.js';

// Алкомаркеты сервер в каталоге не показывает, поэтому и в фильтре их нет.
const FILTER_OPTIONS = CLIENT_TYPE_OPTIONS.filter(([value]) => value !== 'LIQUOR_STORE');

export function formatPrice(price) {
  return Number(price).toLocaleString('ru-RU', { style: 'currency', currency: 'RUB' });
}

// container - куда рисовать; onError - что делать с ошибкой сервера;
// options.onAdd(partner, product) - добавить товар в корзину (только для покупателя).
export async function renderCatalog(container, onError, options = {}) {
  let type = '';

  async function showPartners() {
    const partners = await api.catalogPartners(type);
    const cards = partners.map((p) => `
      <button class="partner" data-partner="${p.id}">
        <b>${esc(p.name)}</b>
        <small>${esc(label(CLIENT_TYPE_OPTIONS, p.clientType))} · ${esc(p.address)}</small>
      </button>`).join('');
    container.innerHTML = `
      <div class="card">
        <h2>Заведения</h2>
        <label>Что ищем</label>
        <select id="catalog-type">
          <option value="">Все</option>
          ${FILTER_OPTIONS.map(([v, t]) => `<option value="${v}" ${v === type ? 'selected' : ''}>${esc(t)}</option>`).join('')}
        </select>
        <div class="partners">${cards || '<p>Пока нечего показать.</p>'}</div>
      </div>`;
    document.getElementById('catalog-type').onchange = (e) => { type = e.target.value; run(showPartners); };
    container.querySelectorAll('[data-partner]').forEach((b) => {
      b.onclick = () => run(() => showMenu(b.dataset.partner));
    });
  }

  async function showMenu(id) {
    const [partner, products] = await Promise.all([api.catalogPartner(id), api.catalogMenu(id)]);
    // Меню приходит отсортированным по разделу; собираем товары в группы по разделам.
    const sections = new Map();
    for (const p of products) {
      const name = p.category || 'Без раздела';
      if (!sections.has(name)) sections.set(name, []);
      sections.get(name).push(p);
    }
    const addButton = (p) => options.onAdd
      ? `<button data-add="${p.id}">В корзину</button>` : '';
    const html = [...sections].map(([name, items]) => `
      <h3>${esc(name)}</h3>
      <table>${items.map((p) => `
        <tr>
          <td><b>${esc(p.name)}</b><br><small>${esc(p.description)}</small></td>
          <td class="price">${formatPrice(p.price)}</td>
          <td class="add">${addButton(p)}</td>
        </tr>`).join('')}
      </table>`).join('');
    const hint = options.onAdd ? '' : '<p><small>Чтобы заказать, войдите или зарегистрируйтесь как покупатель.</small></p>';
    container.innerHTML = `
      <div class="card">
        <button class="secondary" id="catalog-back">← Все заведения</button>
        <h2>${esc(partner.name)}</h2>
        <p><small>${esc(label(CLIENT_TYPE_OPTIONS, partner.clientType))} · ${esc(partner.address)}</small></p>
        ${html}
        ${hint}
      </div>`;
    document.getElementById('catalog-back').onclick = () => run(showPartners);
    container.querySelectorAll('[data-add]').forEach((b) => {
      b.onclick = () => options.onAdd(partner, products.find((p) => String(p.id) === b.dataset.add));
    });
  }

  async function run(step) {
    try { await step(); } catch (e) { onError(e); }
  }

  await showPartners();
}
