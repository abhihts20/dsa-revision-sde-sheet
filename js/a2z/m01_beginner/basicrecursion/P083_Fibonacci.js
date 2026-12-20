'use strict';
// #83 Fibonacci Number: F(0) = 0, F(1) = 1, F(n) = F(n-1) + F(n-2).
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P083_Fibonacci.java
// F(90) = 2880067194370816120 exceeds 2^53, so the iterative and matrix versions use BigInt.

// APPROACH 1 — BRUTE: plain recursion. Each call spawns two more: Time O(2^n), Space O(n).
const fibRecursive = n => (n <= 1 ? n : fibRecursive(n - 1) + fibRecursive(n - 2));

// APPROACH 2 — BETTER: memoization (top-down DP); each F(k) is computed once.
// Time O(n), Space O(n).
function fibMemo(n, memo = new Map()) {
    if (n <= 1) return n;
    if (memo.has(n)) return memo.get(n);
    const v = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    memo.set(n, v);
    return v;
}

// APPROACH 3 — OPTIMAL (typical constraints): two rolling variables. Time O(n), Space O(1).
function fibIterative(n) {
    if (n <= 1) return BigInt(n);
    let prev2 = 0n, prev1 = 1n;                       // F(0), F(1)
    for (let i = 2; i <= n; i++) [prev2, prev1] = [prev1, prev1 + prev2];
    return prev1;
}

// APPROACH 4 — OPTIMAL for huge n: [[1,1],[1,0]]^n = [[F(n+1),F(n)],[F(n),F(n-1)]], computed
// with fast exponentiation (square the base, multiply it in when the bit is set).
// Time O(log n), Space O(1).
function fibMatrix(n) {
    const mul = (a, b) => [
        [a[0][0] * b[0][0] + a[0][1] * b[1][0], a[0][0] * b[0][1] + a[0][1] * b[1][1]],
        [a[1][0] * b[0][0] + a[1][1] * b[1][0], a[1][0] * b[0][1] + a[1][1] * b[1][1]],
    ];
    let result = [[1n, 0n], [0n, 1n]], base = [[1n, 1n], [1n, 0n]];
    while (n > 0) {
        if (n & 1) result = mul(result, base);        // current bit set -> include base
        base = mul(base, base);                       // square for the next bit
        n >>= 1;
    }
    return result[0][1];                              // F(n)
}

function main() {
    const n = 7;
    console.log('Recursive: ' + fibRecursive(n));
    console.log('Memo     : ' + fibMemo(n));
    console.log('Iterative: ' + fibIterative(n));
    console.log('Matrix   : ' + fibMatrix(n));
    console.log('F(90)    : ' + fibIterative(90) + ' = ' + fibMatrix(90));
}

module.exports = { fibRecursive, fibMemo, fibIterative, fibMatrix };
if (require.main === module) main();
