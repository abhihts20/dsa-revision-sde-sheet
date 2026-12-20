'use strict';
// #128 Count subarrays with given sum
// Full walkthrough: src/main/java/a2z/m04_hashing/P128_CountSubarraysSumK.java

// APPROACH 1 — BRUTE: all subarrays, sum from scratch. Time O(n^3), Space O(1).
function countBrute(nums, k) {
    let cnt = 0;
    for (let i = 0; i < nums.length; i++)
        for (let j = i; j < nums.length; j++) {
            let sum = 0;
            for (let x = i; x <= j; x++) sum += nums[x];
            if (sum === k) cnt++;
        }
    return cnt;
}

// APPROACH 2 — BETTER: running sum per start. Time O(n^2), Space O(1).
function countBetter(nums, k) {
    let cnt = 0;
    for (let i = 0; i < nums.length; i++) {
        let sum = 0;
        for (let j = i; j < nums.length; j++) if ((sum += nums[j]) === k) cnt++;
    }
    return cnt;
}

// APPROACH 3 — OPTIMAL: prefix sum + Map of prefix-sum COUNTS.
// At index j with prefix sum S, every earlier prefix equal to S - k starts a subarray with
// sum S - (S - k) = k, so add count[S - k]; then record S. Seed count[0] = 1 (the empty
// prefix) so subarrays starting at 0 count. Works with negative numbers.
// Example [1,2,1,2,1], k=3: prefixes 1,3,4,6,7 -> look for 0,1,3,4 at j=1..4 -> 4 subarrays.
// Time O(n), Space O(n).
function countPrefix(nums, k) {
    const count = new Map([[0, 1]]);
    let sum = 0, ans = 0;
    for (const x of nums) {
        sum += x;
        ans += count.get(sum - k) || 0;               // all valid starts for this end
        count.set(sum, (count.get(sum) || 0) + 1);    // record AFTER the lookup
    }
    return ans;
}

function main() {
    const a = [1, 2, 3];
    console.log('Brute : ' + countBrute(a, 3));
    console.log('Better: ' + countBetter(a, 3));
    console.log('Prefix: ' + countPrefix(a, 3));
    console.log('Neg   : ' + countPrefix([3, -3, 3], 3));
}

module.exports = { countBrute, countBetter, countPrefix };
if (require.main === module) main();
