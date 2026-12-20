'use strict';
// #139 Find minimum in Rotated Sorted Array (distinct values)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P139_MinimumInRotatedSortedArray.java

// APPROACH 1 — BRUTE: linear minimum. Time O(n), Space O(1).
const findMinLinear = nums => Math.min(...nums);

// APPROACH 2 — OPTIMAL #1: in the sorted half, the minimum is its first element; take it as
// a candidate and discard that half. If the whole range is sorted, nums[low] is its min.
// Time O(log n), Space O(1).
function findMin(nums) {
    let low = 0, high = nums.length - 1, ans = Infinity;
    while (low <= high) {
        if (nums[low] <= nums[high]) { ans = Math.min(ans, nums[low]); break; }   // range sorted
        const mid = low + ((high - low) >> 1);
        if (nums[low] <= nums[mid]) { ans = Math.min(ans, nums[low]); low = mid + 1; }   // left sorted
        else { ans = Math.min(ans, nums[mid]); high = mid - 1; }                         // right sorted
    }
    return ans;
}

// APPROACH 3 — OPTIMAL #2: compare nums[mid] with nums[high]. If nums[mid] > nums[high], the
// "drop" (the minimum) is strictly right of mid; otherwise mid..high is sorted and the
// minimum is at mid or to its left. Time O(log n), Space O(1).
function findMinCompareHigh(nums) {
    let low = 0, high = nums.length - 1;
    while (low < high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] > nums[high]) low = mid + 1;
        else high = mid;
    }
    return nums[low];
}

function main() {
    const a = [5, 6, 7, 2, 3];
    console.log('Linear     : ' + findMinLinear(a));
    console.log('Sorted half: ' + findMin(a));
    console.log('vs high    : ' + findMinCompareHigh(a));
}

module.exports = { findMinLinear, findMin, findMinCompareHigh };
if (require.main === module) main();
