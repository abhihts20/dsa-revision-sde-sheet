'use strict';
// #135 Floor and Ceil in Sorted Array
// floor = largest element <= x, ceil = smallest element >= x (-1 if missing).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P135_FloorAndCeil.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: one linear scan. Sorted, so the LAST v <= x is the floor and the FIRST
// v >= x is the ceil. Time O(n), Space O(1).
function floorCeilLinear(nums, x) {
    let floor = -1, ceil = -1;
    for (const v of nums) {
        if (v <= x) floor = v;
        if (v >= x && ceil === -1) ceil = v;
    }
    return [floor, ceil];
}

// APPROACH 2 — OPTIMAL: two binary searches. Floor: on a hit record it and go RIGHT for a
// bigger one. Ceil: on a hit record it and go LEFT for a smaller one. Time O(log n).
function floor(nums, x) {
    let low = 0, high = nums.length - 1, ans = -1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] <= x) { ans = nums[mid]; low = mid + 1; }
        else high = mid - 1;
    }
    return ans;
}

function ceil(nums, x) {
    let low = 0, high = nums.length - 1, ans = -1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] >= x) { ans = nums[mid]; high = mid - 1; }
        else low = mid + 1;
    }
    return ans;
}

const floorCeil = (nums, x) => [floor(nums, x), ceil(nums, x)];

function main() {
    const a = [2, 4, 6, 8];
    console.log('Linear: ' + show(floorCeilLinear(a, 5)));
    console.log('Binary: ' + show(floorCeil(a, 5)) + ' ' + show(floorCeil(a, 1)) + ' ' + show(floorCeil(a, 6)));
}

module.exports = { floorCeilLinear, floor, ceil, floorCeil };
if (require.main === module) main();
