'use strict';
// #120 Reverse Pairs: pairs i < j with nums[i] > 2 * nums[j].
// Full walkthrough: src/main/java/a2z/m03_arrays/hard/P120_ReversePairs.java
// (2 * nums[j] can overflow a Java int; JS numbers are exact far beyond that.)

// APPROACH 1 — BRUTE: check every pair. Time O(n^2), Space O(1).
function reversePairsBrute(nums) {
    let cnt = 0;
    for (let i = 0; i < nums.length; i++) for (let j = i + 1; j < nums.length; j++) if (nums[i] > 2 * nums[j]) cnt++;
    return cnt;
}

// APPROACH 2 — OPTIMAL: merge sort with a SEPARATE counting pass before each merge.
// The condition a[i] > 2*a[j] isn't the merge's comparison, so count first: both halves are
// sorted, so as i moves right in the left half, the pointer into the right half only moves
// forward (a bigger a[i] pairs with at least as many). Then merge as usual.
// Time O(n log n), Space O(n).
function reversePairs(nums) {
    const a = [...nums];
    const sortCount = (low, high) => {
        if (low >= high) return 0;
        const mid = (low + high) >>> 1;
        let cnt = sortCount(low, mid) + sortCount(mid + 1, high);
        let right = mid + 1;                          // first right index NOT paired with a[i]
        for (let i = low; i <= mid; i++) {
            while (right <= high && a[i] > 2 * a[right]) right++;
            cnt += right - (mid + 1);
        }
        const temp = [];
        let l = low, r = mid + 1;
        while (l <= mid && r <= high) temp.push(a[l] <= a[r] ? a[l++] : a[r++]);
        while (l <= mid) temp.push(a[l++]);
        while (r <= high) temp.push(a[r++]);
        temp.forEach((v, k) => { a[low + k] = v; });
        return cnt;
    };
    return sortCount(0, a.length - 1);
}

function main() {
    const a = [1, 3, 2, 3, 1], big = Array(6).fill(2147483647);
    console.log('Brute  : ' + reversePairsBrute(a));
    console.log('Optimal: ' + reversePairs(a));
    console.log('Overflow-safe: ' + reversePairs(big));
}

module.exports = { reversePairsBrute, reversePairs };
if (require.main === module) main();
