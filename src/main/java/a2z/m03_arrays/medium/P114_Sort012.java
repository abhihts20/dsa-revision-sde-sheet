package a2z.m03_arrays.medium;

import java.util.Arrays;

/**
 * =====================================================================================
 * #114 Sort an array of 0's 1's and 2's  (Dutch National Flag)
 * https://takeuforward.org/practice/dsa/sort-an-array-of-0's-1's-and-2's
 * =====================================================================================
 *
 * PROBLEM
 *   Sort in place an array containing only 0s, 1s and 2s.
 *     Input : [2, 0, 1, 2, 0]
 *     Output: [0, 0, 1, 2, 2]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "In place? Single pass required?" (The follow-up usually
 *    asks for one pass and O(1) space.)
 *
 * 2. Progression:
 *    "Any sort works in O(n log n). Since there are only three values, counting sort
 *     gives O(n) with two passes. The optimal one-pass solution is Dijkstra's Dutch
 *     National Flag algorithm with three pointers."
 *
 * 3. KEY INSIGHT:
 *    "Keep three regions growing from the edges: 0s on the left, 2s on the right,
 *     1s in the middle, and an unknown region that shrinks by one every step."
 *
 * 4. Pattern recognition:
 *    3-way partitioning is also used in 3-way QuickSort (#88) and in "partition
 *    around a pivot value" problems.
 *
 * 5. Approaches at a glance:
 *    | Approach               | Time       | Space | Passes |
 *    |------------------------|------------|-------|--------|
 *    | Arrays.sort            | O(n log n) | O(log n)| -    |
 *    | Counting               | O(n)       | O(1)  | 2      |
 *    | Dutch National Flag    | O(n)       | O(1)  | 1      |
 * =====================================================================================
 */
public class P114_Sort012 {

    // =================================================================================
    // * APPROACH 1 — BRUTE: just sort
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The trivial answer is to call a general sort: O(n log n). But it ignores that
    // ?    there are only three distinct values, which is the hint for a linear solution."
    //
    // * COMPLEXITY: Time O(n log n), Space O(log n) for the sort's recursion.
    // =================================================================================
    static void sortBrute(int[] nums) {
        Arrays.sort(nums);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: count, then overwrite
    // =================================================================================
    // ? INTUITION
    // ?   Only the counts of each value matter. Count 0s and 1s (the rest are 2s), then
    // ?   write c0 zeros, c1 ones, and fill the rest with twos.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the values are only 0, 1 and 2, I can count each in one pass, then
    // ?    overwrite the array in a second pass: first c0 zeros, then c1 ones, then twos.
    // ?    That's O(n) time and O(1) space, but it takes two passes. The follow-up is
    // ?    usually a single pass."
    //
    // * DRY RUN ([2,0,1,2,0]): c0=2, c1=1 -> indices 0,1 -> 0; index 2 -> 1; 3,4 -> 2.
    //
    // * COMPLEXITY: Time O(2n), Space O(1).
    // =================================================================================
    static void sortCounting(int[] nums) {
        int c0 = 0, c1 = 0;
        for (int x : nums) {
            if (x == 0) c0++;
            else if (x == 1) c1++;
        }
        for (int i = 0; i < nums.length; i++) {
            if (i < c0) nums[i] = 0;                 // first c0 slots
            else if (i < c0 + c1) nums[i] = 1;       // next c1 slots
            else nums[i] = 2;                        // remainder
        }
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: Dutch National Flag (three pointers, one pass)
    // =================================================================================
    // ? INTUITION
    // ?   Maintain four regions at all times:
    // ?        [0 ......... low-1]   -> all 0s
    // ?        [low ....... mid-1]   -> all 1s
    // ?        [mid ....... high ]   -> UNKNOWN (not yet examined)
    // ?        [high+1 .... n-1  ]   -> all 2s
    // ?   Initially everything is unknown (low = mid = 0, high = n-1). Examine nums[mid]:
    // ?     0 -> belongs on the left. Swap with nums[low] (which is a 1, or mid itself),
    // ?          then low++ and mid++.
    // ?     1 -> already in the right region. mid++.
    // ?     2 -> belongs on the right. Swap with nums[high], then high--. Do NOT advance
    // ?          mid: the value that just arrived from high hasn't been examined yet.
    // ?   Stop when mid > high, meaning the unknown region is empty.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll use three pointers: low, mid, high. Everything before low is 0, between
    // ?    low and mid is 1, after high is 2, and mid to high is unexplored. I look at
    // ?    nums[mid]. If it's 0, I swap it with nums[low] and move both low and mid
    // ?    forward. Whatever came from low was a 1 I'd already seen, so it's safe to
    // ?    skip. If it's 1, I just move mid. If it's 2, I swap it with nums[high] and move
    // ?    high back, but I keep mid where it is, because the element swapped in from
    // ?    high hasn't been checked. Every step shrinks the unknown region by one, so it's
    // ?    a single pass: O(n) time, O(1) space."
    //
    // * DRY RUN  ([2, 0, 1, 2, 0])
    //   low mid high | array            | nums[mid] | action
    //    0   0   4   | [2,0,1,2,0]      |    2      | swap(mid,high) -> [0,0,1,2,2], high=3
    //    0   0   3   | [0,0,1,2,2]      |    0      | swap(low,mid), low=1, mid=1
    //    1   1   3   | [0,0,1,2,2]      |    0      | swap(low,mid), low=2, mid=2
    //    2   2   3   | [0,0,1,2,2]      |    1      | mid=3
    //    2   3   3   | [0,0,1,2,2]      |    2      | swap(mid,high) (same idx), high=2
    //    mid(3) > high(2) -> stop.  Result [0,0,1,2,2]
    //
    // WHY IT TERMINATES / IS CORRECT
    //   Each iteration either increases mid or decreases high, so (high - mid) strictly
    //   shrinks: at most n iterations. The region invariants hold after every step, so
    //   when the unknown region is empty the array is sorted.
    //
    // * COMPLEXITY: Time O(n) single pass, Space O(1).
    // =================================================================================
    static void sortDnf(int[] nums) {
        int low = 0, mid = 0, high = nums.length - 1;
        while (mid <= high) {                        // unknown region [mid..high] not empty
            if (nums[mid] == 0) {
                swap(nums, low, mid);                // send 0 to the 0-region
                low++;
                mid++;                               // the value from low was a 1 -> already classified
            } else if (nums[mid] == 1) {
                mid++;                               // 1 is already where it belongs
            } else {
                swap(nums, mid, high);               // send 2 to the 2-region
                high--;                              // don't move mid: new nums[mid] unexamined
            }
        }
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    public static void main(String[] args) {
        int[] a = {2, 0, 1, 2, 0}, b = a.clone(), c = a.clone();
        sortBrute(a);
        sortCounting(b);
        sortDnf(c);
        System.out.println("Sort    : " + Arrays.toString(a));
        System.out.println("Counting: " + Arrays.toString(b));
        System.out.println("DNF     : " + Arrays.toString(c));
    }
}
