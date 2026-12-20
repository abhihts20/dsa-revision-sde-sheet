'use strict';
// #108 Pascal's Triangle III: the first n rows.
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P108_PascalsTriangleIII.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: every cell with its own nCr. Time O(n^3), Space O(1) extra.
function generateBrute(n) {
    const res = [];
    for (let r = 0; r < n; r++) {
        const row = [];
        for (let c = 0; c <= r; c++) {
            let v = 1;
            for (let i = 0; i < c; i++) v = (v * (r - i)) / (i + 1);   // C(r, c) from scratch
            row.push(v);
        }
        res.push(row);
    }
    return res;
}

// APPROACH 2 — OPTIMAL #1: DP, each inner cell = the two cells above it. Time O(n^2).
function generateDp(n) {
    const res = [];
    for (let r = 0; r < n; r++) {
        const row = [];
        for (let c = 0; c <= r; c++) row.push(c === 0 || c === r ? 1 : res[r - 1][c - 1] + res[r - 1][c]);
        res.push(row);
    }
    return res;
}

// APPROACH 3 — OPTIMAL #2 (Striver): each row with the ratio C(r,k) = C(r,k-1)*(r-k+1)/k.
// Time O(n^2), Space O(1) extra.
function generate(n) {
    const res = [];
    for (let r = 0; r < n; r++) {
        const row = [1];
        let v = 1;
        for (let k = 1; k <= r; k++) row.push((v = (v * (r - k + 1)) / k));
        res.push(row);
    }
    return res;
}

function main() {
    console.log('Brute : ' + show(generateBrute(5)));
    console.log('DP    : ' + show(generateDp(5)));
    console.log('Ratio : ' + show(generate(5)));
}

module.exports = { generateBrute, generateDp, generate };
if (require.main === module) main();
