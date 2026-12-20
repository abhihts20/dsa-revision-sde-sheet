#!/usr/bin/env python3
"""
Turn the annotated Java solution files in src/main/java into JSON the reader UI
(docs/index.html) consumes.

Run:  python3 tools/build_ui.py
Out:  docs/data/index.json          navigation + search index
      docs/data/g/<groupId>.json    full parsed content, one bundle per module/track

The parser leans on the conventions these files already follow:
  * a leading /** ... */ javadoc header fenced by ===== lines
  * body sections fenced by  // ===== ... =====  banners, one per approach
  * marker comments:  // ? intuition / script,  // * algorithm / dry run,  // ! warnings
  * headings sit at comment-indent <= 1, body text is indented further
"""
from __future__ import annotations

import json
import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "src" / "main" / "java"
OUT = ROOT / "docs" / "data"
JS_SRC = ROOT / "js"                       # JavaScript twins, same relative paths as SRC

DIVIDER = re.compile(r"^[=\-_~*#]{5,}$")
TABLE_ROW = re.compile(r"^\|.*\|\s*$")
CAPS_LEAD = re.compile(r"^[A-Z][A-Z0-9'’]*(?:[ \-/&][A-Z0-9'’]+)*")
MARKERS = {"?": "why", "*": "step", "!": "warn"}

DIFFICULTIES = {
    "fundamentals": "Fundamentals",
    "logicbuilding": "Logic building",
    "easy": "Easy",
    "medium": "Medium",
    "hard": "Hard",
}

MODULE_LABELS = {
    "a2z": "A2Z Sheet",
    "patterns": "Patterns",
}


# --------------------------------------------------------------------------- utils
def pretty(name: str) -> str:
    """m03_arrays -> Arrays ; t02_twopointers_slidingwindow -> Twopointers Slidingwindow"""
    name = re.sub(r"^[a-z]\d+_", "", name)
    return " ".join(w.capitalize() for w in name.split("_"))


ACRONYMS = {
    "DP", "BFS", "DFS", "BST", "LIS", "LCS", "MCM", "XOR", "LCA", "KMP", "DSU", "GCD",
    "LCM", "MST", "LRU", "LFU", "RMQ", "BIT", "TLE", "II", "III", "IV", "LL", "BT", "K",
}


def soften_caps(text: str) -> str:
    """'PATTERN GUIDE — GRAPHS' -> 'Pattern Guide — Graphs'. A heading shouted in
    source comments should not shout at 28px on screen."""
    if re.search(r"[a-z]", text):
        return text

    def fix(m: re.Match) -> str:
        w = m.group(0)
        return w if w.upper() in ACRONYMS else w.capitalize()

    return re.sub(r"[A-Za-z][A-Za-z']*", fix, text)


def split_camel(name: str) -> str:
    """P115_KadanesAlgorithm -> Kadanes Algorithm"""
    name = re.sub(r"^[PQ]?\d+_?", "", name)
    name = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", " ", name)
    name = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", " ", name)
    return name.strip()



def dedent_block(text: str) -> str:
    lines = text.split("\n")
    widths = [len(l) - len(l.lstrip()) for l in lines if l.strip()]
    cut = min(widths) if widths else 0
    return "\n".join(l[cut:] if l.strip() else "" for l in lines)


ALIGNED = re.compile(r"\S {3,}\S")
# content under these headings is a trace or a table: always monospace
FORCE_MONO = re.compile(
    r"DRY RUN|TRACE|COMPLEX|RECURRENCE|STATE|TABLE|EXAMPLE|WALKTHROUGH|SIMULAT", re.I
)


def is_prose(text: str) -> bool:
    """
    True when a block is sentences rather than something whose columns matter.
    Prose is set in a reading face; everything else stays monospace so dry-run
    tables, recurrences and ASCII diagrams keep their alignment.
    """
    lines = [l for l in text.split("\n") if l.strip()]
    if not lines:
        return False
    plain = 0
    for l in lines:
        if "|" in l or ALIGNED.search(l) or "->" in l and ALIGNED.search(l):
            continue
        plain += 1
    return plain / len(lines) >= 0.6


