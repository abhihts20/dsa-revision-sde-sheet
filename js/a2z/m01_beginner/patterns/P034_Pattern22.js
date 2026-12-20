'use strict';
// #34 Pattern 22 — Concentric number squares of size (2n-1) x (2n-1), n on the outside.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P034_Pattern22.java

// APPROACH 1 — BRUTE: paint squares from outside in
// Intuition: paint the whole grid with n, then the inner square with n-1, and so on.
// Time O(n^3), Space O(n^2).
function printPaintRings(n) {
    const size = 2 * n - 1;
    const g = Array.from({ length: size }, () => new Array(size).fill(0));
    for (let v = n; v >= 1; v--) {
        const off = n - v;                            // this square's distance from the border
        for (let i = off; i < size - off; i++)
            for (let j = off; j < size - off; j++) g[i][j] = v;   // paint the whole inner square
    }
    for (const r of g) console.log(r.join(' '));
}

// APPROACH 2 — OPTIMAL: distance to the nearest edge
// Intuition: a cell's value is n minus its ring index, and its ring index is its
// distance to the nearest edge: d = min(top, bottom, left, right).
// Example n = 3, centre cell (2,2): d = 2 -> value 3 - 2 = 1.
// Time O(n^2), Space O(1).
function printMinDistance(n) {
    const size = 2 * n - 1;
    for (let i = 0; i < size; i++) {
        const row = [];
        for (let j = 0; j < size; j++) {
            const d = Math.min(i, size - 1 - i, j, size - 1 - j);   // ring index
            row.push(n - d);                          // outer ring (d = 0) shows n
        }
        console.log(row.join(' '));
    }
}

function main() {
    printPaintRings(3);
    console.log('--');
    printMinDistance(3);
}

module.exports = { printPaintRings, printMinDistance };
if (require.main === module) main();
