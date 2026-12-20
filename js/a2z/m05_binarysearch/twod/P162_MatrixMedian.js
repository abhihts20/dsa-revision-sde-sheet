'use strict';
// #162 Matrix Median: the median of an n x m matrix (rows and columns sorted; nm is odd).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/twod/P162_MatrixMedian.java

// APPROACH 1 — BRUTE: flatten, sort, take the middle. Time O(nm log nm), Space O(nm).
function medianBrute(mat) {
    const all = mat.flat().sort((a, b) => a - b);
    return all[Math.floor(all.length / 2)];
}

const upperBound = (row, x) => {
    let low = 0, high = row.length - 1, ans = row.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (row[mid] > x) { ans = mid; high = mid - 1; }
        else low = mid + 1;
    }
    return ans;
};

// APPROACH 2 — OPTIMAL: binary search on the VALUE. For a candidate x, count how many values
// are <= x (a binary search per row). The median is the smallest x with count > nm/2, i.e. the
// first x where more than half the values are <= x. Every row is sorted, so each count is O(log m).
// Time O(n log m log(max - min)), Space O(1).
function median(mat) {
    const n = mat.length, m = mat[0].length;
    let low = Math.min(...mat.map(r => r[0])), high = Math.max(...mat.map(r => r[m - 1]));
    const need = Math.floor((n * m) / 2);             // elements strictly before the median
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        const cnt = mat.reduce((s, row) => s + upperBound(row, mid), 0);   // #elements <= mid
        if (cnt <= need) low = mid + 1;               // too few -> median is bigger
        else high = mid - 1;
    }
    return low;
}

function main() {
    const mat = [[1, 3, 5], [2, 6, 9], [3, 6, 9]];
    console.log('Sort  : ' + medianBrute(mat));
    console.log('Binary: ' + median(mat));
}

module.exports = { medianBrute, median };
if (require.main === module) main();
