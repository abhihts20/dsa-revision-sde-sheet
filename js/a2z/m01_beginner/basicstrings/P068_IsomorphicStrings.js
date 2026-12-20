'use strict';
// #68 Isomorphic Strings (a one-to-one character mapping turns s into t)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P068_IsomorphicStrings.java

// APPROACH 1 — BRUTE: for every pair of positions, "same in s" must equal "same in t".
// Time O(n^2), Space O(1).
function isIsomorphicBrute(s, t) {
    if (s.length !== t.length) return false;
    for (let i = 0; i < s.length; i++)
        for (let j = i + 1; j < s.length; j++)
            if ((s[i] === s[j]) !== (t[i] === t[j])) return false;   // patterns differ
    return true;
}

// APPROACH 2 — BETTER: two maps (s->t and t->s) so the mapping is both ways consistent.
// Time O(n), Space O(k).
function isIsomorphicMaps(s, t) {
    if (s.length !== t.length) return false;
    const st = new Map(), ts = new Map();
    for (let i = 0; i < s.length; i++) {
        const a = s[i], b = t[i];
        if (st.has(a) && st.get(a) !== b) return false;   // a maps elsewhere
        if (ts.has(b) && ts.get(b) !== a) return false;   // b already taken
        st.set(a, b);
        ts.set(b, a);
    }
    return true;
}

// APPROACH 3 — OPTIMAL (Striver): lastS[c] = (last index where c appeared in s) + 1, with 0
// meaning "never seen"; same for t. Two characters correspond iff they have the same
// history, so at each i the two last-seen values must be equal.
// Example "foo"/"bar": at i=2, lastS['o'] = 2 but lastT['r'] = 0 -> false. Time O(n), Space O(1).
function isIsomorphic(s, t) {
    if (s.length !== t.length) return false;
    const lastS = new Array(256).fill(0), lastT = new Array(256).fill(0);
    for (let i = 0; i < s.length; i++) {
        const a = s.charCodeAt(i), b = t.charCodeAt(i);
        if (lastS[a] !== lastT[b]) return false;      // different histories
        lastS[a] = lastT[b] = i + 1;
    }
    return true;
}

function main() {
    for (const [a, b] of [['paper', 'title'], ['foo', 'bar'], ['badc', 'baba'], ['egg', 'add']]) {
        console.log(a + ',' + b + ' -> brute=' + isIsomorphicBrute(a, b) + ' maps=' + isIsomorphicMaps(a, b) + ' lastSeen=' + isIsomorphic(a, b));
    }
}

module.exports = { isIsomorphicBrute, isIsomorphicMaps, isIsomorphic };
if (require.main === module) main();
