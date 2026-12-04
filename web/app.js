import { DEFAULT_MATERIALS, THICKNESS_UNITS, SIZE_UNITS, parseNumber, calculate, fmt } from './calc.js';

const $ = (id) => document.getElementById(id);
const KEY = 'sc.state.v1';

// Everything (materials + last inputs) lives in localStorage on this device.
function loadState() {
  try {
    const s = JSON.parse(localStorage.getItem(KEY));
    if (s && Array.isArray(s.materials) && s.materials.length) return s;
  } catch { /* corrupt storage: fall through to defaults */ }
  return { materials: DEFAULT_MATERIALS, selected: DEFAULT_MATERIALS[0].id, tUnit: 'mm', sUnit: 'cm', inputs: {} };
}
const state = loadState();
const save = () => localStorage.setItem(KEY, JSON.stringify(state));
const selectedMaterial = () => state.materials.find((m) => m.id === state.selected) ?? state.materials[0];
const esc = (s) => s.replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);

const FIELDS = ['thickness', 'length', 'width', 'quantity'];

// ---------- calculator ----------
function renderChips() {
  const sel = selectedMaterial();
  $('material-chips').innerHTML = state.materials.map((m) => `
    <label class="chip"><input type="radio" name="material" value="${m.id}" ${m.id === sel.id ? 'checked' : ''}>
      <span>${esc(m.name)} <small>${fmt(m.density, 3)}</small></span></label>`).join('') +
    `<button type="button" class="chip-add" id="chip-add"><svg><use href="#i-plus"/></svg>چگالی جدید</button>`;
  $('chip-add').onclick = () => openEditor(null);
}

function renderSegmented(name, units) {
  const el = document.querySelector(`[data-name="${name}"]`);
  el.innerHTML = Object.keys(units).map((u) =>
    `<label><input type="radio" name="${name}" value="${u}" ${state[name] === u ? 'checked' : ''}>${u}</label>`).join('');
}

function values() {
  const v = {};
  for (const f of FIELDS) {
    const raw = $(f).value;
    const n = parseNumber(raw);
    const invalid = raw.trim() !== '' && n === null;
    $(f).closest('.field').classList.toggle('invalid', invalid);
    $(f).setAttribute('aria-invalid', invalid);
    $(`${f}-err`).hidden = !invalid;
    v[f] = n ?? 0;
  }
  return v;
}

let last = null;
function update() {
  const v = values();
  last = calculate({ density: selectedMaterial().density, tUnit: state.tUnit, sUnit: state.sUnit, ...v });
  $('result-empty').hidden = !!last;
  $('result-body').hidden = !last;
  if (last) {
    $('r-grams').textContent = fmt(last.sheetGrams, 3);
    $('r-perkg').textContent = `${fmt(last.sheetsPerKg, 1)} عدد`;
    $('r-gsm').textContent = `${fmt(last.gsm)} g/m²`;
    $('r-total-wrap').hidden = last.totalKg === null;
    if (last.totalKg !== null) $('r-total').textContent = `${fmt(last.totalKg, 3)} کیلوگرم`;
  }
  state.inputs = Object.fromEntries(FIELDS.map((f) => [f, $(f).value]));
  save();
}

$('calc').addEventListener('input', (e) => {
  if (e.target.name === 'material') state.selected = Number(e.target.value);
  if (e.target.name === 'tUnit' || e.target.name === 'sUnit') state[e.target.name] = e.target.value;
  update();
});
$('calc').addEventListener('submit', (e) => e.preventDefault());
// Enter moves to the next field, like the Android keyboard's "Next".
$('calc').addEventListener('keydown', (e) => {
  if (e.key !== 'Enter' || e.target.tagName !== 'INPUT') return;
  e.preventDefault();
  const i = FIELDS.indexOf(e.target.id);
  if (i >= 0 && i < FIELDS.length - 1) $(FIELDS[i + 1]).focus(); else e.target.blur();
});

$('clear').onclick = () => { FIELDS.forEach((f) => ($(f).value = '')); update(); $('thickness').focus(); };

function toast(msg) {
  const t = $('toast');
  t.textContent = msg; t.hidden = false;
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => (t.hidden = true), 2500);
}

