'use strict';
// #48 Return the Largest Digit in a Number
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P048_LargestDigit.java

// APPROACH 1 — BRUTE: sort the digit characters. Time O(d log d), Space O(d).
const largestBySort = n => Number([...String(n)].sort().pop());

// APPROACH 2 — OPTIMAL: one pass with a running max. Time O(log10 n), Space O(1).
function largestByDivision(n) {
    let max = 0;                                      // correct for n = 0 too
    while (n > 0) {
        max = Math.max(max, n % 10);
        if (max === 9) break;                         // can't beat 9 -> early exit
        n = Math.trunc(n / 10);
    }
    return max;
}

function main() {
    console.log('Sort    : ' + largestBySort(30472));
    console.log('Division: ' + largestByDivision(30472));
}

module.exports = { largestBySort, largestByDivision };
if (require.main === module) main();
