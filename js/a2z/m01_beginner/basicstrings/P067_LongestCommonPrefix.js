'use strict';
// #67 Longest Common Prefix
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P067_LongestCommonPrefix.java

// APPROACH 1 — Horizontal scanning: shrink a candidate prefix until every string starts
// with it. Time O(S) total characters, Space O(1).
function lcpHorizontal(strs) {
    if (strs.length === 0) return '';
    let prefix = strs[0];
    for (let i = 1; i < strs.length; i++) {
        while (!strs[i].startsWith(prefix)) {
            prefix = prefix.slice(0, -1);             // drop the last char
            if (prefix === '') return '';
        }
    }
    return prefix;
}

// APPROACH 2 — Vertical scanning: column by column; stop at the first mismatch.
// Time O(n * m), Space O(1).
function lcpVertical(strs) {
    if (strs.length === 0) return '';
    for (let c = 0; c < strs[0].length; c++) {
        for (let i = 1; i < strs.length; i++) {
            if (c === strs[i].length || strs[i][c] !== strs[0][c]) return strs[0].slice(0, c);
        }
    }
    return strs[0];
}

// APPROACH 3 — Sort; then only the first and last strings matter (they differ the most).
// Time O(n log n * m), Space O(n) for the copy.
function lcpSort(strs) {
    if (strs.length === 0) return '';
    const copy = [...strs].sort();
    const first = copy[0], last = copy[copy.length - 1];
    let i = 0;
    while (i < first.length && i < last.length && first[i] === last[i]) i++;
    return first.slice(0, i);
}

function main() {
    const s = ['interview', 'internet', 'interval'];
    console.log('Horizontal: ' + lcpHorizontal(s));
    console.log('Vertical  : ' + lcpVertical(s));
    console.log('Sort      : ' + lcpSort(s));
}

module.exports = { lcpHorizontal, lcpVertical, lcpSort };
if (require.main === module) main();
