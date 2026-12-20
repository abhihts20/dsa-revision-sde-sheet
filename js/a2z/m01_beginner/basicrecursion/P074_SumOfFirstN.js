'use strict';
// #74 Sum of First N Numbers (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P074_SumOfFirstN.java

// APPROACH 1 — Parameterised recursion: carry the running sum down the calls.
// sumParam(i, sum): add i now, recurse on i-1; at i = 0 the answer is already in sum.
// Time O(N), Space O(N) stack.
const sumParam = (i, sum) => (i === 0 ? sum : sumParam(i - 1, sum + i));

// APPROACH 2 — Functional recursion: f(n) = n + f(n-1), f(0) = 0; the answer is built on
// the way back UP. Example f(3) = 3 + f(2) = 3 + (2 + (1 + 0)) = 6. Time O(N), Space O(N).
const sumFunctional = n => (n === 0 ? 0 : n + sumFunctional(n - 1));

// APPROACH 3 — OPTIMAL: Gauss, 1 + ... + n = n(n+1)/2 (pair the first and last terms:
// each pair sums to n+1, and there are n/2 pairs). Time O(1), Space O(1).
const sumFormula = n => (n * (n + 1)) / 2;

function main() {
    console.log('Parameterised: ' + sumParam(6, 0));
    console.log('Functional   : ' + sumFunctional(6));
    console.log('Formula      : ' + sumFormula(6));
}

module.exports = { sumParam, sumFunctional, sumFormula };
if (require.main === module) main();
