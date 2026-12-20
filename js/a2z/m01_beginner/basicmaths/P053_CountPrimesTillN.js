'use strict';
// #53 Count of Prime Numbers till N
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P053_CountPrimesTillN.java

// APPROACH 1 — BRUTE: test each i against all smaller divisors. Time O(n^2).
function countBrute(n) {
    let count = 0;
    for (let i = 2; i <= n; i++) {
        let prime = true;
        for (let j = 2; j < i && prime; j++) if (i % j === 0) prime = false;
        if (prime) count++;
    }
    return count;
}

// APPROACH 2 — BETTER: each test only up to sqrt(i). Time O(n√n).
function countSqrt(n) {
    let count = 0;
    for (let i = 2; i <= n; i++) {
        let prime = true;
        for (let j = 2; j * j <= i && prime; j++) if (i % j === 0) prime = false;
        if (prime) count++;
    }
    return count;
}

// APPROACH 3 — OPTIMAL: Sieve of Eratosthenes. Time O(n log log n), Space O(n).
// Intuition: for each prime p cross out p*p, p*p+p, ... (smaller multiples were already
// crossed out by smaller primes). Whatever survives is prime.
function countSieve(n) {
    if (n < 2) return 0;
    const composite = new Uint8Array(n + 1);
    for (let p = 2; p * p <= n; p++) {
        if (!composite[p]) for (let m = p * p; m <= n; m += p) composite[m] = 1;
    }
    let count = 0;
    for (let i = 2; i <= n; i++) if (!composite[i]) count++;
    return count;
}

function main() {
    console.log('Brute: ' + countBrute(20) + '  Sqrt: ' + countSqrt(20) + '  Sieve: ' + countSieve(20));
    console.log('Sieve(1e6): ' + countSieve(1000000));
}

module.exports = { countBrute, countSqrt, countSieve };
if (require.main === module) main();
