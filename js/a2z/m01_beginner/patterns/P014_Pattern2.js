'use strict';
// #14 Pattern 2 — Right-angled star triangle: row i has i stars.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P014_Pattern2.java

// APPROACH 1 — Nested loops, inner bound = row number
// Intuition: the number of stars in a row equals the row number (1-based).
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 1; i <= n; i++) {                    // row i
        let row = '';
        for (let j = 1; j <= i; j++) row += '*';      // exactly i stars in row i
        console.log(row);
    }
}

// APPROACH 2 — Incremental row building
// Intuition: row i is row i-1 plus one more star, so keep growing one string.
// Time O(n^2) output, Space O(n).
function printIncremental(n) {
    let row = '';
    for (let i = 1; i <= n; i++) {
        row += '*';                                   // grow by one star
        console.log(row);                             // emit current row
    }
}

function main() {
    printNested(3);
    console.log('--');
    printIncremental(3);
}

module.exports = { printNested, printIncremental };
if (require.main === module) main();