# ------------------------------------------------------------------------- chunking
def chunk_lines(lines: list[tuple[str, str]]) -> list[dict]:
    """
    lines: list of (marker, text) where text keeps its original indentation.
    Returns a list of chunks: {kind: heading|table|pre, marker, lines|text}
    """
    chunks: list[dict] = []
    buf: list[str] = []
    buf_marker = ""
    heading = ""

    def flush():
        nonlocal buf, buf_marker
        while buf and not buf[-1].strip():
            buf.pop()
        while buf and not buf[0].strip():
            buf.pop(0)
        if buf:
            body = dedent_block("\n".join(buf))
            prose = is_prose(body) and not FORCE_MONO.search(heading)
            chunks.append({"kind": "pre", "marker": buf_marker, "text": body, "prose": prose})
        buf = []
        buf_marker = ""

    i = 0
    while i < len(lines):
        marker, text = lines[i]
        stripped = text.strip()

        if not stripped or DIVIDER.match(stripped):
            flush()
            i += 1
            continue

        indent = len(text) - len(text.lstrip())

        # a run of table rows
        if TABLE_ROW.match(stripped):
            flush()
            rows = []
            while i < len(lines) and TABLE_ROW.match(lines[i][1].strip()):
                rows.append(lines[i][1].strip())
                i += 1
            chunks.append({"kind": "table", "marker": marker, "rows": rows})
            continue

        # a heading: shallow indent + a leading run of capitals, short, and not a
        # sentence (a long all-caps sentence in the pattern guides is prose, not a heading)
        lead = CAPS_LEAD.match(stripped)
        head_words = len(re.split(r"[:(\u2014]", stripped, maxsplit=1)[0].split())
        if (
            indent <= 1
            and lead
            and len(lead.group(0)) >= 2
            and len(stripped) <= 78
            and head_words <= 8
            and stripped[-1] not in ",.;"
        ):
            flush()
            heading = stripped
            chunks.append({"kind": "heading", "marker": marker, "text": stripped})
            i += 1
            continue

        if buf and marker != buf_marker:
            flush()
        if not buf:
            buf_marker = marker
        buf.append(text)
        i += 1

    flush()
    return chunks


def parse_table(rows: list[str]) -> dict:
    cells = [[c.strip() for c in r.strip().strip("|").split("|")] for r in rows]
    header, body = None, cells
    if len(cells) >= 2 and all(set(c) <= set("-: ") and c for c in cells[1]):
        header, body = cells[0], cells[2:]
    width = max((len(r) for r in cells), default=0)
    if header:
        header += [""] * (width - len(header))
    body = [r + [""] * (width - len(r)) for r in body]
    return {"head": header, "body": body}


def finalize(chunks: list[dict]) -> list[dict]:
    out = []
    for c in chunks:
        if c["kind"] == "table":
            t = parse_table(c["rows"])
            out.append({"kind": "table", "marker": c["marker"], **t})
        else:
            out.append(c)
    return out


# -------------------------------------------------------------------------- parsing
def parse_comment_line(raw: str) -> tuple[str, str] | None:
    """'   // ?   Every subarray...' -> ('?', '  Every subarray...'), else None."""
    s = raw.strip()
    if not s.startswith("//"):
        return None
    body = s[2:]
    if body[:1] == "/":                      # ///
        body = body.lstrip("/")
    marker = ""
    m = re.match(r"^ ?([?*!])(\s|$)", body)
    if m:
        marker = m.group(1)
        body = body[m.end(1):]
    if body.startswith(" "):
        body = body[1:]
    return marker, body.rstrip()


def parse_header(lines: list[str], start: int) -> tuple[list[str], int]:
    """Collect the javadoc block starting at `start` (the /** line). Returns (content, next_index)."""
    content: list[str] = []
    i = start
    first = lines[i].strip()
    if first.startswith("/**"):
        rest = first[3:]
        if rest.strip().endswith("*/"):
            rest = rest.strip()[:-2]
            return [rest.strip()], i + 1
        if rest.strip():
            content.append(rest.strip())
        i += 1
    while i < len(lines):
        s = lines[i].rstrip()
        t = s.strip()
        if t.endswith("*/"):
            t = t[: t.rfind("*/")].rstrip()
            t = re.sub(r"^\*\s?", "", t.lstrip())
            if t.strip():
                content.append(t)
            return content, i + 1
        stripped = re.sub(r"^\s*\*\s?", "", s) if re.match(r"^\s*\*", s) else s.strip()
        content.append(stripped.rstrip())
        i += 1
    return content, i


