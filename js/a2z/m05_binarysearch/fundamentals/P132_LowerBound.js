'use strict';
// #132 Lower Bound: the first index i with nums[i] >= x (n if none).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/fundamentals/P132_LowerBound.java

// APPROACH 1 — BRUTE: linear scan. Time O(n), Space O(1).
function lowerBoundLinear(nums, x) {
    const i = nums.findIndex(v => v >= x);
    return i === -1 ? nums.length : i;
}

// APPROACH 2 — OPTIMAL: binary search with an answer variable.
// The predicate nums[i] >= x looks like F F F T T T on a sorted array; find the first T.
// When mid satisfies it, record it and keep looking LEFT for an earlier one.
// Example [1,3,3,5,8], x=4: mid=2 (3 < 4) -> right ; mid=3 (5 >= 4) ans=3, go left -> 3.
// Time O(log n), Space O(1).
function lowerBound(nums, x) {
    let low = 0, high = nums.length - 1, ans = nums.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] >= x) { ans = mid; high = mid - 1; }
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [1, 3, 3, 5, 8];
    console.log('Linear: ' + lowerBoundLinear(a, 4));
    console.log('Binary: ' + lowerBound(a, 4) + ' ' + lowerBound(a, 3) + ' ' + lowerBound(a, 9));
}

module.exports = { lowerBoundLinear, lowerBound };
if (require.main === module) main();
