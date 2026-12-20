'use strict';
// #109 Rotate matrix by 90 degrees (clockwise, n x n)
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P109_RotateMatrix90.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: copy into a new matrix. Row i becomes column n-1-i:
// res[j][n-1-i] = mat[i][j]. Example: mat[0][0] (top-left) lands at res[0][n-1] (top-right).
// Time O(n^2), Space O(n^2).
function rotateBrute(mat) {
    const n = mat.length;
    const res = Array.from({ length: n }, () => new Array(n));
    for (let i = 0; i < n; i++) for (let j = 0; j < n; j++) res[j][n - 1 - i] = mat[i][j];
    for (let i = 0; i < n; i++) mat[i] = res[i];
}

// APPROACH 2 — OPTIMAL #1: transpose (swap across the main diagonal), then reverse each row.
// Transpose sends (i, j) -> (j, i); reversing the row sends (j, i) -> (j, n-1-i), which is
// exactly the clockwise rotation above. Time O(n^2), Space O(1).
function rotate(mat) {
    const n = mat.length;
    for (let i = 0; i < n; i++)
        for (let j = i + 1; j < n; j++) [mat[i][j], mat[j][i]] = [mat[j][i], mat[i][j]];
    for (const row of mat) row.reverse();
}

// APPROACH 3 — OPTIMAL #2: rotate 4 cells at a time, ring by ring (left -> top -> right ->
// bottom -> left). Time O(n^2), Space O(1).
function rotateLayers(mat) {
    const n = mat.length;
    for (let layer = 0; layer < Math.floor(n / 2); layer++) {
        const first = layer, last = n - 1 - layer;
        for (let i = first; i < last; i++) {
            const off = i - first;
            const top = mat[first][i];                                // save top
            mat[first][i] = mat[last - off][first];                   // left   -> top
            mat[last - off][first] = mat[last][last - off];           // bottom -> left
            mat[last][last - off] = mat[i][last];                     // right  -> bottom
            mat[i][last] = top;                                       // top    -> right
        }
    }
}

function main() {
    const mk = () => [[1, 2, 3], [4, 5, 6], [7, 8, 9]];
    const a = mk(), b = mk(), c = mk();
    rotateBrute(a);
    rotate(b);
    rotateLayers(c);
    console.log('Brute     : ' + show(a));
    console.log('Transpose : ' + show(b));
    console.log('Layers    : ' + show(c));
}

module.exports = { rotateBrute, rotate, rotateLayers };
if (require.main === module) main();
