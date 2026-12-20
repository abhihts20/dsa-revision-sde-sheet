'use strict';
// #105 Print the matrix in spiral manner
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P105_SpiralMatrix.java
const { show } = require('../../../lib/show');

// APPROACH 1 — SIMULATION: walk right/down/left/up and turn clockwise whenever the next cell
// is outside or already visited. Time O(m*n), Space O(m*n) for the visited grid.
function spiralSimulation(mat) {
    const res = [];
    if (mat.length === 0) return res;
    const m = mat.length, n = mat[0].length;
    const seen = Array.from({ length: m }, () => new Array(n).fill(false));
    const dr = [0, 1, 0, -1], dc = [1, 0, -1, 0];    // right, down, left, up
    let r = 0, c = 0, d = 0;
    for (let k = 0; k < m * n; k++) {
        res.push(mat[r][c]);
        seen[r][c] = true;
        let nr = r + dr[d], nc = c + dc[d];
        if (nr < 0 || nr >= m || nc < 0 || nc >= n || seen[nr][nc]) {
            d = (d + 1) % 4;                          // blocked -> turn clockwise
            nr = r + dr[d];
            nc = c + dc[d];
        }
        r = nr;
        c = nc;
    }
    return res;
}

// APPROACH 2 — OPTIMAL: four shrinking boundaries (top, bottom, left, right, inclusive).
// Walk the top row, right column, bottom row, left column, shrinking each boundary after
// use. The two inner checks stop a single remaining row/column from being walked twice.
// Time O(m*n), Space O(1) extra.
function spiral(mat) {
    const res = [];
    if (mat.length === 0) return res;
    let top = 0, bottom = mat.length - 1, left = 0, right = mat[0].length - 1;
    while (top <= bottom && left <= right) {
        for (let j = left; j <= right; j++) res.push(mat[top][j]);       // → top row
        top++;
        for (let i = top; i <= bottom; i++) res.push(mat[i][right]);     // ↓ right column
        right--;
        if (top <= bottom) {
            for (let j = right; j >= left; j--) res.push(mat[bottom][j]); // ← bottom row
            bottom--;
        }
        if (left <= right) {
            for (let i = bottom; i >= top; i--) res.push(mat[i][left]);   // ↑ left column
            left++;
        }
    }
    return res;
}

function main() {
    const m1 = [[1, 2], [3, 4], [5, 6]], m2 = [[1, 2, 3, 4], [5, 6, 7, 8], [9, 10, 11, 12]], m3 = [[1, 2, 3]];
    console.log('Simulation: ' + show(spiralSimulation(m1)));
    console.log('Boundaries: ' + show(spiral(m1)));
    console.log('3x4       : ' + show(spiral(m2)));
    console.log('Single row: ' + show(spiral(m3)));
}

module.exports = { spiralSimulation, spiral };
if (require.main === module) main();
