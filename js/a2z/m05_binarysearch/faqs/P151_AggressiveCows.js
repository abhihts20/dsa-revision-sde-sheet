'use strict';
// #151 Aggressive Cows: place k cows in stalls so the minimum distance between any two is max.
// Full walkthrough: src/main/java/a2z/m05_binarysearch/faqs/P151_AggressiveCows.java

// canPlace(d): greedily put a cow in the first stall, then each next stall at least d away.
function canPlace(s, d, k) {
    let cows = 1, last = s[0];
    for (let i = 1; i < s.length && cows < k; i++) {
        if (s[i] - last >= d) { cows++; last = s[i]; }
    }
    return cows >= k;
}

// APPROACH 1 — BRUTE: try every distance upward; stop at the first infeasible one.
function aggressiveCowsLinear(stalls, k) {
    const s = [...stalls].sort((a, b) => a - b);
    const limit = s[s.length - 1] - s[0];
    for (let d = 1; d <= limit; d++) if (!canPlace(s, d, k)) return d - 1;
    return limit;
}

// APPROACH 2 — OPTIMAL: "maximise the minimum" -> binary search the distance. Feasibility is
// monotonic (if d works, every smaller d works). Time O(n log n + n log(max - min)).
function aggressiveCows(stalls, k) {
    const s = [...stalls].sort((a, b) => a - b);
    let low = 1, high = s[s.length - 1] - s[0], ans = 0;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (canPlace(s, mid, k)) { ans = mid; low = mid + 1; }   // achievable; try bigger
        else high = mid - 1;
    }
    return ans;
}

function main() {
    const a = [1, 2, 4, 8, 9];
    console.log('Linear: ' + aggressiveCowsLinear(a, 3));
    console.log('Binary: ' + aggressiveCows(a, 3) + ' ' + aggressiveCows([0, 3, 4, 7, 10, 9], 4));
}

module.exports = { aggressiveCowsLinear, aggressiveCows };
if (require.main === module) main();
