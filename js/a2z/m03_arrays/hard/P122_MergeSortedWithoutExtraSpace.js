'use strict';
// #122 Merge two sorted arrays without extra space
// Full walkthrough: src/main/java/a2z/m03_arrays/hard/P122_MergeSortedWithoutExtraSpace.java
const { show } = require('../../../lib/show');
const byNum = (a, b) => a - b;

// Variant A (LeetCode 88): nums1 has m real values followed by n free slots.

// APPROACH 1 — BRUTE: merge into a temp array, then copy back. Time O(m+n), Space O(m+n).
function mergeBrute(nums1, m, nums2, n) {
    const temp = [];
    let i = 0, j = 0;
    while (i < m && j < n) temp.push(nums1[i] <= nums2[j] ? nums1[i++] : nums2[j++]);
    while (i < m) temp.push(nums1[i++]);
    while (j < n) temp.push(nums2[j++]);
    temp.forEach((v, k) => { nums1[k] = v; });
}

// APPROACH 2 — OPTIMAL: fill from the BACK. The largest remaining value belongs in the last
// free slot, and writing at the back never overwrites an unread nums1 value.
// Time O(m + n), Space O(1).
function merge(nums1, m, nums2, n) {
    let i = m - 1, j = n - 1, k = m + n - 1;
    while (j >= 0) nums1[k--] = i >= 0 && nums1[i] > nums2[j] ? nums1[i--] : nums2[j--];
}

// Variant B (Striver): both arrays are full; afterwards a holds the smallest values, b the rest.

// Swap + sort: while a's largest is bigger than b's smallest, swap them (walking a from the
// end, b from the start); then sort each array. Time O(min(n,m) + n log n + m log m), Space O(1).
function mergeTwoFullSwapSort(a, b) {
    for (let i = a.length - 1, j = 0; i >= 0 && j < b.length && a[i] > b[j]; i--, j++) [a[i], b[j]] = [b[j], a[i]];
    a.sort(byNum);
    b.sort(byNum);
}

// Gap method (Shell-sort idea): treat a ++ b as one virtual array of length len. Compare
// elements gap apart and swap if out of order; gap starts at ceil(len/2) and halves (ceil)
// until a pass with gap 1 finishes. Time O((n+m) log(n+m)), Space O(1).
function mergeTwoFullGap(a, b) {
    const n = a.length, len = n + b.length;
    const get = x => (x < n ? a[x] : b[x - n]);
    const set = (x, v) => { if (x < n) a[x] = v; else b[x - n] = v; };
    let gap = Math.ceil(len / 2);
    while (gap > 0) {
        for (let left = 0, right = gap; right < len; left++, right++) {
            const vl = get(left), vr = get(right);
            if (vl > vr) { set(left, vr); set(right, vl); }
        }
        if (gap === 1) break;
        gap = Math.ceil(gap / 2);
    }
}

function main() {
    const n1 = [1, 4, 7, 0, 0], n2 = [2, 5], t1 = [1, 4, 7, 0, 0];
    mergeBrute(t1, 3, n2, 2);
    merge(n1, 3, n2, 2);
    console.log('Temp array : ' + show(t1));
    console.log('From back  : ' + show(n1));
    const a = [1, 4, 8, 10], b = [2, 3, 9];
    mergeTwoFullSwapSort(a, b);
    console.log('Swap+sort  : ' + show(a) + ' ' + show(b));
    const c = [1, 4, 8, 10], d = [2, 3, 9];
    mergeTwoFullGap(c, d);
    console.log('Gap method : ' + show(c) + ' ' + show(d));
}

module.exports = { mergeBrute, merge, mergeTwoFullSwapSort, mergeTwoFullGap };
if (require.main === module) main();
