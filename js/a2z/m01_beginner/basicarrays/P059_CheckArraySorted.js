'use strict';
// #59 Check if the Array is Sorted I (non-decreasing)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicarrays/P059_CheckArraySorted.java

// APPROACH 1 — BRUTE: compare every pair (i < j). Time O(n^2), Space O(1).
function isSortedBrute(arr) {
    for (let i = 0; i < arr.length; i++)
        for (let j = i + 1; j < arr.length; j++) if (arr[i] > arr[j]) return false;
    return true;
}

// APPROACH 2 — OPTIMAL: if every neighbour pair is in order, the whole array is
// (order is transitive). Time O(n), Space O(1).
function isSorted(arr) {
    for (let i = 1; i < arr.length; i++) if (arr[i - 1] > arr[i]) return false;   // a "drop"
    return true;
}

function main() {
    console.log('Brute  : ' + isSortedBrute([1, 3, 3, 8]));
    console.log('Optimal: ' + isSorted([1, 3, 3, 8]));
    console.log('Optimal: ' + isSorted([1, 5, 2]));
}

module.exports = { isSortedBrute, isSorted };
if (require.main === module) main();
