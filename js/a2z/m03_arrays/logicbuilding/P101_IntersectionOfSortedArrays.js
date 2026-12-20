'use strict';
// #101 Intersection of two sorted arrays (with multiplicity: [1,2,2] ∩ [2,2,5] = [2,2])
// Full walkthrough: src/main/java/a2z/m03_arrays/logicbuilding/P101_IntersectionOfSortedArrays.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: for each a[i], take the first unused equal b[j]. Time O(n*m), Space O(m).
function intersectionBrute(a, b) {
    const res = [], used = new Array(b.length).fill(false);
    for (const x of a) {
        for (let j = 0; j < b.length; j++) {
            if (b[j] === x && !used[j]) { res.push(x); used[j] = true; break; }
            if (b[j] > x) break;                      // sorted: no partner further right
        }
    }
    return res;
}

// APPROACH 2 — OPTIMAL: two pointers. The smaller head can never match anything later in
// the other array, so advance it; equal heads are a match, consume one copy from each.
// Time O(n + m), Space O(1) extra.
function intersection(a, b) {
    const res = [];
    let i = 0, j = 0;
    while (i < a.length && j < b.length) {
        if (a[i] < b[j]) i++;
        else if (a[i] > b[j]) j++;
        else { res.push(a[i]); i++; j++; }
    }
    return res;
}

function main() {
    const a = [1, 2, 2, 4, 5], b = [2, 2, 5, 7];
    console.log('Brute       : ' + show(intersectionBrute(a, b)));
    console.log('Two pointers: ' + show(intersection(a, b)));
}

module.exports = { intersectionBrute, intersection };
if (require.main === module) main();
