'use strict';
// #60 Reverse an array
// Full walkthrough: src/main/java/a2z/m01_beginner/basicarrays/P060_ReverseArray.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: temp array filled backwards (temp[i] = arr[n-1-i]). Time O(n), Space O(n).
function reverseWithTemp(arr) {
    const n = arr.length;
    const temp = arr.map((_, i) => arr[n - 1 - i]);   // mirrored index
    for (let i = 0; i < n; i++) arr[i] = temp[i];
}

// APPROACH 2 — OPTIMAL: two pointers swapping inward. Time O(n), Space O(1).
function reverseTwoPointers(arr) {
    for (let l = 0, r = arr.length - 1; l < r; l++, r--) [arr[l], arr[r]] = [arr[r], arr[l]];
}

function main() {
    const a = [9, 4, 6, 1], b = [9, 4, 6, 1];
    reverseWithTemp(a);
    reverseTwoPointers(b);
    console.log('Temp        : ' + show(a));
    console.log('Two pointers: ' + show(b));
}

module.exports = { reverseWithTemp, reverseTwoPointers };
if (require.main === module) main();
