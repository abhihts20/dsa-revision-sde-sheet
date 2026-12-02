package a2z.m03_arrays.fundamentals;

import java.util.Arrays;

/**
 * =====================================================================================
 * #93 Second Largest Element
 * https://takeuforward.org/practice/dsa/second-largest-element
 * =====================================================================================
 *
 * PROBLEM
 *   Return the second-largest DISTINCT value, or -1 if it doesn't exist.
 *     Input : [10, 10, 9, 3]  -> Output: 9
 *     Input : [7, 7, 7]       -> Output: -1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Distinct?" (Yes. In [10, 10, 9], the answer is 9, not 10.)
 *    - "What if it doesn't exist?" (Return -1.)
 *    - "Can values be negative?" (Then the sentinels must be MIN_VALUE or long-based,
 *      not -1, or -1 could be confused with a real value.)
 *
 * 2. Progression:
 *    "Sort and walk back from the end: O(n log n). Two passes, first max and then the
 *     max among values != max: O(n). One pass tracking both largest and second: O(n),
 *     a single scan."
 *
 * 3. KEY INSIGHT:
 *    "When a new maximum arrives, the OLD maximum becomes the second largest. That
 *     'demotion' is the whole trick of the one-pass solution."
 *
 * 4. Approaches at a glance:
 *    | Approach                | Time       | Space | Passes |
 *    |-------------------------|------------|-------|--------|
 *    | Sort + scan back        | O(n log n) | O(n)* | -      |
 *    | Two passes              | O(n)       | O(1)  | 2      |
 *    | One pass (largest, 2nd) | O(n)       | O(1)  | 1      |
 * =====================================================================================
 */
public class P093_SecondLargestElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort, then walk back past duplicates of the max
    // =================================================================================
    // ? INTUITION
    // ?   After sorting, the largest is at the end. The first value from the right that
    // ?   differs from it is the second-largest distinct value.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the array; the maximum is the last element. I walk left from the
    // ?    second-last element and return the first value not equal to the maximum,
    // ?    which skips duplicates of the max. If every value equals the max I return -1.
    // ?    That's O(n log n) because of sorting."
    //
    // * DRY RUN  ([10, 10, 9, 3]) -> sorted [3, 9, 10, 10]; largest = 10
    //   i=2: 10 == 10 skip ; i=1: 9 != 10 -> return 9
    //
    // * COMPLEXITY: Time O(n log n), Space O(n) for the copy.
    // =================================================================================
    static int secondLargestSort(int[] nums) {
        int[] c = nums.clone();
        Arrays.sort(c);
        int largest = c[c.length - 1];
        for (int i = c.length - 2; i >= 0; i--) {
            if (c[i] != largest) return c[i];       // first value strictly smaller than max
        }
        return -1;                                  // all elements equal
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: two passes
    // =================================================================================
    // ? INTUITION
    // ?   Pass 1 finds the maximum. Pass 2 finds the maximum among the elements that are
    // ?   NOT equal to it, which is the second largest distinct value.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I don't need full sorting. In the first pass I find the largest. In the second
    // ?    pass I find the biggest element that's different from the largest. If none
    // ?    exists I return -1. That's O(n) time and O(1) space with two passes, and it can
    // ?    be combined into one."
    //
    // * DRY RUN ([10, 10, 9, 3]): pass 1 -> 10; pass 2 skips 10s, sees 9, 3 -> 9
    //
    // * COMPLEXITY: Time O(2n) = O(n), Space O(1).
    // =================================================================================
    static int secondLargestTwoPass(int[] nums) {
        int largest = Integer.MIN_VALUE;
        for (int x : nums) largest = Math.max(largest, x);      // pass 1
        long second = Long.MIN_VALUE;                            // long -> "not found" is unambiguous
        for (int x : nums) {
            if (x != largest && x > second) second = x;          // pass 2: best among non-max values
        }
        return second == Long.MIN_VALUE ? -1 : (int) second;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: one pass tracking largest AND second largest
    // =================================================================================
    // ? INTUITION
    // ?   Maintain two variables. For each x, three cases:
    // ?     x > largest            -> the old largest becomes second; x becomes largest
    // ?     second < x < largest   -> x becomes the new second
    // ?     x == largest           -> ignore (we need a DISTINCT second value)
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll do it in one pass with two variables, largest and second, both starting
    // ?    at minus infinity. For each element: if it's greater than largest, the current
    // ?    largest gets demoted to second and the element becomes largest. Else if it's
    // ?    strictly less than largest but greater than second, it becomes the new second.
    // ?    Equal to largest is ignored, which handles duplicates. At the end, if second was
    // ?    never set, there's no second largest, so I return -1. O(n) time, O(1) space."
    //
    // * DRY RUN  ([10, 10, 9, 3])
    //   x  | case              | largest | second
    //   10 | x > largest       |   10    |  -inf
    //   10 | equal -> ignore   |   10    |  -inf
    //   9  | second < x < L    |   10    |   9
    //   3  | nothing           |   10    |   9      -> answer 9
    //
    //   ([1, 5, 3, 7]): 1 -> L=1 ; 5 -> L=5,S=1 ; 3 -> S=3 ; 7 -> L=7,S=5 -> 5
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: all equal -> -1; single element -> -1; negatives handled via long sentinel.
    // =================================================================================
    static int secondLargest(int[] nums) {
        long largest = Long.MIN_VALUE, second = Long.MIN_VALUE;  // long sentinels = "unset"
        for (int x : nums) {
            if (x > largest) {
                second = largest;                   // demote the previous max
                largest = x;
            } else if (x < largest && x > second) {
                second = x;                         // new runner-up (strictly below max)
            }
            // x == largest: duplicate of the max, ignored on purpose
        }
        return second == Long.MIN_VALUE ? -1 : (int) second;
    }

    public static void main(String[] args) {
        int[] a = {10, 10, 9, 3}, b = {7, 7, 7}, c = {1, 5, 3, 7};
        System.out.println("Sort    : " + secondLargestSort(a) + " " + secondLargestSort(b));       // 9 -1
        System.out.println("TwoPass : " + secondLargestTwoPass(a) + " " + secondLargestTwoPass(b)); // 9 -1
        System.out.println("OnePass : " + secondLargest(a) + " " + secondLargest(b) + " " + secondLargest(c)); // 9 -1 5
    }
}
