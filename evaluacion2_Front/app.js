const API = 'http://localhost:8080/api';

let eventos       = [];
let ponentes      = [];
let patrocinadores = [];
let perfiles      = [];

async function req(url, opts = {}) {
  const res = await fetch(API + url, { headers: { 'Content-Type': 'application/json' }, ...opts });
  if (!res.ok) throw new Error(await res.text().catch(() => `HTTP ${res.status}`));
  if (res.status === 204) return null;
  return res.json();
}

function toast(msg, type = 'success') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = `toast ${type}`;
  clearTimeout(t._t);
  t._t = setTimeout(() => t.classList.add('hidden'), 3000);
}

function openModal(title, html, onSave) {
  document.getElementById('modal-title').textContent = title;
  document.getElementById('modal-body').innerHTML = html;
  document.getElementById('modal-overlay').classList.remove('hidden');
  document.getElementById('modal-save-btn').onclick = onSave;
}
function closeModal() { document.getElementById('modal-overlay').classList.add('hidden'); }

function openConfirm(msg, onOk) {
  document.getElementById('confirm-msg').textContent = msg;
  document.getElementById('confirm-overlay').classList.remove('hidden');
  document.getElementById('confirm-ok-btn').onclick = () => { closeConfirm(); onOk(); };
}
function closeConfirm() { document.getElementById('confirm-overlay').classList.add('hidden'); }

const v = id => document.getElementById(id)?.value?.trim() ?? '';

document.getElementById('modal-close-btn').onclick    = closeModal;
document.getElementById('modal-cancel-btn').onclick   = closeModal;
document.getElementById('confirm-cancel-btn').onclick = closeConfirm;
document.getElementById('modal-overlay').onclick  = e => { if (e.target === e.currentTarget) closeModal(); };
document.getElementById('confirm-overlay').onclick = e => { if (e.target === e.currentTarget) closeConfirm(); };

document.querySelectorAll('.nav-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    btn.classList.add('active');
    document.getElementById(`section-${btn.dataset.section}`).classList.add('active');
    ({ eventos: loadEventos, ponentes: loadPonentes, patrocinadores: loadPatrocinadores, perfiles: loadPerfiles })[btn.dataset.section]?.();
  });
});

function row(cols) { return `<tr>${cols.map(c => `<td>${c ?? '—'}</td>`).join('')}</tr>`; }
function actions(editFn, delFn) {
  return `<td><div class="actions-cell">
    <button class="btn-icon edit" onclick="${editFn}">Editar</button>
    <button class="btn-icon del" onclick="${delFn}">Eliminar</button>
  </div></td>`;
}
function empty(n, msg = 'Sin registros') { return `<tr><td colspan="${n}" class="empty">${msg}</td></tr>`; }

async function loadEventos() {
  const tb = document.getElementById('body-eventos');
  tb.innerHTML = empty(7, 'Cargando...');
  try {
    eventos = await req('/eventos');
    tb.innerHTML = eventos.length
      ? eventos.map(e => row([e.id, e.nombre, e.tipo, e.fecha, e.capacidad, e.ponente?.nombre]) +
          actions(`editEvento(${e.id})`, `deleteEvento(${e.id},'${e.nombre}')`)).join('')
      : empty(7);
  } catch(e) { tb.innerHTML = empty(7, e.message); }
}

async function eventoForm(ev = {}) {
  if (!ponentes.length) ponentes = await req('/ponentes').catch(() => []);
  const opts = ponentes.map(p =>
    `<option value="${p.id}" ${ev.ponente?.id === p.id ? 'selected' : ''}>${p.nombre}</option>`
  ).join('');
  return `
    <div class="form-group"><label>Nombre (5-150 caracteres)</label>
      <input id="f-nombre" minlength="5" maxlength="150" value="${ev.nombre || ''}"/></div>
    <div class="form-group"><label>Tipo</label>
      <input id="f-tipo" value="${ev.tipo || ''}"/></div>
    <div class="form-group"><label>Fecha</label>
      <input id="f-fecha" value="${ev.fecha || ''}"/></div>
    <div class="form-group"><label>Capacidad</label>
      <input id="f-capacidad" type="number" min="0" value="${ev.capacidad ?? ''}"/></div>
    <div class="form-group"><label>Ponente</label>
      <select id="f-ponente"><option value="">Sin ponente</option>${opts}</select></div>`;
}

