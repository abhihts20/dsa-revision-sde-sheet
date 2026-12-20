'use strict';
// #140 Find out how many times the array is rotated = the index of the minimum.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P140_TimesArrayRotated.java

// APPROACH 1 — BRUTE: index of the minimum by linear scan. Time O(n), Space O(1).
function rotationsLinear(nums) {
    let idx = 0;
    for (let i = 1; i < nums.length; i++) if (nums[i] < nums[idx]) idx = i;
    return idx;
}

// APPROACH 2 — OPTIMAL: #139's "minimum of the sorted half" search, tracking the index too.
// Time O(log n), Space O(1).
function rotations(nums) {
    let low = 0, high = nums.length - 1, min = Infinity, idx = -1;
    const consider = i => { if (nums[i] < min) { min = nums[i]; idx = i; } };
    while (low <= high) {
        if (nums[low] <= nums[high]) { consider(low); break; }   // sorted range
        const mid = low + ((high - low) >> 1);
        if (nums[low] <= nums[mid]) { consider(low); low = mid + 1; }
        else { consider(mid); high = mid - 1; }
    }
    return idx;
}

function main() {
    const a = [15, 18, 2, 3, 6, 12];
    console.log('Linear: ' + rotationsLinear(a));
    console.log('Binary: ' + rotations(a) + ' ' + rotations([1, 2, 3]));
}

module.exports = { rotationsLinear, rotations };
if (require.main === module) main();
