'use strict';
// #90 Recursive Insertion Sort
// Full walkthrough: src/main/java/a2z/m02_sorting/P090_RecursiveInsertionSort.java
const { show } = require('../../lib/show');

// insert(j): move nums[j] left until its left neighbour is not bigger.
function insert(nums, j) {
    if (j === 0 || nums[j - 1] <= nums[j]) return;   // correct position reached
    [nums[j - 1], nums[j]] = [nums[j], nums[j - 1]];
    insert(nums, j - 1);
}

// APPROACH 1 — Forward recursion over i: insert nums[i] into the sorted prefix, then
// continue with i+1. Time O(n^2) worst / O(n) best, Space O(n) stack.
function insertionSort(nums, i) {
    if (i >= nums.length) return;
    insert(nums, i);
    insertionSort(nums, i + 1);
}

// APPROACH 2 — "Sort the first n-1, then insert the last" (classic formulation).
// Time O(n^2), Space O(n) stack.
function insertionSortPrefix(nums, n) {
    if (n <= 1) return;
    insertionSortPrefix(nums, n - 1);                 // first n-1 elements now sorted
    insert(nums, n - 1);                              // insert the n-th element
}

function main() {
    const a = [10, -1, 5], b = [10, -1, 5, 3];
    insertionSort(a, 1);
    insertionSortPrefix(b, b.length);
    console.log('Forward: ' + show(a));
    console.log('Prefix : ' + show(b));
}

module.exports = { insertionSort, insertionSortPrefix };
if (require.main === module) main();
