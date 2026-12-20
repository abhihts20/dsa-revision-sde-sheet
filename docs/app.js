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

// JavaScript adds its own keywords on top of the Java set; the Java words are harmless in JS.
const KW_JS = new Set([...KW, ...('const let function async await typeof export require yield of undefined ' +
  'constructor static delete in with debugger').split(' ')]);

function highlight(src, lang) {
  const words = lang === 'js' ? KW_JS : KW;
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
    else if (words.has(t)) out += `<span class="tok-kw">${esc(t)}</span>`;
    else if (/^[A-Z]/.test(t)) out += `<span class="tok-type">${esc(t)}</span>`;
    else out += esc(t);
  }
  return out + esc(src.slice(last));
}

/* --------------------------------------------------------------------- chunks */
function renderChunks(chunks) {
  // A heading owns everything that follows it until the next heading, so the
  // label and its body read as one block with a single marker rail.
  const frag = document.createDocumentFragment();
  let group = null;

  const openGroup = (marker, headText) => {
    group = el('div', `note-group${MARK[marker] ? ' m-' + MARK[marker] : ''}`);
    if (headText != null) {
      const [, label, qual] = headText.match(/^([^(:]+)(.*)$/) || [, headText, ''];
      group.appendChild(el('div', 'n-head',
        `<span class="label">${esc(label.trim())}</span>` +
        (qual.trim() ? `<span class="qual">${esc(qual.trim())}</span>` : '')));
    }
    frag.appendChild(group);
  };

  for (const c of chunks) {
    if (c.kind === 'heading') { openGroup(c.marker, c.text); continue; }
    if (!group) openGroup(c.marker, null);
    group.appendChild(c.kind === 'table' ? buildTable(c) : buildPre(c));
  }
  return frag;
}

function buildTable(c) {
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
  return t;
}

function buildPre(c) {
  const text = c.text || '';
  // `prose` is decided at build time: sentences get a reading face, anything
  // whose columns matter (dry runs, recurrences, ASCII tables) stays monospace.
  return c.prose ? el('div', 'prose', esc(text)) : el('pre', 'mono', esc(text));
}

function dedent(text) {   // code blocks only — note chunks arrive dedented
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
    const ord = (g.module.match(/^[a-z](\d+)/) || [, ''])[1];
    const btn = el('button', 'grp-btn state',
      `${CHEV}${ord ? `<span class="grp-num">${esc(ord)}</span>` : ''}` +
      `<span class="grp-name">${esc(g.label)}</span>` +
      `<span class="grp-count">${doneN ? doneN + '/' : ''}${g.count}</span>`);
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
  const b = el('button', `item state${S.done.has(it.id) ? ' done' : ''}${it.guide ? ' guide' : ''}`);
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
  document.body.classList.remove('nav-open');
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
  const g = S.groups.find(x => x.id === `${d.sheet}__${d.module}`);
  $('#crumb').innerHTML =
    `<span>${esc(g ? g.sheetLabel : d.sheet)}</span><span class="sep">/</span>` +
    `<span>${esc(g ? g.label : d.module)}</span>` +
    (d.subs.length ? `<span class="sep">/</span><span>${esc(d.subs.join(' › '))}</span>` : '');

  const doc = el('div', 'doc');
  const col = el('div', 'col');
  doc.appendChild(col);

  /* ---- header */
  const head = el('div', 'phead');
  head.appendChild(el('h1', null, esc(d.title)));

  // a dek under the title: the statement itself, lifted out of the overview
  const { dek, brief } = splitBrief(d);
  if (dek) head.appendChild(el('p', 'dek', esc(dek)));
  if (d.pattern) head.appendChild(el('div', 'pattern', `<b>Pattern</b> — ${esc(d.pattern)}`));

  const meta = el('div', 'phead-meta');
  const factRow = el('div', 'phead-facts');
  const facts = [];
  if (d.number) facts.push(esc(d.number));
  if (d.difficulty) facts.push(`<span class="diff-${esc(d.difficulty.split(' ')[0])}">${esc(d.difficulty)}</span>`);
  if (d.isGuide) facts.push('Pattern guide');
  if (d.js) facts.push('JavaScript');
  const nApp = d.sections.filter(x => x.title).length;
  if (nApp) facts.push(`${nApp} approach${nApp === 1 ? '' : 'es'}`);
  const bestCx = [...d.complexities].reverse().find(Boolean);
  if (bestCx) facts.push(`optimal ${esc(bestCx)}`);
  d.extras.forEach(e => facts.push(esc(e)));
  facts.forEach(f => factRow.appendChild(el('span', 'fact', f)));
  if (d.url) {
    const a = el('a', 'fact', `${esc(hostOf(d.url))} ↗`);
    a.href = d.url; a.target = '_blank'; a.rel = 'noreferrer';
    factRow.appendChild(a);
  }
  factRow.appendChild(el('span', 'fact path', esc(d.path)));
  meta.appendChild(factRow);
  meta.appendChild(markButton(d.id));
  head.appendChild(meta);
  col.appendChild(head);

  /* ---- overview */
  if (brief.length) {
    const ov = el('div', 'overview notes-only');
    ov.appendChild(renderChunks(brief));
    col.appendChild(ov);
  }

  /* ---- approaches */
  const titled = [];
  let idx = 0;
  d.sections.forEach(sec => {
    const body = document.createDocumentFragment();
    let hasCode = false, hasNotes = false;
    sec.blocks.forEach(blk => {
      if (blk.type === 'notes') {
        hasNotes = true;
        const w = el('div', 'notes-only');
        w.appendChild(renderChunks(blk.chunks));
        body.appendChild(w);
      } else {
        hasCode = true;
        body.appendChild(codeBlock(blk.text));
      }
    });

    if (!sec.title) {
      // the bare `public class X {` / `}` fragments carry nothing to read
      if (!hasNotes && sec.blocks.every(b => b.text.split('\n').length <= 3)) return;
      const bare = el('div', 'approach open code-only');
      bare.appendChild(apBody(body));
      col.appendChild(bare);
      return;
    }

    const parts = parseApproachTitle(sec.title);
    const cx = d.complexities[d.sections.indexOf(sec)] || '';
    const n = ++idx;
    const art = el('article', `approach${n <= 2 ? ' open' : ''}`);
    art.id = `ap-${n}`;
    const h = el('button', 'ap-head state');
    h.setAttribute('aria-expanded', n <= 2);
    h.title = sec.title;
    h.innerHTML =
      `<span class="ap-index">${parts.index || n}</span>` +
      `<span class="ap-main">` +
        // the kicker line only earns its space when there is a title under it
        (parts.kicker && parts.title ? `<span class="ap-kicker">${esc(parts.kicker)}</span>` : '') +
        `<span class="ap-title">${esc(parts.title || parts.kicker)}</span>` +
      `</span>` +
      (cx ? `<span class="ap-cx">${esc(cx)}</span>` : '') + CHEV;
    h.onclick = () => {
      const open = art.classList.toggle('open');
      h.setAttribute('aria-expanded', open);
    };
    art.appendChild(h);
    art.appendChild(apBody(body));
    col.appendChild(art);
    titled.push({ n, kicker: parts.kicker, title: parts.title, cx, id: `ap-${n}` });
  });

  /* ---- JavaScript twin: the whole program, same approaches, checked against the Java output */
  if (d.js) {
    const art = el('article', 'approach code-only open');
    art.id = 'ap-js';
    const h = el('button', 'ap-head state');
    h.setAttribute('aria-expanded', true);
    h.title = 'JavaScript version of this problem';
    h.innerHTML =
      `<span class="ap-index">JS</span>` +
      `<span class="ap-main">` +
        `<span class="ap-kicker">Node.js · same approaches as the Java above</span>` +
        `<span class="ap-title">JavaScript solution</span>` +
      `</span>` + CHEV;
    h.onclick = () => {
      const open = art.classList.toggle('open');
      h.setAttribute('aria-expanded', open);
    };
    art.appendChild(h);
    const body = document.createDocumentFragment();
    body.appendChild(codeBlock(d.js, 'js'));
    art.appendChild(apBody(body));
    col.appendChild(art);
  }

  /* ---- right rail */
  doc.appendChild(buildRail(titled, d));
  host.appendChild(doc);
}

/* grid-template-rows 0fr -> 1fr animates height with no measuring, but it only
   works when the growing row's child clips and carries no padding of its own. */
function apBody(content) {
  const body = el('div', 'ap-body');
  const clip = el('div', 'ap-clip');
  const inner = el('div', 'ap-inner');
  inner.appendChild(content);
  clip.appendChild(inner);
  body.appendChild(clip);
  return body;
}

/* The PROBLEM block opens with the statement and then indents a worked example.
   The statement becomes the dek under the title, the example stays in the
   overview, and neither is shown twice. */
function splitBrief(d) {
  const brief = d.brief.map(c => ({ ...c }));
  const i = brief.findIndex(c => c.kind === 'heading' && /^PROBLEM/i.test(c.text));
  if (i < 0) return { dek: '', brief };
  const body = brief[i + 1];
  if (!body || body.kind !== 'pre') return { dek: '', brief };

  const lines = body.text.split('\n');
  let cut = 0;
  while (cut < lines.length && lines[cut].trim() && !/^\s/.test(lines[cut])) cut++;
  if (!cut) return { dek: '', brief };

  const dek = lines.slice(0, cut).join('\n').trim();
  const rest = lines.slice(cut).join('\n').replace(/^\n+/, '').trimEnd();
  if (rest.trim()) body.text = rest;
  else brief.splice(i, 2);              // nothing left under PROBLEM: drop the heading too
  return { dek, brief };
}

function markButton(id) {
  const b = el('button', 'mark-btn state',
    `<span>✓</span><span>${S.done.has(id) ? 'Revised' : 'Mark revised'}</span>`);
  b.setAttribute('aria-pressed', S.done.has(id));
  b.onclick = () => toggleDone(id, b);
  return b;
}

function buildRail(items, d) {
  const rail = el('aside', 'rail');
  if (items.length) {
    rail.appendChild(el('div', 'rail-title', 'Approaches'));
    const list = el('div', 'rail-list');
    items.forEach(it => {
      const b = el('button', 'rail-item state');
      b.innerHTML =
        `<span class="rail-n">${it.n}</span>` +
        `<span class="rail-t">${esc(it.kicker || it.title)}</span>` +
        (it.cx ? `<span class="rail-cx">${esc(it.cx)}</span>` : '');
      b.onclick = () => {
        const card = document.getElementById(it.id);
        card.classList.add('open');
        card.querySelector('.ap-head').setAttribute('aria-expanded', true);
        card.scrollIntoView({ block: 'start' });
      };
      list.appendChild(b);
    });
    rail.appendChild(list);
    rail.appendChild(el('div', 'rail-sep'));
  }
  rail.appendChild(el('div', 'rail-note',
    `<span><kbd>e</kbd><kbd>c</kbd> expand &amp; collapse</span>` +
    `<span><kbd>j</kbd><kbd>k</kbd> next problem</span>` +
    `<span><kbd>r</kbd> mark revised</span>`));
  return rail;
}

const ACRONYMS = new Set(['DP','BFS','DFS','BST','LIS','LCS','MCM','XOR','LCA','KMP','DSU','GCD','LCM',
  'MST','API','II','III','IV','O','N','K','TLE','ASCII','LRU','LFU','BIT','RMQ']);

function titleCase(s) {
  return s.trim().toLowerCase().split(/\s+/).map((w, i) => {
    const up = w.toUpperCase();
    if (ACRONYMS.has(up)) return up;
    return i === 0 ? w.charAt(0).toUpperCase() + w.slice(1) : w;
  }).join(' ');
}

function parseApproachTitle(raw) {
  let t = raw.trim(), index = '';
  const ap = t.match(/^APPROACH\s*(\d+)\s*[—–:\-]*\s*(.*)$/i);
  if (ap) { index = ap[1]; t = ap[2]; }
  let kicker = '', title = '';
  const dash = t.match(/^([A-Z][A-Z0-9 '\-&]{1,26}?)\s*[—–]\s*(.+)$/);
  const colon = t.match(/^([A-Z][A-Z0-9 '\-&]{1,26}?)\s*:\s*(.+)$/);
  const m = dash || colon;
  if (m) { kicker = titleCase(m[1]); title = m[2].trim(); }
  else if (/^[A-Z0-9 '\-&]+$/.test(t) && t.length <= 30) { kicker = titleCase(t); }
  else { title = t; }
  return { index, kicker, title };
}

function codeBlock(text, lang = 'java') {
  const w = el('div', 'code-wrap code-only');
  const sig = lang === 'js' ? '' : signature(text);
  const bar = el('div', 'code-bar', `<span class="sig">${esc(sig || (lang === 'js' ? 'javascript' : 'java'))}</span>`);
  const copy = el('button', 'copy-btn state', 'copy');
  copy.onclick = () => { navigator.clipboard.writeText(text).then(() => toast('Code copied')); };
  bar.appendChild(copy);
  w.appendChild(bar);
  w.appendChild(el('pre', 'code', highlight(dedent(text), lang)));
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
  document.querySelector('meta[name="color-scheme"]')?.setAttribute('content', t);
}

function step(dir) {
  const list = S.list.length ? S.list : S.items;
  const i = list.findIndex(x => x.id === S.cur);
  const next = list[Math.max(0, Math.min(list.length - 1, i + dir))];
  if (next && next.id !== S.cur) open(next.id);
}

function setAllOpen(open) {
  document.querySelectorAll('.approach').forEach(a => {
    a.classList.toggle('open', open);
    const h = a.querySelector('.ap-head');
    if (h) h.setAttribute('aria-expanded', open);
  });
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
  const n = S.items.length, guides = S.items.filter(i => i.guide).length;
  $('#scroll').innerHTML = `
    <div class="welcome">
      <h1>DSA revision reader</h1>
      <p>Every solution in this repo laid out for reading — the interview script, the intuition,
         the dry run and the commented code, one card per approach.</p>
      <div class="wcards">
        <div class="wcard"><b>${n - guides}</b><span>problems</span></div>
        <div class="wcard"><b>${guides}</b><span>pattern guides</span></div>
        <div class="wcard"><b>${S.groups.length}</b><span>topics</span></div>
        <div class="wcard"><b>${S.done.size}</b><span>revised</span></div>
      </div>
      <div class="keys">
        <div><kbd>/</kbd> search<span style="color:var(--fg-3)">·</span><kbd>j</kbd><kbd>k</kbd> next &amp; previous problem<span style="color:var(--fg-3)">·</span><kbd>r</kbd> mark revised</div>
        <div><kbd>e</kbd><kbd>c</kbd> expand &amp; collapse approaches<span style="color:var(--fg-3)">·</span><kbd>t</kbd> theme</div>
      </div>
      <div class="modes">
        <div class="mode-row"><b><kbd>1</kbd> Full</b><span>Notes and code together.</span></div>
        <div class="mode-row"><b><kbd>2</kbd> Notes</b><span>Code hidden — read the idea, then write the solution yourself.</span></div>
        <div class="mode-row"><b><kbd>3</kbd> Code</b><span>Notes hidden — read the code and recall why it works.</span></div>
        <div class="mode-row"><b><kbd>4</kbd> Comments</b><span>Syntax dimmed so the inline comments carry the page.</span></div>
      </div>
    </div>`;
  $('#crumb').innerHTML = `<span>${n} files parsed from src/main/java</span>`;
}

/* --------------------------------------------------------------------- boot */
async function boot() {
  setTheme(store.get(LS.theme, 'light'));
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
  $('#scrim').onclick = () => document.body.classList.remove('nav-open');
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
      case 'e': setAllOpen(true); break;
      case 'c': setAllOpen(false); break;
    }
  });
  addEventListener('hashchange', () => {
    const h = location.hash.slice(1);
    if (h && h !== S.cur && S.byId.has(h)) open(h, false);
  });
}

boot();
})();
