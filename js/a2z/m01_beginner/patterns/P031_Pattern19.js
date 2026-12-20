'use strict';
// #31 Pattern 19 — Symmetric void: two star wings with a growing, then shrinking gap.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P031_Pattern19.java

const row = (stars, gap) => '*'.repeat(stars) + ' '.repeat(gap) + '*'.repeat(stars);

// APPROACH 1 — Two halves with their own formulas
// Time O(n^2), Space O(1).
function printHalves(n) {
    for (let i = 0; i < n; i++) console.log(row(n - i, 2 * i));             // upper half
    for (let i = 0; i < n; i++) console.log(row(i + 1, 2 * (n - i - 1)));   // lower half
}

// APPROACH 2 — One loop with a mirrored distance d
// Intuition: d = distance from the outer edge row: 0..n-1 then n-1..0.
// Time O(n^2), Space O(n).
function printOneLoop(n) {
    for (let r = 0; r < 2 * n; r++) {
        const d = r < n ? r : 2 * n - 1 - r;
        console.log(row(n - d, 2 * d));
    }
}

function main() {
    printHalves(3);
    console.log('--');
    printOneLoop(3);
}

module.exports = { printHalves, printOneLoop };
if (require.main === module) main();
