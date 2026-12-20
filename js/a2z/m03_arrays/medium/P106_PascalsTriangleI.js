'use strict';
// #106 Pascal's Triangle I: the value at row r, column c (both 1-based).
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P106_PascalsTriangleI.java
// Key fact: the value at (r, c) is C(r-1, c-1) = (r-1)! / ((c-1)! (r-c)!).

// APPROACH 1 — BRUTE: build rows until row r; each inner value is the sum of the two
// above it. Time O(r^2), Space O(r).
function valueByBuilding(r, c) {
    let row = [1];
    for (let i = 2; i <= r; i++) {
        const next = new Array(i).fill(1);           // edges are always 1
        for (let j = 1; j < i - 1; j++) next[j] = row[j - 1] + row[j];
        row = next;
    }
    return row[c - 1];
}

// APPROACH 2 — Factorial formula (shows why approach 3 exists: factorials overflow fast).
function valueByFactorial(r, c) {
    const fact = x => { let f = 1; for (let i = 2; i <= x; i++) f *= i; return f; };
    const n = r - 1, k = c - 1;
    return fact(n) / (fact(k) * fact(n - k));
}

// APPROACH 3 — OPTIMAL: multiplicative nCr.
// C(n, k) = [n * (n-1) * ... * (n-k+1)] / [1 * 2 * ... * k]. Multiply one numerator term and
// divide one denominator term per step; after step i the value is exactly C(n, i+1), an
// integer, so every division is exact. Use k = min(k, n-k) (C(n,k) = C(n,n-k)).
// Example C(4,2): 1*4/1 = 4 -> 4*3/2 = 6. Time O(min(k, n-k)), Space O(1).
function nCr(n, k) {
    k = Math.min(k, n - k);
    let res = 1;
    for (let i = 0; i < k; i++) res = (res * (n - i)) / (i + 1);
    return res;
}

const value = (r, c) => nCr(r - 1, c - 1);           // 1-based (r, c) -> C(n, k)

function main() {
    console.log('Build    : ' + valueByBuilding(5, 3));
    console.log('Factorial: ' + valueByFactorial(5, 3));
    console.log('nCr      : ' + value(5, 3));
    console.log('Big      : ' + value(31, 16));
}

module.exports = { valueByBuilding, valueByFactorial, nCr, value };
if (require.main === module) main();
