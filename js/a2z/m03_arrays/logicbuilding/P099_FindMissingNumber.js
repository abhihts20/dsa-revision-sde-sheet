'use strict';
// #99 Find missing number: n distinct values from 0..n, exactly one missing.
// Full walkthrough: src/main/java/a2z/m03_arrays/logicbuilding/P099_FindMissingNumber.java

// APPROACH 1 — BRUTE: search for every candidate 0..n. Time O(n^2), Space O(1).
function missingBrute(nums) {
    for (let cand = 0; cand <= nums.length; cand++) if (!nums.includes(cand)) return cand;
    return -1;
}

// APPROACH 2 — BETTER: presence array; the unmarked index is missing. Time O(n), Space O(n).
function missingHash(nums) {
    const present = new Array(nums.length + 1).fill(false);
    for (const x of nums) present[x] = true;
    return present.indexOf(false);
}

// APPROACH 3 — OPTIMAL #1: sum formula. 0 + 1 + ... + n = n(n+1)/2; the shortfall between
// that and the actual sum is the missing value. Example [3,0,1]: 6 - 4 = 2. Time O(n), Space O(1).
function missingSum(nums) {
    const n = nums.length;
    return (n * (n + 1)) / 2 - nums.reduce((a, b) => a + b, 0);
}

// APPROACH 4 — OPTIMAL #2: XOR. XOR all indices 0..n with all values: every present value
// cancels its equal index (x ^ x = 0), leaving only the missing one. No overflow risk.
function missingXor(nums) {
    let xor = nums.length;                            // indices only reach n-1, so add n here
    nums.forEach((x, i) => { xor ^= i ^ x; });
    return xor;
}

function main() {
    const a = [3, 0, 1];
    console.log('Brute: ' + missingBrute(a) + '  Hash: ' + missingHash(a) + '  Sum: ' + missingSum(a) + '  XOR: ' + missingXor(a));
    console.log('Missing n: ' + missingXor([0]));
}

module.exports = { missingBrute, missingHash, missingSum, missingXor };
if (require.main === module) main();
