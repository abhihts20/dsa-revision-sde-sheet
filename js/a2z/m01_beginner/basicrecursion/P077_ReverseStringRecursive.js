'use strict';
// #77 Reverse a String I (recursion, on a char array)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P077_ReverseStringRecursive.java
const { show } = require('../../../lib/show');

// APPROACH 1 — Two-pointer recursion: swap s[l], s[r], then solve the inner part.
// Time O(n), Space O(n) stack.
function reverse(s, l, r) {
    if (l >= r) return;                               // nothing left to swap
    [s[l], s[r]] = [s[r], s[l]];
    reverse(s, l + 1, r - 1);
}

// APPROACH 2 — Single-index recursion: swap s[i] with its mirror s[n-1-i] until the middle.
function reverseSingle(s, i) {
    const n = s.length;
    if (i >= Math.floor(n / 2)) return;               // reached the middle
    [s[i], s[n - 1 - i]] = [s[n - 1 - i], s[i]];
    reverseSingle(s, i + 1);
}

function main() {
    const a = [...'abc'], b = [...'abcd'];
    reverse(a, 0, a.length - 1);
    reverseSingle(b, 0);
    console.log('Two indices: ' + show(a));
    console.log('One index  : ' + show(b));
}

module.exports = { reverse, reverseSingle };
if (require.main === module) main();
