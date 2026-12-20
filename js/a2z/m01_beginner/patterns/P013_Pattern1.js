'use strict';
// #13 Pattern 1 — Solid square: print an n x n grid of '*'.
// Full walkthrough (interview script, dry run, edge cases):
//   src/main/java/a2z/m01_beginner/patterns/P013_Pattern1.java
// Pattern rule for every pattern problem: outer loop = ROWS, inner loop(s) = COLUMNS.

// APPROACH 1 — Nested loops, one character at a time
// Intuition: n rows, and every row has n stars, so the inner bound never changes.
// Time O(n^2), Space O(1) beyond the row being printed.
function printNested(n) {
    for (let i = 0; i < n; i++) {                     // one iteration per row
        let row = '';
        for (let j = 0; j < n; j++) row += '*';       // n columns in every row
        console.log(row);                             // row done -> next line
    }
}

// APPROACH 2 — Build the row once, print it n times
// Intuition: every row is identical, so build "***" once and reuse it.
// Time O(n^2) output, Space O(n) for the row.
function printWithRow(n) {
    const row = '*'.repeat(n);                        // e.g. n=3 -> "***"
    console.log(Array(n).fill(row).join('\n'));       // single output call
}

function main() {
    printNested(3);
    console.log('--');
    printWithRow(3);
}

module.exports = { printNested, printWithRow };
if (require.main === module) main();
