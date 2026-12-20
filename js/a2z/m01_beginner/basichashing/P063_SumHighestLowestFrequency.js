'use strict';
// #63 Sum of Highest and Lowest Frequency
// Full walkthrough: src/main/java/a2z/m01_beginner/basichashing/P063_SumHighestLowestFrequency.java

// APPROACH 1 — BRUTE: count each value once, marking counted positions. Time O(n^2), Space O(n).
function sumBrute(arr) {
    const n = arr.length, visited = new Array(n).fill(false);
    let maxF = 0, minF = Infinity;
    for (let i = 0; i < n; i++) {
        if (visited[i]) continue;                     // value already counted
        let f = 0;
        for (let j = i; j < n; j++) if (arr[j] === arr[i]) { f++; visited[j] = true; }
        maxF = Math.max(maxF, f);
        minF = Math.min(minF, f);
    }
    return maxF + minF;
}

// APPROACH 2 — OPTIMAL: Map counting, then min and max over the counts. Time O(n).
function sumMap(arr) {
    const freq = new Map();
    for (const x of arr) freq.set(x, (freq.get(x) || 0) + 1);
    const fs = [...freq.values()];
    return Math.max(...fs) + Math.min(...fs);
}

function main() {
    const a = [8, 8, 8, 3, 5, 5];
    console.log('Brute  : ' + sumBrute(a));
    console.log('HashMap: ' + sumMap(a));
}

module.exports = { sumBrute, sumMap };
if (require.main === module) main();
