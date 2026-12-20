'use strict';
// #33 Pattern 21 — Hollow square: '*' on the border, spaces inside.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P033_Pattern21.java

// APPROACH 1 — Border check per cell
// Intuition: a cell is on the border if it is in the first/last row or column.
// Time O(n^2), Space O(1).
function printBorderCheck(n) {
    for (let i = 0; i < n; i++) {
        let line = '';
        for (let j = 0; j < n; j++) {
            const border = i === 0 || j === 0 || i === n - 1 || j === n - 1;
            line += border ? '*' : ' ';
        }
        console.log(line);
    }
}

// APPROACH 2 — Only two row types exist
// Intuition: the first and last rows are full; every other row is "*   *".
// Time O(n^2) output, Space O(n).
function printTwoRowTypes(n) {
    const full = '*'.repeat(n);
    const hollow = n === 1 ? '*' : '*' + ' '.repeat(n - 2) + '*';
    for (let i = 0; i < n; i++) console.log(i === 0 || i === n - 1 ? full : hollow);
}

function main() {
    printBorderCheck(4);
    console.log('--');
    printTwoRowTypes(4);
}

module.exports = { printBorderCheck, printTwoRowTypes };
if (require.main === module) main();
