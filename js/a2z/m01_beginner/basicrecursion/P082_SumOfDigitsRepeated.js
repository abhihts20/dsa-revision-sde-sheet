'use strict';
// #82 Sum of Digits in a Given Number, repeated until one digit remains (digital root)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P082_SumOfDigitsRepeated.java

function digitSum(num) {
    let sum = 0;
    for (let t = num; t > 0; t = Math.trunc(t / 10)) sum += t % 10;
    return sum;
}

// APPROACH 1 — Recursion: one round of digit summing, then repeat on the smaller number.
// Example 9875 -> 29 -> 11 -> 2. Time O(log n), Space O(rounds) stack.
const digitalRootRecursive = num => (num < 10 ? num : digitalRootRecursive(digitSum(num)));

// APPROACH 2 — Iterative loop (same idea, no stack). Time O(log n), Space O(1).
function digitalRootIterative(num) {
    while (num >= 10) num = digitSum(num);
    return num;
}

// APPROACH 3 — OPTIMAL: digital root = 1 + (num - 1) % 9 for num > 0.
// Why: 10 ≡ 1 (mod 9), so a number and its digit sum leave the same remainder mod 9;
// the "1 + (num-1)" shift maps multiples of 9 to 9 instead of 0.
// Example 9875: 9874 % 9 = 1 -> 1 + 1 = 2. Time O(1).
const digitalRootMath = num => (num === 0 ? 0 : 1 + ((num - 1) % 9));

function main() {
    console.log('Recursive: ' + digitalRootRecursive(9875));
    console.log('Iterative: ' + digitalRootIterative(9875));
    console.log('Formula  : ' + digitalRootMath(9875));
}

module.exports = { digitalRootRecursive, digitalRootIterative, digitalRootMath };
if (require.main === module) main();
