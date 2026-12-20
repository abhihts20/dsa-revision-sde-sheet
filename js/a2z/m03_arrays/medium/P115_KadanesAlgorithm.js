'use strict';
// #115 Kadane's Algorithm (Maximum Subarray Sum)
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P115_KadanesAlgorithm.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: every subarray (i, j), summed from scratch. Time O(n^3), Space O(1).
function maxSubarrayBrute(nums) {
    let best = -Infinity;
    for (let i = 0; i < nums.length; i++) {
        for (let j = i; j < nums.length; j++) {
            let sum = 0;
            for (let k = i; k <= j; k++) sum += nums[k];
            best = Math.max(best, sum);
        }
    }
    return best;
}

// APPROACH 2 — BETTER: sum(i..j) = sum(i..j-1) + nums[j], so for a fixed start keep a running
// sum while j moves right. Time O(n^2), Space O(1).
function maxSubarrayBetter(nums) {
    let best = -Infinity;
    for (let i = 0; i < nums.length; i++) {
        let sum = 0;
        for (let j = i; j < nums.length; j++) best = Math.max(best, (sum += nums[j]));
    }
    return best;
}

// APPROACH 3 — OPTIMAL: Kadane's Algorithm
// Intuition: sum = best sum of a subarray ENDING here. A negative running sum can only drag
// any future subarray down, so when it goes negative, drop it and start fresh.
// Record the best BEFORE resetting so an all-negative array returns its largest element.
// (DP view: dp[i] = max(nums[i], dp[i-1] + nums[i]), kept in one variable.)
// Example [-2,1,-3,4,-1,2,1,-5,4]: sums -2(reset) 1 -2(reset) 4 3 5 6 1 5 -> best 6.
// Time O(n), Space O(1).
function maxSubarray(nums) {
    let sum = 0, best = -Infinity;
    for (const x of nums) {
        sum += x;
        best = Math.max(best, sum);
        if (sum < 0) sum = 0;                         // a negative prefix only hurts
    }
    return best;
}

// Variant — also return the subarray: remember where the current run started (reset point)
// and copy the boundaries whenever a new best is found. Time O(n), Space O(1).
function maxSubarrayWithRange(nums) {
    let sum = 0, best = -Infinity, start = 0, ansStart = -1, ansEnd = -1;
    for (let i = 0; i < nums.length; i++) {
        if (sum === 0) start = i;                     // a fresh subarray begins at i
        sum += nums[i];
        if (sum > best) { best = sum; ansStart = start; ansEnd = i; }
        if (sum < 0) sum = 0;
    }
    return nums.slice(ansStart, ansEnd + 1);
}

function main() {
    const a = [-2, 1, -3, 4, -1, 2, 1, -5, 4];
    console.log('Brute  : ' + maxSubarrayBrute(a));
    console.log('Better : ' + maxSubarrayBetter(a));
    console.log('Kadane : ' + maxSubarray(a));
    console.log('Range  : ' + show(maxSubarrayWithRange(a)));
    console.log('All negative: ' + maxSubarray([-3, -1, -2]));
}

module.exports = { maxSubarrayBrute, maxSubarrayBetter, maxSubarray, maxSubarrayWithRange };
if (require.main === module) main();
