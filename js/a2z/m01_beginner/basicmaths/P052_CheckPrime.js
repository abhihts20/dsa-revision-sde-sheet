'use strict';
// #52 Check for Prime Number
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P052_CheckPrime.java

// APPROACH 1 — BRUTE: count divisors 1..n; prime iff exactly 2. Time O(n), Space O(1).
function isPrimeBrute(n) {
    let count = 0;
    for (let i = 1; i <= n; i++) if (n % i === 0) count++;
    return count === 2;
}

// APPROACH 2 — OPTIMAL: if n = a*b with a <= b then a <= sqrt(n), so test up to sqrt(n).
// Time O(√n), Space O(1).
function isPrimeSqrt(n) {
    if (n < 2) return false;
    for (let i = 2; i * i <= n; i++) if (n % i === 0) return false;
    return true;
}

// APPROACH 3 — 6k ± 1: every prime > 3 has the form 6k-1 or 6k+1. ~1/3 of the checks.
function isPrime6k(n) {
    if (n < 2) return false;
    if (n < 4) return true;                           // 2 and 3
    if (n % 2 === 0 || n % 3 === 0) return false;
    for (let i = 5; i * i <= n; i += 6) if (n % i === 0 || n % (i + 2) === 0) return false;
    return true;
}

function main() {
    for (const n of [1, 2, 29, 49, 97, 100]) {
        console.log(n + ' -> brute=' + isPrimeBrute(n) + ' sqrt=' + isPrimeSqrt(n) + ' 6k=' + isPrime6k(n));
    }
}

module.exports = { isPrimeBrute, isPrimeSqrt, isPrime6k };
if (require.main === module) main();
