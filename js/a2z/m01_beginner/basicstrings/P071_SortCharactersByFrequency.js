'use strict';
// #71 Sort Characters by Frequency (distinct chars, most frequent first; ties alphabetical)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P071_SortCharactersByFrequency.java
const { show } = require('../../../lib/show');

function freq26(s) {
    const f = new Array(26).fill(0);
    for (const c of s) f[c.charCodeAt(0) - 97]++;
    return f;
}
const ch = i => String.fromCharCode(97 + i);

// APPROACH 1 — Count, then sort with a comparator. Time O(n + k log k), Space O(k).
function sortBySorting(s) {
    const f = freq26(s);
    const chars = [];
    for (let i = 0; i < 26; i++) if (f[i] > 0) chars.push(i);
    chars.sort((x, y) => (f[x] !== f[y] ? f[y] - f[x] : x - y));   // higher freq first, then a..z
    return chars.map(ch);
}

// APPROACH 2 — OPTIMAL: bucket sort. A frequency is at most n, so bucket[f] holds the
// characters that occur exactly f times; read buckets from n down to 1.
// Example "banana": bucket[3] = [a], bucket[2] = [n], bucket[1] = [b] -> [a, n, b]. Time O(n + 26).
function sortByBuckets(s) {
    const n = s.length, f = freq26(s);
    const bucket = Array.from({ length: n + 1 }, () => []);
    for (let i = 0; i < 26; i++) if (f[i] > 0) bucket[f[i]].push(ch(i));   // a..z order inside
    const res = [];
    for (let k = n; k >= 1; k--) res.push(...bucket[k]);
    return res;
}

function main() {
    console.log('Comparator: ' + show(sortBySorting('banana')));
    console.log('Buckets   : ' + show(sortByBuckets('banana')));
    console.log('Buckets   : ' + show(sortByBuckets('tree')));
}

module.exports = { sortBySorting, sortByBuckets };
if (require.main === module) main();
