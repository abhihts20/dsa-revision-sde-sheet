'use strict';
// #113 4 Sum: all unique quadruplets summing to target.
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P113_FourSum.java
const { show } = require('../../../lib/show');

const byNum = (a, b) => a - b;
function uniqueSorted(list) {
    const seen = new Map();
    for (const q of list) seen.set(q.join(','), q);
    return [...seen.values()].sort((x, y) => x[0] - y[0] || x[1] - y[1] || x[2] - y[2] || x[3] - y[3]);
}

// APPROACH 1 — BRUTE: four nested loops + dedupe of sorted quadruplets. Time O(n^4).
// (JS numbers are exact up to 2^53, so the long-overflow concern from Java doesn't apply
// at int scale.)
function fourSumBrute(nums, target) {
    const found = [], n = nums.length;
    for (let i = 0; i < n; i++)
        for (let j = i + 1; j < n; j++)
            for (let k = j + 1; k < n; k++)
                for (let l = k + 1; l < n; l++)
                    if (nums[i] + nums[j] + nums[k] + nums[l] === target) found.push([nums[i], nums[j], nums[k], nums[l]].sort(byNum));
    return uniqueSorted(found);
}

// APPROACH 2 — BETTER: fix i, j, k and look up the 4th value (target - the three) in a set of
// the values between j and k. Time O(n^3), Space O(n).
function fourSumHash(nums, target) {
    const found = [], n = nums.length;
    for (let i = 0; i < n; i++) {
        for (let j = i + 1; j < n; j++) {
            const between = new Set();
            for (let k = j + 1; k < n; k++) {
                const fourth = target - nums[i] - nums[j] - nums[k];
                if (between.has(fourth)) found.push([nums[i], nums[j], nums[k], fourth].sort(byNum));
                between.add(nums[k]);
            }
        }
    }
    return uniqueSorted(found);
}

// APPROACH 3 — OPTIMAL: sort, fix i and j (skipping duplicate values), then two pointers for
// k and l. Same idea as 3 Sum with one more fixed loop. Time O(n^3), Space O(1) extra.
function fourSum(nums, target) {
    const a = [...nums].sort(byNum), res = [], n = a.length;
    for (let i = 0; i < n; i++) {
        if (i > 0 && a[i] === a[i - 1]) continue;
        for (let j = i + 1; j < n; j++) {
            if (j > i + 1 && a[j] === a[j - 1]) continue;
            let k = j + 1, l = n - 1;
            while (k < l) {
                const sum = a[i] + a[j] + a[k] + a[l];
                if (sum < target) k++;
                else if (sum > target) l--;
                else {
                    res.push([a[i], a[j], a[k], a[l]]);
                    k++;
                    l--;
                    while (k < l && a[k] === a[k - 1]) k++;
                    while (k < l && a[l] === a[l + 1]) l--;
                }
            }
        }
    }
    return res;
}

function main() {
    const a = [2, 2, 2, 2, 2], b = [1, 0, -1, 0, -2, 2];
    console.log('Brute  : ' + show(fourSumBrute(a, 8)));
    console.log('Hash   : ' + show(fourSumHash(a, 8)));
    console.log('Optimal: ' + show(fourSum(a, 8)));
    console.log('Example 2: ' + show(fourSum(b, 0)));
}

module.exports = { fourSumBrute, fourSumHash, fourSum };
if (require.main === module) main();
