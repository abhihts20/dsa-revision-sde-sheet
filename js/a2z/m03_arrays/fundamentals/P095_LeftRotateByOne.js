'use strict';
// #95 Left Rotate Array by One: [4, 8, 15, 16] -> [8, 15, 16, 4]
// Full walkthrough: src/main/java/a2z/m03_arrays/fundamentals/P095_LeftRotateByOne.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: temp[i-1] = nums[i], and nums[0] goes to the end. Time O(n), Space O(n).
function rotateTemp(nums) {
    const n = nums.length;
    if (n === 0) return;
    const temp = [...nums.slice(1), nums[0]];
    for (let i = 0; i < n; i++) nums[i] = temp[i];
}

// APPROACH 2 — OPTIMAL: only nums[0] would be lost by shifting, so save just that.
// Time O(n), Space O(1).
function rotate(nums) {
    const n = nums.length;
    if (n === 0) return;
    const first = nums[0];
    for (let i = 1; i < n; i++) nums[i - 1] = nums[i];   // shift left by one
    nums[n - 1] = first;                                 // wrap the first element to the end
}

function main() {
    const a = [4, 8, 15, 16], b = [4, 8, 15, 16];
    rotateTemp(a);
    rotate(b);
    console.log('Temp   : ' + show(a));
    console.log('Optimal: ' + show(b));
}

module.exports = { rotateTemp, rotate };
if (require.main === module) main();
