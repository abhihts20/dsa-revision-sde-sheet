/* DSA Revision Reader — vanilla JS, no build step, works offline. */
(() => {
'use strict';

const LS = { theme: 'dsa.theme', done: 'dsa.done', last: 'dsa.last', open: 'dsa.open', view: 'dsa.view' };
const S = {
  groups: [], items: [], byId: new Map(), byGroup: new Map(),
  cache: new Map(), cur: null, list: [], query: '',
  done: new Set(), openGroups: new Set(), view: 'all',
};

const $ = (s, r = document) => r.querySelector(s);
const el = (t, c, h) => { const n = document.createElement(t); if (c) n.className = c; if (h != null) n.innerHTML = h; return n; };
const esc = s => String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const MARK = { '?': 'why', '*': 'step', '!': 'warn' };

const store = {
  get(k, d) { try { const v = localStorage.getItem(k); return v == null ? d : JSON.parse(v); } catch { return d; } },
  set(k, v) { try { localStorage.setItem(k, JSON.stringify(v)); } catch {} },
};

/* ------------------------------------------------------------- java highlighter */
const KW = new Set(('abstract assert boolean break byte case catch char class const continue default do double else enum ' +
  'extends final finally float for goto if implements import instanceof int interface long native new package private ' +
  'protected public return short static strictfp super switch synchronized this throw throws transient try void volatile ' +
  'while var record yield sealed permits true false null').split(' '));
const TOKEN = /(\/\/[^\n]*)|(\/\*[\s\S]*?\*\/)|("(?:\\.|[^"\\\n])*")|('(?:\\.|[^'\\\n])*')|(@[A-Za-z_]\w*)|\b(0[xXbB][0-9a-fA-F_]+[lLfFdD]?|\d[\d_]*\.?[\d_]*(?:[eE][+-]?\d+)?[lLfFdD]?)\b|\b([A-Za-z_$][\w$]*)\b/g;

function highlight(src) {
  let out = '', last = 0, m;
  TOKEN.lastIndex = 0;
  while ((m = TOKEN.exec(src))) {
    out += esc(src.slice(last, m.index));
    last = m.index + m[0].length;
    const t = m[0];
    if (m[1] || m[2]) out += `<span class="tok-cm">${esc(t)}</span>`;
    else if (m[3] || m[4]) out += `<span class="tok-str">${esc(t)}</span>`;
    else if (m[5]) out += `<span class="tok-ann">${esc(t)}</span>`;
    else if (m[6]) out += `<span class="tok-num">${esc(t)}</span>`;
    else if (KW.has(t)) out += `<span class="tok-kw">${esc(t)}</span>`;
    else if (/^[A-Z]/.test(t)) out += `<span class="tok-type">${esc(t)}</span>`;
    else out += esc(t);
  }
  return out + esc(src.slice(last));
}

/* --------------------------------------------------------------------- chunks */
function renderChunks(chunks) {
  const frag = document.createDocumentFragment();
  for (const c of chunks) {
    const cls = MARK[c.marker] ? ` m-${MARK[c.marker]}` : '';
    if (c.kind === 'heading') {
      frag.appendChild(el('div', `note-head${cls}`, `<span class="dot"></span>${esc(c.text)}`));
    } else if (c.kind === 'table') {
      const t = el('table', 'cmp');
      if (c.head) {
        const tr = el('tr');
        c.head.forEach(h => tr.appendChild(el('th', null, esc(h))));
        t.appendChild(el('thead')).appendChild(tr);
      }
      const tb = el('tbody');
      (c.body || []).forEach(row => {
        const tr = el('tr');
        row.forEach(d => tr.appendChild(el('td', null, esc(d))));
        tb.appendChild(tr);
      });
      t.appendChild(tb);
      frag.appendChild(t);
    } else {
      const text = c.text || '';
      // prose if no line relies on alignment (no ascii tables / deep indents)
      const prose = !/^\s{3,}\S/m.test(text) && !/[|+]{2,}|\s{3,}\S/.test(text);
      frag.appendChild(el('pre', `block${cls}${prose ? ' prose' : ''}`, esc(dedent(text))));
    }
  }
  return frag;
}

function dedent(text) {
  const lines = text.split('\n');
  let min = Infinity;
  for (const l of lines) if (l.trim()) min = Math.min(min, l.length - l.trimStart().length);
  if (!isFinite(min) || min === 0) return text;
  return lines.map(l => l.slice(min)).join('\n');
}

function signature(code) {
  const m = code.match(/^\s*(?:public |private |protected |static |final |abstract )*[\w<>,\[\]. ]+\s+(\w+)\s*\(/m);
  return m ? m[1] + '(…)' : '';
}

/* ----------------------------------------------------------------------- data */
async function loadIndex() {
  const r = await fetch('data/index.json');
  if (!r.ok) throw new Error('data/index.json missing — run: python3 tools/build_ui.py');
  const d = await r.json();
  S.groups = d.groups;
  S.items = d.items;
  for (const it of d.items) {
    S.byId.set(it.id, it);
    if (!S.byGroup.has(it.g)) S.byGroup.set(it.g, []);
    S.byGroup.get(it.g).push(it);
  }
}

async function loadGroup(gid) {
  if (S.cache.has(gid)) return S.cache.get(gid);
  const r = await fetch(`data/g/${gid}.json`);
  const g = await r.json();
  const map = new Map(g.items.map(i => [i.id, i]));
  S.cache.set(gid, map);
  return map;
}

/* -------------------------------------------------------------------- sidebar */
const CHEV = '<svg class="chev" width="10" height="10" viewBox="0 0 10 10"><path d="M3 1.5 7 5 3 8.5" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';

function renderTree() {
  const tree = $('#tree');
  tree.innerHTML = '';
  if (S.query) return renderResults(tree);

  let sheet = null;
  for (const g of S.groups) {
    if (g.sheet !== sheet) {
      sheet = g.sheet;
      const n = S.groups.filter(x => x.sheet === sheet).reduce((a, x) => a + x.count, 0);
      tree.appendChild(el('div', 'sheet-label', `${esc(g.sheetLabel)} · ${n}`));
    }
    const open = S.openGroups.has(g.id);
    const wrap = el('div', `grp${open ? ' open' : ''}`);
    wrap.dataset.g = g.id;
    const doneN = (S.byGroup.get(g.id) || []).filter(i => S.done.has(i.id)).length;
    const btn = el('button', 'grp-btn',
      `${CHEV}<span class="grp-name">${esc(g.label)}</span><span class="grp-count">${doneN ? doneN + '/' : ''}${g.count}</span>`);
    btn.onclick = () => {
      S.openGroups.has(g.id) ? S.openGroups.delete(g.id) : S.openGroups.add(g.id);
      store.set(LS.open, [...S.openGroups]);
      renderTree();
    };
    wrap.appendChild(btn);
    const box = el('div', 'grp-items');
    if (open) fillItems(box, S.byGroup.get(g.id) || [], true);
    wrap.appendChild(box);
    tree.appendChild(wrap);
  }
  highlightActive();
}

function fillItems(box, items, grouped) {
  let sub = null;
  for (const it of items) {
    const key = (it.s || []).join('/');
    if (grouped && key !== sub) {
      sub = key;
      if (key) box.appendChild(el('div', 'sub-label', esc(key.split('/').join(' › '))));
    }
    box.appendChild(itemBtn(it, grouped));
  }
}

function itemBtn(it, hideGroup) {
  const b = el('button', `item${S.done.has(it.id) ? ' done' : ''}${it.guide ? ' guide' : ''}`);
  b.dataset.id = it.id;
  const g = S.groups.find(x => x.id === it.g);
  b.innerHTML =
    `<span class="item-num">${esc(it.n || '—')}</span>` +
    `<span class="item-t">${esc(it.t)}${hideGroup ? '' : ` <span style="color:var(--fg-3)">· ${esc(g ? g.label : '')}</span>`}</span>` +
    `<span class="tick">✓</span>`;
  b.onclick = () => open(it.id);
  return b;
}

function renderResults(tree) {
  const q = S.query.toLowerCase().trim();
  const terms = q.split(/\s+/).filter(Boolean);
  const hits = S.items.filter(it => terms.every(t => it.q.includes(t)));
  S.list = hits;
  tree.appendChild(el('div', 'results-head', `${hits.length} match${hits.length === 1 ? '' : 'es'}`));
  if (!hits.length) tree.appendChild(el('div', 'empty-note', 'Nothing matched. Try a shorter term, e.g. “kadane”, “dijkstra”, “dp on subsequences”.'));
  const box = el('div');
  box.style.padding = '0 0 0 2px';
  fillItems(box, hits.slice(0, 400), false);
  tree.appendChild(box);
  highlightActive();
}

function highlightActive() {
  document.querySelectorAll('.item.active').forEach(n => n.classList.remove('active'));
  if (!S.cur) return;
  const n = document.querySelector(`.item[data-id="${CSS.escape(S.cur)}"]`);
  if (n) { n.classList.add('active'); n.scrollIntoView({ block: 'nearest' }); }
}

/* ----------------------------------------------------------------- main view */
async function open(id, push = true) {
  const meta = S.byId.get(id);
  if (!meta) return;
  S.cur = id;
  store.set(LS.last, id);
  if (!S.query) {
    S.openGroups.add(meta.g);
    S.list = S.byGroup.get(meta.g) || [];
  }
  if (push) history.replaceState(null, '', '#' + id);
  const map = await loadGroup(meta.g);
  const doc = map.get(id);
  renderTree();
  renderDoc(doc);
  $('#scroll').scrollTop = 0;
  updateNav();
}

function renderDoc(d) {
  const host = $('#scroll');
  host.innerHTML = '';
  const doc = el('div', 'doc');
  const g = S.groups.find(x => x.id === `${d.sheet}__${d.module}`);
  $('#crumb').innerHTML =
    `<span>${esc(g ? g.sheetLabel : d.sheet)}</span><span style="color:var(--line)">/</span>` +
    `<span>${esc(g ? g.label : d.module)}</span>` +
    (d.subs.length ? `<span style="color:var(--line)">/</span><span>${esc(d.subs.join(' › '))}</span>` : '');

  /* header */
  const head = el('div', 'phead');
  const chips = el('div', 'chips');
  if (d.number) chips.appendChild(el('span', 'chip num', esc(d.number)));
  if (d.difficulty) chips.appendChild(el('span', `chip ${esc(d.difficulty.split(' ')[0])}`, esc(d.difficulty)));
  if (d.isGuide) chips.appendChild(el('span', 'chip', 'Pattern guide'));
  const bestCx = [...d.complexities].reverse().find(Boolean);
  if (bestCx) chips.appendChild(el('span', 'chip cx', esc('optimal ' + bestCx)));
  const nApp = d.sections.filter(s => s.title).length;
  if (nApp) chips.appendChild(el('span', 'chip', `${nApp} approach${nApp === 1 ? '' : 'es'}`));
  head.appendChild(chips);
  head.appendChild(el('h1', null, esc(d.title)));
  if (d.pattern) head.appendChild(el('div', 'pattern', `Pattern — ${esc(d.pattern)}`));

  const meta = el('div', 'phead-meta');
  const mark = el('button', 'mark-btn', `<span>✓</span><span>${S.done.has(d.id) ? 'Revised' : 'Mark revised'}</span>`);
  mark.setAttribute('aria-pressed', S.done.has(d.id));
  mark.onclick = () => toggleDone(d.id, mark);
  meta.appendChild(mark);
  if (d.url) meta.appendChild(el('a', null, `${esc(hostOf(d.url))} ↗`)).href = d.url;
  d.extras.forEach(e => meta.appendChild(el('span', null, esc(e))));
  meta.appendChild(el('span', null, `<code style="font-family:var(--mono);font-size:11px">${esc(d.path)}</code>`));
  head.appendChild(meta);
  doc.appendChild(head);

  /* table of contents */
  const titled = d.sections.filter(s => s.title);
  if (titled.length > 1) {
    const toc = el('div', 'toc');
    titled.forEach((s, i) => {
      const b = el('button', null, esc(shortTitle(s.title)));
      b.onclick = () => {
        const card = doc.querySelector(`[data-sec="${i}"]`);
        card.classList.add('open');
        card.scrollIntoView({ block: 'start' });
      };
      toc.appendChild(b);
    });
    doc.appendChild(toc);
  }

  /* brief */
  if (d.brief.length) {
    doc.appendChild(card('Overview', 'Problem & interview framing', renderChunks(d.brief), true, '', 'notes-only'));
  }

  /* sections */
  let si = -1;
  d.sections.forEach(sec => {
    const body = document.createDocumentFragment();
    let hasNotes = false, hasCode = false;
    sec.blocks.forEach(blk => {
      if (blk.type === 'notes') {
        hasNotes = true;
        const w = el('div', 'note notes-only');
        w.appendChild(renderChunks(blk.chunks));
        body.appendChild(w);
      } else {
        hasCode = true;
        body.appendChild(codeBlock(blk.text));
      }
    });
    if (!sec.title) {
      if (hasCode && !hasNotes && sec.blocks.every(b => b.text.split('\n').length <= 3)) return; // class braces
      doc.appendChild(card('', 'Code', body, false, '', 'code-only'));
      return;
    }
    si++;
    const c = card(sec.title, kickerFor(sec.title), body, si < 2, MARK[sec.marker] || '');
    c.dataset.sec = si;
    doc.appendChild(c);
  });

  host.appendChild(doc);
}

function card(title, kicker, body, open, marker, extraClass) {
  const c = el('div', `card${open ? ' open' : ''}${marker ? ' sec-' + marker : ''}${extraClass ? ' ' + extraClass : ''}`);
  const h = el('button', 'card-head',
    `${CHEV}<span class="card-title">${kicker ? `<span class="kicker">${esc(kicker)}</span>` : ''}${esc(title || 'Code')}</span>`);
  h.onclick = () => c.classList.toggle('open');
  c.appendChild(h);
  const b = el('div', 'card-body');
  b.appendChild(body);
  c.appendChild(b);
  return c;
}

function kickerFor(t) {
  const u = t.toUpperCase();
  if (u.startsWith('APPROACH')) return 'Approach';
  if (u.startsWith('FOLLOW')) return 'Follow-up';
  if (u.startsWith('OPTIMAL')) return 'Optimal';
  if (u.startsWith('BRUTE')) return 'Brute force';
  if (u.startsWith('BETTER')) return 'Better';
  if (u.startsWith('PATTERN')) return 'Pattern';
  if (u.startsWith('VARIANT')) return 'Variant';
  return '';
}

function shortTitle(t) {
  return t.replace(/^(APPROACH\s*\d+\s*[—–:-]?\s*)/i, m => m.match(/\d+/) ? '#' + m.match(/\d+/)[0] + ' ' : '')
          .split(/[:(]/)[0].trim().slice(0, 34) || t.slice(0, 34);
}

function codeBlock(text) {
  const w = el('div', 'code-wrap code-only');
  const sig = signature(text);
  const bar = el('div', 'code-bar', `<span class="sig">${esc(sig || 'java')}</span>`);
  const copy = el('button', 'copy-btn', 'copy');
  copy.onclick = () => { navigator.clipboard.writeText(text).then(() => toast('Code copied')); };
  bar.appendChild(copy);
  w.appendChild(bar);
  w.appendChild(el('pre', 'code', highlight(dedent(text))));
  return w;
}

function hostOf(u) { try { return new URL(u).hostname.replace(/^www\./, ''); } catch { return u; } }

/* ---------------------------------------------------------------- behaviour */
function toggleDone(id, btn) {
  S.done.has(id) ? S.done.delete(id) : S.done.add(id);
  store.set(LS.done, [...S.done]);
  if (btn) {
    btn.setAttribute('aria-pressed', S.done.has(id));
    btn.lastChild.textContent = S.done.has(id) ? 'Revised' : 'Mark revised';
  }
  renderTree();
  renderProgress();
}

function renderProgress() {
  const n = S.done.size, t = S.items.length;
  $('#pfill').style.width = (t ? (n / t) * 100 : 0) + '%';
  $('#ptxt').textContent = `${n} of ${t} revised`;
}

function setView(v) {
  S.view = v;
  store.set(LS.view, v);
  document.body.classList.toggle('view-code', v === 'code');
  document.body.classList.toggle('view-notes', v === 'notes');
  document.body.classList.toggle('hl-comments', v === 'comments');
  document.querySelectorAll('.seg button').forEach(b => b.setAttribute('aria-pressed', b.dataset.view === v));
}

function setTheme(t) {
  document.documentElement.dataset.theme = t;
  store.set(LS.theme, t);
  $('#theme-btn').textContent = t === 'light' ? '◐' : '◑';
}

function step(dir) {
  const list = S.list.length ? S.list : S.items;
  const i = list.findIndex(x => x.id === S.cur);
  const next = list[Math.max(0, Math.min(list.length - 1, i + dir))];
  if (next && next.id !== S.cur) open(next.id);
}

function updateNav() {
  const list = S.list.length ? S.list : S.items;
  const i = list.findIndex(x => x.id === S.cur);
  $('#prev').disabled = i <= 0;
  $('#next').disabled = i < 0 || i >= list.length - 1;
}

let tT;
function toast(msg) {
  const t = $('#toast');
  t.textContent = msg;
  t.classList.add('show');
  clearTimeout(tT);
  tT = setTimeout(() => t.classList.remove('show'), 1500);
}

function welcome() {
  const n = S.items.length, g = S.groups.length;
  const guides = S.items.filter(i => i.guide).length;
  $('#scroll').innerHTML = `
    <div class="welcome">
      <h1>DSA revision reader</h1>
      <p>Every solution in this repo, with its interview script, intuition, dry run and complexity
         notes laid out for reading — pick a topic on the left or hit <kbd>/</kbd> to search.</p>
      <div class="wcards">
        <div class="wcard"><b>${n - guides}</b><span>problems</span></div>
        <div class="wcard"><b>${guides}</b><span>pattern guides</span></div>
        <div class="wcard"><b>${g}</b><span>topics</span></div>
        <div class="wcard"><b>${S.done.size}</b><span>revised</span></div>
      </div>
      <div class="keys">
        <div><kbd>/</kbd> search &nbsp;·&nbsp; <kbd>j</kbd><kbd>k</kbd> next / previous problem</div>
        <div><kbd>r</kbd> mark revised &nbsp;·&nbsp; <kbd>1</kbd><kbd>2</kbd><kbd>3</kbd><kbd>4</kbd> reading mode &nbsp;·&nbsp; <kbd>t</kbd> theme</div>
        <div><kbd>e</kbd> expand all approaches &nbsp;·&nbsp; <kbd>c</kbd> collapse all</div>
      </div>
      <p style="color:var(--fg-3);font-size:12.5px;margin-top:26px">
        <b>Reading modes.</b> <i>Full</i> shows notes and code. <i>Notes</i> hides the code — read the
        intuition and try to write the solution yourself. <i>Code</i> hides the notes — read the code and
        recall why it works. <i>Comments</i> dims the syntax so the inline comments stand out.
      </p>
    </div>`;
  $('#crumb').innerHTML = `<span>${S.items.length} files parsed from src/main/java</span>`;
}

/* --------------------------------------------------------------------- boot */
async function boot() {
  setTheme(store.get(LS.theme, matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark'));
  S.done = new Set(store.get(LS.done, []));
  S.openGroups = new Set(store.get(LS.open, []));
  setView(store.get(LS.view, 'all'));

  try {
    await loadIndex();
  } catch (e) {
    $('#scroll').innerHTML = `<div class="welcome"><h1>No data yet</h1><p>${esc(e.message)}</p>
      <pre class="block">python3 tools/build_ui.py</pre></div>`;
    return;
  }

  renderTree();
  renderProgress();

  const hash = location.hash.slice(1);
  const last = store.get(LS.last, null);
  if (hash && S.byId.has(hash)) open(hash, false);
  else if (last && S.byId.has(last)) open(last, false);
  else welcome();

  /* search */
  const sb = $('#search');
  let t;
  sb.oninput = () => {
    clearTimeout(t);
    t = setTimeout(() => { S.query = sb.value; renderTree(); updateNav(); }, 90);
  };
  sb.onkeydown = e => {
    if (e.key === 'Escape') { sb.value = ''; S.query = ''; renderTree(); sb.blur(); }
    if (e.key === 'Enter') { const f = S.list[0]; if (f) { open(f.id); sb.blur(); } }
  };

  $('#prev').onclick = () => step(-1);
  $('#next').onclick = () => step(1);
  $('#theme-btn').onclick = () => setTheme(document.documentElement.dataset.theme === 'light' ? 'dark' : 'light');
  $('#reset-btn').onclick = () => {
    if (!S.done.size || !confirm(`Clear all ${S.done.size} revised marks?`)) return;
    S.done.clear(); store.set(LS.done, []); renderTree(); renderProgress(); toast('Progress cleared');
  };
  $('#nav-toggle').onclick = () => document.body.classList.toggle('nav-open');
  document.querySelectorAll('.seg button').forEach(b => b.onclick = () => setView(b.dataset.view));

  const VIEWS = { 1: 'all', 2: 'notes', 3: 'code', 4: 'comments' };
  addEventListener('keydown', e => {
    if (e.target.tagName === 'INPUT' || e.metaKey || e.ctrlKey || e.altKey) return;
    if (e.key === '/') { e.preventDefault(); sb.focus(); sb.select(); return; }
    if (VIEWS[e.key]) { setView(VIEWS[e.key]); toast('Mode: ' + VIEWS[e.key]); return; }
    switch (e.key) {
      case 'j': case 'ArrowDown': if (!e.shiftKey) { e.preventDefault(); step(1); } break;
      case 'k': case 'ArrowUp': if (!e.shiftKey) { e.preventDefault(); step(-1); } break;
      case 'r': if (S.cur) { toggleDone(S.cur, $('.mark-btn')); toast(S.done.has(S.cur) ? 'Marked revised' : 'Unmarked'); } break;
      case 't': setTheme(document.documentElement.dataset.theme === 'light' ? 'dark' : 'light'); break;
      case 'e': document.querySelectorAll('.card').forEach(c => c.classList.add('open')); break;
      case 'c': document.querySelectorAll('.card').forEach(c => c.classList.remove('open')); break;
    }
  });
  addEventListener('hashchange', () => {
    const h = location.hash.slice(1);
    if (h && h !== S.cur && S.byId.has(h)) open(h, false);
  });
}

boot();
})();