def parse_file(path: Path) -> dict:
    text = path.read_text(encoding="utf-8", errors="replace")
    lines = text.split("\n")

    rel = path.relative_to(SRC).as_posix()
    parts = rel.split("/")
    sheet = parts[0]
    module = parts[1] if len(parts) > 2 else ""
    subs = parts[2:-1]
    stem = path.stem

    pkg = ""
    imports: list[str] = []
    header: list[str] = []
    body_start = 0

    i = 0
    while i < len(lines):
        s = lines[i].strip()
        if s.startswith("package "):
            pkg = s
            i += 1
            continue
        if s.startswith("import "):
            imports.append(s)
            i += 1
            continue
        if s.startswith("/**") and not header:
            header, i = parse_header(lines, i)
            body_start = i
            break
        if s.startswith("/*"):
            header, i = parse_header(lines, i)
            body_start = i
            break
        if s and not s.startswith("//"):
            body_start = i
            break
        i += 1
    else:
        body_start = len(lines)

    # ---- header -> title / url / brief chunks
    title = split_camel(stem)
    url = ""
    extras: list[str] = []
    pattern_note = ""
    brief_lines: list[tuple[str, str]] = []

    hdr = list(header)
    # drop leading blanks
    while hdr and not hdr[0].strip():
        hdr.pop(0)
    # title block: lines up to the second divider
    cursor = 0
    if hdr and DIVIDER.match(hdr[0].strip()):
        cursor = 1
        tblock = []
        while cursor < len(hdr) and not DIVIDER.match(hdr[cursor].strip()):
            tblock.append(hdr[cursor])
            cursor += 1
        cursor += 1
        if tblock:
            first = tblock[0].strip()
            if "PATTERN:" in first:
                first, pattern_note = first.split("PATTERN:", 1)
                pattern_note = pattern_note.strip()
            # strip only a leading problem id (#115, P115, Q01) — never a leading
            # number that is part of the title itself ("3 Sum", "4 Sum").
            title = re.sub(r"^(?:#\s*\d+|[PQ]\d+)\s+", "", first.strip()).strip()
            title = soften_caps(title or split_camel(stem))
            for extra in tblock[1:]:
                e = extra.strip()
                if not e:
                    continue
                if e.startswith("http"):
                    url = e
                else:
                    extras.append(e)
    for ln in hdr[cursor:]:
        brief_lines.append(("", ln))

    brief = finalize(chunk_lines(brief_lines))

    problem = ""
    for idx, c in enumerate(brief):
        if c["kind"] == "heading" and c["text"].upper().startswith("PROBLEM"):
            for nxt in brief[idx + 1:]:
                if nxt["kind"] == "pre":
                    problem = nxt["text"]
                    break
            break

    # ---- body -> sections of (notes, code)
    sections: list[dict] = []
    current = {"title": "", "marker": "", "blocks": []}
    sections.append(current)

    pending: list[tuple[str, str]] = []   # comment run
    code: list[str] = []                  # code run
    blanks: list[str] = []
    banner_open = False                   # last divider opened a new section banner

    def flush_code():
        nonlocal code
        while code and not code[-1].strip():
            code.pop()
        while code and not code[0].strip():
            code.pop(0)
        if code:
            current["blocks"].append({"type": "code", "text": "\n".join(code)})
        code = []

    def flush_comment():
        nonlocal pending, banner_open
        if pending:
            chunks = finalize(chunk_lines(pending))
            if banner_open and chunks and chunks[0]["kind"] == "heading":
                head = chunks.pop(0)
                _new_section({"title": head["text"], "marker": head["marker"], "blocks": []})
            if chunks:
                current["blocks"].append({"type": "notes", "chunks": chunks})
        pending = []
        banner_open = False

    def _new_section(sec):
        nonlocal current
        if not current["title"] and not current["blocks"]:
            sections.pop()
        sections.append(sec)
        current = sec

    for raw in lines[body_start:]:
        parsed = parse_comment_line(raw)
        if parsed is not None:
            if code:
                flush_code()
            marker, ctext = parsed
            if DIVIDER.match(ctext.strip()):
                if pending:
                    # a closing / separating rule: flush what we have, no new banner
                    flush_comment()
                else:
                    banner_open = True
                continue
            pending.extend([("", b) for b in blanks])
            blanks = []
            pending.append((marker, ctext))
            continue

        if not raw.strip():
            if pending or code:
                blanks.append("")
            continue

        if pending:
            flush_comment()
        if blanks:
            code.extend(blanks)
            blanks = []
        code.append(raw.rstrip())

    flush_comment()
    flush_code()
    sections = [s for s in sections if s["blocks"] or s["title"]]

    # ---- derived metadata
    difficulty = ""
    for s in subs:
        if s in DIFFICULTIES:
            difficulty = DIFFICULTIES[s]
    num_m = re.match(r"^([PQ])(\d+)_", stem)
    number = f"{num_m.group(1)}{int(num_m.group(2))}" if num_m else ""
    order = int(num_m.group(2)) if num_m else 0

    complexities = []
    for sec in sections:
        best = ""
        for blk in sec["blocks"]:
            if blk["type"] != "notes":
                continue
            hit = False
            for c in blk["chunks"]:
                if c["kind"] == "heading" and "COMPLEX" in c["text"].upper():
                    hit = True
                    continue
                if hit and c["kind"] == "pre":
                    m = re.search(r"O\([^)]*\)", c["text"])
                    if m:
                        best = m.group(0)
                    break
                if hit and c["kind"] == "table":
                    hit = False
            if best:
                break
        complexities.append(best)

    is_guide = stem == "PatternGuide"
    pid = rel[:-5].replace("/", "__")

    searchable = " ".join(
        [title, number, stem, pattern_note, problem, " ".join(s["title"] for s in sections)]
    ).lower()

    return {
        "id": pid,
        "path": rel,
        "sheet": sheet,
        "module": module,
        "subs": subs,
        "file": path.name,
        "title": title,
        "number": number,
        "order": order,
        "url": url,
        "extras": extras,
        "pattern": pattern_note,
        "difficulty": difficulty,
        "isGuide": is_guide,
        "package": pkg,
        "imports": imports,
        "brief": brief,
        "problem": problem,
        "sections": sections,
        "complexities": complexities,
        "search": searchable,
        "loc": len([l for l in lines if l.strip()]),
    }



