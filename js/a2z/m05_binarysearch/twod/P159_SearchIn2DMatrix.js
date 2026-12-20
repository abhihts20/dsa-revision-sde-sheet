'use strict';
// #159 Search in a 2D Matrix: rows are sorted, and each row starts after the previous row ends.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/twod/P159_SearchIn2DMatrix.java

// APPROACH 1 — BRUTE: scan every cell. Time O(n*m).
const searchBrute = (mat, t) => mat.some(row => row.includes(t));

// APPROACH 2 — BETTER: only one row can contain t; find it, then binary search inside.
// Time O(n + log m), Space O(1).
function searchRowThenBinary(mat, t) {
    for (const row of mat) {
        if (row[0] <= t && t <= row[row.length - 1]) {
            let lo = 0, hi = row.length - 1;
            while (lo <= hi) {
                const mid = lo + ((hi - lo) >> 1);
                if (row[mid] === t) return true;
                if (row[mid] < t) lo = mid + 1; else hi = mid - 1;
            }
            return false;
        }
    }
    return false;
}

// APPROACH 3 — OPTIMAL: treat the matrix as one sorted array of n*m values. Virtual index
// mid -> (row = floor(mid / m), col = mid % m). Time O(log(n*m)), Space O(1).
function search(mat, t) {
    const n = mat.length;
    if (n === 0) return false;
    const m = mat[0].length;
    let low = 0, high = n * m - 1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        const val = mat[Math.floor(mid / m)][mid % m];
        if (val === t) return true;
        if (val < t) low = mid + 1;
        else high = mid - 1;
    }
    return false;
}

function main() {
    const mat = [[1, 3, 5], [7, 9, 11]];
    console.log('Brute  : ' + searchBrute(mat, 9));
    console.log('Row+BS : ' + searchRowThenBinary(mat, 9));
    console.log('Virtual: ' + search(mat, 9) + ' ' + search(mat, 6));
}

module.exports = { searchBrute, searchRowThenBinary, search };
if (require.main === module) main();
