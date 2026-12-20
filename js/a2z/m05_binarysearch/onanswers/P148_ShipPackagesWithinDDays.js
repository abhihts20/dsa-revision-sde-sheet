'use strict';
// #148 Capacity to Ship Packages Within D Days (packages go in order)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P148_ShipPackagesWithinDDays.java

// daysNeeded(cap): load packages greedily; when the next one doesn't fit, start a new day.
function daysNeeded(weights, cap) {
    let days = 1, load = 0;
    for (const w of weights) {
        if (load + w > cap) { days++; load = w; }
        else load += w;
    }
    return days;
}

// APPROACH 1 — BRUTE: try capacities from max(weights) (the heaviest must fit) up to the total.
// Time O((sum - max) * n).
function shipWithinDaysLinear(weights, days) {
    const max = Math.max(...weights), sum = weights.reduce((a, b) => a + b, 0);
    for (let cap = max; cap <= sum; cap++) if (daysNeeded(weights, cap) <= days) return cap;
    return sum;
}

// APPROACH 2 — OPTIMAL: binary search the capacity in [max, sum]; a bigger ship never needs
// more days. Time O(n log(sum - max)), Space O(1).
function shipWithinDays(weights, days) {
    let low = Math.max(...weights), high = weights.reduce((a, b) => a + b, 0), ans = high;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (daysNeeded(weights, mid) <= days) { ans = mid; high = mid - 1; }   // try smaller
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [3, 2, 2, 4, 1, 4];
    console.log('Linear: ' + shipWithinDaysLinear(a, 3));
    console.log('Binary: ' + shipWithinDays(a, 3) + ' ' + shipWithinDays([1, 2, 3, 4, 5, 6, 7, 8, 9, 10], 5));
}

module.exports = { shipWithinDaysLinear, shipWithinDays };
if (require.main === module) main();
