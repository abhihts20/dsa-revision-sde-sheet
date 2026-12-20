'use strict';
// #144 Find Nth root of a number: the integer X with X^N = M, or -1.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P144_NthRoot.java

// compare(x): 1 if x^n > m, 0 if equal, -1 if smaller. Stops multiplying as soon as the product
// passes m, so it never computes a huge power.
function compare(x, n, m) {
    let prod = 1;
    for (let i = 0; i < n; i++) {
        prod *= x;
        if (prod > m) return 1;
    }
    return prod === m ? 0 : -1;
}

// APPROACH 1 — BRUTE: try X = 1, 2, ... until X^N reaches or passes M. Time O(M^(1/N) * N).
function nthRootLinear(n, m) {
    for (let x = 1; ; x++) {
        const cmp = compare(x, n, m);
        if (cmp === 0) return x;
        if (cmp > 0) return -1;                       // overshot: no integer root
    }
}

// APPROACH 2 — OPTIMAL: x^n grows with x, so binary search x in [1, m].
// Time O(N log M), Space O(1).
function nthRoot(n, m) {
    let low = 1, high = m;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        const cmp = compare(mid, n, m);
        if (cmp === 0) return mid;
        if (cmp < 0) low = mid + 1;
        else high = mid - 1;
    }
    return -1;
}

function main() {
    console.log('Linear: ' + nthRootLinear(4, 81) + ' ' + nthRootLinear(3, 30));
    console.log('Binary: ' + nthRoot(4, 81) + ' ' + nthRoot(3, 30) + ' ' + nthRoot(3, 27));
}

module.exports = { nthRootLinear, nthRoot };
if (require.main === module) main();
