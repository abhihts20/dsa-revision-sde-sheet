package a2z.m05_binarysearch.faqs;

/**
 * =====================================================================================
 * #155 Kth element of 2 sorted arrays
 * https://takeuforward.org/practice/dsa/kth-element-of-2-sorted-arrays
 * =====================================================================================
 *
 * PROBLEM
 *   Return the k-th smallest element (1-based) in the merged order of two sorted arrays.
 *     Input : a = [1, 4, 8], b = [2, 3, 9], k = 4  ->  Output: 4   (merged 1 2 3 4 8 9)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Relation to #154: "Same partition idea, but the LEFT side has exactly k elements
 *    instead of half. The answer is max(l1, l2) of the valid partition."
 * 2. The extra twist: the range of cut1 is constrained.
 *    - cut1 >= max(0, k - m): b can contribute at most m elements.
 *    - cut1 <= min(k, n): a can't contribute more than k or more than its size.
 * 3. Approaches at a glance:
 *    | Approach                       | Time              | Space |
 *    |--------------------------------|-------------------|-------|
 *    | Two-pointer merge to k         | O(k)              | O(1)  |
 *    | Binary search on partition     | O(log(min(n,m)))  | O(1)  |
 * =====================================================================================
 */
public class P155_KthElementOfTwoSortedArrays {

    // =================================================================================
    // * APPROACH 1 — BRUTE/BETTER: merge with two pointers, stop at the k-th element
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk both arrays with two pointers like a merge, taking the smaller head each
    // ?    time, and return the k-th element taken. O(k) time, O(1) space."
    //
    // * DRY RUN (k = 4): take 1, 2, 3, 4 -> 4th = 4
    // * COMPLEXITY: Time O(k), Space O(1).
    // =================================================================================
    static int kthMerge(int[] a, int[] b, int k) {
        int i = 0, j = 0, cnt = 0;
        while (true) {
            int v;
            if (j >= b.length || (i < a.length && a[i] <= b[j])) v = a[i++];
            else v = b[j++];
            if (++cnt == k) return v;
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on how many elements come from a
    // =================================================================================
    // ? INTUITION
    // ?   The first k merged elements = cut1 from a + cut2 = k - cut1 from b.
    // ?   Valid iff l1 <= r2 and l2 <= r1; then the k-th element = max(l1, l2).
    // ?   Search cut1 in [max(0, k - m), min(k, n)] on the smaller array.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This is the median-partition technique with the left part fixed at k elements.
    // ?    I binary search cut1, how many of the first k come from the smaller array, so
    // ?    cut2 = k - cut1 come from the other. cut1 can't be less than k - m, because the
    // ?    other array has only m elements, and can't exceed min(k, n). Using the boundary
    // ?    elements l1, r1, l2, r2: if l1 > r2 I took too many from the first array; if
    // ?    l2 > r1, too few. When it's valid, the k-th element is the larger of l1 and l2.
    // ?    O(log(min(n, m)))."
    //
    // * DRY RUN (a = [1, 4, 8], b = [2, 3, 9], k = 4)   range cut1 in [1, 3]
    //   low high cut1 cut2 | l1 r1 | l2 r2 | check          | action
    //    1    3    2    2  |  4  8 |  3  9 | 4<=9 ✓, 3<=8 ✓ | valid -> max(4,3) = 4
    //
    // * COMPLEXITY: Time O(log(min(n, m))), Space O(1).
    // =================================================================================
    static int kth(int[] a, int[] b, int k) {
        if (a.length > b.length) return kth(b, a, k);       // binary search the smaller array
        int n = a.length, m = b.length;
        int low = Math.max(0, k - m), high = Math.min(k, n);
        while (low <= high) {
            int cut1 = (low + high) >>> 1;
            int cut2 = k - cut1;
            int l1 = cut1 > 0 ? a[cut1 - 1] : Integer.MIN_VALUE;
            int r1 = cut1 < n ? a[cut1] : Integer.MAX_VALUE;
            int l2 = cut2 > 0 ? b[cut2 - 1] : Integer.MIN_VALUE;
            int r2 = cut2 < m ? b[cut2] : Integer.MAX_VALUE;
            if (l1 <= r2 && l2 <= r1) return Math.max(l1, l2);   // valid partition
            if (l1 > r2) high = cut1 - 1;                         // too many from a
            else low = cut1 + 1;                                  // too few from a
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {1, 4, 8}, b = {2, 3, 9};
        System.out.println("Merge    : " + kthMerge(a, b, 4));                    // 4
        System.out.println("Partition: " + kth(a, b, 4) + " " + kth(a, b, 6) + " " + kth(a, b, 1)); // 4 9 1
    }
}
