'use strict';
// #84 Selection Sort
// Full walkthrough: src/main/java/a2z/m02_sorting/P084_SelectionSort.java
const { show } = require('../../lib/show');
const swap = (a, i, j) => { [a[i], a[j]] = [a[j], a[i]]; };

// APPROACH 1 — Classic selection sort
// Intuition: for each position i, find the minimum of the unsorted part nums[i..n-1] and
// swap it into position i. After pass i, nums[0..i] is final.
// Time O(n^2) in every case (the scans never stop early), Space O(1). Not stable.
// Fewest swaps of the simple sorts: at most n-1.
function selectionSort(nums) {
    const n = nums.length;
    for (let i = 0; i < n - 1; i++) {                 // position to fill next
        let minIdx = i;
        for (let j = i + 1; j < n; j++) if (nums[j] < nums[minIdx]) minIdx = j;
        if (minIdx !== i) swap(nums, i, minIdx);      // move the minimum into position i
    }
}

// APPROACH 2 — Double-ended: one scan finds both the min and the max, placing two
// elements per pass. Still Time O(n^2), Space O(1), about half the passes.
function selectionSortBothEnds(nums) {
    let l = 0, r = nums.length - 1;
    while (l < r) {
        let minIdx = l, maxIdx = l;
        for (let j = l; j <= r; j++) {
            if (nums[j] < nums[minIdx]) minIdx = j;
            if (nums[j] > nums[maxIdx]) maxIdx = j;
        }
        swap(nums, l, minIdx);                        // min to the left end
        if (maxIdx === l) maxIdx = minIdx;            // the max was at l and just moved
        swap(nums, r, maxIdx);                        // max to the right end
        l++;
        r--;
    }
}

function main() {
    const a = [9, 2, 6, 1], b = [9, 2, 6, 1, 5, 9, 0];
    selectionSort(a);
    selectionSortBothEnds(b);
    console.log('Classic    : ' + show(a));
    console.log('Both ends  : ' + show(b));
}

module.exports = { selectionSort, selectionSortBothEnds };
if (require.main === module) main();
