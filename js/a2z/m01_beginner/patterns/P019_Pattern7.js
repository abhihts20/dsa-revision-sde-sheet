'use strict';
// #19 Pattern 7 — Centred star pyramid: row i has (n-i) spaces then (2i-1) stars.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P019_Pattern7.java

// APPROACH 1 — One inner loop per segment (spaces, then stars)
// Intuition: split every row into segments and find a formula for each segment's length.
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 1; i <= n; i++) {
        let row = '';
        for (let s = 0; s < n - i; s++) row += ' ';         // leading spaces
        for (let k = 0; k < 2 * i - 1; k++) row += '*';     // odd number of stars
        console.log(row);
    }
}

// APPROACH 2 — Same formulas with String.prototype.repeat
// Time O(n^2), Space O(n) per row.
function printRepeat(n) {
    for (let i = 1; i <= n; i++) console.log(' '.repeat(n - i) + '*'.repeat(2 * i - 1));
}

function main() {
    printNested(4);
    console.log('--');
    printRepeat(4);
}

module.exports = { printNested, printRepeat };
if (require.main === module) main();
