'use strict';
// #56 Divisors of a Number (in increasing order)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P056_DivisorsOfNumber.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: check every i in 1..n. Time O(n).
function divisorsBrute(n) {
    const res = [];
    for (let i = 1; i <= n; i++) if (n % i === 0) res.push(i);
    return res;
}

// APPROACH 2 — BETTER: collect pairs (i, n/i) for i <= sqrt(n), then sort.
// Time O(√n + D log D), D = number of divisors.
function divisorsSqrtSort(n) {
    const res = [];
    for (let i = 1; i * i <= n; i++) {
        if (n % i === 0) {
            res.push(i);
            if (i !== n / i) res.push(n / i);         // avoid duplicating the square root
        }
    }
    return res.sort((x, y) => x - y);                 // numeric sort (default sort is by string!)
}

// APPROACH 3 — OPTIMAL: small divisors come out increasing, their partners decreasing,
// so append the partners reversed. Time O(√n).
function divisorsSqrt(n) {
    const small = [], large = [];
    for (let i = 1; i * i <= n; i++) {
        if (n % i === 0) {
            small.push(i);
            if (i !== n / i) large.push(n / i);
        }
    }
    return small.concat(large.reverse());
}

function main() {
    console.log('Brute     : ' + show(divisorsBrute(12)));
    console.log('Sqrt+sort : ' + show(divisorsSqrtSort(12)));
    console.log('Sqrt only : ' + show(divisorsSqrt(36)));
}

module.exports = { divisorsBrute, divisorsSqrtSort, divisorsSqrt };
if (require.main === module) main();
