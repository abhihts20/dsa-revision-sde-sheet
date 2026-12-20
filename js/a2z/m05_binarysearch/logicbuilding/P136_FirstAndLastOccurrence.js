'use strict';
// #136 First and last occurrence of target in a sorted array ([-1, -1] if absent)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P136_FirstAndLastOccurrence.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: linear scan. Time O(n), Space O(1).
const firstLastLinear = (nums, t) => [nums.indexOf(t), nums.lastIndexOf(t)];

// APPROACH 2 — BETTER: first = lowerBound(t), last = upperBound(t) - 1 (if t is present).
function bound(nums, x, strict) {
    let low = 0, high = nums.length - 1, ans = nums.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (strict ? nums[mid] > x : nums[mid] >= x) { ans = mid; high = mid - 1; }
        else low = mid + 1;
    }
    return ans;
}

function firstLastBounds(nums, t) {
    const lb = bound(nums, t, false);
    if (lb === nums.length || nums[lb] !== t) return [-1, -1];
    return [lb, bound(nums, t, true) - 1];
}

// APPROACH 3 — OPTIMAL (Striver): two "biased" binary searches. On a match, record it and
// keep going LEFT (first occurrence) or RIGHT (last occurrence). Time O(log n), Space O(1).
function firstOcc(nums, t) {
    let low = 0, high = nums.length - 1, ans = -1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] === t) { ans = mid; high = mid - 1; }
        else if (nums[mid] < t) low = mid + 1;
        else high = mid - 1;
    }
    return ans;
}

function lastOcc(nums, t) {
    let low = 0, high = nums.length - 1, ans = -1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (nums[mid] === t) { ans = mid; low = mid + 1; }
        else if (nums[mid] < t) low = mid + 1;
        else high = mid - 1;
    }
    return ans;
}

function firstLast(nums, t) {
    const first = firstOcc(nums, t);
    return first === -1 ? [-1, -1] : [first, lastOcc(nums, t)];   // absent -> skip the 2nd search
}

function main() {
    const a = [1, 2, 2, 2, 3];
    console.log('Linear : ' + show(firstLastLinear(a, 2)));
    console.log('Bounds : ' + show(firstLastBounds(a, 2)));
    console.log('Biased : ' + show(firstLast(a, 2)) + ' ' + show(firstLast(a, 5)));
}

module.exports = { firstLastLinear, firstLastBounds, firstOcc, lastOcc, firstLast };
if (require.main === module) main();
