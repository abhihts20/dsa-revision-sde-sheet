'use strict';
// #62 Second Highest Occurring Element (ties -> smallest value; -1 if none)
// Full walkthrough: src/main/java/a2z/m01_beginner/basichashing/P062_SecondHighestOccurringElement.java

function counts(arr) {
    const freq = new Map();
    for (const x of arr) freq.set(x, (freq.get(x) || 0) + 1);
    return freq;
}

// APPROACH 1 — Group values by frequency, take the second-largest frequency.
// Java uses a TreeMap; in JS, collect (freq -> min value) and sort the distinct frequencies.
// Time O(n + k log k), Space O(k).
function secondMostFrequentTree(arr) {
    const byFreq = new Map();                         // frequency -> smallest value with it
    for (const [v, f] of counts(arr)) byFreq.set(f, Math.min(byFreq.has(f) ? byFreq.get(f) : Infinity, v));
    const freqs = [...byFreq.keys()].sort((a, b) => b - a);
    return freqs.length < 2 ? -1 : byFreq.get(freqs[1]);   // largest freq below the max
}

// APPROACH 2 — OPTIMAL: track the top-2 frequencies in one pass over the counts.
// Time O(n), Space O(k).
function secondMostFrequent(arr) {
    let maxF = 0, maxV = -1, secF = 0, secV = -1;
    for (const [v, f] of counts(arr)) {
        if (f > maxF) {                               // new highest -> demote old highest
            [secF, secV, maxF, maxV] = [maxF, maxV, f, v];
        } else if (f === maxF) {
            maxV = Math.min(maxV, v);                 // tie for highest
        } else if (f > secF) {
            [secF, secV] = [f, v];                    // new second
        } else if (f === secF) {
            secV = Math.min(secV, v);                 // tie for second -> smaller value
        }
    }
    return secF === 0 ? -1 : secV;
}

function main() {
    const a = [5, 5, 5, 2, 2, 9], b = [1, 2, 3];
    console.log('TreeMap: ' + secondMostFrequentTree(a) + ' ' + secondMostFrequentTree(b));
    console.log('Top-2  : ' + secondMostFrequent(a) + ' ' + secondMostFrequent(b));
}

module.exports = { secondMostFrequentTree, secondMostFrequent };
if (require.main === module) main();
