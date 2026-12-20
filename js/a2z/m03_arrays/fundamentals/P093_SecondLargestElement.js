'use strict';
// #93 Second Largest Element (strictly smaller than the max; -1 if none)
// Full walkthrough: src/main/java/a2z/m03_arrays/fundamentals/P093_SecondLargestElement.java

// APPROACH 1 — BRUTE: sort, then walk back past duplicates of the max. Time O(n log n).
function secondLargestSort(nums) {
    const c = [...nums].sort((a, b) => a - b);
    const largest = c.at(-1);
    for (let i = c.length - 2; i >= 0; i--) if (c[i] !== largest) return c[i];
    return -1;                                        // all elements equal
}

// APPROACH 2 — BETTER: pass 1 finds the max, pass 2 the best value below it. Time O(n).
function secondLargestTwoPass(nums) {
    const largest = Math.max(...nums);
    let second = -Infinity;                           // -Infinity = "not found"
    for (const x of nums) if (x !== largest && x > second) second = x;
    return second === -Infinity ? -1 : second;
}

// APPROACH 3 — OPTIMAL: one pass tracking largest AND second largest.
// A new max demotes the old max to second; a value strictly between them becomes second.
// Time O(n), Space O(1).
function secondLargest(nums) {
    let largest = -Infinity, second = -Infinity;
    for (const x of nums) {
        if (x > largest) {
            second = largest;                         // demote the previous max
            largest = x;
        } else if (x < largest && x > second) {
            second = x;                               // new runner-up
        }
    }
    return second === -Infinity ? -1 : second;
}

function main() {
    const a = [10, 10, 9, 3], b = [7, 7, 7], c = [1, 5, 3, 7];
    console.log('Sort    : ' + secondLargestSort(a) + ' ' + secondLargestSort(b));
    console.log('TwoPass : ' + secondLargestTwoPass(a) + ' ' + secondLargestTwoPass(b));
    console.log('OnePass : ' + secondLargest(a) + ' ' + secondLargest(b) + ' ' + secondLargest(c));
}

module.exports = { secondLargestSort, secondLargestTwoPass, secondLargest };
if (require.main === module) main();
