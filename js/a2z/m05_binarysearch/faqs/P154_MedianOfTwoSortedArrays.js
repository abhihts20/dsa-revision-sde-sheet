'use strict';
// #154 Median of 2 sorted arrays
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P154_MedianOfTwoSortedArrays.java

// APPROACH 1 — BRUTE: merge fully, pick the middle. Time O(n+m), Space O(n+m).
function medianMerge(a, b) {
    const merged = [...a, ...b].sort((x, y) => x - y);
    const t = merged.length, h = Math.floor(t / 2);
    return t % 2 === 1 ? merged[h] : (merged[h - 1] + merged[h]) / 2;
}

// APPROACH 2 — BETTER: two-pointer merge without storing; stop at the middle positions.
// Time O(n+m), Space O(1).
function medianTwoPointers(a, b) {
    const n = a.length, m = b.length, t = n + m;
    const idx2 = Math.floor(t / 2), idx1 = idx2 - 1;
    let el1 = -1, el2 = -1, cnt = 0, i = 0, j = 0;
    while (cnt <= idx2) {
        const v = j >= m || (i < n && a[i] <= b[j]) ? a[i++] : b[j++];
        if (cnt === idx1) el1 = v;
        if (cnt === idx2) el2 = v;
        cnt++;
    }
    return t % 2 === 1 ? el2 : (el1 + el2) / 2;
}

// APPROACH 3 — OPTIMAL: binary search the PARTITION of the smaller array. Choose cut1 elements
// from a and cut2 = left - cut1 from b so that the left halves hold exactly half the values.
// The partition is valid when every left element is <= every right element:
// max(l1, l2) <= min(r1, r2). If l1 > r2, too many came from a (move cut1 left); else too few.
// Time O(log(min(n, m))), Space O(1).
function median(a, b) {
    if (a.length > b.length) return median(b, a);
    const n = a.length, m = b.length, left = Math.floor((n + m + 1) / 2);
    let low = 0, high = n;
    while (low <= high) {
        const cut1 = (low + high) >> 1, cut2 = left - cut1;
        const l1 = cut1 > 0 ? a[cut1 - 1] : -Infinity, r1 = cut1 < n ? a[cut1] : Infinity;
        const l2 = cut2 > 0 ? b[cut2 - 1] : -Infinity, r2 = cut2 < m ? b[cut2] : Infinity;
        if (l1 <= r2 && l2 <= r1) {
            if ((n + m) % 2 === 1) return Math.max(l1, l2);
            return (Math.max(l1, l2) + Math.min(r1, r2)) / 2;
        } else if (l1 > r2) high = cut1 - 1;
        else low = cut1 + 1;
    }
    return 0;                                         // unreachable for valid input
}

function main() {
    const a = [1, 3], b = [2, 7, 9];
    console.log('Merge       : ' + medianMerge(a, b).toFixed(1));
    console.log('Two pointers: ' + medianTwoPointers(a, b).toFixed(1));
    console.log('Partition   : ' + median(a, b).toFixed(1) + ' ' + median([1, 2], [3, 4]).toFixed(1));
}

module.exports = { medianMerge, medianTwoPointers, median };
if (require.main === module) main();
