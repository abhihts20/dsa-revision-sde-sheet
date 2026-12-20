'use strict';
// #137 Search in rotated sorted array-I (distinct values)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P137_SearchRotatedSortedArrayI.java

// APPROACH 1 — BRUTE: linear search. Time O(n), Space O(1).
const searchLinear = (nums, k) => nums.indexOf(k);

function bs(a, low, high, k) {
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (a[mid] === k) return mid;
        if (a[mid] < k) low = mid + 1; else high = mid - 1;
    }
    return -1;
}

// APPROACH 2 — BETTER: find the rotation point (index of the minimum), then run a normal
// binary search in whichever sorted part can contain k. Time O(log n), Space O(1).
function searchViaPivot(nums, k) {
    const n = nums.length;
    let low = 0, high = n - 1;
    while (low < high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] > nums[high]) low = mid + 1;    // the minimum is right of mid
        else high = mid;                              // the minimum is mid or left of it
    }
    const pivot = low;
    return k >= nums[pivot] && k <= nums[n - 1] ? bs(nums, pivot, n - 1, k) : bs(nums, 0, pivot - 1, k);
}

// APPROACH 3 — OPTIMAL: one binary search with the "sorted half" rule.
// At any mid, at least one half is sorted (the rotation point lies in only one of them).
// Check whether k lies inside the sorted half's range: if yes search there, else the other half.
// Example [6,7,1,2,3,4], k=3: mid=2 (1); left [6,7,1] isn't sorted, right [1..4] is and holds 3.
// Time O(log n), Space O(1).
function search(nums, k) {
    let low = 0, high = nums.length - 1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] === k) return mid;
        if (nums[low] <= nums[mid]) {                 // left half sorted
            if (nums[low] <= k && k < nums[mid]) high = mid - 1;
            else low = mid + 1;
        } else {                                      // right half sorted
            if (nums[mid] < k && k <= nums[high]) low = mid + 1;
            else high = mid - 1;
        }
    }
    return -1;
}

function main() {
    const a = [6, 7, 1, 2, 3, 4];
    console.log('Linear: ' + searchLinear(a, 3));
    console.log('Pivot : ' + searchViaPivot(a, 3) + ' ' + searchViaPivot(a, 7));
    console.log('Single: ' + search(a, 3) + ' ' + search(a, 7) + ' ' + search(a, 5));
}

module.exports = { searchLinear, searchViaPivot, search };
if (require.main === module) main();
