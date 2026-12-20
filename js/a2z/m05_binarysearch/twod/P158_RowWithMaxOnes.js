'use strict';
// #158 Find row with maximum 1's in a binary matrix whose rows are sorted (0s then 1s).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/twod/P158_RowWithMaxOnes.java

// APPROACH 1 — BRUTE: count the 1s in every row. Time O(n*m). Strict > keeps the first row on ties.
function rowMaxOnesBrute(mat) {
    let best = 0, idx = -1;
    mat.forEach((row, i) => {
        const cnt = row.reduce((a, b) => a + b, 0);
        if (cnt > best) { best = cnt; idx = i; }
    });
    return idx;
}

// APPROACH 2 — BETTER: each row is sorted, so the count of 1s is m - (first index of a 1).
// Time O(n log m), Space O(1).
function lowerBoundOne(row) {
    let low = 0, high = row.length - 1, ans = row.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (row[mid] >= 1) { ans = mid; high = mid - 1; }
        else low = mid + 1;
    }
    return ans;
}

function rowMaxOnesBinary(mat) {
    let best = 0, idx = -1;
    mat.forEach((row, i) => {
        const ones = row.length - lowerBoundOne(row);
        if (ones > best) { best = ones; idx = i; }
    });
    return idx;
}

// APPROACH 3 — OPTIMAL: staircase walk from the top-right corner. Each row that shows a 1 at
// column c has at least c+1 ones, so move left; a 0 means the row can't beat the best: move down.
// Time O(n + m), Space O(1).
function rowMaxOnes(mat) {
    const n = mat.length;
    if (n === 0) return -1;
    let r = 0, c = mat[0].length - 1, ans = -1;
    while (r < n && c >= 0) {
        if (mat[r][c] === 1) { ans = r; c--; }
        else r++;
    }
    return ans;
}

function main() {
    const m = [[0, 0, 1], [0, 1, 1], [0, 0, 0]];
    console.log('Brute    : ' + rowMaxOnesBrute(m));
    console.log('Binary   : ' + rowMaxOnesBinary(m));
    console.log('Staircase: ' + rowMaxOnes(m) + ' ' + rowMaxOnes([[0, 0], [0, 0]]));
}

module.exports = { rowMaxOnesBrute, rowMaxOnesBinary, rowMaxOnes };
if (require.main === module) main();
