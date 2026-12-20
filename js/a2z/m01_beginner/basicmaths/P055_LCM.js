'use strict';
// #55 LCM of two numbers
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P055_LCM.java

// APPROACH 1 — BRUTE: walk multiples of the larger number until the smaller divides it.
function lcmBrute(a, b) {
    const big = Math.max(a, b), small = Math.min(a, b);
    let m = big;
    while (m % small !== 0) m += big;
    return m;
}

const gcd = (a, b) => (b === 0 ? a : gcd(b, a % b));

// APPROACH 2 — OPTIMAL: lcm(a, b) = a / gcd(a, b) * b (divide first to keep numbers small).
// Example (6, 8): gcd 2 -> 6 / 2 * 8 = 24. Time O(log min(a,b)).
const lcmGcd = (a, b) => (a / gcd(a, b)) * b;

function main() {
    console.log('Brute: ' + lcmBrute(6, 8));
    console.log('GCD  : ' + lcmGcd(6, 8));
}

module.exports = { lcmBrute, lcmGcd };
if (require.main === module) main();
