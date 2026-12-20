'use strict';
// #70 Valid Anagram
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P070_ValidAnagram.java

// APPROACH 1 — BRUTE: anagrams sort to the same string. Time O(n log n), Space O(n).
const sorted = s => [...s].sort().join('');
const isAnagramSort = (s, t) => s.length === t.length && sorted(s) === sorted(t);

// APPROACH 2 — BETTER (any alphabet): Map counts; s adds, t removes. Time O(n), Space O(k).
function isAnagramMap(s, t) {
    if (s.length !== t.length) return false;
    const cnt = new Map();
    for (const c of s) cnt.set(c, (cnt.get(c) || 0) + 1);
    for (const c of t) {
        const left = (cnt.get(c) || 0) - 1;
        if (left < 0) return false;                   // t uses c more often than s
        cnt.set(c, left);
    }
    return true;
}

// APPROACH 3 — OPTIMAL (lowercase): one array of 26 counts. Time O(n), Space O(1).
function isAnagram(s, t) {
    if (s.length !== t.length) return false;
    const cnt = new Array(26).fill(0);
    for (let i = 0; i < s.length; i++) {
        cnt[s.charCodeAt(i) - 97]++;                  // s adds
        cnt[t.charCodeAt(i) - 97]--;                  // t removes
    }
    return cnt.every(c => c === 0);
}

function main() {
    console.log('Sort   : ' + isAnagramSort('listen', 'silent'));
    console.log('HashMap: ' + isAnagramMap('listen', 'silent'));
    console.log('int[26]: ' + isAnagram('listen', 'silent') + ' ' + isAnagram('rat', 'car'));
}

module.exports = { isAnagramSort, isAnagramMap, isAnagram };
if (require.main === module) main();
