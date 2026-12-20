'use strict';
// #119 Count Inversions: pairs i < j with nums[i] > nums[j].
// Full walkthrough: src/main/java/a2z/m03_arrays/hard/P119_CountInversions.java

// APPROACH 1 — BRUTE: check every pair. Time O(n^2), Space O(1).
function countBrute(nums) {
    let cnt = 0;
    for (let i = 0; i < nums.length; i++) for (let j = i + 1; j < nums.length; j++) if (nums[i] > nums[j]) cnt++;
    return cnt;
}

// APPROACH 2 — OPTIMAL: merge sort with counting.
// Inversions = those inside the left half + inside the right half + "cross" pairs. While
// merging two SORTED halves, when a[right] is taken before a[left], it is smaller than
// a[left] AND every element after it in the left half, so it closes (mid - left + 1)
// cross inversions at once.
// Example merging [2,3,5] and [1,4]: 1 goes first -> 3 inversions (2,3,5 are all > 1).
// Time O(n log n), Space O(n).
function countInversions(nums) {
    const a = [...nums];                              // don't disturb the caller's array
    const sortCount = (low, high) => {
        if (low >= high) return 0;
        const mid = (low + high) >>> 1;
        let cnt = sortCount(low, mid) + sortCount(mid + 1, high);
        const temp = [];
        let left = low, right = mid + 1;
        while (left <= mid && right <= high) {
            if (a[left] <= a[right]) temp.push(a[left++]);
            else { cnt += mid - left + 1; temp.push(a[right++]); }   // a[left..mid] > a[right]
        }
        while (left <= mid) temp.push(a[left++]);
        while (right <= high) temp.push(a[right++]);
        temp.forEach((v, k) => { a[low + k] = v; });
        return cnt;
    };
    return sortCount(0, a.length - 1);
}

function main() {
    const a = [5, 3, 2, 4, 1];
    console.log('Brute     : ' + countBrute(a));
    console.log('Merge sort: ' + countInversions(a));
    console.log('Sorted    : ' + countInversions([1, 2, 3]));
    console.log('Dupes     : ' + countInversions([2, 2, 1]));
}

module.exports = { countBrute, countInversions };
if (require.main === module) main();
