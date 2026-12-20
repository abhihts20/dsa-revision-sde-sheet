'use strict';
// #116 Next Permutation (lexicographically next arrangement, in place; wrap to the smallest)
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P116_NextPermutation.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: generate all distinct permutations in sorted order, find the current
// one, take the next (wrapping around). Time O(n! * n), Space O(n! * n).
function nextPermutationBrute(nums) {
    const sorted = [...nums].sort((a, b) => a - b), all = [];
    const used = new Array(sorted.length).fill(false), cur = [];
    (function permute() {
        if (cur.length === sorted.length) { all.push([...cur]); return; }
        for (let i = 0; i < sorted.length; i++) {
            if (used[i] || (i > 0 && sorted[i] === sorted[i - 1] && !used[i - 1])) continue;   // skip duplicate branches
            used[i] = true; cur.push(sorted[i]);
            permute();
            used[i] = false; cur.pop();
        }
    })();
    const key = nums.join(',');
    const i = all.findIndex(p => p.join(',') === key);
    const next = all[(i + 1) % all.length];
    next.forEach((v, k) => { nums[k] = v; });
}

// APPROACH 2 — OPTIMAL: the 3-step algorithm
//   1. Breakpoint: the rightmost i with nums[i] < nums[i+1]. Everything after i is
//      non-increasing, i.e. already the LARGEST arrangement of that suffix, so i must change.
//   2. Swap nums[i] with the smallest element in the suffix that is still > nums[i]
//      (scanning from the right, the first one > nums[i]).
//   3. Reverse the suffix to make it ascending (its smallest arrangement).
//   No breakpoint (fully descending) -> reverse everything (wrap to the first permutation).
// Example [2,1,5,4,3,0,0]: breakpoint i=1 (1 < 5); swap with 3 -> [2,3,5,4,1,0,0];
// reverse the suffix -> [2,3,0,0,1,4,5]. Time O(n), Space O(1).
function nextPermutation(nums) {
    const n = nums.length;
    let i = n - 2;
    while (i >= 0 && nums[i] >= nums[i + 1]) i--;     // step 1
    if (i >= 0) {
        let j = n - 1;
        while (nums[j] <= nums[i]) j--;               // step 2
        [nums[i], nums[j]] = [nums[j], nums[i]];
    }
    for (let l = i + 1, r = n - 1; l < r; l++, r--) [nums[l], nums[r]] = [nums[r], nums[l]];   // step 3
}

function main() {
    const a = [1, 3, 2], b = [1, 3, 2], c = [2, 1, 5, 4, 3, 0, 0], d = [3, 2, 1], e = [1, 5, 1];
    nextPermutationBrute(a);
    [b, c, d, e].forEach(nextPermutation);
    console.log('Brute   [1,3,2]         -> ' + show(a));
    console.log('Optimal [1,3,2]         -> ' + show(b));
    console.log('Optimal [2,1,5,4,3,0,0] -> ' + show(c));
    console.log('Optimal [3,2,1]         -> ' + show(d));
    console.log('Optimal [1,5,1]         -> ' + show(e));
}

module.exports = { nextPermutationBrute, nextPermutation };
if (require.main === module) main();
