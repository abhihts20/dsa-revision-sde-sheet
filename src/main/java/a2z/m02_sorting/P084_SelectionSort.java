package a2z.m02_sorting;

import java.util.Arrays;

/**
 * =====================================================================================
 * #84 Selection Sort
 * https://takeuforward.org/practice/dsa/selection-sort
 * =====================================================================================
 *
 * PROBLEM
 *   Sort nums in non-decreasing order using selection sort.
 *     Input : [9, 2, 6, 1]
 *     Output: [1, 2, 6, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. One-line definition:
 *    "Repeatedly SELECT the minimum of the unsorted part and swap it to the front of
 *     the unsorted part."
 *
 * 2. Properties interviewers ask about:
 *    - Time: O(n^2) in ALL cases (it always scans the whole unsorted part).
 *    - Space: O(1), in place.
 *    - Stable? NO. A long-distance swap can jump an element over an equal one:
 *      [4a, 4b, 1] -> swap 4a with 1 -> [1, 4b, 4a].
 *    - Swaps: at most n-1. Useful when writes are expensive (e.g. flash memory).
 *    - Not adaptive: a sorted input still takes O(n^2).
 *
 * 3. Invariant (say this to prove correctness):
 *    "After pass i, positions 0..i contain the i+1 smallest elements, in sorted order."
 *
 * 4. Approaches at a glance:
 *    | Approach                 | Time   | Space | Comparisons      |
 *    |--------------------------|--------|-------|------------------|
 *    | Classic selection sort   | O(n^2) | O(1)  | ~n^2/2           |
 *    | Double-ended (min & max) | O(n^2) | O(1)  | ~n^2/2, half the passes |
 * =====================================================================================
 */
public class P084_SelectionSort {

    // =================================================================================
    // * APPROACH 1 — Classic selection sort
    // =================================================================================
    // ? INTUITION
    // ?   Split the array into a sorted prefix (initially empty) and an unsorted suffix.
    // ?   Each pass finds the minimum of the suffix and swaps it to the front of the
    // ?   suffix, growing the sorted prefix by one element.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Selection sort maintains a sorted part on the left. For each position i from 0
    // ?    to n-2, I scan the unsorted part i..n-1 to find the index of the minimum, then
    // ?    swap it into position i. After that pass, position i holds the correct element
    // ?    and never changes again. Each pass scans the remaining part fully, so it's
    // ?    always about n^2/2 comparisons, which is O(n^2) best, average and worst, with
    // ?    O(1) space and at most n-1 swaps. It's not stable because the swap can move an
    // ?    element past an equal one."
    //
    // * ALGORITHM
    //   for i in 0..n-2:
    //     minIdx = index of min in nums[i..n-1]
    //     swap(nums[i], nums[minIdx])
    //
    // * DRY RUN  ([9, 2, 6, 1])
    //   i | unsorted part   | min (idx) | after swap
    //   0 | [9, 2, 6, 1]    | 1 (3)     | [1, 2, 6, 9]
    //   1 | [2, 6, 9]       | 2 (1)     | [1, 2, 6, 9]  (no swap needed)
    //   2 | [6, 9]          | 6 (2)     | [1, 2, 6, 9]
    //   done (last element is automatically in place)
    //
    // * COMPLEXITY
    //   Time : (n-1) + (n-2) + ... + 1 = n(n-1)/2 comparisons -> O(n^2), always.
    //   Space: O(1).
    // =================================================================================
    static void selectionSort(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n - 1; i++) {          // position to fill next
            int minIdx = i;                         // assume first unsorted is the min
            for (int j = i + 1; j < n; j++) {       // scan the rest of the unsorted part
                if (nums[j] < nums[minIdx]) {
                    minIdx = j;                     // found a smaller element
                }
            }
            if (minIdx != i) {                      // move the minimum into position i
                int t = nums[i];
                nums[i] = nums[minIdx];
                nums[minIdx] = t;
            }
        }
    }

    // =================================================================================
    // * APPROACH 2 — Double-ended selection sort (min AND max per pass)
    // =================================================================================
    // ? INTUITION
    // ?   One scan of the unsorted window can find both its minimum and maximum. Place
    // ?   the min at the left end and the max at the right end; the window shrinks from
    // ?   BOTH sides, so the number of passes halves.
    // ?   Subtle bug to mention: if the max was at index l, swapping the min into l moves
    // ?   that max to minIdx. Fix maxIdx before the second swap.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A small optimisation: in each pass I track both the minimum and the maximum of
    // ?    the unsorted window [l, r]. I swap the min to l and the max to r, then shrink
    // ?    the window from both sides. The one catch: if the maximum was sitting at l, the
    // ?    first swap moves it to minIdx, so I update maxIdx before the second swap. It's
    // ?    still O(n^2), but with half as many passes."
    //
    // * DRY RUN  ([9, 2, 6, 1, 5])
    //   l=0,r=4: min=1(3), max=9(0) -> swap(0,3): [1,2,6,9,5]; max moved -> maxIdx=3;
    //            swap(4,3): [1,2,6,5,9]
    //   l=1,r=3: min=2(1), max=6(2) -> [1,2,6,5,9] -> swap(3,2): [1,2,5,6,9]
    //   l=2,r=2: stop
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void selectionSortBothEnds(int[] nums) {
        int l = 0, r = nums.length - 1;
        while (l < r) {
            int minIdx = l, maxIdx = l;
            for (int j = l; j <= r; j++) {          // one scan finds both extremes
                if (nums[j] < nums[minIdx]) minIdx = j;
                if (nums[j] > nums[maxIdx]) maxIdx = j;
            }
            swap(nums, l, minIdx);                  // min to the left end
            if (maxIdx == l) maxIdx = minIdx;       // the max was at l and just moved
            swap(nums, r, maxIdx);                  // max to the right end
            l++;
            r--;
        }
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    public static void main(String[] args) {
        int[] a = {9, 2, 6, 1}, b = {9, 2, 6, 1, 5, 9, 0};
        selectionSort(a);
        selectionSortBothEnds(b);
        System.out.println("Classic    : " + Arrays.toString(a)); // [1, 2, 6, 9]
        System.out.println("Both ends  : " + Arrays.toString(b)); // [0, 1, 2, 5, 6, 9, 9]
    }
}
