package a2z.m05_binarysearch.faqs;

/**
 * =====================================================================================
 * #154 Median of 2 sorted arrays
 * https://takeuforward.org/practice/dsa/median-of-2-sorted-arrays
 * =====================================================================================
 *
 * PROBLEM
 *   Return the median of all elements of two sorted arrays (average of the two middle
 *   values if the total length is even).
 *     Input : a = [1, 3], b = [2, 7, 9]  ->  Output: 3.0     (merged 1 2 3 7 9)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    "Brute: merge into a new array, O(n+m) time and space. Better: merge with two
 *     pointers but only COUNT up to the middle, O(n+m) time and O(1) space. Optimal:
 *     binary search on how many elements the LEFT HALF takes from the smaller array,
 *     O(log(min(n, m)))."
 *
 * 2. KEY INSIGHT (optimal):
 *    "The median splits the merged array into a left half and a right half of known
 *     sizes. Choose how many elements (cut1) come from array a; then cut2 = half - cut1
 *     come from b. The split is valid iff
 *         l1 <= r2  and  l2 <= r1
 *     where l1/r1 are the elements just left/right of the cut in a, and l2/r2 in b.
 *     If l1 > r2, I took too many from a -> move left. If l2 > r1 -> move right."
 *
 *      a:  ... l1 | r1 ...
 *      b:  ... l2 | r2 ...
 *      left half = everything left of the bars; valid if max(left) <= min(right).
 *
 * 3. Approaches at a glance:
 *    | Approach                       | Time               | Space   |
 *    |--------------------------------|--------------------|---------|
 *    | Merge into new array           | O(n+m)             | O(n+m)  |
 *    | Two pointers, stop at middle   | O(n+m)             | O(1)    |
 *    | Binary search on the partition | O(log(min(n,m)))   | O(1)    |
 * =====================================================================================
 */
public class P154_MedianOfTwoSortedArrays {

