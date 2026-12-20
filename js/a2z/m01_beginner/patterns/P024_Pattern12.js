'use strict';
// #24 Pattern 12 — Number crown: 1..i, then 2(n-i) spaces, then i..1.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P024_Pattern12.java

const up = i => Array.from({ length: i }, (_, k) => k + 1).join('');   // "12..i"

// APPROACH 1 — Three segments per row
// Time O(n^2), Space O(1) apart from the row.
function printNested(n) {
    for (let i = 1; i <= n; i++) {
        let row = '';
        for (let j = 1; j <= i; j++) row += j;                   // 1..i
        for (let s = 0; s < 2 * (n - i); s++) row += ' ';        // gap
        for (let j = i; j >= 1; j--) row += j;                   // i..1
        console.log(row);
    }
}

// APPROACH 2 — Maintain the gap in a variable (Striver's explanation)
// Intuition: the gap starts at 2(n-1) and shrinks by 2 each row.
// Time O(n^2), Space O(1).
function printWithGapVar(n) {
    let gap = 2 * (n - 1);                            // first row's gap
    for (let i = 1; i <= n; i++) {
        console.log(up(i) + ' '.repeat(gap) + up(i).split('').reverse().join(''));
        gap -= 2;                                     // next row: two fewer spaces
    }
}

function main() {
    printNested(4);
    console.log('--');
    printWithGapVar(4);
}

module.exports = { printNested, printWithGapVar };
if (require.main === module) main();
