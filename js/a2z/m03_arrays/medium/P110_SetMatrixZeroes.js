'use strict';
// #110 Set Matrix Zeroes: if a cell is 0, zero its whole row and column (in place).
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P110_SetMatrixZeroes.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: for each ORIGINAL zero, mark its row/column non-zeros with a sentinel
// (so they aren't mistaken for original zeros), then convert marks to 0.
// Time O(m*n*(m+n)), Space O(1). Assumes the sentinel never appears in the input.
function setZeroesBrute(mat) {
    const m = mat.length, n = mat[0].length, MARK = null;
    for (let i = 0; i < m; i++) {
        for (let j = 0; j < n; j++) {
            if (mat[i][j] === 0) {
                for (let c = 0; c < n; c++) if (mat[i][c] !== 0) mat[i][c] = MARK;
                for (let r = 0; r < m; r++) if (mat[r][j] !== 0) mat[r][j] = MARK;
            }
        }
    }
    for (const row of mat) for (let j = 0; j < n; j++) if (row[j] === MARK) row[j] = 0;
}

// APPROACH 2 — BETTER: row[] and col[] marker arrays, then one apply pass.
// Time O(2*m*n), Space O(m + n).
function setZeroesMarkers(mat) {
    const m = mat.length, n = mat[0].length;
    const row = new Array(m).fill(false), col = new Array(n).fill(false);
    for (let i = 0; i < m; i++) for (let j = 0; j < n; j++) if (mat[i][j] === 0) row[i] = col[j] = true;
    for (let i = 0; i < m; i++) for (let j = 0; j < n; j++) if (row[i] || col[j]) mat[i][j] = 0;
}

// APPROACH 3 — OPTIMAL: use row 0 and column 0 themselves as the marker arrays.
// mat[i][0] = 0 marks row i; mat[0][j] = 0 marks column j. Cell (0,0) can only hold one
// marker, so it marks row 0 and an extra variable col0 marks column 0. Apply the inner cells
// first, then row 0, then column 0 (in that order, so the markers aren't destroyed early).
// Time O(2*m*n), Space O(1).
function setZeroes(mat) {
    const m = mat.length, n = mat[0].length;
    let col0 = 1;
    for (let i = 0; i < m; i++) {
        for (let j = 0; j < n; j++) {
            if (mat[i][j] === 0) {
                mat[i][0] = 0;                        // mark row i
                if (j === 0) col0 = 0;                // mark column 0 via the extra variable
                else mat[0][j] = 0;                   // mark column j inside row 0
            }
        }
    }
    for (let i = 1; i < m; i++)
        for (let j = 1; j < n; j++) if (mat[i][0] === 0 || mat[0][j] === 0) mat[i][j] = 0;
    if (mat[0][0] === 0) for (let j = 0; j < n; j++) mat[0][j] = 0;
    if (col0 === 0) for (let i = 0; i < m; i++) mat[i][0] = 0;
}

function main() {
    const a = [[1, 2, 3], [4, 0, 6]], b = [[1, 2, 3], [4, 0, 6]], c = [[0, 1, 2, 0], [3, 4, 5, 2], [1, 3, 1, 5]];
    setZeroesBrute(a);
    setZeroesMarkers(b);
    setZeroes(c);
    console.log('Sentinel: ' + show(a));
    console.log('Markers : ' + show(b));
    console.log('O(1)    : ' + show(c));
}

module.exports = { setZeroesBrute, setZeroesMarkers, setZeroes };
if (require.main === module) main();
