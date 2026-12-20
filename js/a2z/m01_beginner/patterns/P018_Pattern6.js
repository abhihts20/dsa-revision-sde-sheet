'use strict';
// #18 Pattern 6 — Inverted number triangle: row i prints 1..(n-i+1).
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P018_Pattern6.java

// APPROACH 1 — Nested loops
// Intuition: same shape as Pattern 5, but print the column number instead of '*'.
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 1; i <= n; i++) {
        let row = '';
        for (let j = 1; j <= n - i + 1; j++) row += j;     // 1, 2, ..., (n-i+1)
        console.log(row);
    }
}

// APPROACH 2 — Every row is a PREFIX of "123...n"
// Intuition: build "123...n" once and remember where each number ends (end[k]), so
// numbers with 2+ digits still cut correctly; then print shrinking prefixes.
// Time O(n^2) output, Space O(n).
function printPrefixes(n) {
    let full = '';
    const end = new Array(n + 1).fill(0);             // end[k] = length of prefix holding 1..k
    for (let j = 1; j <= n; j++) {
        full += j;                                    // "123...n"
        end[j] = full.length;
    }
    for (let k = n; k >= 1; k--) console.log(full.slice(0, end[k]));   // prefix with 1..k
}

function main() {
    printNested(4);
    console.log('--');
    printPrefixes(4);
}

module.exports = { printNested, printPrefixes };
if (require.main === module) main();
