'use strict';
// #89 Recursive Bubble Sort
// Full walkthrough: src/main/java/a2z/m02_sorting/P089_RecursiveBubbleSort.java
const { show } = require('../../lib/show');

// APPROACH 1 — Recursion replaces the OUTER loop: one pass bubbles the max of nums[0..n-1]
// to index n-1, then sort the first n-1. Early exit when a pass makes no swap.
// Time O(n^2) worst / O(n) best, Space O(n) stack.
function bubbleSort(nums, n) {
    if (n <= 1) return;
    let swapped = false;
    for (let j = 0; j < n - 1; j++) {
        if (nums[j] > nums[j + 1]) {
            [nums[j], nums[j + 1]] = [nums[j + 1], nums[j]];
            swapped = true;
        }
    }
    if (!swapped) return;                             // prefix already sorted
    bubbleSort(nums, n - 1);                          // largest is fixed -> smaller problem
}

// APPROACH 2 — Fully recursive: the inner loop is recursion too. Time O(n^2), Space O(n).
function bubblePass(nums, j, n) {
    if (j >= n - 1) return;                           // pass finished
    if (nums[j] > nums[j + 1]) [nums[j], nums[j + 1]] = [nums[j + 1], nums[j]];
    bubblePass(nums, j + 1, n);
}

function bubbleSortPure(nums, n) {
    if (n <= 1) return;
    bubblePass(nums, 0, n);                           // recursive "inner loop"
    bubbleSortPure(nums, n - 1);                      // recursive "outer loop"
}

function main() {
    const a = [4, 3, 9, 0], b = [4, 3, 9, 0];
    bubbleSort(a, a.length);
    bubbleSortPure(b, b.length);
    console.log('Outer recursion: ' + show(a));
    console.log('Pure recursion : ' + show(b));
}

module.exports = { bubbleSort, bubbleSortPure };
if (require.main === module) main();
