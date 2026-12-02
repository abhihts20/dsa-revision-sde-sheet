package a2z.m02_sorting;

import java.util.Arrays;

/**
 * =====================================================================================
 * #87 Merge Sorting
 * https://takeuforward.org/practice/dsa/merge-sorting
 * =====================================================================================
 *
 * PROBLEM
 *   Sort nums with merge sort.
 *     Input : [8, 3, 5, 1, 9]
 *     Output: [1, 3, 5, 8, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. One-line definition (divide & conquer):
 *    "Split the array in half, sort each half recursively, then MERGE the two sorted
 *     halves with two pointers."
 *
 * 2. Properties:
 *    - Time: O(n log n) in best, average AND worst case (guaranteed).
 *    - Space: O(n) auxiliary for merging + O(log n) recursion stack.
 *    - Stable: YES (take from the LEFT half on ties).
 *    - Great for linked lists (no random access needed, O(1) extra space there) and
 *      external sorting (huge files).
 *
 * 3. Recurrence (say it):
 *    Let T(n) = the time to sort n elements. Merge sort sorts two halves of size n/2
 *    (that's the 2T(n/2)) and then merges them in linear time (the O(n)):
 *        T(n) = 2T(n/2) + O(n)  ->  O(n log n)
 *    "There are log n levels of halving (n -> n/2 -> n/4 -> ... -> 1), and at each level
 *     the merges together touch all n elements once, so n work per level times log n
 *     levels." Example: n = 8 -> 3 levels (8, 4, 2) of merging, each doing ~8 units of
 *     work -> about 24 = 8 * log2(8).
 *
 * 4. Pattern recognition: the merge step is reused in Count Inversions (#119),
 *    Reverse Pairs (#120), Merge Two Sorted Lists, Sort Linked List (#238), and
 *    Merge K Sorted Lists.
 *
 * 5. Approaches at a glance:
 *    | Approach                    | Time       | Space            |
 *    |-----------------------------|------------|------------------|
 *    | Top-down recursive          | O(n log n) | O(n) + O(log n)  |
 *    | Bottom-up iterative         | O(n log n) | O(n), no stack   |
 * =====================================================================================
 */
public class P087_MergeSort {

    // =================================================================================
    // * APPROACH 1 — Top-down (recursive) merge sort
    // =================================================================================
    // ? INTUITION
    // ?   A single element is trivially sorted. Two sorted halves can be merged into one
    // ?   sorted array in linear time by repeatedly taking the smaller front element.
    // ?   Recursion splits until single elements, then merges back up.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Merge sort is divide and conquer. mergeSort(low, high): if there's one element
    // ?    or none, return. Otherwise compute mid, recursively sort low..mid and mid+1..high,
    // ?    and merge them. The merge uses two pointers, one at the start of each half: I
    // ?    copy the smaller of the two into a temp array, and when one half runs out I copy
    // ?    the rest of the other. Then I copy temp back. Using <= when comparing makes it
    // ?    stable. The recursion depth is log n, each level does O(n) merging work, so it's
    // ?    O(n log n) in every case, with O(n) extra space for the temp array."
    //
    // * DRY RUN  ([8, 3, 5, 1, 9])
    //   split:            [8, 3, 5 | 1, 9]
    //   split left:       [8, 3 | 5]        split right: [1 | 9]
    //   split:            [8 | 3]
    //   merge [8],[3]    -> [3, 8]
    //   merge [3,8],[5]  -> [3, 5, 8]
    //   merge [1],[9]    -> [1, 9]
    //   merge [3,5,8],[1,9]:
    //       3 vs 1 -> 1 ; 3 vs 9 -> 3 ; 5 vs 9 -> 5 ; 8 vs 9 -> 8 ; left done -> 9
    //       -> [1, 3, 5, 8, 9]
    //
    // * COMPLEXITY
    //   Time : O(n log n) — log n levels, O(n) merge work per level.
    //   Space: O(n) temp arrays + O(log n) recursion stack.
    // =================================================================================
    static void mergeSort(int[] nums, int low, int high) {
        if (low >= high) return;                    // 0 or 1 element -> already sorted
        int mid = (low + high) >>> 1;               // unsigned shift avoids (low+high) overflow
        mergeSort(nums, low, mid);                  // sort left half
        mergeSort(nums, mid + 1, high);             // sort right half
        merge(nums, low, mid, high);                // combine two sorted halves
    }

    // Merges sorted nums[low..mid] and sorted nums[mid+1..high] into sorted nums[low..high].
    static void merge(int[] nums, int low, int mid, int high) {
        int[] temp = new int[high - low + 1];
        int left = low;                             // pointer into left half
        int right = mid + 1;                        // pointer into right half
        int k = 0;                                  // pointer into temp
        while (left <= mid && right <= high) {
            if (nums[left] <= nums[right]) {        // "<=" -> take left on ties -> stable
                temp[k++] = nums[left++];
            } else {
                temp[k++] = nums[right++];
            }
        }
        while (left <= mid) temp[k++] = nums[left++];      // remaining left elements
        while (right <= high) temp[k++] = nums[right++];   // remaining right elements
        System.arraycopy(temp, 0, nums, low, temp.length); // write back into place
    }

    // =================================================================================
    // * APPROACH 2 — Bottom-up (iterative) merge sort
    // =================================================================================
    // ? INTUITION
    // ?   Skip the recursion: treat every element as a sorted run of width 1, merge
    // ?   neighbouring runs into width 2, then 4, 8, ... until one run covers the array.
    // ?   One buffer is allocated once and reused.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If recursion depth is a concern, I can do merge sort bottom-up. I start with
    // ?    runs of size 1 and merge adjacent pairs of runs, doubling the run width each
    // ?    round: 1, 2, 4, and so on. There are log n rounds and each round is O(n), so
    // ?    it's still O(n log n), with one O(n) buffer and no recursion stack."
    //
    // * DRY RUN  ([8, 3, 5, 1, 9])
    //   width 1: [3,8] [1,5] [9]       -> [3, 8, 1, 5, 9]
    //   width 2: [1,3,5,8] [9]         -> [1, 3, 5, 8, 9]
    //   width 4: [1,3,5,8,9]           -> [1, 3, 5, 8, 9]
    //
    // * COMPLEXITY: Time O(n log n), Space O(n), no recursion.
    // =================================================================================
    static void mergeSortBottomUp(int[] nums) {
        int n = nums.length;
        int[] buf = new int[n];                     // single reusable buffer
        for (int width = 1; width < n; width *= 2) {          // size of runs being merged
            for (int low = 0; low < n - width; low += 2 * width) {
                int mid = low + width - 1;                     // end of left run
                int high = Math.min(low + 2 * width - 1, n - 1); // end of right run
                int l = low, r = mid + 1, k = low;
                while (l <= mid && r <= high) buf[k++] = nums[l] <= nums[r] ? nums[l++] : nums[r++];
                while (l <= mid) buf[k++] = nums[l++];
                while (r <= high) buf[k++] = nums[r++];
                System.arraycopy(buf, low, nums, low, high - low + 1);
            }
        }
    }

    public static void main(String[] args) {
        int[] a = {8, 3, 5, 1, 9}, b = {8, 3, 5, 1, 9, 0, -2};
        mergeSort(a, 0, a.length - 1);
        mergeSortBottomUp(b);
        System.out.println("Top-down : " + Arrays.toString(a)); // [1, 3, 5, 8, 9]
        System.out.println("Bottom-up: " + Arrays.toString(b)); // [-2, 0, 1, 3, 5, 8, 9]
    }
}
