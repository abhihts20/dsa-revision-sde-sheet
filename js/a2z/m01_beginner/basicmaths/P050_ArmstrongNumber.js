'use strict';
// #50 Check if the Number is Armstrong (sum of digit^k equals n, k = digit count)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicmaths/P050_ArmstrongNumber.java

// APPROACH 1 — BRUTE: string digits + Math.pow. Time O(d), Space O(d).
function isArmstrongString(n) {
    const s = String(n), k = s.length;
    return [...s].reduce((sum, c) => sum + Number(c) ** k, 0) === n;
}

// APPROACH 2 — OPTIMAL: two digit loops with integer power. Time O(d^2), Space O(1).
// Example 153: 1^3 + 5^3 + 3^3 = 1 + 125 + 27 = 153.
function isArmstrongMath(n) {
    let k = n === 0 ? 1 : 0;
    for (let t = n; t > 0; t = Math.trunc(t / 10)) k++;    // pass 1: count digits
    let sum = 0;
    for (let t = n; t > 0; t = Math.trunc(t / 10)) {       // pass 2: add digit^k
        let p = 1;
        for (let i = 0; i < k; i++) p *= t % 10;
        sum += p;
    }
    return sum === n;
}

function main() {
    for (const n of [370, 153, 9474, 123, 0]) {
        console.log(n + ' -> string=' + isArmstrongString(n) + ' math=' + isArmstrongMath(n));
    }
}

module.exports = { isArmstrongString, isArmstrongMath };
if (require.main === module) main();
