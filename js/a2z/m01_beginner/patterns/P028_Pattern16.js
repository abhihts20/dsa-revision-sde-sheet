'use strict';
// #28 Pattern 16 — Letter repeated per row: row i prints the i-th letter i+1 times.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P028_Pattern16.java

const letter = k => String.fromCharCode(65 + k);

// APPROACH 1 — Nested loops
// Time O(n^2), Space O(1).
function printNested(n) {
    for (let i = 0; i < n; i++) {
        const ch = letter(i);                         // this row's letter
        let row = '';
        for (let j = 0; j <= i; j++) row += ch;       // i + 1 copies
        console.log(row);
    }
}

// APPROACH 2 — String.prototype.repeat
// Time O(n^2), Space O(n).
function printRepeat(n) {
    for (let i = 0; i < n; i++) console.log(letter(i).repeat(i + 1));
}

function main() {
    printNested(4);
    console.log('--');
    printRepeat(4);
}

module.exports = { printNested, printRepeat };
if (require.main === module) main();