document.getElementById('btn-nuevo-evento').addEventListener('click', async () => {
  openModal('Nuevo evento', await eventoForm(), async () => {
    const ponenteId = v('f-ponente');
    try {
      await req('/eventos', { method: 'POST', body: JSON.stringify({
        nombre: v('f-nombre'), tipo: v('f-tipo'), fecha: v('f-fecha'),
        capacidad: parseInt(v('f-capacidad')),
        ponente: ponenteId ? { id: parseInt(ponenteId) } : null,
      })});
      closeModal(); toast('Evento creado'); loadEventos();
    } catch(e) { toast(e.message, 'error'); }
  });
});

window.editEvento = async (id) => {
  const ev = eventos.find(x => x.id === id);
  openModal('Editar evento', await eventoForm(ev), async () => {
    const ponenteId = v('f-ponente');
    try {
      await req(`/eventos/${id}`, { method: 'PUT', body: JSON.stringify({
        nombre: v('f-nombre'), tipo: v('f-tipo'), fecha: v('f-fecha'),
        capacidad: parseInt(v('f-capacidad')),
        ponente: ponenteId ? { id: parseInt(ponenteId) } : null,
      })});
      closeModal(); toast('Evento actualizado'); loadEventos();
    } catch(e) { toast(e.message, 'error'); }
  });
};

window.deleteEvento = (id, nombre) => openConfirm(`Eliminar evento "${nombre}"?`, async () => {
  try { await req(`/eventos/${id}`, { method: 'DELETE' }); toast('Evento eliminado'); loadEventos(); }
  catch(e) { toast(e.message, 'error'); }
});

async function loadPonentes() {
  const tb = document.getElementById('body-ponentes');
  tb.innerHTML = empty(6, 'Cargando...');
  try {
    ponentes = await req('/ponentes');
    tb.innerHTML = ponentes.length
      ? ponentes.map(p => row([p.id, p.nombre, p.especialidad, p.email, p.experiencia + ' años']) +
          actions(`editPonente(${p.id})`, `deletePonente(${p.id},'${p.nombre}')`)).join('')
      : empty(6);
  } catch(e) { tb.innerHTML = empty(6, e.message); }
}

function ponenteForm(p = {}) {
  return `
    <div class="form-group"><label>Nombre (3-100 caracteres)</label>
      <input id="f-nombre" minlength="3" maxlength="100" value="${p.nombre || ''}"/></div>
    <div class="form-group"><label>Especialidad</label>
      <input id="f-especialidad" value="${p.especialidad || ''}"/></div>
    <div class="form-group"><label>Email</label>
      <input id="f-email" type="email" value="${p.email || ''}"/></div>
    <div class="form-group"><label>Años de experiencia</label>
      <input id="f-experiencia" type="number" min="0" value="${p.experiencia ?? ''}"/></div>`;
}

document.getElementById('btn-nuevo-ponente').addEventListener('click', () => {
  openModal('Nuevo ponente', ponenteForm(), async () => {
    try {
      await req('/ponentes', { method: 'POST', body: JSON.stringify({
        nombre: v('f-nombre'), especialidad: v('f-especialidad'),
        email: v('f-email'), experiencia: parseInt(v('f-experiencia')),
      })});
      closeModal(); toast('Ponente creado'); loadPonentes();
    } catch(e) { toast(e.message, 'error'); }
  });
});

window.editPonente = (id) => {
  const p = ponentes.find(x => x.id === id);
  openModal('Editar ponente', ponenteForm(p), async () => {
    try {
      await req(`/ponentes/${id}`, { method: 'PUT', body: JSON.stringify({
        nombre: v('f-nombre'), especialidad: v('f-especialidad'),
        email: v('f-email'), experiencia: parseInt(v('f-experiencia')),
      })});
      closeModal(); toast('Ponente actualizado'); loadPonentes();
    } catch(e) { toast(e.message, 'error'); }
  });
};

window.deletePonente = (id, nombre) => openConfirm(`Eliminar ponente "${nombre}"?`, async () => {
  try { await req(`/ponentes/${id}`, { method: 'DELETE' }); toast('Ponente eliminado'); loadPonentes(); }
  catch(e) { toast(e.message, 'error'); }
});

