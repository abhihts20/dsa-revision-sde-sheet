'use strict';
// #156 Minimize Max Distance to Gas Station: add k stations (anywhere) to minimise the largest
// gap between adjacent stations. Answer is real-valued.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P156_MinimiseMaxDistanceGasStation.java

// APPROACH 1 — BRUTE: add each station to the CURRENTLY largest section (greedy). Each section
// with h stations added has length gap / (h + 1). Time O(k * n).
function minMaxDistBrute(arr, k) {
    const n = arr.length, howMany = new Array(n - 1).fill(0);
    const sec = i => (arr[i + 1] - arr[i]) / (howMany[i] + 1);
    for (let s = 0; s < k; s++) {
        let best = -1, bestIdx = -1;
        for (let i = 0; i < n - 1; i++) if (sec(i) > best) { best = sec(i); bestIdx = i; }
        howMany[bestIdx]++;
    }
    let ans = 0;
    for (let i = 0; i < n - 1; i++) ans = Math.max(ans, sec(i));
    return ans;
}

// APPROACH 2 — BETTER: the same greedy with a max-heap of sections (pop the largest, refine it).
// Time O(n log n + k log n), Space O(n).
function minMaxDistHeap(arr, k) {
    const n = arr.length, howMany = new Array(n - 1).fill(0);
    const heap = [];
    const push = x => { heap.push(x); heap.sort((a, b) => b.v - a.v); };   // small n: simple heap
    for (let i = 0; i < n - 1; i++) push({ v: arr[i + 1] - arr[i], i });
    for (let s = 0; s < k; s++) {
        const top = heap.shift();
        howMany[top.i]++;
        push({ v: (arr[top.i + 1] - arr[top.i]) / (howMany[top.i] + 1), i: top.i });
    }
    return heap[0].v;
}

// APPROACH 3 — OPTIMAL: binary search on the real-valued answer d. stationsNeeded(d) counts the
// stations a gap needs: ceil(gap/d) - 1 = floor(gap/d) unless gap is an exact multiple of d.
// Iterate a fixed precision (1e-6) instead of an integer +1 step.
// Time O(n * log(maxGap / eps)), Space O(1).
function stationsNeeded(arr, d) {
    let cnt = 0;
    for (let i = 0; i + 1 < arr.length; i++) {
        const gap = arr[i + 1] - arr[i];
        let inBetween = Math.floor(gap / d);
        if (gap === inBetween * d) inBetween--;       // exact multiple -> one fewer station needed
        cnt += inBetween;
    }
    return cnt;
}

function minMaxDist(arr, k) {
    let low = 0, high = 0;
    for (let i = 0; i + 1 < arr.length; i++) high = Math.max(high, arr[i + 1] - arr[i]);
    const eps = 1e-6;
    while (high - low > eps) {
        const mid = (low + high) / 2;
        if (stationsNeeded(arr, mid) <= k) high = mid;   // achievable: try smaller
        else low = mid;                                   // not achievable: go larger
    }
    return high;
}

function main() {
    const a = [1, 7];
    console.log('Brute : ' + minMaxDistBrute(a, 2).toFixed(5));
    console.log('Heap  : ' + minMaxDistHeap(a, 2).toFixed(5));
    console.log('Binary: ' + minMaxDist(a, 2).toFixed(5));
    const b = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10];
    console.log('10 stations, k=9 -> ' + minMaxDistHeap(b, 9).toFixed(5) + ' ' + minMaxDist(b, 9).toFixed(5));
}

module.exports = { minMaxDistBrute, minMaxDistHeap, minMaxDist };
if (require.main === module) main();
