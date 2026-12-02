package a2z.m03_arrays.hard;

import java.util.Arrays;

/**
 * =====================================================================================
 * #122 Merge two sorted arrays without extra space
 * https://takeuforward.org/practice/dsa/merge-two-sorted-arrays-without-extra-space
 * =====================================================================================
 *
 * PROBLEM
 *   nums1 has length m + n: its first m values are sorted and the rest are 0s
 *   (placeholders). nums2 has n sorted values. Merge nums2 into nums1 IN PLACE so nums1
 *   becomes fully sorted.
 *     Input : nums1 = [1, 4, 7, 0, 0], m = 3, nums2 = [2, 5], n = 2
 *     Output: nums1 = [1, 2, 4, 5, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "nums1 has buffer space at the end?" (Yes, in this version. There's a
 *    harder variant where both arrays are full and must STAY separate (a gets the n
 *    smallest, b the rest), solved with the 'gap' / Shell sort method. Both are covered
 *    below.)
 *
 * 2. Progression:
 *    "Brute: merge into a temp array with two pointers, copy back: O(m+n) time but
 *     O(m+n) space. Optimal for the buffer version: fill nums1 from the BACK with the
 *     larger of the two tails. Nothing gets overwritten before it's read, O(m+n) time,
 *     O(1) space."
 *
 * 3. KEY INSIGHT (buffer version):
 *    "The free space is at the END of nums1, so place the LARGEST elements first,
 *     writing from the end. The write pointer is always at or ahead of the nums1 read
 *     pointer, so unread values are never overwritten."
 *
 * 4. Approaches at a glance:
 *    | Approach                                  | Time               | Space    |
 *    |-------------------------------------------|--------------------|----------|
 *    | Temp array merge                          | O(m+n)             | O(m+n)   |
 *    | Three pointers from the back (optimal)    | O(m+n)             | O(1)     |
 *    | Two full arrays: swap tails + sort        | O((m+n) log(m+n))  | O(1)     |
 *    | Two full arrays: gap method (Shell sort)  | O((m+n) log(m+n))  | O(1)     |
 * =====================================================================================
 */
public class P122_MergeSortedWithoutExtraSpace {

