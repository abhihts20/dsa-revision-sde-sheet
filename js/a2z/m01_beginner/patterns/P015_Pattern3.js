'use strict';
// #15 Pattern 3 — Number triangle: row i prints 1..i.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P015_Pattern3.java

// APPROACH 1 — Nested loops, print the column index
// Intuition: the value printed in column j is j itself.
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 1; i <= n; i++) {
        let row = '';
        for (let j = 1; j <= i; j++) row += j;        // value = column index
        console.log(row);
    }
}

// APPROACH 2 — Incremental: row i = row (i-1) + "i"
// Intuition: each row extends the previous one by exactly one number.
// Time O(n^2) output, Space O(n).
function printIncremental(n) {
    let row = '';
    for (let i = 1; i <= n; i++) {
        row += i;                                     // extend previous row
        console.log(row);
    }
}

function main() {
    printNested(4);
    console.log('--');
    printIncremental(4);
}

module.exports = { printNested, printIncremental };
if (require.main === module) main();
