'use strict';
// #69 Rotate String: can some rotation of s equal goal?
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P069_RotateString.java

// APPROACH 1 — BRUTE: build every rotation. Time O(n^2), Space O(n).
function rotateBrute(s, goal) {
    if (s.length !== goal.length) return false;
    if (s === '') return true;
    for (let k = 0; k < s.length; k++) if (s.slice(k) + s.slice(0, k) === goal) return true;
    return false;
}

// APPROACH 2 — BETTER: every rotation of s appears inside s + s.
// Example "waterbottle" + "waterbottle" contains "erbottlewat". Time O(n*m) naive search.
const rotateConcat = (s, goal) => s.length === goal.length && (s + s).includes(goal);

// APPROACH 3 — OPTIMAL: same check, with KMP for a guaranteed O(n) search.
// lps[i] = length of the longest proper prefix of goal[0..i] that is also a suffix.
function rotateKmp(s, goal) {
    if (s.length !== goal.length) return false;
    if (s === '') return true;
    const m = goal.length, lps = new Array(m).fill(0);
    for (let i = 1, len = 0; i < m; ) {               // build LPS for the pattern
        if (goal[i] === goal[len]) lps[i++] = ++len;  // extend the current border
        else if (len > 0) len = lps[len - 1];         // try a shorter border
        else lps[i++] = 0;
    }
    const text = s + s;
    for (let i = 0, j = 0; i < text.length; ) {      // KMP scan
        if (text[i] === goal[j]) {
            i++;
            if (++j === m) return true;               // full pattern matched
        } else if (j > 0) j = lps[j - 1];             // shift the pattern, keep the text pointer
        else i++;
    }
    return false;
}

function main() {
    console.log('Brute : ' + rotateBrute('waterbottle', 'erbottlewat'));
    console.log('Concat: ' + rotateConcat('waterbottle', 'erbottlewat'));
    console.log('KMP   : ' + rotateKmp('waterbottle', 'erbottlewat'));
    console.log('KMP   : ' + rotateKmp('abcde', 'abced'));
}

module.exports = { rotateBrute, rotateConcat, rotateKmp };
if (require.main === module) main();
