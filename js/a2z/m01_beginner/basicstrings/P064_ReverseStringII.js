'use strict';
// #64 Reverse a String II (reverse a char array in place)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P064_ReverseStringII.java
// JS strings are immutable, so "in place" means working on an array of characters.
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: copy reversed into a new array (violates O(1) space). Time O(n), Space O(n).
function reverseCopy(s) {
    const t = s.map((_, i) => s[s.length - 1 - i]);
    for (let i = 0; i < s.length; i++) s[i] = t[i];
}

// APPROACH 2 — OPTIMAL: two pointers swap the outer pair and move inward. Time O(n), Space O(1).
function reverseTwoPointers(s) {
    for (let l = 0, r = s.length - 1; l < r; l++, r--) [s[l], s[r]] = [s[r], s[l]];
}

function main() {
    const a = [...'code'], b = [...'code'];
    reverseCopy(a);
    reverseTwoPointers(b);
    console.log('Copy        : ' + show(a));
    console.log('Two pointers: ' + show(b));
}

module.exports = { reverseCopy, reverseTwoPointers };
if (require.main === module) main();
