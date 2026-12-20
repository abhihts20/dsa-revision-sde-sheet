'use strict';
// #94 Maximum Consecutive Ones
// Full walkthrough: src/main/java/a2z/m03_arrays/fundamentals/P094_MaxConsecutiveOnes.java

// APPROACH 1 — BRUTE: from every start, count how far the 1s go. Time O(n^2), Space O(1).
function maxOnesBrute(nums) {
    let best = 0;
    for (let i = 0; i < nums.length; i++) {
        let len = 0;
        for (let j = i; j < nums.length && nums[j] === 1; j++) len++;
        best = Math.max(best, len);
    }
    return best;
}

// APPROACH 2 — OPTIMAL: one running counter; a 0 resets the streak. Time O(n), Space O(1).
function maxOnes(nums) {
    let count = 0, best = 0;
    for (const x of nums) {
        count = x === 1 ? count + 1 : 0;
        best = Math.max(best, count);
    }
    return best;
}

function main() {
    const a = [1, 0, 1, 1, 1, 0, 1];
    console.log('Brute  : ' + maxOnesBrute(a));
    console.log('Optimal: ' + maxOnes(a));
}

module.exports = { maxOnesBrute, maxOnes };
if (require.main === module) main();
