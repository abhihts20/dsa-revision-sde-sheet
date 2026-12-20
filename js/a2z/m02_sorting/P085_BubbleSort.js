'use strict';
// #85 Bubble Sort
// Full walkthrough: src/main/java/a2z/m02_sorting/P085_BubbleSort.java
const { show } = require('../../lib/show');

// APPROACH 1 — Plain bubble sort
// Intuition: compare neighbours and swap when out of order; each pass "bubbles" the largest
// remaining element to the end, so nums[i+1..n-1] is final after the pass ending at i.
// Time O(n^2) always, Space O(1). Stable (swap only on strictly greater).
function bubbleSort(nums) {
    for (let i = nums.length - 1; i >= 1; i--)
        for (let j = 0; j < i; j++)
            if (nums[j] > nums[j + 1]) [nums[j], nums[j + 1]] = [nums[j + 1], nums[j]];
}

// APPROACH 2 — Optimised: a pass with no swaps means the array is already sorted.
// Best O(n) (sorted input), Average/Worst O(n^2), Space O(1).
function bubbleSortOptimised(nums) {
    for (let i = nums.length - 1; i >= 1; i--) {
        let swapped = false;
        for (let j = 0; j < i; j++) {
            if (nums[j] > nums[j + 1]) {
                [nums[j], nums[j + 1]] = [nums[j + 1], nums[j]];
                swapped = true;
            }
        }
        if (!swapped) break;                          // no swaps -> already sorted
    }
}

function main() {
    const a = [5, 1, 4, 2], b = [5, 1, 4, 2], c = [1, 2, 3, 4];
    bubbleSort(a);
    bubbleSortOptimised(b);
    bubbleSortOptimised(c);
    console.log('Plain    : ' + show(a));
    console.log('Optimised: ' + show(b));
    console.log('Sorted in: ' + show(c));
}

module.exports = { bubbleSort, bubbleSortOptimised };
if (require.main === module) main();
