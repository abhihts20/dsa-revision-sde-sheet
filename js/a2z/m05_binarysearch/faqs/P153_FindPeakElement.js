'use strict';
// #153 Find peak element: any index i with arr[i] greater than its neighbours (ends count as -inf).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P153_FindPeakElement.java

// APPROACH 1 — BRUTE: check every element against its neighbours. Time O(n).
function peakLinear(arr) {
    const n = arr.length;
    for (let i = 0; i < n; i++) {
        if ((i === 0 || arr[i] > arr[i - 1]) && (i === n - 1 || arr[i] > arr[i + 1])) return i;
    }
    return -1;
}

// APPROACH 2 — OPTIMAL: binary search on the slope. If arr[mid] < arr[mid+1] we are going
// uphill, so a peak exists to the right; otherwise mid is a peak or a peak lies to its left.
// Time O(log n), Space O(1).
function peak(arr) {
    let low = 0, high = arr.length - 1;
    while (low < high) {
        const mid = low + ((high - low) >> 1);
        if (arr[mid] < arr[mid + 1]) low = mid + 1;
        else high = mid;
    }
    return low;
}

function main() {
    const a = [1, 3, 20, 4, 1, 0];
    console.log('Linear: ' + peakLinear(a));
    console.log('Binary: ' + peak(a) + ' ' + peak([1, 2, 3, 4, 5]));
}

module.exports = { peakLinear, peak };
if (require.main === module) main();
