'use strict';
// #126 Longest subarray with sum K
// Full walkthrough: src/main/java/a2z/m04_hashing/P126_LongestSubarraySumK.java

// APPROACH 1 — BRUTE: every subarray, sum from scratch. Time O(n^3), Space O(1).
function longestBrute(nums, k) {
    let best = 0;
    for (let i = 0; i < nums.length; i++)
        for (let j = i; j < nums.length; j++) {
            let sum = 0;
            for (let x = i; x <= j; x++) sum += nums[x];
            if (sum === k) best = Math.max(best, j - i + 1);
        }
    return best;
}

// APPROACH 2 — BETTER: running sum per start. Time O(n^2), Space O(1).
function longestBetter(nums, k) {
    let best = 0;
    for (let i = 0; i < nums.length; i++) {
        let sum = 0;
        for (let j = i; j < nums.length; j++) if ((sum += nums[j]) === k) best = Math.max(best, j - i + 1);
    }
    return best;
}

// APPROACH 3 — OPTIMAL (any integers): prefix sum + Map of the FIRST index of each prefix.
// prefix[j] = nums[0] + ... + nums[j]; for i < j, sum(i+1..j) = prefix[j] - prefix[i].
// So a subarray ending at j has sum k iff some earlier prefix equals prefix[j] - k; the
// EARLIEST such i gives the longest one (length j - i). Seed {0: -1} so subarrays starting
// at index 0 count.
// Example [2,3,-1,4], k=6: prefixes 2,5,4,8 ; at j=3, 8-6 = 2 was first seen at i=0 -> length 3.
// Time O(n), Space O(n).
function longestPrefixHash(nums, k) {
    const firstIdx = new Map([[0, -1]]);
    let sum = 0, best = 0;
    for (let j = 0; j < nums.length; j++) {
        sum += nums[j];
        if (firstIdx.has(sum - k)) best = Math.max(best, j - firstIdx.get(sum - k));
        if (!firstIdx.has(sum)) firstIdx.set(sum, j); // keep the FIRST occurrence only
    }
    return best;
}

// APPROACH 4 — OPTIMAL (non-negative values only): sliding window. With no negatives, adding
// an element never decreases the sum, so shrink from the left while the sum is too big.
// Time O(n), Space O(1).
function longestTwoPointers(nums, k) {
    let left = 0, sum = 0, best = 0;
    for (let right = 0; right < nums.length; right++) {
        sum += nums[right];
        while (left <= right && sum > k) sum -= nums[left++];
        if (sum === k) best = Math.max(best, right - left + 1);
    }
    return best;
}

function main() {
    const a = [1, 2, 3, 1, 1, 1, 1];
    console.log('Brute       : ' + longestBrute(a, 3));
    console.log('Better      : ' + longestBetter(a, 3));
    console.log('Prefix+Hash : ' + longestPrefixHash(a, 3));
    console.log('Two pointers: ' + longestTwoPointers(a, 3));
    const neg = [2, 0, 0, 3, -1, 1];
    console.log('With negatives/zeros (k=3): hash=' + longestPrefixHash(neg, 3) + ' brute=' + longestBetter(neg, 3));
}

module.exports = { longestBrute, longestBetter, longestPrefixHash, longestTwoPointers };
if (require.main === module) main();
