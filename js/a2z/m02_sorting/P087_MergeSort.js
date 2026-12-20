'use strict';
// #87 Merge Sorting
// Full walkthrough: src/main/java/a2z/m02_sorting/P087_MergeSort.java
const { show } = require('../../lib/show');

// APPROACH 1 — Top-down (recursive) merge sort
// Intuition: divide the range in half, sort each half recursively, then merge the two
// sorted halves with two pointers.
// Recurrence: T(n) = 2T(n/2) + O(n) (two half-size sorts + a linear merge) -> O(n log n):
// log n levels of halving, and each level's merges touch all n elements once.
// Time O(n log n) in every case, Space O(n) buffer + O(log n) stack. Stable.
function mergeSort(nums, low, high) {
    if (low >= high) return;                          // 0 or 1 element -> sorted
    const mid = (low + high) >>> 1;
    mergeSort(nums, low, mid);
    mergeSort(nums, mid + 1, high);
    merge(nums, low, mid, high);
}

function merge(nums, low, mid, high) {
    const temp = [];
    let left = low, right = mid + 1;
    while (left <= mid && right <= high) {
        temp.push(nums[left] <= nums[right] ? nums[left++] : nums[right++]);   // "<=" keeps it stable
    }
    while (left <= mid) temp.push(nums[left++]);      // remaining left elements
    while (right <= high) temp.push(nums[right++]);   // remaining right elements
    for (let k = 0; k < temp.length; k++) nums[low + k] = temp[k];   // write back
}

// APPROACH 2 — Bottom-up (iterative): merge runs of width 1, 2, 4, ... with one reusable
// buffer. Time O(n log n), Space O(n), no recursion.
function mergeSortBottomUp(nums) {
    const n = nums.length, buf = new Array(n);
    for (let width = 1; width < n; width *= 2) {
        for (let low = 0; low < n - width; low += 2 * width) {
            const mid = low + width - 1, high = Math.min(low + 2 * width - 1, n - 1);
            let l = low, r = mid + 1, k = low;
            while (l <= mid && r <= high) buf[k++] = nums[l] <= nums[r] ? nums[l++] : nums[r++];
            while (l <= mid) buf[k++] = nums[l++];
            while (r <= high) buf[k++] = nums[r++];
            for (let t = low; t <= high; t++) nums[t] = buf[t];
        }
    }
}

function main() {
    const a = [8, 3, 5, 1, 9], b = [8, 3, 5, 1, 9, 0, -2];
    mergeSort(a, 0, a.length - 1);
    mergeSortBottomUp(b);
    console.log('Top-down : ' + show(a));
    console.log('Bottom-up: ' + show(b));
}

module.exports = { mergeSort, merge, mergeSortBottomUp };
if (require.main === module) main();