    // =================================================================================
    // * APPROACH 1 — BRUTE: merge fully, pick the middle
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Merge both arrays into one sorted array with the merge step of merge sort. If the
    // ?    total length is odd, return the middle element; if even, the average of the two
    // ?    middle elements. O(n+m) time and space."
    //
    // * DRY RUN: merged [1,2,3,7,9], total 5 (odd) -> index 2 -> 3.0
    // * COMPLEXITY: Time O(n+m), Space O(n+m).
    // =================================================================================
    static double medianMerge(int[] a, int[] b) {
        int n = a.length, m = b.length;
        int[] merged = new int[n + m];
        int i = 0, j = 0, k = 0;
        while (i < n && j < m) merged[k++] = a[i] <= b[j] ? a[i++] : b[j++];
        while (i < n) merged[k++] = a[i++];
        while (j < m) merged[k++] = b[j++];
        int t = n + m;
        if (t % 2 == 1) return merged[t / 2];
        return (merged[t / 2 - 1] + (double) merged[t / 2]) / 2.0;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: two-pointer merge without storing, stop at the middle
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I don't need the whole merged array, just the elements at positions t/2 - 1 and
    // ?    t/2. I run the merge with a counter and record those two values as they pass by.
    // ?    O(n+m) time but O(1) space."
    //
    // * DRY RUN (t = 5, need idx 1 and 2): taken 1 (idx0), 2 (idx1 -> el1), 3 (idx2 -> el2)
    //   odd -> el2 = 3.0
    //
    // * COMPLEXITY: Time O(n+m), Space O(1).
    // =================================================================================
    static double medianTwoPointers(int[] a, int[] b) {
        int n = a.length, m = b.length, t = n + m;
        int idx2 = t / 2, idx1 = idx2 - 1;           // the two middle positions
        int el1 = -1, el2 = -1, cnt = 0, i = 0, j = 0;
        while (cnt <= idx2) {
            int v;
            if (j >= m || (i < n && a[i] <= b[j])) v = a[i++];
            else v = b[j++];
            if (cnt == idx1) el1 = v;
            if (cnt == idx2) el2 = v;
            cnt++;
        }
        if (t % 2 == 1) return el2;
        return (el1 + (double) el2) / 2.0;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search on the partition of the smaller array
    // =================================================================================
    // ? INTUITION
    // ?   Let a be the SMALLER array (swap if needed) so the binary search range [0, n] is
    // ?   small and cut2 never goes negative. left = (n + m + 1) / 2 = size of the left half
    // ?   (the extra element goes left for odd totals).
    // ?   For cut1 in [0, n]: cut2 = left - cut1.
    // ?     l1 = a[cut1-1] (or -inf), r1 = a[cut1] (or +inf)
    // ?     l2 = b[cut2-1] (or -inf), r2 = b[cut2] (or +inf)
    // ?   Valid partition: l1 <= r2 && l2 <= r1. Then
    // ?     odd total : median = max(l1, l2)
    // ?     even total: median = (max(l1, l2) + min(r1, r2)) / 2
    // ?   If l1 > r2: too many from a -> high = cut1 - 1. Else (l2 > r1): low = cut1 + 1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The median divides the combined array into two halves. If I decide how many
    // ?    elements the left half takes from the first array, the number from the second
    // ?    is fixed, because the left half's size is (n + m + 1) / 2. So I binary search
    // ?    on that count over the smaller array. For a cut, I look at the four boundary
    // ?    elements: l1 and r1 around the cut in the first array, l2 and r2 in the second.
    // ?    The partition is correct when l1 <= r2 and l2 <= r1, meaning everything on the
    // ?    left is <= everything on the right. If l1 > r2, I took too many from the first
    // ?    array, so I move left; otherwise I move right. Out-of-range boundaries are
    // ?    treated as minus or plus infinity. Once valid, the median is max(l1, l2) for an
    // ?    odd total, or the average of max(l1, l2) and min(r1, r2) for an even total. Time
    // ?    is O(log(min(n, m)))."
    //
    // * DRY RUN (a = [1, 3], b = [2, 7, 9])  n = 2, m = 3, left = 3
    //   low high cut1 cut2 | l1  r1  | l2  r2 | check            | action
    //    0   2    1    2   |  1   3  |  7   9 | l2(7) > r1(3)    | low = 2
    //    2   2    2    1   |  3  +inf|  2   7 | 3<=7 ✓ , 2<=inf ✓ -> valid
    //   total odd -> median = max(l1, l2) = max(3, 2) = 3.0
    //
    // * COMPLEXITY: Time O(log(min(n, m))), Space O(1).
    // =================================================================================
    static double median(int[] a, int[] b) {
        if (a.length > b.length) return median(b, a);        // binary search the smaller one
        int n = a.length, m = b.length;
        int left = (n + m + 1) / 2;                          // size of the left half
        int low = 0, high = n;
        while (low <= high) {
            int cut1 = (low + high) >>> 1;                   // elements taken from a
            int cut2 = left - cut1;                          // elements taken from b
            int l1 = cut1 > 0 ? a[cut1 - 1] : Integer.MIN_VALUE;
            int r1 = cut1 < n ? a[cut1] : Integer.MAX_VALUE;
            int l2 = cut2 > 0 ? b[cut2 - 1] : Integer.MIN_VALUE;
            int r2 = cut2 < m ? b[cut2] : Integer.MAX_VALUE;
            if (l1 <= r2 && l2 <= r1) {                      // correct partition
                if ((n + m) % 2 == 1) return Math.max(l1, l2);
                return (Math.max(l1, l2) + (double) Math.min(r1, r2)) / 2.0;
            } else if (l1 > r2) {
                high = cut1 - 1;                             // took too many from a
            } else {
                low = cut1 + 1;                              // took too few from a
            }
        }
        return 0;                                            // unreachable for valid input
    }

    public static void main(String[] args) {
        int[] a = {1, 3}, b = {2, 7, 9};
        System.out.println("Merge       : " + medianMerge(a, b));                 // 3.0
        System.out.println("Two pointers: " + medianTwoPointers(a, b));           // 3.0
        System.out.println("Partition   : " + median(a, b) + " " + median(new int[]{1, 2}, new int[]{3, 4})); // 3.0 2.5
    }
}