async function loadPatrocinadores() {
  const tb = document.getElementById('body-patrocinadores');
  tb.innerHTML = empty(6, 'Cargando...');
  try {
    patrocinadores = await req('/patrocinadores');
    tb.innerHTML = patrocinadores.length
      ? patrocinadores.map(p => row([
          p.id, p.empresa, p.sector,
          `$${Number(p.montoAporte).toFixed(2)}`,
          (p.eventos || []).map(e => `<span class="badge">${e.nombre}</span>`).join('') || '—',
        ]) + actions(`editPatrocinador(${p.id})`, `deletePatrocinador(${p.id},'${p.empresa}')`)).join('')
      : empty(6);
  } catch(e) { tb.innerHTML = empty(6, e.message); }
}

async function setupEventoSelect(seleccionados = []) {
  if (!eventos.length) eventos = await req('/eventos').catch(() => []);
  let selected = seleccionados.map(e => ({ id: e.id, nombre: e.nombre }));

  function render() {
    document.getElementById('ev-chips').innerHTML = selected.length
      ? selected.map(e => `<span class="chip">${e.nombre}<span class="chip-remove" data-id="${e.id}">x</span></span>`).join('')
      : '<span style="color:var(--muted);font-size:12px">Ninguno</span>';
    const sel = document.getElementById('ev-add');
    sel.innerHTML = '<option value="">Agregar evento...</option>' +
      eventos.filter(e => !selected.find(s => s.id === e.id))
        .map(e => `<option value="${e.id}">${e.nombre}</option>`).join('');
  }

  render();

  document.getElementById('ev-chips').addEventListener('click', e => {
    const id = Number(e.target.dataset.id);
    if (id) { selected = selected.filter(x => x.id !== id); render(); }
  });
  document.getElementById('ev-add').addEventListener('change', e => {
    const id = Number(e.target.value);
    const ev = eventos.find(x => x.id === id);
    if (ev) { selected.push(ev); render(); }
  });

  document.getElementById('ev-group')._getIds = () => selected.map(e => ({ id: e.id }));
}

function patrocinadorFormHTML(p = {}) {
  return `
    <div class="form-group"><label>Empresa (2-100 caracteres)</label>
      <input id="f-empresa" minlength="2" maxlength="100" value="${p.empresa || ''}"/></div>
    <div class="form-group"><label>Sector</label>
      <input id="f-sector" value="${p.sector || ''}"/></div>
    <div class="form-group"><label>Monto aporte</label>
      <input id="f-monto" type="number" min="0" step="0.01" value="${p.montoAporte ?? ''}"/></div>
    <div class="form-group" id="ev-group"><label>Eventos</label>
      <div id="ev-chips" class="multi-chips"></div>
      <select id="ev-add" style="margin-top:6px;background:var(--bg);border:1px solid var(--border);border-radius:6px;color:var(--text);padding:8px;font-size:13px;width:100%;outline:none;">
        <option value="">Agregar evento...</option>
      </select>
    </div>`;
}

document.getElementById('btn-nuevo-patrocinador').addEventListener('click', async () => {
  openModal('Nuevo patrocinador', patrocinadorFormHTML(), async () => {
    try {
      await req('/patrocinadores', { method: 'POST', body: JSON.stringify({
        empresa: v('f-empresa'), sector: v('f-sector'),
        montoAporte: parseFloat(v('f-monto')),
        eventos: document.getElementById('ev-group')?._getIds?.() || [],
      })});
      closeModal(); toast('Patrocinador creado'); loadPatrocinadores();
    } catch(e) { toast(e.message, 'error'); }
  });
  await setupEventoSelect([]);
});

window.editPatrocinador = async (id) => {
  const p = patrocinadores.find(x => x.id === id);
  openModal('Editar patrocinador', patrocinadorFormHTML(p), async () => {
    try {
      await req(`/patrocinadores/${id}`, { method: 'PUT', body: JSON.stringify({
        empresa: v('f-empresa'), sector: v('f-sector'),
        montoAporte: parseFloat(v('f-monto')),
        eventos: document.getElementById('ev-group')?._getIds?.() || [],
      })});
      closeModal(); toast('Patrocinador actualizado'); loadPatrocinadores();
    } catch(e) { toast(e.message, 'error'); }
  });
  await setupEventoSelect(p.eventos || []);
};

