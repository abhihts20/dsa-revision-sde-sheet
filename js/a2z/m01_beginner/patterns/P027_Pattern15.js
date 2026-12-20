'use strict';
// #27 Pattern 15 — Inverted letter triangle: row i (0-based) prints the first n-i letters.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P027_Pattern15.java

const letter = k => String.fromCharCode(65 + k);

// APPROACH 1 — Nested loops
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 0; i < n; i++) {
        let row = '';
        for (let c = 0; c < n - i; c++) row += letter(c);   // n - i letters
        console.log(row);
    }
}

// APPROACH 2 — Build the full row once, print shrinking prefixes
// Time O(n^2), Space O(n).
function printPrefixes(n) {
    let full = '';
    for (let i = 0; i < n; i++) full += letter(i);
    for (let len = n; len >= 1; len--) console.log(full.slice(0, len));   // first len letters
}

function main() {
    printNested(5);
    console.log('--');
    printPrefixes(5);
}

module.exports = { printNested, printPrefixes };
if (require.main === module) main();
