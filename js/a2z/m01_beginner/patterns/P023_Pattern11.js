'use strict';
// #23 Pattern 11 — Binary number triangle: rows of alternating 1/0, odd rows start with 1.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P023_Pattern11.java

// APPROACH 1 — Decide the start bit per row, then toggle
// Time O(n^2), Space O(1).
function printToggle(n) {
    for (let i = 1; i <= n; i++) {
        let v = i % 2 === 1 ? 1 : 0;                  // odd row -> 1, even row -> 0
        const row = [];
        for (let j = 1; j <= i; j++) {
            row.push(v);
            v = 1 - v;                                // flip 1 <-> 0
        }
        console.log(row.join(' '));
    }
}

// APPROACH 2 — Closed formula: (i + j) % 2 == 0 -> 1
// Intuition: like a chessboard, the bit only depends on the parity of row + column.
// Time O(n^2), Space O(1).
function printFormula(n) {
    for (let i = 1; i <= n; i++) {
        const row = [];
        for (let j = 1; j <= i; j++) row.push((i + j) % 2 === 0 ? 1 : 0);   // chessboard parity
        console.log(row.join(' '));
    }
}

function main() {
    printToggle(4);
    console.log('--');
    printFormula(4);
}

module.exports = { printToggle, printFormula };
if (require.main === module) main();