    // =================================================================================
    // * APPROACH 1 — BRUTE: merge into a temp array, then copy back
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The standard merge from merge sort: two pointers over nums1's first m elements
    // ?    and nums2, always taking the smaller, writing into a temp array of size m + n,
    // ?    then copying it into nums1. O(m+n) time but O(m+n) extra space, which the
    // ?    problem forbids."
    //
    // * DRY RUN: [1,4,7] & [2,5] -> 1,2,4,5,7
    // * COMPLEXITY: Time O(m+n), Space O(m+n).
    // =================================================================================
    static void mergeBrute(int[] nums1, int m, int[] nums2, int n) {
        int[] temp = new int[m + n];
        int i = 0, j = 0, k = 0;
        while (i < m && j < n) temp[k++] = nums1[i] <= nums2[j] ? nums1[i++] : nums2[j++];
        while (i < m) temp[k++] = nums1[i++];
        while (j < n) temp[k++] = nums2[j++];
        System.arraycopy(temp, 0, nums1, 0, m + n);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: three pointers, fill from the back
    // =================================================================================
    // ? INTUITION
    // ?   i = last real element of nums1 (m-1), j = last of nums2 (n-1), k = last slot
    // ?   (m+n-1). Repeatedly put the larger of nums1[i] and nums2[j] at k and step back.
    // ?   When nums2 is exhausted, nums1's remaining prefix is already in place. When
    // ?   nums1 is exhausted first, copy nums2's leftovers.
    // ?   Safety: k = i + j + 1 >= i at every step, so we never overwrite an unread nums1
    // ?   element.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the empty slots are at the end of nums1, I merge from the back. I keep i at
    // ?    the last real element of nums1, j at the end of nums2, and k at the very last
    // ?    slot. At each step I write the larger of nums1[i] and nums2[j] into nums1[k] and
    // ?    move that pointer and k back. k is always at least i, so I never overwrite
    // ?    something I haven't read. When j runs out I'm done, because the rest of nums1 is
    // ?    already sorted in place. If i runs out first, I copy the remaining nums2
    // ?    elements. O(m+n) time and O(1) space."
    //
    // * DRY RUN (nums1 = [1, 4, 7, 0, 0], m = 3, nums2 = [2, 5], n = 2)
    //   i j k | compare        | write    | nums1
    //   2 1 4 | 7 vs 5 -> 7    | nums1[4] | [1,4,7,0,7]
    //   1 1 3 | 4 vs 5 -> 5    | nums1[3] | [1,4,7,5,7]
    //   1 0 2 | 4 vs 2 -> 4    | nums1[2] | [1,4,4,5,7]
    //   0 0 1 | 1 vs 2 -> 2    | nums1[1] | [1,2,4,5,7]
    //   j < 0 -> stop.   Result [1, 2, 4, 5, 7]
    //
    // * COMPLEXITY: Time O(m + n), Space O(1).
    // ! EDGE CASES: m = 0 (copy all of nums2); n = 0 (nothing to do).
    // =================================================================================
    static void merge(int[] nums1, int m, int[] nums2, int n) {
        int i = m - 1;                               // last real element in nums1
        int j = n - 1;                               // last element in nums2
        int k = m + n - 1;                           // last slot in nums1
        while (j >= 0) {                             // until every nums2 element is placed
            if (i >= 0 && nums1[i] > nums2[j]) {
                nums1[k--] = nums1[i--];             // nums1's tail is larger
            } else {
                nums1[k--] = nums2[j--];             // nums2's tail is larger (or nums1 exhausted)
            }
        }
        // any remaining nums1[0..i] are already in their correct place
    }

    // =================================================================================
    // * VARIANT A — Two FULL arrays a (size n) and b (size m) that must stay separate.
    //             Optimal #1: swap the largest of a with the smallest of b, then sort both.
    // =================================================================================
    // ? INTUITION
    // ?   After merging, a should hold the n smallest values. Walk i from the END of a and
    // ?   j from the START of b: while a[i] > b[j], swap them. a's largest gets exchanged
    // ?   for b's smallest, and once a[i] <= b[j], every remaining pair is in order too.
    // ?   Then each array has the right SET of elements but unsorted, so sort both.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If both arrays are full and must remain separate, the first array must end up
    // ?    with the n smallest elements. I compare a's largest with b's smallest; if a's is
    // ?    bigger, they're on the wrong sides, so I swap and move inward. Once a's element is
    // ?    not bigger, everything is on the correct side. Then I sort each array. That's
    // ?    O(min(n,m)) swaps plus O(n log n + m log m) for sorting, with O(1) extra space."
    //
    // * DRY RUN (a = [1, 4, 8, 10], b = [2, 3, 9])
    //   a[3]=10 > b[0]=2 swap -> a=[1,4,8,2], b=[10,3,9]
    //   a[2]=8  > b[1]=3 swap -> a=[1,4,3,2], b=[10,8,9]
    //   a[1]=4  < b[2]=9 stop
    //   sort -> a=[1,2,3,4], b=[8,9,10]
    //
    // * COMPLEXITY: Time O(min(n,m) + n log n + m log m), Space O(1).
    // =================================================================================
    static void mergeTwoFullSwapSort(int[] a, int[] b) {
        int i = a.length - 1, j = 0;
        while (i >= 0 && j < b.length && a[i] > b[j]) {
            int t = a[i];                            // a's big element moves to b,
            a[i] = b[j];                             // b's small element moves to a
            b[j] = t;
            i--;
            j++;
        }
        Arrays.sort(a);
        Arrays.sort(b);
    }

    // =================================================================================
    // * VARIANT B — Two FULL arrays, Optimal #2: the Gap method (Shell sort idea)
    // =================================================================================
    // ? INTUITION
    // ?   View a and b as ONE virtual array of length len = n + m. Start with
    // ?   gap = ceil(len / 2). Compare elements `gap` apart; swap if out of order. Halve the
    // ?   gap (ceiling) and repeat until a pass with gap = 1 is done. Comparing far-apart
    // ?   elements first moves elements long distances quickly, like Shell sort.
    // ?   Index mapping: virtual idx < n -> a[idx], else b[idx - n].
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid sorting at the end, I can use the gap method from Shell sort. I treat
    // ?    both arrays as one virtual array. With gap = ceil(total / 2), I compare each pair
    // ?    of elements gap apart, which may be in a, in b, or one in each, and swap if the
    // ?    left is bigger. Then gap = ceil(gap / 2) and repeat, finishing with gap 1. Each
    // ?    pass is O(n + m) and there are log(n + m) passes, so O((n + m) log(n + m)) time,
    // ?    O(1) space."
    //
    // * DRY RUN (a = [1, 4, 8, 10], b = [2, 3, 9])  virtual = [1,4,8,10 | 2,3,9], len = 7
    //   gap 4: (0,4) 1<2 ok ; (1,5) 4>3 swap ; (2,6) 8<9 ok
    //          -> [1,3,8,10 | 2,4,9]
    //   gap 2: (0,2) ok ; (1,3) ok ; (2,4) 8>2 swap ; (3,5) 10>4 swap ; (4,6) 8<9 ok
    //          -> [1,3,2,4 | 8,10,9]
    //   gap 1: (1,2) 3>2 swap ; (5,6) 10>9 swap ; others ok
    //          -> [1,2,3,4 | 8,9,10]   => a = [1,2,3,4], b = [8,9,10]
    //
    // * COMPLEXITY: Time O((n+m) log(n+m)), Space O(1).
    // =================================================================================
    static void mergeTwoFullGap(int[] a, int[] b) {
        int n = a.length, m = b.length, len = n + m;
        int gap = (len / 2) + (len % 2);             // ceil(len / 2)
        while (gap > 0) {
            int left = 0, right = left + gap;
            while (right < len) {
                swapIfGreater(a, b, left, right, n); // compare virtual positions left & right
                left++;
                right++;
            }
            if (gap == 1) break;                     // finished the final pass
            gap = (gap / 2) + (gap % 2);             // ceil(gap / 2)
        }
    }

    // Swap virtual elements at positions x < y if they are out of order.
    private static void swapIfGreater(int[] a, int[] b, int x, int y, int n) {
        int vx = x < n ? a[x] : b[x - n];
        int vy = y < n ? a[y] : b[y - n];
        if (vx > vy) {
            if (x < n) a[x] = vy; else b[x - n] = vy;
            if (y < n) a[y] = vx; else b[y - n] = vx;
        }
    }

    public static void main(String[] args) {
        int[] n1 = {1, 4, 7, 0, 0}, n2 = {2, 5};
        int[] t1 = {1, 4, 7, 0, 0};
        mergeBrute(t1, 3, n2, 2);
        merge(n1, 3, n2, 2);
        System.out.println("Temp array : " + Arrays.toString(t1)); // [1, 2, 4, 5, 7]
        System.out.println("From back  : " + Arrays.toString(n1)); // [1, 2, 4, 5, 7]

        int[] a = {1, 4, 8, 10}, b = {2, 3, 9};
        mergeTwoFullSwapSort(a, b);
        System.out.println("Swap+sort  : " + Arrays.toString(a) + " " + Arrays.toString(b));
        int[] c = {1, 4, 8, 10}, d = {2, 3, 9};
        mergeTwoFullGap(c, d);
        System.out.println("Gap method : " + Arrays.toString(c) + " " + Arrays.toString(d));
    }
}
