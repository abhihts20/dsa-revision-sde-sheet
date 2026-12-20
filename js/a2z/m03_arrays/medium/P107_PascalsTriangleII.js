'use strict';
// #107 Pascal's Triangle II: the whole r-th row (1-based).
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P107_PascalsTriangleII.java
const { show } = require('../../../lib/show');

function nCr(n, k) {
    let res = 1;
    for (let i = 0; i < k; i++) res = (res * (n - i)) / (i + 1);
    return res;
}

// APPROACH 1 — BRUTE: an independent nCr for every column. Time O(r^2), Space O(1) extra.
const rowBrute = r => Array.from({ length: r }, (_, c) => nCr(r - 1, c));

// APPROACH 2 — BETTER: in-place DP on one array. Going right-to-left, row[j] += row[j-1]
// turns row i-1 into row i because row[j-1] still holds the OLD value when it is read.
// Time O(r^2), Space O(r).
function rowDp(r) {
    const row = new Array(r).fill(0);
    row[0] = 1;
    for (let i = 1; i < r; i++) for (let j = i; j >= 1; j--) row[j] += row[j - 1];
    return row;
}

// APPROACH 3 — OPTIMAL: each entry from the previous one in O(1):
// C(n, k) / C(n, k-1) = (n - k + 1) / k, so C(n, k) = C(n, k-1) * (n - k + 1) / k.
// Example row 5 (n = 4): 1 -> 1*4/1 = 4 -> 4*3/2 = 6 -> 6*2/3 = 4 -> 4*1/4 = 1. Time O(r).
function row(r) {
    const n = r - 1, res = [1];
    let val = 1;
    for (let k = 1; k <= n; k++) {
        val = (val * (n - k + 1)) / k;
        res.push(val);
    }
    return res;
}

function main() {
    console.log('nCr each : ' + show(rowBrute(5)));
    console.log('Row DP   : ' + show(rowDp(5)));
    console.log('Ratio    : ' + show(row(5)));
}

module.exports = { rowBrute, rowDp, row };
if (require.main === module) main();
