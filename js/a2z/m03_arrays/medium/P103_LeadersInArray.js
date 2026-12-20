'use strict';
// #103 Leaders in an Array: elements strictly greater than everything to their right.
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P103_LeadersInArray.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: compare each element with everything to its right. Time O(n^2).
function leadersBrute(nums) {
    return nums.filter((x, i) => nums.slice(i + 1).every(y => y < x));
}

// APPROACH 2 — OPTIMAL: scan from the right keeping maxRight = max of nums[i+1..n-1].
// nums[i] is a leader exactly when nums[i] > maxRight. Collect right-to-left, then reverse.
// Example [16,17,4,3,5,2]: 2 (max -inf) yes, 5 yes, 3 no, 4 no, 17 yes, 16 no -> [17,5,2].
// Time O(n), Space O(1) extra.
function leaders(nums) {
    const res = [];
    let maxRight = -Infinity;
    for (let i = nums.length - 1; i >= 0; i--) {
        if (nums[i] > maxRight) {
            res.push(nums[i]);
            maxRight = nums[i];
        }
    }
    return res.reverse();
}

function main() {
    const a = [16, 17, 4, 3, 5, 2];
    console.log('Brute  : ' + show(leadersBrute(a)));
    console.log('Optimal: ' + show(leaders(a)));
    console.log('Dupes  : ' + show(leaders([5, 5])));
}

module.exports = { leadersBrute, leaders };
if (require.main === module) main();
