'use strict';
// #117 Majority Element-II: all elements appearing more than n/3 times (at most two exist).
// Full walkthrough: src/main/java/a2z/m03_arrays/hard/P117_MajorityElementII.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: count each distinct value. Time O(n^2), Space O(1).
function majorityBrute(nums) {
    const res = [], third = Math.floor(nums.length / 3);
    for (const x of nums) {
        if (res.includes(x)) continue;
        if (nums.filter(y => y === x).length > third) res.push(x);
        if (res.length === 2) break;                  // at most two answers exist
    }
    return res;
}

// APPROACH 2 — BETTER: Map counts; record a value the moment its count reaches
// floor(n/3) + 1 (the smallest qualifying count). Time O(n), Space O(n).
function majorityHash(nums) {
    const res = [], cnt = new Map(), need = Math.floor(nums.length / 3) + 1;
    for (const x of nums) {
        const c = (cnt.get(x) || 0) + 1;
        cnt.set(x, c);
        if (c === need) res.push(x);                  // just crossed the threshold
        if (res.length === 2) break;
    }
    return res;
}

// APPROACH 3 — OPTIMAL: extended Moore's Voting with two candidates.
// Why at most two: three values each > n/3 would need more than n elements.
// Each time x matches neither candidate, cancel one vote from EACH candidate: three distinct
// values are discarded together, which can never eliminate a true > n/3 element.
// A second pass verifies the survivors. Time O(n), Space O(1).
function majorityMoore(nums) {
    let el1 = null, el2 = null, c1 = 0, c2 = 0;
    for (const x of nums) {
        if (c1 === 0 && x !== el2) { el1 = x; c1 = 1; }        // free slot 1
        else if (c2 === 0 && x !== el1) { el2 = x; c2 = 1; }   // free slot 2
        else if (x === el1) c1++;
        else if (x === el2) c2++;
        else { c1--; c2--; }                                   // three distinct values cancel
    }
    const threshold = Math.floor(nums.length / 3), res = [];
    if (nums.filter(x => x === el1).length > threshold) res.push(el1);
    if (el2 !== el1 && nums.filter(x => x === el2).length > threshold) res.push(el2);
    return res;
}

function main() {
    const a = [2, 2, 1, 3, 1, 1, 2];
    console.log('Brute : ' + show(majorityBrute(a)));
    console.log('Hash  : ' + show(majorityHash(a)));
    console.log('Moore : ' + show(majorityMoore(a)));
    console.log('None  : ' + show(majorityMoore([1, 2, 3])));
    console.log('Single: ' + show(majorityMoore([4, 4, 4])));
}

module.exports = { majorityBrute, majorityHash, majorityMoore };
if (require.main === module) main();
