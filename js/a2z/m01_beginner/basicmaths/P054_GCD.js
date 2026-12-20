'use strict';
// #54 GCD of Two Numbers
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P054_GCD.java

// APPROACH 1 — BRUTE: keep the largest i in 1..min(a,b) dividing both. Time O(min(a,b)).
function gcdBrute(a, b) {
    let g = 1;
    for (let i = 1; i <= Math.min(a, b); i++) if (a % i === 0 && b % i === 0) g = i;
    return g;
}

// APPROACH 2 — BETTER: scan downward; the first common divisor is the greatest.
function gcdDownward(a, b) {
    for (let i = Math.min(a, b); i >= 1; i--) if (a % i === 0 && b % i === 0) return i;
    return 1;
}

// APPROACH 3 — OPTIMAL: Euclid, gcd(a, b) = gcd(b, a % b), gcd(a, 0) = a.
// Why: a and b have exactly the same common divisors as b and a % b.
// Example: (18, 24) -> (24, 18) -> (18, 6) -> (6, 0) -> 6. Time O(log min(a,b)).
function gcdEuclid(a, b) {
    while (b !== 0) [a, b] = [b, a % b];
    return a;
}

function main() {
    console.log('Brute   : ' + gcdBrute(18, 24));
    console.log('Downward: ' + gcdDownward(18, 24));
    console.log('Euclid  : ' + gcdEuclid(18, 24));
}

module.exports = { gcdBrute, gcdDownward, gcdEuclid };
if (require.main === module) main();
