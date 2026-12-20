'use strict';
// #96 Left Rotate Array by K Places
// Full walkthrough: src/main/java/a2z/m03_arrays/fundamentals/P096_LeftRotateByK.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: rotate by one, k times (k %= n since n rotations is a no-op).
// Time O(n*k), Space O(1).
function rotateBrute(nums, k) {
    const n = nums.length;
    if (n === 0) return;
    k %= n;
    for (let r = 0; r < k; r++) {
        const first = nums[0];
        for (let i = 1; i < n; i++) nums[i - 1] = nums[i];
        nums[n - 1] = first;
    }
}

// APPROACH 2 — BETTER: save the first k elements, shift the rest left by k, then put the
// saved block at the end. Time O(n), Space O(k).
function rotateTemp(nums, k) {
    const n = nums.length;
    if (n === 0) return;
    k %= n;
    const temp = nums.slice(0, k);                    // the block that wraps around
    for (let i = k; i < n; i++) nums[i - k] = nums[i];
    for (let i = 0; i < k; i++) nums[n - k + i] = temp[i];
}

// APPROACH 3 — OPTIMAL: reversal algorithm. Write nums = [A | B] with A = the first k
// elements. We want [B | A]. Reversing A, then B, then the whole array gives exactly that:
// rev(rev(A) rev(B)) = B A.
// Example [1,2,3,4,5], k=3: [3,2,1 | 5,4] -> reverse all -> [4,5,1,2,3]. Time O(n), Space O(1).
function rotateReversal(nums, k) {
    const n = nums.length;
    if (n === 0) return;
    k %= n;
    const reverse = (l, r) => { for (; l < r; l++, r--) [nums[l], nums[r]] = [nums[r], nums[l]]; };
    reverse(0, k - 1);                                // reverse block A
    reverse(k, n - 1);                                // reverse block B
    reverse(0, n - 1);                                // reverse everything -> [B | A]
}

function main() {
    const a = [1, 2, 3, 4, 5], b = [...a], c = [...a];
    rotateBrute(a, 3);
    rotateTemp(b, 3);
    rotateReversal(c, 8);                             // 8 % 5 = 3
    console.log('Brute   : ' + show(a));
    console.log('Temp    : ' + show(b));
    console.log('Reversal: ' + show(c));
}

module.exports = { rotateBrute, rotateTemp, rotateReversal };
if (require.main === module) main();
