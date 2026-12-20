'use strict';
// #131 Search X in sorted array (Binary Search)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/fundamentals/P131_BinarySearch.java

// APPROACH 1 — BRUTE: linear search. Time O(n), Space O(1).
const linearSearch = (nums, target) => nums.indexOf(target);

// APPROACH 2 — OPTIMAL: iterative binary search.
// Intuition: in a sorted array, one comparison with the middle element rules out a whole
// half. Keep the search range [low, high] (inclusive) and halve it until it is empty.
// mid = low + floor((high - low) / 2) is the overflow-safe midpoint (matters in Java/C++).
// Example [2,5,8,12,16], target 12: mid=2 (8 < 12) -> low=3 ; mid=3 -> found. Time O(log n).
function binarySearch(nums, target) {
    let low = 0, high = nums.length - 1;
    while (low <= high) {                             // range [low, high] is non-empty
        const mid = low + ((high - low) >> 1);
        if (nums[mid] === target) return mid;
        if (target > nums[mid]) low = mid + 1;        // discard the left half (incl. mid)
        else high = mid - 1;                          // discard the right half (incl. mid)
    }
    return -1;
}

// APPROACH 3 — Recursive binary search (same logic). Time O(log n), Space O(log n) stack.
function binarySearchRecursive(nums, low, high, target) {
    if (low > high) return -1;
    const mid = low + ((high - low) >> 1);
    if (nums[mid] === target) return mid;
    return target > nums[mid]
        ? binarySearchRecursive(nums, mid + 1, high, target)
        : binarySearchRecursive(nums, low, mid - 1, target);
}

function main() {
    const a = [2, 5, 8, 12, 16];
    console.log('Linear   : ' + linearSearch(a, 12));
    console.log('Iterative: ' + binarySearch(a, 12) + ' / ' + binarySearch(a, 6));
    console.log('Recursive: ' + binarySearchRecursive(a, 0, a.length - 1, 12));
}

module.exports = { linearSearch, binarySearch, binarySearchRecursive };
if (require.main === module) main();
