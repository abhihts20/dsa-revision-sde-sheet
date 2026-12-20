'use strict';
// #141 Single element in sorted array (every other value appears exactly twice)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P141_SingleElementInSortedArray.java

// APPROACH 1 — BRUTE: the single differs from both neighbours. Time O(n), Space O(1).
function singleLinear(nums) {
    const n = nums.length;
    for (let i = 0; i < n; i++) {
        if ((i === 0 || nums[i - 1] !== nums[i]) && (i === n - 1 || nums[i + 1] !== nums[i])) return nums[i];
    }
    return -1;
}

// APPROACH 2 — XOR of everything: pairs cancel. Time O(n), Space O(1).
const singleXor = nums => nums.reduce((x, v) => x ^ v, 0);

// APPROACH 3 — OPTIMAL: binary search on pair parity.
// Before the single element, each pair starts at an EVEN index: (0,1), (2,3), ...
// After it, pairs start at ODD indices. So at mid: if (mid even and nums[mid] == nums[mid+1])
// or (mid odd and nums[mid] == nums[mid-1]), the left side is "normal" and the single is to
// the right; otherwise it is to the left. Edge cases (single at either end) handled first.
// Time O(log n), Space O(1).
function single(nums) {
    const n = nums.length;
    if (n === 1) return nums[0];
    if (nums[0] !== nums[1]) return nums[0];
    if (nums[n - 1] !== nums[n - 2]) return nums[n - 1];
    let low = 1, high = n - 2;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] !== nums[mid - 1] && nums[mid] !== nums[mid + 1]) return nums[mid];
        const leftNormal = (mid % 2 === 0 && nums[mid] === nums[mid + 1]) || (mid % 2 === 1 && nums[mid] === nums[mid - 1]);
        if (leftNormal) low = mid + 1;
        else high = mid - 1;
    }
    return -1;
}

function main() {
    const a = [1, 1, 3, 3, 4, 8, 8];
    console.log('Linear: ' + singleLinear(a));
    console.log('XOR   : ' + singleXor(a));
    console.log('Binary: ' + single(a) + ' ' + single([1, 2, 2]) + ' ' + single([1, 1, 2]));
}

module.exports = { singleLinear, singleXor, single };
if (require.main === module) main();
