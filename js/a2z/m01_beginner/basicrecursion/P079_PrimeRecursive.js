'use strict';
// #79 Check if a Number is Prime or Not (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P079_PrimeRecursive.java

// APPROACH 1 — BRUTE recursion: try every d from 2 to num-1. Time O(n), Space O(n) stack.
function isPrimeBrute(num, d) {
    if (num < 2) return false;
    if (d === num) return true;                       // no divisor below num
    if (num % d === 0) return false;
    return isPrimeBrute(num, d + 1);
}

// APPROACH 2 — OPTIMAL: stop once d*d > num (any factor pair has one side <= sqrt(num)).
// Time O(√n), Space O(√n) stack.
function isPrime(num, d) {
    if (num < 2) return false;
    if (d * d > num) return true;                     // every candidate up to sqrt tested
    if (num % d === 0) return false;
    return isPrime(num, d + 1);
}

function main() {
    console.log('Brute : 21 -> ' + isPrimeBrute(21, 2));
    console.log('Sqrt  : 21 -> ' + isPrime(21, 2) + ', 97 -> ' + isPrime(97, 2));
}

module.exports = { isPrimeBrute, isPrime };
if (require.main === module) main();
