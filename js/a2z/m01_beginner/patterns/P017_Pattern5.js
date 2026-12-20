'use strict';
// #17 Pattern 5 — Inverted star triangle: row i (1-based) has n - i + 1 stars.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P017_Pattern5.java

// APPROACH 1 — Nested loops with formula n - i + 1
// Intuition: the count starts at n and drops by one each row.
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 1; i <= n; i++) {
        let row = '';
        for (let j = 1; j <= n - i + 1; j++) row += '*';   // decreasing count per row
        console.log(row);
    }
}

// APPROACH 2 — Start with the widest row, shrink by one each time
// Intuition: each row is the previous row minus its last character.
// Time O(n^2) output, Space O(n).
function printShrinking(n) {
    let row = '*'.repeat(n);                          // widest row first
    while (row.length > 0) {
        console.log(row);
        row = row.slice(0, -1);                       // remove one star
    }
}

function main() {
    printNested(4);
    console.log('--');
    printShrinking(4);
}

module.exports = { printNested, printShrinking };
if (require.main === module) main();
