'use strict';
// #88 Quick Sorting
// Full walkthrough: src/main/java/a2z/m02_sorting/P088_QuickSort.java
const { show } = require('../../lib/show');
const swap = (a, i, j) => { [a[i], a[j]] = [a[j], a[i]]; };
const randInt = (lo, hi) => lo + Math.floor(Math.random() * (hi - lo + 1));   // inclusive

// APPROACH 1 — Striver's quick sort: first element as pivot, two pointers
// Intuition: put the pivot at its final index with everything <= pivot on its left and
// everything > pivot on its right, then sort the two sides independently.
// Time O(n log n) average, O(n^2) worst (already sorted input with this pivot choice);
// Space O(log n) average stack. In-place, not stable.
function quickSort(nums, low, high) {
    if (low >= high) return;
    const p = partitionFirstPivot(nums, low, high);
    quickSort(nums, low, p - 1);
    quickSort(nums, p + 1, high);
}

function partitionFirstPivot(nums, low, high) {
    const pivot = nums[low];
    let i = low, j = high;
    while (i < j) {
        while (i <= high - 1 && nums[i] <= pivot) i++;   // find an element > pivot
        while (j >= low + 1 && nums[j] > pivot) j--;     // find an element <= pivot
        if (i < j) swap(nums, i, j);                      // both on the wrong side
    }
    swap(nums, low, j);                                   // pivot to its final index
    return j;
}

// APPROACH 2 — Random pivot + Lomuto partition: a random pivot makes the O(n^2) case
// vanishingly unlikely for any input. Expected Time O(n log n), Space O(log n).
function quickSortRandom(nums, low, high) {
    if (low >= high) return;
    swap(nums, randInt(low, high), high);             // random pivot moved to the end
    const pivot = nums[high];
    let store = low;                                  // nums[low..store-1] < pivot
    for (let k = low; k < high; k++) if (nums[k] < pivot) swap(nums, k, store++);
    swap(nums, store, high);                          // pivot right after the smaller region
    quickSortRandom(nums, low, store - 1);
    quickSortRandom(nums, store + 1, high);
}

// APPROACH 3 — 3-way partition (Dutch flag) for many duplicates: split into < p, == p, > p
// and recurse only on the outer parts. O(n) when all keys are equal.
function quickSort3Way(nums, low, high) {
    if (low >= high) return;
    const pivot = nums[randInt(low, high)];
    let lt = low, i = low, gt = high;                 // [low,lt) < p, [lt,i) == p, (gt,high] > p
    while (i <= gt) {
        if (nums[i] < pivot) swap(nums, lt++, i++);
        else if (nums[i] > pivot) swap(nums, i, gt--);   // new nums[i] is unexamined
        else i++;
    }
    quickSort3Way(nums, low, lt - 1);
    quickSort3Way(nums, gt + 1, high);
}

function main() {
    const a = [6, 2, 8, 4, 1], b = [6, 2, 8, 4, 1, 6], c = [3, 3, 1, 3, 2, 3];
    quickSort(a, 0, a.length - 1);
    quickSortRandom(b, 0, b.length - 1);
    quickSort3Way(c, 0, c.length - 1);
    console.log('First pivot : ' + show(a));
    console.log('Random pivot: ' + show(b));
    console.log('3-way       : ' + show(c));
}

module.exports = { quickSort, partitionFirstPivot, quickSortRandom, quickSort3Way };
if (require.main === module) main();
