'use strict';
// #44 Count all Digits of a Number
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P044_CountAllDigits.java

// APPROACH 1 — BRUTE: convert to a string. Time O(d), Space O(d).
const countByString = n => String(n).length;         // "0" has length 1 -> handles n = 0

// APPROACH 2 — BETTER: strip digits with / 10. Time O(log10 n), Space O(1).
// Intuition: each integer division by 10 removes exactly one digit.
function countByDivision(n) {
    if (n === 0) return 1;                            // the loop wouldn't run
    let count = 0;
    while (n > 0) {
        count++;
        n = Math.trunc(n / 10);                       // JS '/' is float division: truncate
    }
    return count;
}

// APPROACH 3 — OPTIMAL: logarithm. Time O(1), Space O(1).
// Intuition: a d-digit number lies in [10^(d-1), 10^d), so floor(log10 n) = d - 1.
const countByLog = n => (n === 0 ? 1 : Math.floor(Math.log10(n)) + 1);

function main() {
    const n = 90210;
    console.log('String  : ' + countByString(n));
    console.log('Division: ' + countByDivision(n) + ' (n=0 -> ' + countByDivision(0) + ')');
    console.log('Log10   : ' + countByLog(n) + ' (n=0 -> ' + countByLog(0) + ')');
}

module.exports = { countByString, countByDivision, countByLog };
if (require.main === module) main();
