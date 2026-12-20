'use strict';
// #32 Pattern 20 — Butterfly: stars grow 1..n then shrink, with a gap keeping width 2n.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P032_Pattern20.java

// APPROACH 1 — Single loop with "stars" and derived "gap"
// Intuition: the width is fixed at 2n, so gap = 2n - 2*stars.
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let r = 1; r <= 2 * n - 1; r++) {
        const stars = r <= n ? r : 2 * n - r;         // 1,2,..,n,..,2,1
        const gap = 2 * (n - stars);
        console.log('*'.repeat(stars) + ' '.repeat(gap) + '*'.repeat(stars));
    }
}

// APPROACH 2 — Grid thinking: "is cell (r, c) filled?"
// Intuition: a cell is filled if it is in the left wing (c < stars) or the right wing.
// Time O(n^2), Space O(1).
function printGrid(n) {
    for (let r = 1; r <= 2 * n - 1; r++) {
        const stars = r <= n ? r : 2 * n - r;
        let line = '';
        for (let c = 0; c < 2 * n; c++) line += c < stars || c >= 2 * n - stars ? '*' : ' ';
        console.log(line);
    }
}

function main() {
    printNested(3);
    console.log('--');
    printGrid(3);
}

module.exports = { printNested, printGrid };
if (require.main === module) main();
