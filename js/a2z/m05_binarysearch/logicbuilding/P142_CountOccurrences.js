'use strict';
// #142 Count Occurrences in a Sorted Array
// Full walkthrough: src/main/java/a2z/m05_binarysearch/logicbuilding/P142_CountOccurrences.java

// APPROACH 1 — BRUTE: linear count. Time O(n), Space O(1).
const countLinear = (arr, t) => arr.filter(x => x === t).length;

// APPROACH 2 — OPTIMAL: count = upperBound(t) - lowerBound(t): the copies of t occupy exactly
// the half-open index range [lowerBound, upperBound).
// Example [2,4,4,4,7,9], t=4: lower 1, upper 4 -> 3. Time O(log n), Space O(1).
function firstIndex(arr, x, strict) {
    let low = 0, high = arr.length - 1, ans = arr.length;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (strict ? arr[mid] > x : arr[mid] >= x) { ans = mid; high = mid - 1; }
        else low = mid + 1;
    }
    return ans;
}

const count = (arr, t) => firstIndex(arr, t, true) - firstIndex(arr, t, false);

function main() {
    const a = [2, 4, 4, 4, 7, 9];
    console.log('Linear: ' + countLinear(a, 4));
    console.log('Binary: ' + count(a, 4) + ' ' + count(a, 5));
}

module.exports = { countLinear, count };
if (require.main === module) main();
