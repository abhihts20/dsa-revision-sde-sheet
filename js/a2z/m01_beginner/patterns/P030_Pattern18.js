'use strict';
// #30 Pattern 18 — Letter triangle from the n-th letter: row i shows the last i+1 letters.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P030_Pattern18.java

const letter = k => String.fromCharCode(65 + k);

// APPROACH 1 — Compute each row's starting letter
// Intuition: row i starts i letters before the n-th letter and runs up to it.
// Time O(n^2), Space O(1).
function printNested(n) {
    const last = n - 1;                               // index of the n-th letter
    for (let i = 0; i < n; i++) {
        const row = [];
        for (let c = last - i; c <= last; c++) row.push(letter(c));
        console.log(row.join(' '));
    }
}

// APPROACH 2 — Prepend one letter per row
// Time O(n^2), Space O(n).
function printPrepend(n) {
    const row = [];
    for (let i = 0; i < n; i++) {
        row.unshift(letter(n - 1 - i));               // add the next earlier letter to the front
        console.log(row.join(' '));
    }
}

function main() {
    printNested(5);
    console.log('--');
    printPrepend(5);
}

module.exports = { printNested, printPrepend };
if (require.main === module) main();
