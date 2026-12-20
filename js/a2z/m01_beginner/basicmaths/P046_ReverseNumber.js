'use strict';
// #46 Reverse a number (1200 -> 21)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P046_ReverseNumber.java

// APPROACH 1 — BRUTE: reverse the string, parse back. Time O(d), Space O(d).
const reverseByString = n => Number([...String(n)].reverse().join(''));

// APPROACH 2 — OPTIMAL: pop the last digit of n, push it onto rev. Time O(log10 n), Space O(1).
// JS numbers are exact up to 2^53, so 9999999991 (needs Java long) is fine here.
function reverseByMath(n) {
    let rev = 0;
    while (n > 0) {
        rev = rev * 10 + (n % 10);
        n = Math.trunc(n / 10);
    }
    return rev;
}

function main() {
    console.log('String: ' + reverseByString(1200));
    console.log('Math  : ' + reverseByMath(1200));
    console.log('Big   : ' + reverseByMath(1999999999));
}

module.exports = { reverseByString, reverseByMath };
if (require.main === module) main();
