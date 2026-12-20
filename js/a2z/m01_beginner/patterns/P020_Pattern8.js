'use strict';
// #20 Pattern 8 — Inverted centred pyramid: row i (0-based) has i spaces, 2(n-i)-1 stars.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P020_Pattern8.java

// APPROACH 1 — Nested loops with formulas
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 0; i < n; i++) {
        let row = '';
        for (let s = 0; s < i; s++) row += ' ';                  // i spaces
        for (let k = 0; k < 2 * (n - i) - 1; k++) row += '*';    // shrinking stars
        console.log(row);
    }
}

// APPROACH 2 — Reuse Pattern 7's rows in reverse order
// Intuition: this pattern is Pattern 7 printed bottom-up.
// Time O(n^2), Space O(n).
function printReverseOfPyramid(n) {
    for (let i = n; i >= 1; i--) console.log(' '.repeat(n - i) + '*'.repeat(2 * i - 1));
}

function main() {
    printNested(4);
    console.log('--');
    printReverseOfPyramid(4);
}

module.exports = { printNested, printReverseOfPyramid };
if (require.main === module) main();
