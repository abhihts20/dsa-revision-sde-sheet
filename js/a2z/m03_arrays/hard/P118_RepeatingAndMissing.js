'use strict';
// #118 Find the repeating and missing number: values 1..n, one repeats (A), one is missing (B).
// Full walkthrough: src/main/java/a2z/m03_arrays/hard/P118_RepeatingAndMissing.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: count each value 1..n. Time O(n^2), Space O(1).
function findBrute(nums) {
    let repeating = -1, missing = -1;
    for (let v = 1; v <= nums.length; v++) {
        const cnt = nums.filter(x => x === v).length;
        if (cnt === 2) repeating = v;
        else if (cnt === 0) missing = v;
    }
    return [repeating, missing];
}

// APPROACH 2 — BETTER: frequency array. Time O(2n), Space O(n).
function findHash(nums) {
    const freq = new Array(nums.length + 1).fill(0);
    for (const x of nums) freq[x]++;
    return [freq.indexOf(2), freq.indexOf(0, 1)];
}

// APPROACH 3 — OPTIMAL #1: two equations.
//   S  - Sn  = A - B           (actual sum minus 1+..+n = n(n+1)/2)
//   S2 - S2n = A^2 - B^2       (actual sum of squares minus n(n+1)(2n+1)/6)
//   so A + B = (A^2 - B^2) / (A - B); solving the pair gives A and B.
// Example [4,3,6,2,1,1]: A-B = 17-21 = -4 ; A^2-B^2 = 67-91 = -24 -> A+B = 6 -> A=1, B=5.
// Time O(n), Space O(1). (Sums of squares stay far below 2^53 at normal sizes.)
function findMath(nums) {
    const n = nums.length;
    const sn = (n * (n + 1)) / 2, s2n = (n * (n + 1) * (2 * n + 1)) / 6;
    let s = 0, s2 = 0;
    for (const x of nums) { s += x; s2 += x * x; }
    const val1 = s - sn;                              // A - B
    const val2 = (s2 - s2n) / val1;                   // A + B
    const a = (val1 + val2) / 2;
    return [a, a - val1];
}

// APPROACH 4 — OPTIMAL #2: XOR with bit grouping (no overflow at all).
// XOR of all values and 1..n leaves A ^ B (everything else appears twice). A and B differ at
// its lowest set bit, so split both lists by that bit; XOR-ing each group isolates A and B.
// One more pass tells which of the two repeats. Time O(n), Space O(1).
function findXor(nums) {
    const n = nums.length;
    let xr = 0;
    for (let i = 0; i < n; i++) xr ^= nums[i] ^ (i + 1);
    const bit = xr & -xr;                             // rightmost set bit
    let one = 0, zero = 0;
    for (let i = 0; i < n; i++) {
        if (nums[i] & bit) one ^= nums[i]; else zero ^= nums[i];
        if ((i + 1) & bit) one ^= i + 1; else zero ^= i + 1;
    }
    return nums.filter(x => x === zero).length === 2 ? [zero, one] : [one, zero];
}

function main() {
    const a = [4, 3, 6, 2, 1, 1];
    console.log('Brute: ' + show(findBrute(a)));
    console.log('Hash : ' + show(findHash(a)));
    console.log('Math : ' + show(findMath(a)));
    console.log('XOR  : ' + show(findXor(a)));
}

module.exports = { findBrute, findHash, findMath, findXor };
if (require.main === module) main();
