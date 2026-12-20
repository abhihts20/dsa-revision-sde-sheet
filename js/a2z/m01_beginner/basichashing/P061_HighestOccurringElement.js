'use strict';
// #61 Highest Occurring Element in an Array (ties -> smallest value)
// Full walkthrough: src/main/java/a2z/m01_beginner/basichashing/P061_HighestOccurringElement.java

// APPROACH 1 — BRUTE: count each element with an inner loop. Time O(n^2), Space O(1).
function mostFrequentBrute(nums) {
    let bestVal = Infinity, bestFreq = 0;
    for (const x of nums) {
        const freq = nums.filter(y => y === x).length;
        if (freq > bestFreq || (freq === bestFreq && x < bestVal)) {
            bestFreq = freq;                          // better frequency, or same & smaller value
            bestVal = x;
        }
    }
    return bestVal;
}

// APPROACH 2 — OPTIMAL (any values): Map frequency count. Time O(n) avg, Space O(k).
function mostFrequentMap(nums) {
    const freq = new Map();
    for (const x of nums) freq.set(x, (freq.get(x) || 0) + 1);   // freq[x]++
    let bestVal = Infinity, bestFreq = 0;
    for (const [v, f] of freq) {
        if (f > bestFreq || (f === bestFreq && v < bestVal)) {
            bestFreq = f;
            bestVal = v;
        }
    }
    return bestVal;
}

// APPROACH 3 — OPTIMAL (small non-negative values): counting array. Time O(n + MAX).
function mostFrequentArray(nums) {
    const cnt = new Array(Math.max(...nums) + 1).fill(0);
    for (const x of nums) cnt[x]++;
    let best = 0;
    for (let v = 1; v < cnt.length; v++) if (cnt[v] > cnt[best]) best = v;   // strict > keeps smaller on ties
    return best;
}

function main() {
    const a = [4, 1, 4, 1, 7];
    console.log('Brute  : ' + mostFrequentBrute(a));
    console.log('HashMap: ' + mostFrequentMap(a));
    console.log('Array  : ' + mostFrequentArray(a));
}

module.exports = { mostFrequentBrute, mostFrequentMap, mostFrequentArray };
if (require.main === module) main();
