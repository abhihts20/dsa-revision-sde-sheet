#!/usr/bin/env python3
"""
Check that every JS solution prints exactly what its Java twin prints.

Each file js/<path>/<Name>.js mirrors src/main/java/<path>/<Name>.java, and its main()
runs the same examples. This script runs both and compares stdout line by line.

  python3 tools/compare_js_java.py                 # compare everything under js/
  python3 tools/compare_js_java.py js/a2z/m17_dp   # just one folder (or single files)
  python3 tools/compare_js_java.py --refresh       # re-run the Java side first

The Java outputs are cached in out/java-output/ (rebuilt with --refresh, or when missing).
Small formatting differences are normalised: Java prints 5.0 where JS prints 5, and
trailing spaces are ignored. Needs: JDK 21+, Node 18+.
"""
from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JS = ROOT / "js"
SRC = ROOT / "src" / "main" / "java"
OUT = ROOT / "out"
CACHE = OUT / "java-output"


def capture_java() -> None:
    print("building Java and capturing outputs ...", flush=True)
    subprocess.run(["./build.sh"], cwd=ROOT, check=True, stdout=subprocess.DEVNULL)
    tools_out = OUT / "tools"
    tools_out.mkdir(parents=True, exist_ok=True)
    subprocess.run(["javac", "-d", str(tools_out), str(ROOT / "tools" / "CaptureOutputs.java")], check=True)
    classes = sorted(
        ".".join(p.relative_to(SRC).with_suffix("").parts)
        for p in SRC.rglob("*.java")
        if "public static void main" in p.read_text(encoding="utf-8")
    )
    listing = tools_out / "classes.txt"
    listing.write_text("\n".join(classes), encoding="utf-8")
    subprocess.run(["java", "-cp", f"{OUT}:{tools_out}", "CaptureOutputs", str(listing), str(CACHE)], check=True)


def norm(text: str) -> str:
    text = re.sub(r"(?<![\w.])(-?\d+)\.0(?!\d)", r"\1", text)   # 5.0 -> 5
    return "\n".join(line.rstrip() for line in text.strip().splitlines())


def main(argv: list[str]) -> int:
    refresh = "--refresh" in argv
    targets = [Path(a).resolve() for a in argv if not a.startswith("--")] or [JS]
    if refresh or not CACHE.exists():
        capture_java()
    files: list[Path] = []
    for t in targets:
        files += sorted(t.rglob("*.js")) if t.is_dir() else [t]
    files = [f for f in files if f.relative_to(JS).parts[0] != "lib"]
    ok = 0
    problems = 0
    for f in files:
        cls = ".".join(f.relative_to(JS).with_suffix("").parts)
        expected = CACHE / f"{cls}.txt"
        run = subprocess.run(["node", str(f)], capture_output=True, text=True, timeout=120)
        if run.returncode != 0:
            problems += 1
            print(f"ERROR {cls}\n{run.stderr[-1500:]}")
            continue
        if not expected.exists():
            print(f"NO JAVA OUTPUT  {cls}  (no matching Java class with a main?)")
            continue
        a, b = norm(expected.read_text(encoding="utf-8")), norm(run.stdout)
        if a == b:
            ok += 1
            continue
        problems += 1
        print(f"DIFF  {cls}")
        al, bl = a.splitlines(), b.splitlines()
        for i in range(max(len(al), len(bl))):
            x = al[i] if i < len(al) else "<missing>"
            y = bl[i] if i < len(bl) else "<missing>"
            if x != y:
                print(f"   java: {x}\n   js  : {y}")
    print(f"== {ok} match, {problems} problem(s), {len(files)} JS file(s) checked")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
