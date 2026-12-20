'use strict';
// #81 Check if the Array is Sorted II (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P081_CheckSortedRecursive.java

// APPROACH 1 — Forward recursion on adjacent pairs: sorted(i) = nums[i] <= nums[i+1] AND
// sorted(i+1). Time O(n), Space O(n).
function isSorted(nums, i) {
    if (i >= nums.length - 1) return true;            // 0 or 1 element left
    if (nums[i] > nums[i + 1]) return false;          // found a drop
    return isSorted(nums, i + 1);
}

// APPROACH 2 — Recursion on prefix length n: the last pair is in order and the prefix of
// length n-1 is sorted. Time O(n), Space O(n).
const isSortedPrefix = (nums, n) => n <= 1 || (nums[n - 2] <= nums[n - 1] && isSortedPrefix(nums, n - 1));

function main() {
    const a = [2, 5, 4], b = [1, 2, 2, 9];
    console.log('Forward: ' + isSorted(a, 0) + ' ' + isSorted(b, 0));
    console.log('Prefix : ' + isSortedPrefix(a, a.length) + ' ' + isSortedPrefix(b, b.length));
}

module.exports = { isSorted, isSortedPrefix };
if (require.main === module) main();
