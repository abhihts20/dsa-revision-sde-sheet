'use strict';
// #134 Search insert position: index of target, or where it would be inserted to stay sorted.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P134_SearchInsertPosition.java
// This is exactly the lower bound: the first index with nums[i] >= target.

// APPROACH 1 — BRUTE: linear scan. Time O(n), Space O(1).
function searchInsertLinear(nums, target) {
    const i = nums.findIndex(v => v >= target);
    return i === -1 ? nums.length : i;
}

// APPROACH 2 — OPTIMAL: lower bound by binary search. Time O(log n), Space O(1).
function searchInsert(nums, target) {
    let low = 0, high = nums.length - 1, ans = nums.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] >= target) { ans = mid; high = mid - 1; }   // target fits at or before mid
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [1, 4, 6, 9];
    console.log('Linear: ' + searchInsertLinear(a, 7));
    console.log('Binary: ' + searchInsert(a, 7) + ' ' + searchInsert(a, 6) + ' ' + searchInsert(a, 10));
}

module.exports = { searchInsertLinear, searchInsert };
if (require.main === module) main();
