'use strict';
// #161 Find Peak Element II: a cell strictly greater than its 4 neighbours (outside = -1).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/twod/P161_FindPeakElementII.java
const { show } = require('../../../lib/show');

const get = (mat, i, j) => (i < 0 || j < 0 || i >= mat.length || j >= mat[0].length ? -1 : mat[i][j]);

// APPROACH 1 — BRUTE: check every cell against its 4 neighbours. Time O(n*m).
function peakBrute(mat) {
    for (let i = 0; i < mat.length; i++)
        for (let j = 0; j < mat[0].length; j++) {
            const v = mat[i][j];
            if (v > get(mat, i - 1, j) && v > get(mat, i + 1, j) && v > get(mat, i, j - 1) && v > get(mat, i, j + 1)) return [i, j];
        }
    return [-1, -1];
}

// APPROACH 2 — Global maximum is always a peak: it beats every neighbour by definition.
// Time O(n*m), Space O(1).
function peakGlobalMax(mat) {
    let bi = 0, bj = 0;
    for (let i = 0; i < mat.length; i++)
        for (let j = 0; j < mat[0].length; j++) if (mat[i][j] > mat[bi][bj]) { bi = i; bj = j; }
    return [bi, bj];
}

// APPROACH 3 — OPTIMAL: binary search on COLUMNS. Take the max of the middle column (at row
// `row`). If its left neighbour is bigger, a peak exists on the left half; if its right
// neighbour is bigger, one exists on the right; otherwise it is a peak. Time O(n log m).
function peak(mat) {
    const n = mat.length, m = mat[0].length;
    let low = 0, high = m - 1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        let row = 0;
        for (let i = 1; i < n; i++) if (mat[i][mid] > mat[row][mid]) row = i;   // column max
        const left = get(mat, row, mid - 1), right = get(mat, row, mid + 1), v = mat[row][mid];
        if (v > left && v > right) return [row, mid];
        if (left > v) high = mid - 1;
        else low = mid + 1;
    }
    return [-1, -1];
}

function main() {
    const mat = [[1, 4], [3, 2]];
    console.log('Brute     : ' + show(peakBrute(mat)));
    console.log('Global max: ' + show(peakGlobalMax(mat)));
    console.log('Binary    : ' + show(peak(mat)));
    console.log('Binary #2 : ' + show(peak([[10, 20, 15], [21, 30, 14], [7, 16, 32]])));
}

module.exports = { peakBrute, peakGlobalMax, peak };
if (require.main === module) main();
