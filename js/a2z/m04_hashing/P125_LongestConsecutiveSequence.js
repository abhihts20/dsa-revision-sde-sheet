'use strict';
// #125 Longest Consecutive Sequence in an Array (values, not positions)
// Full walkthrough: src/main/java/a2z/m04_hashing/P125_LongestConsecutiveSequence.java

// APPROACH 1 — BRUTE: from each x, linear-search for x+1, x+2, ... Time O(n^2) or worse.
function longestBrute(nums) {
    let best = 0;
    for (const x of nums) {
        let cur = x, len = 1;
        while (nums.includes(cur + 1)) { cur++; len++; }
        best = Math.max(best, len);
    }
    return best;
}

// APPROACH 2 — BETTER: sort, then scan runs (skip duplicates, reset on a gap).
// Time O(n log n), Space O(n) for the copy.
function longestSort(nums) {
    const a = [...nums].sort((x, y) => x - y);
    let last = -Infinity, cnt = 0, best = 0;
    for (const x of a) {
        if (x - 1 === last) { cnt++; last = x; }      // continues the run
        else if (x !== last) { cnt = 1; last = x; }   // gap -> new run (x === last: duplicate)
        best = Math.max(best, cnt);
    }
    return best;
}

// APPROACH 3 — OPTIMAL: Set + start-of-sequence check.
// Only start counting at x if x-1 is NOT in the set (x starts a run); then walk x+1, x+2, ...
// Every value is walked over by exactly one run, so the total work is O(n).
// Example {9,1,4,7,3,2,8}: starts are 1 (1,2,3,4 -> 4) and 7 (7,8,9 -> 3) -> 4. Space O(n).
function longestHash(nums) {
    const set = new Set(nums);
    let best = 0;
    for (const x of set) {
        if (set.has(x - 1)) continue;                 // not the start of a run
        let len = 1;
        while (set.has(x + len)) len++;
        best = Math.max(best, len);
    }
    return best;
}

function main() {
    const a = [9, 1, 4, 7, 3, 2, 8];
    console.log('Brute: ' + longestBrute(a));
    console.log('Sort : ' + longestSort(a));
    console.log('Hash : ' + longestHash(a));
    console.log('Dupes: ' + longestHash([1, 2, 2, 3]));
}

module.exports = { longestBrute, longestSort, longestHash };
if (require.main === module) main();
