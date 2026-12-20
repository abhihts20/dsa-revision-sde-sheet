'use strict';
// #47 Palindrome Number
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P047_PalindromeNumber.java

// APPROACH 1 — BRUTE: compare the string with its reverse. Time O(d), Space O(d).
const isPalindromeString = n => String(n) === [...String(n)].reverse().join('');

// APPROACH 2 — BETTER: reverse the whole number arithmetically. Time O(d), Space O(1).
function isPalindromeFullReverse(n) {
    if (n < 0) return false;                          // '-' only on the left
    const original = n;
    let rev = 0;
    while (n > 0) {
        rev = rev * 10 + (n % 10);
        n = Math.trunc(n / 10);
    }
    return rev === original;
}

// APPROACH 3 — OPTIMAL: reverse only half the digits. Time O(d/2), Space O(1).
// Intuition: stop when rev >= n; then the halves match if n === rev (even length) or
// n === floor(rev / 10) (odd length; the middle digit sits at the end of rev).
// Example 12321: n=12, rev=123 -> 12 === floor(123/10) -> true.
function isPalindromeHalf(n) {
    if (n < 0 || (n % 10 === 0 && n !== 0)) return false;   // negatives & trailing zeros
    let rev = 0;
    while (n > rev) {
        rev = rev * 10 + (n % 10);
        n = Math.trunc(n / 10);
    }
    return n === rev || n === Math.trunc(rev / 10);
}

function main() {
    for (const n of [4554, 121, 10, -121, 0, 12321]) {
        console.log(n + ' -> string=' + isPalindromeString(n) + ' full=' + isPalindromeFullReverse(n) + ' half=' + isPalindromeHalf(n));
    }
}

module.exports = { isPalindromeString, isPalindromeFullReverse, isPalindromeHalf };
if (require.main === module) main();
