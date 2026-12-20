'use strict';
// #152 Book Allocation: give m students CONTIGUOUS blocks of books; minimise the maximum pages.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P152_BookAllocation.java
// Same engine as #150 and #157: "minimise the largest chunk" -> binary search the limit.

function studentsNeeded(pages, limit) {
    let students = 1, cur = 0;
    for (const p of pages) {
        if (cur + p > limit) { students++; cur = p; }
        else cur += p;
    }
    return students;
}

// APPROACH 1 — BRUTE: try every limit from max(pages) to sum(pages). Time O((sum - max) * n).
function allocateLinear(pages, m) {
    if (m > pages.length) return -1;
    const max = Math.max(...pages), sum = pages.reduce((a, b) => a + b, 0);
    for (let lim = max; lim <= sum; lim++) if (studentsNeeded(pages, lim) <= m) return lim;
    return sum;
}

// APPROACH 2 — OPTIMAL: binary search the page limit. A bigger limit never needs more
// students (monotonic). Time O(n log(sum - max)), Space O(1).
function allocate(pages, m) {
    if (m > pages.length) return -1;                  // someone would get no book
    let low = Math.max(...pages), high = pages.reduce((a, b) => a + b, 0), ans = high;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (studentsNeeded(pages, mid) <= m) { ans = mid; high = mid - 1; }   // try tighter
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [10, 20, 30, 40];
    console.log('Linear: ' + allocateLinear(a, 2));
    console.log('Binary: ' + allocate(a, 2) + ' ' + allocate([25, 46, 28, 49, 24], 4) + ' ' + allocate(a, 5));
}

module.exports = { allocateLinear, allocate };
if (require.main === module) main();
