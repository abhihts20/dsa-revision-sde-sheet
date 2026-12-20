'use strict';
// #121 Maximum Product Subarray
// Full walkthrough: src/main/java/a2z/m03_arrays/hard/P121_MaxProductSubarray.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: every subarray, product from scratch. Time O(n^3), Space O(1).
function maxProductBrute(nums) {
    let best = -Infinity;
    for (let i = 0; i < nums.length; i++)
        for (let j = i; j < nums.length; j++) {
            let prod = 1;
            for (let k = i; k <= j; k++) prod *= nums[k];
            best = Math.max(best, prod);
        }
    return best;
}

// APPROACH 2 — BETTER: product(i..j) = product(i..j-1) * nums[j]. Time O(n^2), Space O(1).
function maxProductBetter(nums) {
    let best = -Infinity;
    for (let i = 0; i < nums.length; i++) {
        let prod = 1;
        for (let j = i; j < nums.length; j++) best = Math.max(best, (prod *= nums[j]));
    }
    return best;
}

// APPROACH 3 — OPTIMAL #1: prefix and suffix products (Striver's observation).
// Zeros split the array into segments. Inside a segment, an even count of negatives means the
// whole segment is best; an odd count means dropping everything up to the first negative or
// from the last negative, i.e. the answer is always some prefix or some suffix of a segment.
// Reset to 1 after a zero to start a new segment. Time O(n), Space O(1).
function maxProductPrefixSuffix(nums) {
    const n = nums.length;
    let pre = 1, suf = 1, best = -Infinity;
    for (let i = 0; i < n; i++) {
        if (pre === 0) pre = 1;
        if (suf === 0) suf = 1;
        pre *= nums[i];
        suf *= nums[n - 1 - i];
        best = Math.max(best, pre, suf);
    }
    return best;
}

// APPROACH 4 — OPTIMAL #2: Kadane-style DP with BOTH the max and the min product ending here.
// A negative x turns the most negative product into the largest, so swap max and min first.
// Each step: extend the previous product or restart at x. Time O(n), Space O(1).
function maxProductDp(nums) {
    let maxEnd = nums[0], minEnd = nums[0], best = nums[0];
    for (let i = 1; i < nums.length; i++) {
        const x = nums[i];
        if (x < 0) [maxEnd, minEnd] = [minEnd, maxEnd];
        maxEnd = Math.max(x, maxEnd * x);
        minEnd = Math.min(x, minEnd * x);
        best = Math.max(best, maxEnd);
    }
    return best;
}

function main() {
    for (const t of [[2, 3, -2, 4], [-2, 3, -4], [-2, 0, -1], [3, -1, 4, 0, -5, -2]]) {
        console.log(show(t) + ' -> brute=' + maxProductBrute(t) + ' better=' + maxProductBetter(t) + ' preSuf=' + maxProductPrefixSuffix(t) + ' dp=' + maxProductDp(t));
    }
}

module.exports = { maxProductBrute, maxProductBetter, maxProductPrefixSuffix, maxProductDp };
if (require.main === module) main();
