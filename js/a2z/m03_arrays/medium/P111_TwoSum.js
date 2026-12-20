'use strict';
// #111 Two Sum: indices of the two numbers adding up to target.
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P111_TwoSum.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: check every pair (j > i: no reuse, no repeats). Time O(n^2), Space O(1).
function twoSumBrute(nums, target) {
    for (let i = 0; i < nums.length; i++)
        for (let j = i + 1; j < nums.length; j++) if (nums[i] + nums[j] === target) return [i, j];
    return [-1, -1];
}

// APPROACH 2 — OPTIMAL (indices): Map value -> index. For each nums[i], the partner it
// needs is target - nums[i]; if that was seen earlier, done. Checking BEFORE inserting
// stops an element pairing with itself. Time O(n) average, Space O(n).
function twoSum(nums, target) {
    const idx = new Map();
    for (let i = 0; i < nums.length; i++) {
        const need = target - nums[i];
        if (idx.has(need)) return [idx.get(need), i];
        idx.set(nums[i], i);
    }
    return [-1, -1];
}

// APPROACH 3 — Sort + two pointers (optimal space for the yes/no variant). Sorting loses
// the indices, so sort [value, index] pairs. If a[l] + a[r] < target, a[l] is too small
// even with the largest partner, so l++; if larger, r--. Time O(n log n).
function twoSumTwoPointers(nums, target) {
    const pairs = nums.map((v, i) => [v, i]).sort((a, b) => a[0] - b[0]);
    let l = 0, r = pairs.length - 1;
    while (l < r) {
        const sum = pairs[l][0] + pairs[r][0];
        if (sum === target) {
            const a = pairs[l][1], b = pairs[r][1];
            return [Math.min(a, b), Math.max(a, b)];
        }
        if (sum < target) l++;
        else r--;
    }
    return [-1, -1];
}

function main() {
    const a = [3, 8, 11, 5];
    console.log('Brute       : ' + show(twoSumBrute(a, 13)));
    console.log('HashMap     : ' + show(twoSum(a, 13)));
    console.log('Two pointers: ' + show(twoSumTwoPointers(a, 13)));
    console.log('Duplicates  : ' + show(twoSum([3, 3], 6)));
}

module.exports = { twoSumBrute, twoSum, twoSumTwoPointers };
if (require.main === module) main();
