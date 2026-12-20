'use strict';
// #157 Split array - largest sum: split into k contiguous parts minimising the largest part sum.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P157_SplitArrayLargestSum.java
// Identical to #152 (book allocation) with different names: binary search the answer.

function partsNeeded(a, limit) {
    let parts = 1, cur = 0;
    for (const x of a) {
        if (cur + x > limit) { parts++; cur = x; }
        else cur += x;
    }
    return parts;
}

// APPROACH 1 — BRUTE: try every limit from max(a) to sum(a). Time O((sum - max) * n).
function splitLinear(a, k) {
    const max = Math.max(...a), sum = a.reduce((x, y) => x + y, 0);
    for (let lim = max; lim <= sum; lim++) if (partsNeeded(a, lim) <= k) return lim;
    return sum;
}

// APPROACH 2 — OPTIMAL: binary search the largest allowed part sum. Time O(n log(sum - max)).
function split(a, k) {
    let low = Math.max(...a), high = a.reduce((x, y) => x + y, 0), ans = high;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (partsNeeded(a, mid) <= k) { ans = mid; high = mid - 1; }   // feasible; try smaller
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [7, 2, 5, 10, 8];
    console.log('Linear: ' + splitLinear(a, 2));
    console.log('Binary: ' + split(a, 2) + ' ' + split([1, 2, 3, 4, 5], 2));
}

module.exports = { splitLinear, split };
if (require.main === module) main();
