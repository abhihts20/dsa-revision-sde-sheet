'use strict';
// #138 Search in rotated sorted array-II (duplicates allowed; return true/false)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P138_SearchRotatedSortedArrayII.java

// APPROACH 1 — BRUTE: linear search. Time O(n), Space O(1).
const searchLinear = (nums, k) => nums.includes(k);

// APPROACH 2 — OPTIMAL: #137's "sorted half" rule, plus one fix. With duplicates,
// nums[low] == nums[mid] == nums[high] makes it impossible to tell which half is sorted
// (e.g. [3,1,2,3,3,3,3]). Those ends aren't k (mid was just checked), so drop both and retry.
// Time O(log n) average, O(n) worst (all equal), Space O(1).
function search(nums, k) {
    let low = 0, high = nums.length - 1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] === k) return true;
        if (nums[low] === nums[mid] && nums[mid] === nums[high]) {
            low++;
            high--;
            continue;
        }
        if (nums[low] <= nums[mid]) {
            if (nums[low] <= k && k < nums[mid]) high = mid - 1;
            else low = mid + 1;
        } else {
            if (nums[mid] < k && k <= nums[high]) low = mid + 1;
            else high = mid - 1;
        }
    }
    return false;
}

function main() {
    console.log('Linear: ' + searchLinear([2, 2, 3, 1, 2], 1));
    console.log('Binary: ' + search([2, 2, 3, 1, 2], 1) + ' ' + search([3, 1, 2, 3, 3, 3, 3], 1) + ' ' + search([2, 5, 6, 0, 0, 1, 2], 3));
}

module.exports = { searchLinear, search };
if (require.main === module) main();
