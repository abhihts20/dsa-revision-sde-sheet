'use strict';
// #155 Kth element of 2 sorted arrays (1-based k)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P155_KthElementOfTwoSortedArrays.java

// APPROACH 1 — BRUTE/BETTER: merge with two pointers and stop at the k-th element. Time O(k).
function kthMerge(a, b, k) {
    let i = 0, j = 0, cnt = 0;
    for (;;) {
        const v = j >= b.length || (i < a.length && a[i] <= b[j]) ? a[i++] : b[j++];
        if (++cnt === k) return v;
    }
}

// APPROACH 2 — OPTIMAL: binary search how many of the first k elements come from a (cut1);
// the rest (cut2 = k - cut1) come from b. A valid cut has every left value <= every right value.
// Time O(log(min(n, m))), Space O(1).
function kth(a, b, k) {
    if (a.length > b.length) return kth(b, a, k);
    const n = a.length, m = b.length;
    let low = Math.max(0, k - m), high = Math.min(k, n);
    while (low <= high) {
        const cut1 = (low + high) >> 1, cut2 = k - cut1;
        const l1 = cut1 > 0 ? a[cut1 - 1] : -Infinity, r1 = cut1 < n ? a[cut1] : Infinity;
        const l2 = cut2 > 0 ? b[cut2 - 1] : -Infinity, r2 = cut2 < m ? b[cut2] : Infinity;
        if (l1 <= r2 && l2 <= r1) return Math.max(l1, l2);
        if (l1 > r2) high = cut1 - 1;
        else low = cut1 + 1;
    }
    return -1;
}

function main() {
    const a = [1, 4, 8], b = [2, 3, 9];
    console.log('Merge    : ' + kthMerge(a, b, 4));
    console.log('Partition: ' + kth(a, b, 4) + ' ' + kth(a, b, 6) + ' ' + kth(a, b, 1));
}

module.exports = { kthMerge, kth };
if (require.main === module) main();
