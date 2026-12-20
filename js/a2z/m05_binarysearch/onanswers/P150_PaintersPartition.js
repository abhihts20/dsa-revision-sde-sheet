'use strict';
// #150 Painter's Partition: A painters paint CONTIGUOUS blocks of boards (C = board lengths),
// B time units per unit length. Minimise the finishing time (the largest block * B), mod 10000003.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P150_PaintersPartition.java

const MOD = 10000003;

// paintersNeeded(limit): give boards to the current painter until the next would exceed limit.
function paintersNeeded(c, limit) {
    let painters = 1, cur = 0;
    for (const len of c) {
        if (cur + len > limit) { painters++; cur = len; }
        else cur += len;
    }
    return painters;
}

// APPROACH 1 — BRUTE: try every possible max block length from max(C) to sum(C).
// Time O((sum - max) * n).
function paintLinear(a, b, c) {
    const max = Math.max(...c), sum = c.reduce((x, y) => x + y, 0);
    for (let lim = max; lim <= sum; lim++) if (paintersNeeded(c, lim) <= a) return ((lim % MOD) * (b % MOD)) % MOD;
    return ((sum % MOD) * (b % MOD)) % MOD;
}

// APPROACH 2 — OPTIMAL: binary search the max block length (same as Book Allocation / Split
// Array Largest Sum). Take the modulo only on the final answer, never during the search.
// Time O(n log(sum - max)), Space O(1).
function paint(a, b, c) {
    let low = Math.max(...c), high = c.reduce((x, y) => x + y, 0), ans = high;
    while (low <= high) {
        const mid = low + Math.floor((high - low) / 2);
        if (paintersNeeded(c, mid) <= a) { ans = mid; high = mid - 1; }
        else low = mid + 1;
    }
    return ((ans % MOD) * (b % MOD)) % MOD;
}

function main() {
    const c = [10, 20, 30, 40];
    console.log('Linear: ' + paintLinear(2, 1, c));
    console.log('Binary: ' + paint(2, 1, c) + ' ' + paint(2, 5, [1, 10]));
}

module.exports = { paintLinear, paint };
if (require.main === module) main();
