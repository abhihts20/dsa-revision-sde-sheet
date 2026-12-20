'use strict';
// #92 Largest Element
// Full walkthrough: src/main/java/a2z/m03_arrays/fundamentals/P092_LargestElement.java

// APPROACH 1 — BRUTE: sort a copy and take the last element. Time O(n log n), Space O(n).
// Note: JS's default sort compares as STRINGS ([10, 9].sort() -> [10, 9]); pass a comparator.
const largestBySort = nums => [...nums].sort((a, b) => a - b).at(-1);

// APPROACH 2 — OPTIMAL: one pass with a running maximum. Time O(n), Space O(1).
// Start from nums[0], not 0: all values may be negative.
function largest(nums) {
    let max = nums[0];
    for (let i = 1; i < nums.length; i++) if (nums[i] > max) max = nums[i];
    return max;
}

function main() {
    const a = [12, 45, 3, 45, 8];
    console.log('Sort       : ' + largestBySort(a));
    console.log('Running max: ' + largest(a));
    console.log('Negatives  : ' + largest([-5, -2, -9]));
}

module.exports = { largestBySort, largest };
if (require.main === module) main();