SUB_RANK = {
    "fundamentals": 0, "basicmaths": 0, "basicrecursion": 0, "basicstrings": 0,
    "basicarrays": 0, "basichashing": 0, "patterns": 0,
    "logicbuilding": 1, "easy": 2, "medium": 3, "hard": 4,
}


def sub_key(subs: list[str]) -> list:
    """Order difficulty folders by difficulty, everything else alphabetically."""
    return [(SUB_RANK.get(s, 5), s) for s in subs]


# ----------------------------------------------------------------------------- main
def main() -> int:
    files = sorted(SRC.rglob("*.java"))
    if not files:
        print(f"no .java files under {SRC}", file=sys.stderr)
        return 1

    groups: dict[str, dict] = {}
    index_items: list[dict] = []

    for f in files:
        try:
            doc = parse_file(f)
        except Exception as exc:                      # keep the build going
            print(f"!! {f.relative_to(ROOT)}: {exc}", file=sys.stderr)
            continue

        # the JavaScript twin lives at js/<same path>.js, when it has been written
        js_file = JS_SRC / f.relative_to(SRC).with_suffix(".js")
        doc["js"] = js_file.read_text(encoding="utf-8") if js_file.exists() else None

        gid = f"{doc['sheet']}__{doc['module']}" if doc["module"] else doc["sheet"]
        g = groups.setdefault(
            gid,
            {
                "id": gid,
                "sheet": doc["sheet"],
                "sheetLabel": MODULE_LABELS.get(doc["sheet"], pretty(doc["sheet"])),
                "module": doc["module"],
                "label": pretty(doc["module"]) if doc["module"] else pretty(doc["sheet"]),
                "items": [],
            },
        )
        g["items"].append(doc)

        index_items.append(
            {
                "id": doc["id"],
                "g": gid,
                "t": doc["title"],
                "n": doc["number"],
                "o": doc["order"],
                "s": doc["subs"],
                "d": doc["difficulty"],
                "p": doc["pattern"],
                "guide": doc["isGuide"],
                "j": doc["js"] is not None,
                "c": doc["complexities"][-1] if doc["complexities"] else "",
                "q": doc["search"],
                "b": doc["problem"].strip().split("\n")[0].strip() if doc["problem"] else "",
            }
        )

    (OUT / "g").mkdir(parents=True, exist_ok=True)
    for gid, g in groups.items():
        g["items"].sort(key=lambda d: (not d["isGuide"], sub_key(d["subs"]), d["order"], d["file"]))
        (OUT / "g" / f"{gid}.json").write_text(
            json.dumps(g, ensure_ascii=False, separators=(",", ":")), encoding="utf-8"
        )

    sheets_order = {"a2z": 0, "patterns": 1}
    group_list = sorted(
        (
            {
                "id": g["id"],
                "sheet": g["sheet"],
                "sheetLabel": g["sheetLabel"],
                "module": g["module"],
                "label": g["label"],
                "count": len(g["items"]),
            }
            for g in groups.values()
        ),
        key=lambda g: (sheets_order.get(g["sheet"], 9), g["module"]),
    )
    index_items.sort(key=lambda it: (it["g"], not it["guide"], sub_key(it["s"]), it["o"], it["t"]))

    (OUT / "index.json").write_text(
        json.dumps(
            {"groups": group_list, "items": index_items, "total": len(index_items)},
            ensure_ascii=False,
            separators=(",", ":"),
        ),
        encoding="utf-8",
    )

    size = sum(p.stat().st_size for p in OUT.rglob("*.json"))
    print(f"parsed {len(index_items)} files into {len(group_list)} groups  ({size/1e6:.1f} MB json)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
