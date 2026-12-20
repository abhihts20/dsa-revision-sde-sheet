'use strict';
// #149 Kth Missing Positive Number (arr strictly increasing positive integers)
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P149_KthMissingPositive.java

// APPROACH 1 — BRUTE: every array value <= k occupies a slot before the answer, pushing the
// answer one further. Time O(n), Space O(1).
function kthMissingLinear(arr, k) {
    for (const x of arr) {
        if (x <= k) k++;
        else break;
    }
    return k;
}

// APPROACH 2 — OPTIMAL: binary search on the missing count.
// With nothing missing, arr[i] would equal i + 1, so missing(i) = arr[i] - (i + 1) counts the
// missing positives before arr[i]; it never decreases. After the search, high is the last
// index with missing(high) < k, and the answer is arr[high] + (k - missing(high)) = high+1+k
// = low + k (also correct when high = -1).
// Example [2,3,4,7,11], k=5: missing = [1,1,1,3,6] -> high = 3 -> 3 + 1 + 5 = 9. Time O(log n).
function kthMissing(arr, k) {
    let low = 0, high = arr.length - 1;
    while (low <= high) {
        const mid = low + ((high - low) >> 1);
        if (arr[mid] - (mid + 1) < k) low = mid + 1;  // the k-th missing is further right
        else high = mid - 1;
    }
    return low + k;
}

function main() {
    const a = [2, 3, 4, 7, 11];
    console.log('Linear: ' + kthMissingLinear(a, 5));
    console.log('Binary: ' + kthMissing(a, 5) + ' ' + kthMissing([1, 2, 3, 4], 2));
}

module.exports = { kthMissingLinear, kthMissing };
if (require.main === module) main();
