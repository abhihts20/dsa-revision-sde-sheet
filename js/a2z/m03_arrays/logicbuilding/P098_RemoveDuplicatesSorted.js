'use strict';
// #98 Remove duplicates from sorted array (in place; return the count k of unique values)
// Full walkthrough: src/main/java/a2z/m03_arrays/logicbuilding/P098_RemoveDuplicatesSorted.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: a Set keeps distinct values in insertion order. Time O(n), Space O(n).
function removeDuplicatesSet(nums) {
    const seen = [...new Set(nums)];
    seen.forEach((x, k) => { nums[k] = x; });
    return seen.length;
}

// APPROACH 2 — OPTIMAL: two pointers. nums[0..i] holds the unique values so far; j reads
// ahead, and every value different from nums[i] is a new distinct value (input is sorted).
// Time O(n), Space O(1).
function removeDuplicates(nums) {
    if (nums.length === 0) return 0;
    let i = 0;
    for (let j = 1; j < nums.length; j++) if (nums[j] !== nums[i]) nums[++i] = nums[j];
    return i + 1;
}

function main() {
    const a = [1, 1, 2, 4, 4, 4], b = [...a];
    const k1 = removeDuplicatesSet(a), k2 = removeDuplicates(b);
    console.log('Set     : k=' + k1 + ' ' + show(a.slice(0, k1)));
    console.log('Pointers: k=' + k2 + ' ' + show(b.slice(0, k2)));
}

module.exports = { removeDuplicatesSet, removeDuplicates };
if (require.main === module) main();
