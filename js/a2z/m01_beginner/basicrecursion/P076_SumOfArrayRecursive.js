'use strict';
// #76 Sum of Array Elements II (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P076_SumOfArrayRecursive.java

// APPROACH 1 — Linear recursion: sum(i) = nums[i] + sum(i+1), empty suffix = 0.
// Time O(n), Space O(n) stack.
const sumFrom = (nums, i) => (i === nums.length ? 0 : nums[i] + sumFrom(nums, i + 1));

// APPROACH 2 — Divide and conquer: sum(l..r) = sum(l..mid) + sum(mid+1..r).
// Time O(n), Space O(log n) stack (the depth halves each time).
function sumDivide(nums, l, r) {
    if (l > r) return 0;                              // empty range
    if (l === r) return nums[l];                      // single element
    const mid = (l + r) >>> 1;
    return sumDivide(nums, l, mid) + sumDivide(nums, mid + 1, r);
}

function main() {
    const a = [5, 10, 15];
    console.log('Linear: ' + sumFrom(a, 0));
    console.log('Divide: ' + sumDivide(a, 0, a.length - 1));
}

module.exports = { sumFrom, sumDivide };
if (require.main === module) main();
