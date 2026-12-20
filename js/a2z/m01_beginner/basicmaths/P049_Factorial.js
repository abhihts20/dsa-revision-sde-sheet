'use strict';
// #49 Factorial of a given number
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P049_Factorial.java

// APPROACH 1 — Recursion: n! = n * (n-1)!. Time O(n), Space O(n) stack.
const factorialRecursive = n => (n <= 1 ? 1 : n * factorialRecursive(n - 1));

// APPROACH 2 — OPTIMAL: iterative product. Time O(n), Space O(1).
// Number is exact only up to 18! (beyond 2^53), so large n needs BigInt.
function factorialIterative(n) {
    let result = 1;
    for (let i = 2; i <= n; i++) result *= i;         // (i-1)! * i = i!
    return result;
}

// APPROACH 3 — BigInt (follow-up: "what if n = 100?"). Time O(n * bigint multiply).
function factorialBig(n) {
    let r = 1n;
    for (let i = 2n; i <= BigInt(n); i++) r *= i;
    return r;
}

function main() {
    console.log('Recursive : ' + factorialRecursive(5));
    console.log('Iterative : ' + factorialIterative(5));
    console.log('BigInteger: 25! = ' + factorialBig(25));
}

module.exports = { factorialRecursive, factorialIterative, factorialBig };
if (require.main === module) main();
