'use strict';
// #25 Pattern 13 — Floyd's triangle: consecutive numbers 1, 2, 3, ... filling rows of length i.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P025_Pattern13.java

// APPROACH 1 — Running counter
// Intuition: one counter continues across rows.
// Time O(n^2), Space O(1).
function printCounter(n) {
    let num = 1;                                      // continues across rows
    for (let i = 1; i <= n; i++) {
        const row = [];
        for (let j = 1; j <= i; j++) row.push(num++); // print, then advance the counter
        console.log(row.join(' '));
    }
}

// APPROACH 2 — Closed formula for the first number of row i
// Intuition: rows 1..i-1 hold 1 + 2 + ... + (i-1) = i(i-1)/2 numbers, so row i starts at
// i(i-1)/2 + 1. Example: row 4 starts at 4*3/2 + 1 = 7.
// Time O(n^2) printing, O(1) per row start; Space O(1).
function printFormula(n) {
    for (let i = 1; i <= n; i++) {
        const start = (i * (i - 1)) / 2 + 1;          // first value of row i
        const row = [];
        for (let j = 0; j < i; j++) row.push(start + j);
        console.log(row.join(' '));
    }
}

function main() {
    printCounter(4);
    console.log('--');
    printFormula(4);
}

module.exports = { printCounter, printFormula };
if (require.main === module) main();
