'use strict';
// #80 Reverse an array 2 (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P080_ReverseArrayRecursive.java
const { show } = require('../../../lib/show');

// APPROACH 1 — Out-of-place: fill(i) sets res[i] = nums[n-1-i], then recurses on i+1.
// Time O(n), Space O(n) result + O(n) stack.
function fillReversed(nums, res, i) {
    if (i === nums.length) return;
    res[i] = nums[nums.length - 1 - i];               // mirrored element
    fillReversed(nums, res, i + 1);
}

// APPROACH 2 — OPTIMAL: in-place two-pointer swap recursion. Time O(n), Space O(n/2) stack.
function reverseInPlace(nums, l, r) {
    if (l >= r) return;
    [nums[l], nums[r]] = [nums[r], nums[l]];
    reverseInPlace(nums, l + 1, r - 1);
}

function main() {
    const a = [3, 8, 1], res = new Array(a.length);
    fillReversed(a, res, 0);
    reverseInPlace(a, 0, a.length - 1);
    console.log('New array: ' + show(res));
    console.log('In place : ' + show(a));
}

module.exports = { fillReversed, reverseInPlace };
if (require.main === module) main();
