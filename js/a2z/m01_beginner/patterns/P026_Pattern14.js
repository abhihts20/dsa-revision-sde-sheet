'use strict';
// #26 Pattern 14 — Letter triangle: row i prints A..(A+i).
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P026_Pattern14.java

const letter = k => String.fromCharCode(65 + k);      // 0 -> 'A', 1 -> 'B', ...

// APPROACH 1 — Letter code as the loop variable
// Intuition: JS has no char type; loop over char codes and convert with fromCharCode.
// Time O(n^2), Space O(1).
function printChars(n) {
    for (let i = 0; i < n; i++) {
        let row = '';
        for (let c = 0; c <= i; c++) row += letter(c);   // letters A..(A+i)
        console.log(row);
    }
}

// APPROACH 2 — Incremental row (row i = row i-1 + next letter)
// Time O(n^2) output, Space O(n).
function printIncremental(n) {
    let row = '';
    for (let i = 0; i < n; i++) {
        row += letter(i);                             // i-th letter
        console.log(row);
    }
}

function main() {
    printChars(5);
    console.log('--');
    printIncremental(5);
}

module.exports = { printChars, printIncremental };
if (require.main === module) main();
