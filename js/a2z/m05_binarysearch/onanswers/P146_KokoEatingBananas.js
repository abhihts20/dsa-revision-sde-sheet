'use strict';
// #146 Koko eating bananas: the minimum speed k so that all piles are eaten within h hours
// (each hour she eats up to k bananas from ONE pile).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P146_KokoEatingBananas.java

// hours(k) = sum over piles of ceil(pile / k).
const hours = (piles, k) => piles.reduce((t, p) => t + Math.floor((p + k - 1) / k), 0);

// APPROACH 1 — BRUTE: try every speed from 1 to max(pile). Time O(max * n).
function minSpeedLinear(piles, h) {
    const max = Math.max(...piles);
    for (let k = 1; k <= max; k++) if (hours(piles, k) <= h) return k;
    return max;
}

// APPROACH 2 — OPTIMAL: binary search on the speed in [1, max]; a faster speed never needs
// more hours, so feasibility is monotonic. Example [3,6,7,11], h=8: k=4 -> 1+2+2+3 = 8 hours ok,
// k=3 -> 1+2+3+4 = 10 too many -> 4. Time O(n log max), Space O(1).
function minSpeed(piles, h) {
    let low = 1, high = Math.max(...piles), ans = high;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (hours(piles, mid) <= h) { ans = mid; high = mid - 1; }   // feasible; try slower
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [3, 6, 7, 11];
    console.log('Linear: ' + minSpeedLinear(a, 8));
    console.log('Binary: ' + minSpeed(a, 8));
}

module.exports = { minSpeedLinear, minSpeed };
if (require.main === module) main();
