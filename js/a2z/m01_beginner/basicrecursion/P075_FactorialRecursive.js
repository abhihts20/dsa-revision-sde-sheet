'use strict';
// #75 Factorial of a Given Number (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P075_FactorialRecursive.java
// 20! = 2432902008176640000 exceeds Number's exact range (2^53), so this file uses BigInt
// (Java uses long, which holds up to 20!).

// APPROACH 1 — Functional recursion: n! = n * (n-1)!, base 0! = 1! = 1. Time O(n), Space O(n).
const factorial = n => (n <= 1 ? 1n : BigInt(n) * factorial(n - 1));

// APPROACH 2 — Parameterised recursion with an accumulator. Time O(n), Space O(n).
const factorialAcc = (n, acc) => (n <= 1 ? acc : factorialAcc(n - 1, acc * BigInt(n)));

function main() {
    console.log('Functional : ' + factorial(6));
    console.log('Accumulator: ' + factorialAcc(6, 1n));
    console.log('20!        : ' + factorial(20));
}

module.exports = { factorial, factorialAcc };
if (require.main === module) main();
