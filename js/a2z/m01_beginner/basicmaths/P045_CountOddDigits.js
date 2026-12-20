'use strict';
// #45 Count number of odd digits in a number
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P045_CountOddDigits.java

// APPROACH 1 — BRUTE: string scan. Time O(d), Space O(d).
const countByString = n => [...String(n)].filter(c => Number(c) % 2 === 1).length;

// APPROACH 2 — OPTIMAL: digit extraction. Time O(log10 n), Space O(1).
// Intuition: n % 10 is the last digit; (digit & 1) === 1 means it is odd.
function countByDivision(n) {
    let count = 0;
    while (n > 0) {
        if ((n % 10) & 1) count++;
        n = Math.trunc(n / 10);                       // remove last digit
    }
    return count;
}

function main() {
    console.log('String  : ' + countByString(13586));
    console.log('Division: ' + countByDivision(13586));
}

module.exports = { countByString, countByDivision };
if (require.main === module) main();
