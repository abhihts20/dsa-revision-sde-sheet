'use strict';
// #133 Upper Bound: the first index i with nums[i] > x (n if none).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/fundamentals/P133_UpperBound.java
// Useful identities: count(x) = upperBound(x) - lowerBound(x); last occurrence = upperBound(x) - 1.

// APPROACH 1 — BRUTE: linear scan. Time O(n), Space O(1).
function upperBoundLinear(nums, x) {
    const i = nums.findIndex(v => v > x);
    return i === -1 ? nums.length : i;
}

// APPROACH 2 — OPTIMAL: same template as lower bound with a strict comparison.
// Time O(log n), Space O(1).
function upperBound(nums, x) {
    let low = 0, high = nums.length - 1, ans = nums.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] > x) { ans = mid; high = mid - 1; }   // candidate; look further left
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [1, 3, 3, 5, 8];
    console.log('Linear: ' + upperBoundLinear(a, 3));
    console.log('Binary: ' + upperBound(a, 3) + ' ' + upperBound(a, 8) + ' ' + upperBound(a, 0));
}

module.exports = { upperBoundLinear, upperBound };
if (require.main === module) main();
