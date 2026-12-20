'use strict';
// #112 3 Sum: all unique triplets summing to 0.
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P112_ThreeSum.java
const { show } = require('../../../lib/show');

// JS Sets compare arrays by reference, so dedupe triplets by a string key, then sort the
// result for a canonical order.
function uniqueSorted(list) {
    const seen = new Map();
    for (const t of list) seen.set(t.join(','), t);
    return [...seen.values()].sort((x, y) => x[0] - y[0] || x[1] - y[1] || x[2] - y[2]);
}

// APPROACH 1 — BRUTE: all triples; sort each triplet so duplicates look identical.
// Time O(n^3), Space O(#triplets).
function threeSumBrute(nums) {
    const found = [];
    const n = nums.length;
    for (let i = 0; i < n; i++)
        for (let j = i + 1; j < n; j++)
            for (let k = j + 1; k < n; k++)
                if (nums[i] + nums[j] + nums[k] === 0) found.push([nums[i], nums[j], nums[k]].sort((a, b) => a - b));
    return uniqueSorted(found);
}

// APPROACH 2 — BETTER: fix i and j; the third value must be -(nums[i] + nums[j]). Keep a set
// of the values between i and j and look it up. Time O(n^2), Space O(n).
function threeSumHash(nums) {
    const found = [];
    for (let i = 0; i < nums.length; i++) {
        const between = new Set();
        for (let j = i + 1; j < nums.length; j++) {
            const third = -(nums[i] + nums[j]);
            if (between.has(third)) found.push([nums[i], nums[j], third].sort((a, b) => a - b));
            between.add(nums[j]);
        }
    }
    return uniqueSorted(found);
}

// APPROACH 3 — OPTIMAL: sort, fix i, then sorted Two Sum on (i, n-1] for target -a[i] with
// two pointers. Duplicates are skipped by construction: an a[i] equal to a[i-1] would give
// the same triplets, and after a hit, j and k jump past equal values.
// Time O(n^2), Space O(1) extra (besides sorting).
function threeSum(nums) {
    const a = [...nums].sort((x, y) => x - y), res = [];
    const n = a.length;
    for (let i = 0; i < n; i++) {
        if (i > 0 && a[i] === a[i - 1]) continue;     // same first value -> same triplets
        if (a[i] > 0) break;                          // smallest is positive -> no zero sum
        let j = i + 1, k = n - 1;
        while (j < k) {
            const sum = a[i] + a[j] + a[k];
            if (sum < 0) j++;
            else if (sum > 0) k--;
            else {
                res.push([a[i], a[j], a[k]]);
                j++;
                k--;
                while (j < k && a[j] === a[j - 1]) j++;   // skip duplicate second values
                while (j < k && a[k] === a[k + 1]) k--;   // skip duplicate third values
            }
        }
    }
    return res;
}

function main() {
    const a = [-1, 0, 1, 2, -1, -4];
    console.log('Brute  : ' + show(threeSumBrute(a)));
    console.log('Hash   : ' + show(threeSumHash(a)));
    console.log('Optimal: ' + show(threeSum(a)));
    console.log('Zeros  : ' + show(threeSum([0, 0, 0, 0])));
}

module.exports = { threeSumBrute, threeSumHash, threeSum };
if (require.main === module) main();
