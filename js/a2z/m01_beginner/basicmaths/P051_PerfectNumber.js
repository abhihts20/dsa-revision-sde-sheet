'use strict';
// #51 Check for Perfect Number (sum of proper divisors equals n)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P051_PerfectNumber.java

// APPROACH 1 — BRUTE: try every i in 1..n-1. Time O(n), Space O(1).
function isPerfectBrute(n) {
    if (n <= 1) return false;
    let sum = 0;
    for (let i = 1; i < n; i++) if (n % i === 0) sum += i;
    return sum === n;
}

// APPROACH 2 — BETTER: no proper divisor exceeds n/2. Time O(n), Space O(1).
function isPerfectHalf(n) {
    if (n <= 1) return false;
    let sum = 0;
    for (let i = 1; i <= Math.floor(n / 2); i++) if (n % i === 0) sum += i;
    return sum === n;
}

// APPROACH 3 — OPTIMAL: divisors come in pairs (i, n/i) with i <= sqrt(n). Time O(√n).
// Example 28: pairs (2,14), (4,7) plus 1 -> 1+2+14+4+7 = 28.
function isPerfectSqrt(n) {
    if (n <= 1) return false;
    let sum = 1;                                      // 1 is a proper divisor for n > 1
    for (let i = 2; i * i <= n; i++) {
        if (n % i === 0) {
            sum += i;
            if (i !== n / i) sum += n / i;            // skip the duplicate for squares
        }
    }
    return sum === n;
}

function main() {
    for (const n of [6, 28, 496, 12, 1]) {
        console.log(n + ' -> brute=' + isPerfectBrute(n) + ' half=' + isPerfectHalf(n) + ' sqrt=' + isPerfectSqrt(n));
    }
}

module.exports = { isPerfectBrute, isPerfectHalf, isPerfectSqrt };
if (require.main === module) main();
