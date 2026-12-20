'use strict';
// #114 Sort an array of 0's 1's and 2's (Dutch National Flag)
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P114_Sort012.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: just sort. Time O(n log n).
const sortBrute = nums => nums.sort((a, b) => a - b);

// APPROACH 2 — BETTER: count 0s and 1s, then overwrite. Time O(2n), Space O(1).
function sortCounting(nums) {
    const c0 = nums.filter(x => x === 0).length, c1 = nums.filter(x => x === 1).length;
    for (let i = 0; i < nums.length; i++) nums[i] = i < c0 ? 0 : i < c0 + c1 ? 1 : 2;
}

// APPROACH 3 — OPTIMAL: Dutch National Flag, one pass with three pointers.
// Invariant: [0..low-1] = 0s, [low..mid-1] = 1s, [mid..high] = unknown, [high+1..] = 2s.
// A 0 at mid swaps to low (both advance: what came from low is a known 1); a 1 just
// advances mid; a 2 swaps to high and high shrinks (mid stays: the new value is unexamined).
// Time O(n) single pass, Space O(1).
function sortDnf(nums) {
    let low = 0, mid = 0, high = nums.length - 1;
    while (mid <= high) {
        if (nums[mid] === 0) {
            [nums[low], nums[mid]] = [nums[mid], nums[low]];
            low++;
            mid++;
        } else if (nums[mid] === 1) {
            mid++;
        } else {
            [nums[mid], nums[high]] = [nums[high], nums[mid]];
            high--;
        }
    }
}

function main() {
    const a = [2, 0, 1, 2, 0], b = [...a], c = [...a];
    sortBrute(a);
    sortCounting(b);
    sortDnf(c);
    console.log('Sort    : ' + show(a));
    console.log('Counting: ' + show(b));
    console.log('DNF     : ' + show(c));
}

module.exports = { sortBrute, sortCounting, sortDnf };
if (require.main === module) main();
