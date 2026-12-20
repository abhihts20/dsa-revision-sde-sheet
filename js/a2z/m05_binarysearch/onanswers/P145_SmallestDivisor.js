'use strict';
// #145 Find the smallest divisor d such that sum(ceil(nums[i] / d)) <= limit.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P145_SmallestDivisor.java

// ceil(x / d) without floating point: floor((x + d - 1) / d).
const sumOfCeil = (nums, d) => nums.reduce((s, x) => s + Math.floor((x + d - 1) / d), 0);

// APPROACH 1 — BRUTE: try every divisor from 1 up to max(nums). Time O(max * n).
function smallestDivisorLinear(nums, limit) {
    const max = Math.max(...nums);
    for (let d = 1; d <= max; d++) if (sumOfCeil(nums, d) <= limit) return d;
    return -1;
}

// APPROACH 2 — OPTIMAL: binary search on d. A bigger divisor never increases the sum
// (monotonic: F F F T T T), so find the first d that works in [1, max]. If even d = max gives
// a sum of n > limit, it's impossible. Time O(n log max), Space O(1).
function smallestDivisor(nums, limit) {
    if (nums.length > limit) return -1;
    let low = 1, high = Math.max(...nums), ans = -1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (sumOfCeil(nums, mid) <= limit) { ans = mid; high = mid - 1; }   // works; try smaller
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [1, 2, 5, 9];
    console.log('Linear: ' + smallestDivisorLinear(a, 6));
    console.log('Binary: ' + smallestDivisor(a, 6));
}

module.exports = { smallestDivisorLinear, smallestDivisor };
if (require.main === module) main();