$('share').onclick = async () => {
  if (!last) return;
  const m = selectedMaterial();
  const i = state.inputs;
  let text = `${m.name} — چگالی ${fmt(m.density, 3)} g/cm³\n` +
    `ضخامت: ${i.thickness} ${state.tUnit} | ابعاد: ${i.length} × ${i.width} ${state.sUnit}\n` +
    `وزن هر ورق: ${fmt(last.sheetGrams, 3)} گرم\n` +
    `تعداد در کیلو: ${fmt(last.sheetsPerKg, 1)} عدد\n` +
    `گرماژ: ${fmt(last.gsm)} g/m²`;
  if (last.totalKg !== null) text += `\nوزن کل ${i.quantity} ورق: ${fmt(last.totalKg, 3)} کیلوگرم`;
  if (navigator.share) {
    try { await navigator.share({ text }); } catch { /* user cancelled */ }
  } else {
    try { await navigator.clipboard.writeText(text); toast('نتیجه کپی شد'); } catch { toast('کپی ممکن نشد'); }
  }
};

// ---------- materials manager ----------
function renderList() {
  const one = state.materials.length === 1;
  $('material-list').innerHTML = state.materials.map((m) => `
    <li data-id="${m.id}">
      <div><b>${esc(m.name)}</b><small>${fmt(m.density, 4)} g/cm³</small></div>
      <button class="icon-btn" type="button" data-act="edit" aria-label="ویرایش ${esc(m.name)}"><svg><use href="#i-edit"/></svg></button>
      <button class="icon-btn" type="button" data-act="del" aria-label="حذف ${esc(m.name)}" ${one ? 'disabled' : ''}><svg><use href="#i-trash"/></svg></button>
    </li>`).join('');
}

function setMaterials(list) {
  state.materials = list;
  save(); renderList(); renderChips(); update();
}

$('open-materials').onclick = () => { renderList(); $('materials').showModal(); };
$('materials').addEventListener('click', (e) => {
  if (e.target.closest('[data-close]')) return $('materials').close();
  const btn = e.target.closest('[data-act]');
  if (!btn) return;
  const m = state.materials.find((x) => x.id === Number(btn.closest('li').dataset.id));
  if (btn.dataset.act === 'edit') openEditor(m);
  else if (confirm(`«${m.name}» حذف شود؟`)) setMaterials(state.materials.filter((x) => x.id !== m.id));
});
$('add-material').onclick = () => openEditor(null);
$('reset').onclick = () => {
  if (confirm('فهرست مواد به حالت پیش‌فرض برگردد؟ چگالی‌های سفارشی حذف می‌شوند.')) setMaterials(DEFAULT_MATERIALS);
};

let editing = null;
function validDensity() {
  const d = parseNumber($('m-density').value);
  return d !== null && d > 0 && d < 25 ? d : null;
}
function refreshEditor() {
  const raw = $('m-density').value.trim();
  const bad = raw !== '' && validDensity() === null;
  $('m-density').closest('.field').classList.toggle('invalid', bad);
  $('m-density-err').hidden = !bad;
  $('m-save').disabled = !$('m-name').value.trim() || validDensity() === null;
}
function openEditor(m) {
  editing = m;
  $('edit-title').textContent = m ? 'ویرایش ماده' : 'چگالی جدید';
  $('m-name').value = m?.name ?? '';
  $('m-density').value = m ? String(m.density) : '';
  refreshEditor();
  $('edit').showModal();
  $('m-name').focus();
}
$('edit-form').addEventListener('input', refreshEditor);
$('m-cancel').onclick = () => $('edit').close('cancel');
$('edit').addEventListener('close', () => {
  if ($('edit').returnValue !== 'save') return;
  const d = validDensity();
  const name = $('m-name').value.trim();
  if (!name || d === null) return;
  if (editing) {
    setMaterials(state.materials.map((x) => (x.id === editing.id ? { ...x, name, density: d } : x)));
  } else {
    const m = { id: Date.now(), name, density: d };
    state.selected = m.id;
    setMaterials([...state.materials, m]);
  }
  $('edit').returnValue = '';
});

// ---------- boot ----------
renderChips();
renderSegmented('tUnit', THICKNESS_UNITS);
renderSegmented('sUnit', SIZE_UNITS);
FIELDS.forEach((f) => ($(f).value = state.inputs?.[f] ?? ''));
update();

if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
