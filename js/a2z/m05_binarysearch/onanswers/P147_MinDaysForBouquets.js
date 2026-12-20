'use strict';
// #147 Minimum days to make M bouquets of K ADJACENT bloomed roses (nums[i] = bloom day).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P147_MinDaysForBouquets.java

// possible(day): walk the roses counting runs of bloomed (<= day) adjacent roses; every run
// of k makes one bouquet.
function possible(nums, day, m, k) {
    let run = 0, bouquets = 0;
    for (const bloom of nums) {
        if (bloom <= day) {
            if (++run === k) { bouquets++; run = 0; }
        } else run = 0;                               // an unbloomed rose breaks adjacency
    }
    return bouquets >= m;
}

// APPROACH 1 — BRUTE: check every day from min to max bloom day. Time O((max - min) * n).
function minDaysLinear(nums, m, k) {
    if (m * k > nums.length) return -1;               // not enough roses at all
    for (let day = Math.min(...nums); day <= Math.max(...nums); day++) if (possible(nums, day, m, k)) return day;
    return -1;
}

// APPROACH 2 — OPTIMAL: binary search on the day; waiting longer never hurts (monotonic).
// Time O(n log(max - min)), Space O(1).
function minDays(nums, m, k) {
    if (m * k > nums.length) return -1;
    let low = Math.min(...nums), high = Math.max(...nums), ans = -1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (possible(nums, mid, m, k)) { ans = mid; high = mid - 1; }   // try an earlier day
        else low = mid + 1;
    }
    return ans;
}

function main() {
    const a = [1, 10, 3, 10, 2];
    console.log('Linear: ' + minDaysLinear(a, 3, 1));
    console.log('Binary: ' + minDays(a, 3, 1) + ' ' + minDays(a, 3, 2));
    console.log('Binary: ' + minDays([7, 7, 7, 7, 13, 11, 12, 7], 2, 3));
}

module.exports = { minDaysLinear, minDays };
if (require.main === module) main();
