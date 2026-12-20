'use strict';
// #127 Largest Subarray with Sum 0
// Full walkthrough: src/main/java/a2z/m04_hashing/P127_LargestSubarraySum0.java

// APPROACH 1 — BRUTE: every start with a running sum. Time O(n^2), Space O(1).
function largestBrute(arr) {
    let best = 0;
    for (let i = 0; i < arr.length; i++) {
        let sum = 0;
        for (let j = i; j < arr.length; j++) if ((sum += arr[j]) === 0) best = Math.max(best, j - i + 1);
    }
    return best;
}

// APPROACH 2 — OPTIMAL: prefix sums + Map of first occurrence. If the same prefix sum S is
// seen at i and again at j, then sum(i+1..j) = S - S = 0, a zero-sum subarray of length j - i.
// Example [1,-1,3,2,-5]: prefixes 1,0,3,5,0 ; 0 at i=1 and j=4 -> [3,2,-5], length 3.
// Seed {0: -1} for subarrays starting at index 0. Time O(n), Space O(n).
function largestZeroSum(arr) {
    const firstIdx = new Map([[0, -1]]);
    let sum = 0, best = 0;
    arr.forEach((x, j) => {
        sum += x;
        if (firstIdx.has(sum)) best = Math.max(best, j - firstIdx.get(sum));
        else firstIdx.set(sum, j);
    });
    return best;
}

function main() {
    const a = [1, -1, 3, 2, -2, -3, 3];
    console.log('Brute : ' + largestBrute(a));
    console.log('Prefix: ' + largestZeroSum(a));
}

module.exports = { largestBrute, largestZeroSum };
if (require.main === module) main();
