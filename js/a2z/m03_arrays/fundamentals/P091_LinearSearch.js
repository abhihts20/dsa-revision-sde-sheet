'use strict';
// #91 Linear Search: index of the first occurrence of target, or -1.
// Full walkthrough: src/main/java/a2z/m03_arrays/fundamentals/P091_LinearSearch.java

// APPROACH 1 — OPTIMAL: scan left to right, return at the first match.
// Time O(n) worst / O(1) best, Space O(1). (Unsorted data: nothing beats looking at everything.)
function linearSearch(nums, target) {
    for (let i = 0; i < nums.length; i++) if (nums[i] === target) return i;   // first match = smallest index
    return -1;
}

// APPROACH 2 — Sentinel search (micro-optimisation talking point)
// Intuition: the plain loop does two checks per step ("i < n?" and "nums[i] == target?").
// Writing target into the last slot guarantees the loop stops, so one check suffices;
// afterwards restore the slot and decide whether the hit was genuine.
// Time O(n), Space O(1). Temporarily mutates the array.
function sentinelSearch(nums, target) {
    const n = nums.length;
    if (n === 0) return -1;
    const last = nums[n - 1];                         // save the real last element
    nums[n - 1] = target;                             // sentinel
    let i = 0;
    while (nums[i] !== target) i++;                   // only ONE comparison per step
    nums[n - 1] = last;                               // restore the array
    return i < n - 1 || last === target ? i : -1;     // stopped at the sentinel -> not found
}

function main() {
    const a = [7, 4, 9, 4];
    console.log('Linear  : ' + linearSearch(a, 4));
    console.log('Sentinel: ' + sentinelSearch(a, 4));
    console.log('Missing : ' + sentinelSearch(a, 5));
}

module.exports = { linearSearch, sentinelSearch };
if (require.main === module) main();
