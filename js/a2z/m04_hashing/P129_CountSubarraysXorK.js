'use strict';
// #129 Count subarrays with given xor K
// Full walkthrough: src/main/java/a2z/m04_hashing/P129_CountSubarraysXorK.java

// APPROACH 1 — BRUTE: XOR every subarray from scratch. Time O(n^3), Space O(1).
function countBrute(nums, k) {
    let cnt = 0;
    for (let i = 0; i < nums.length; i++)
        for (let j = i; j < nums.length; j++) {
            let x = 0;
            for (let t = i; t <= j; t++) x ^= nums[t];
            if (x === k) cnt++;
        }
    return cnt;
}

// APPROACH 2 — BETTER: running XOR per start. Time O(n^2), Space O(1).
function countBetter(nums, k) {
    let cnt = 0;
    for (let i = 0; i < nums.length; i++) {
        let x = 0;
        for (let j = i; j < nums.length; j++) if ((x ^= nums[j]) === k) cnt++;
    }
    return cnt;
}

// APPROACH 3 — OPTIMAL: prefix XOR + Map of counts.
// X = prefix XOR up to j, P = prefix XOR up to an earlier i. XOR cancels the shared part
// (v ^ v = 0), so xor(i+1..j) = X ^ P. We want X ^ P = k, i.e. P = X ^ k: add count[X ^ k].
// Example [4,2,2,6,4], k=6: prefixes 4,6,4,2,6 -> 1 + 0 + 2 + 1 = 4. Time O(n), Space O(n).
function countPrefixXor(nums, k) {
    const count = new Map([[0, 1]]);
    let xr = 0, ans = 0;
    for (const x of nums) {
        xr ^= x;
        ans += count.get(xr ^ k) || 0;
        count.set(xr, (count.get(xr) || 0) + 1);
    }
    return ans;
}

function main() {
    const a = [5, 6, 7, 8, 9];
    console.log('Brute : ' + countBrute(a, 5));
    console.log('Better: ' + countBetter(a, 5));
    console.log('Prefix: ' + countPrefixXor(a, 5));
    console.log('Classic [4,2,2,6,4], k=6: ' + countPrefixXor([4, 2, 2, 6, 4], 6));
}

module.exports = { countBrute, countBetter, countPrefixXor };
if (require.main === module) main();
