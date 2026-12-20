'use strict';
// #160 Search in 2D matrix II: rows AND columns are sorted (but rows don't chain).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/twod/P160_SearchIn2DMatrixII.java

// APPROACH 1 — BRUTE: scan every cell. Time O(n*m).
const searchBrute = (mat, t) => mat.some(row => row.includes(t));

// APPROACH 2 — BETTER: binary search each row. Time O(n log m), Space O(1).
function searchEachRow(mat, t) {
    for (const row of mat) {
        let lo = 0, hi = row.length - 1;
        while (lo <= hi) {
            const mid = lo + ((hi - lo) >> 1);
            if (row[mid] === t) return true;
            if (row[mid] < t) lo = mid + 1; else hi = mid - 1;
        }
    }
    return false;
}

// APPROACH 3 — OPTIMAL: staircase from the top-right corner. If the value is bigger than t, the
// whole column below it is bigger too: drop the column (c--). If smaller, the whole row to its
// left is smaller: drop the row (r++). Each step discards a row or column. Time O(n + m).
function search(mat, t) {
    if (mat.length === 0) return false;
    let r = 0, c = mat[0].length - 1;
    while (r < mat.length && c >= 0) {
        const v = mat[r][c];
        if (v === t) return true;
        if (v > t) c--;
        else r++;
    }
    return false;
}

function main() {
    const mat = [[1, 4, 7], [2, 5, 8], [3, 6, 9]];
    console.log('Brute    : ' + searchBrute(mat, 10));
    console.log('Each row : ' + searchEachRow(mat, 5));
    console.log('Staircase: ' + search(mat, 5) + ' ' + search(mat, 10));
}

module.exports = { searchBrute, searchEachRow, search };
if (require.main === module) main();
