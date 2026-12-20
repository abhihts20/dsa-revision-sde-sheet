'use strict';
// #100 Union of two sorted arrays (sorted, distinct values)
// Full walkthrough: src/main/java/a2z/m03_arrays/logicbuilding/P100_UnionOfSortedArrays.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: a Set for distinctness, then sort. Time O((n+m) log(n+m)), Space O(n+m).
const unionSet = (a, b) => [...new Set([...a, ...b])].sort((x, y) => x - y);

// APPROACH 2 — OPTIMAL: merge with two pointers (like merge sort), appending a value only if
// it differs from the last one added. Time O(n + m), Space O(1) extra.
function union(a, b) {
    const res = [];
    const add = x => { if (res.length === 0 || res[res.length - 1] !== x) res.push(x); };
    let i = 0, j = 0;
    while (i < a.length && j < b.length) add(a[i] <= b[j] ? a[i++] : b[j++]);   // smaller head
    while (i < a.length) add(a[i++]);
    while (j < b.length) add(b[j++]);
    return res;
}

function main() {
    const a = [1, 3, 5], b = [2, 3, 6];
    console.log('TreeSet : ' + show(unionSet(a, b)));
    console.log('Merge   : ' + show(union(a, b)));
    console.log('Dupes   : ' + show(union([1, 1, 2, 3], [2, 2, 4])));
}

module.exports = { unionSet, union };
if (require.main === module) main();
