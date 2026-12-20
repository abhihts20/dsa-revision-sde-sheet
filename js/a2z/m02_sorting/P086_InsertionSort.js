'use strict';
// #86 Insertion Sorting
// Full walkthrough: src/main/java/a2z/m02_sorting/P086_InsertionSort.java
const { show } = require('../../lib/show');

// APPROACH 1 — Swap-based (Striver's version)
// Intuition: like sorting cards in your hand — nums[0..i-1] is sorted; take nums[i] and
// swap it left while its left neighbour is bigger.
// Time O(n^2) worst / O(n) best (already sorted), Space O(1). Stable.
function insertionSortSwap(nums) {
    for (let i = 1; i < nums.length; i++) {
        for (let j = i; j > 0 && nums[j - 1] > nums[j]; j--) [nums[j - 1], nums[j]] = [nums[j], nums[j - 1]];
    }
}

// APPROACH 2 — Shift-based: hold the key, shift bigger elements right, drop the key into
// the hole. One write per step instead of three. Same complexity.
function insertionSortShift(nums) {
    for (let i = 1; i < nums.length; i++) {
        const key = nums[i];
        let j = i - 1;
        while (j >= 0 && nums[j] > key) {
            nums[j + 1] = nums[j];                    // shift bigger element one step right
            j--;
        }
        nums[j + 1] = key;
    }
}

// APPROACH 3 — Binary insertion sort: binary-search the insertion point in the sorted
// prefix (first index with a value > key, so equal keys stay in order).
// Comparisons O(n log n), moves still O(n^2) -> Time O(n^2), Space O(1).
function insertionSortBinary(nums) {
    for (let i = 1; i < nums.length; i++) {
        const key = nums[i];
        let lo = 0, hi = i;
        while (lo < hi) {
            const mid = (lo + hi) >>> 1;
            if (nums[mid] <= key) lo = mid + 1;       // equal goes right -> stable
            else hi = mid;
        }
        nums.copyWithin(lo + 1, lo, i);               // shift block [lo, i) right by one
        nums[lo] = key;
    }
}

function main() {
    const a = [3, 7, 2, 5], b = [3, 7, 2, 5], c = [3, 7, 2, 5, 2];
    insertionSortSwap(a);
    insertionSortShift(b);
    insertionSortBinary(c);
    console.log('Swap  : ' + show(a));
    console.log('Shift : ' + show(b));
    console.log('Binary: ' + show(c));
}

module.exports = { insertionSortSwap, insertionSortShift, insertionSortBinary };
if (require.main === module) main();
