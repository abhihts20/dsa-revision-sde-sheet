'use strict';
// #16 Pattern 4 — Row number repeated: row i prints i, i times.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P016_Pattern4.java

// APPROACH 1 — Nested loops, print the row index
// Intuition: the value depends on the ROW only; the column just controls the count.
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 1; i <= n; i++) {
        let row = '';
        for (let j = 1; j <= i; j++) row += i;        // value depends on ROW only
        console.log(row);
    }
}

// APPROACH 2 — String.prototype.repeat per row
// Intuition: "i repeated i times" is exactly String(i).repeat(i).
// Time O(n^2), Space O(n) per row.
function printRepeat(n) {
    for (let i = 1; i <= n; i++) console.log(String(i).repeat(i));
}

function main() {
    printNested(4);
    console.log('--');
    printRepeat(4);
}

module.exports = { printNested, printRepeat };
if (require.main === module) main();
