#!/usr/bin/env bash
# Compiles every solution into ./out.
# Usage:
#   ./build.sh                       -> compile everything
#   ./build.sh a2z.m03_arrays.medium.P111_TwoSum   -> compile everything, then run that class's main()
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
find src/main/java -name '*.java' > out/sources.txt
javac -encoding UTF-8 -d out @out/sources.txt
echo "Compiled $(wc -l < out/sources.txt | tr -d ' ') files into ./out"
if [[ $# -gt 0 ]]; then
  java -cp out "$1"
fi
