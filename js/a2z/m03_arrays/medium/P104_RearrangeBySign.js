'use strict';
// #104 Rearrange array elements by sign: equal counts -> +,-,+,-,... keeping relative order.
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P104_RearrangeBySign.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: split by sign, then interleave (pos[i] at 2i, neg[i] at 2i+1).
// Time O(2n), Space O(n).
function rearrangeTwoLists(nums) {
    const pos = nums.filter(x => x > 0), neg = nums.filter(x => x <= 0);
    const res = new Array(nums.length);
    for (let i = 0; i < nums.length / 2; i++) {
        res[2 * i] = pos[i];
        res[2 * i + 1] = neg[i];
    }
    return res;
}

// APPROACH 2 — OPTIMAL: one pass with two write indices: positives go to even slots
// (0, 2, 4, ...), negatives to odd slots (1, 3, 5, ...). Time O(n), Space O(n) output.
function rearrange(nums) {
    const res = new Array(nums.length);
    let posIdx = 0, negIdx = 1;
    for (const x of nums) {
        if (x > 0) { res[posIdx] = x; posIdx += 2; }
        else { res[negIdx] = x; negIdx += 2; }
    }
    return res;
}

// Variant — unequal counts: alternate while both lists have elements, then append the rest.
function rearrangeUnequal(nums) {
    const pos = nums.filter(x => x > 0), neg = nums.filter(x => x <= 0);
    const res = [];
    let i = 0, j = 0;
    while (i < pos.length && j < neg.length) res.push(pos[i++], neg[j++]);
    return res.concat(pos.slice(i), neg.slice(j));
}

function main() {
    const a = [3, -2, 1, -5, -4, 6];
    console.log('Two lists : ' + show(rearrangeTwoLists(a)));
    console.log('One pass  : ' + show(rearrange(a)));
    console.log('Unequal   : ' + show(rearrangeUnequal([1, 2, -4, -5, 3, 4])));
}

module.exports = { rearrangeTwoLists, rearrange, rearrangeUnequal };
if (require.main === module) main();