window.deletePatrocinador = (id, empresa) => openConfirm(`Eliminar patrocinador "${empresa}"?`, async () => {
  try { await req(`/patrocinadores/${id}`, { method: 'DELETE' }); toast('Patrocinador eliminado'); loadPatrocinadores(); }
  catch(e) { toast(e.message, 'error'); }
});

async function loadPerfiles() {
  const tb = document.getElementById('body-perfiles');
  tb.innerHTML = empty(6, 'Cargando...');
  try {
    perfiles = await req('/perfiles');
    tb.innerHTML = perfiles.length
      ? perfiles.map(p => row([
          p.id,
          p.bibliografia ? p.bibliografia.substring(0, 60) + (p.bibliografia.length > 60 ? '...' : '') : '—',
          p.linkedin ? `<a href="${p.linkedin}" target="_blank" style="color:var(--accent)">${p.linkedin}</a>` : '—',
          p.paginaWeb ? `<a href="${p.paginaWeb}" target="_blank" style="color:var(--accent)">${p.paginaWeb}</a>` : '—',
          p.ponente?.nombre,
        ]) + actions(`editPerfil(${p.id})`, `deletePerfil(${p.id},'perfil ${p.id}')`)).join('')
      : empty(6);
  } catch(e) { tb.innerHTML = empty(6, e.message); }
}

async function perfilForm(p = {}) {
  if (!ponentes.length) ponentes = await req('/ponentes').catch(() => []);
  const opts = ponentes.map(po =>
    `<option value="${po.id}" ${p.ponente?.id === po.id ? 'selected' : ''}>${po.nombre}</option>`
  ).join('');
  return `
    <div class="form-group"><label>Bibliografia (max 500 caracteres)</label>
      <textarea id="f-bibliografia" maxlength="500">${p.bibliografia || ''}</textarea></div>
    <div class="form-group"><label>LinkedIn (max 255 caracteres)</label>
      <input id="f-linkedin" maxlength="255" placeholder="https://linkedin.com/in/..." value="${p.linkedin || ''}"/></div>
    <div class="form-group"><label>Pagina Web (max 255 caracteres)</label>
      <input id="f-paginaweb" maxlength="255" placeholder="https://..." value="${p.paginaWeb || ''}"/></div>
    <div class="form-group"><label>Ponente</label>
      <select id="f-ponente"><option value="">Sin ponente</option>${opts}</select></div>`;
}

document.getElementById('btn-nuevo-perfil').addEventListener('click', async () => {
  openModal('Nuevo perfil', await perfilForm(), async () => {
    const ponenteId = v('f-ponente');
    try {
      await req('/perfiles', { method: 'POST', body: JSON.stringify({
        bibliografia: v('f-bibliografia') || null,
        linkedin: v('f-linkedin') || null,
        paginaWeb: v('f-paginaweb') || null,
        ponente: ponenteId ? { id: parseInt(ponenteId) } : null,
      })});
      closeModal(); toast('Perfil creado'); loadPerfiles();
    } catch(e) { toast(e.message, 'error'); }
  });
});

window.editPerfil = async (id) => {
  const p = perfiles.find(x => x.id === id);
  openModal('Editar perfil', await perfilForm(p), async () => {
    const ponenteId = v('f-ponente');
    try {
      await req(`/perfiles/${id}`, { method: 'PUT', body: JSON.stringify({
        bibliografia: v('f-bibliografia') || null,
        linkedin: v('f-linkedin') || null,
        paginaWeb: v('f-paginaweb') || null,
        ponente: ponenteId ? { id: parseInt(ponenteId) } : null,
      })});
      closeModal(); toast('Perfil actualizado'); loadPerfiles();
    } catch(e) { toast(e.message, 'error'); }
  });
};

window.deletePerfil = (id, nombre) => openConfirm(`Eliminar "${nombre}"?`, async () => {
  try { await req(`/perfiles/${id}`, { method: 'DELETE' }); toast('Perfil eliminado'); loadPerfiles(); }
  catch(e) { toast(e.message, 'error'); }
});

loadEventos();