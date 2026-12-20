'use strict';
// #102 Majority Element-I: the element appearing more than n/2 times (guaranteed to exist).
// Full walkthrough: src/main/java/a2z/m03_arrays/medium/P102_MajorityElementI.java

// APPROACH 1 — BRUTE: count every element with an inner loop. Time O(n^2), Space O(1).
function majorityBrute(nums) {
    for (const x of nums) {
        if (nums.filter(y => y === x).length > Math.floor(nums.length / 2)) return x;
    }
    return -1;
}

// APPROACH 2 — BETTER: Map frequency count; return as soon as a count crosses n/2.
// Time O(n) average, Space O(n).
function majorityHash(nums) {
    const cnt = new Map();
    for (const x of nums) {
        const c = (cnt.get(x) || 0) + 1;
        cnt.set(x, c);
        if (c > Math.floor(nums.length / 2)) return x;
    }
    return -1;
}

// APPROACH 3 — OPTIMAL: Moore's Voting Algorithm
// Intuition: pair each majority vote against a different element; every such pair cancels.
// The majority has more than half the votes, so it can't be fully cancelled and survives
// as the final candidate. cnt = net votes of the current candidate el.
// Example [3,1,3,3,2]: el=3 cnt1 -> 1 cancels (0) -> el=3 cnt1 -> 3 cnt2 -> 2 cnt1 -> 3.
// Time O(n), Space O(1). (The verification pass matters only if a majority might not exist.)
function majorityMoore(nums) {
    let cnt = 0, el = 0;
    for (const x of nums) {
        if (cnt === 0) { el = x; cnt = 1; }           // no leader -> x takes over
        else if (x === el) cnt++;                     // a vote for the candidate
        else cnt--;                                   // cancels one candidate vote
    }
    const verify = nums.filter(x => x === el).length;
    return verify > Math.floor(nums.length / 2) ? el : -1;
}

function main() {
    const a = [3, 1, 3, 3, 2], b = [7, 7, 5, 7, 5, 1, 5, 7, 5, 5, 7, 7, 5, 5, 5, 5];
    console.log('Brute : ' + majorityBrute(a) + ' ' + majorityBrute(b));
    console.log('Hash  : ' + majorityHash(a) + ' ' + majorityHash(b));
    console.log('Moore : ' + majorityMoore(a) + ' ' + majorityMoore(b));
}

module.exports = { majorityBrute, majorityHash, majorityMoore };
if (require.main === module) main();
