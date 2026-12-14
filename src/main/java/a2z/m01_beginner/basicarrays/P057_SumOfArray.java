package a2z.m01_beginner.basicarrays;

import java.util.Arrays;

/**
 * =====================================================================================
 * #57 Sum of Array Elements
 * https://takeuforward.org/practice/dsa/sum-of-array-elements
 * =====================================================================================
 *
 * PROBLEM
 *   Return the sum of all elements.
 *     Input : [4, -1, 7, 2]  ->  Output: 12
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Can the sum overflow int?" (n up to 1e5 and values up to 1e9 -> yes,
 *    so use long.)
 * 2. Lower bound: "Every element affects the sum, so all n must be read: O(n) is optimal."
 * 3. Approaches at a glance:
 *    | Approach        | Time | Space |
 *    |-----------------|------|-------|
 *    | Loop accumulator| O(n) | O(1)  |
 *    | Streams         | O(n) | O(1)  |
 * =====================================================================================
 */
public class P057_SumOfArray {

    // =================================================================================
    // * APPROACH 1 — OPTIMAL: single loop accumulator
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a running total in a long, to be safe against overflow, and add each
    // ?    element. Every element must be read anyway, so O(n) time is optimal, with O(1)
    // ?    space."
    //
    // * DRY RUN ([4, -1, 7, 2]): 0 -> 4 -> 3 -> 10 -> 12
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long sumLoop(int[] arr) {
        long sum = 0;                               // long: safe for large totals
        for (int x : arr) {
            sum += x;
        }
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — Streams (same complexity, idiomatic Java)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In production Java I'd write Arrays.stream(arr).asLongStream().sum(). Same O(n);
    // ?    widening to long avoids overflow."
    //
    // * DRY RUN (arr = [4, -1, 7, 2])
    //   stream(arr)       -> 4, -1, 7, 2        (an IntStream over the same cells)
    //   .asLongStream()   -> 4L, -1L, 7L, 2L    (widen first, so the sum cannot overflow)
    //   .sum()            -> 4 + (-1) + 7 + 2 = 12
    //   The widening is the whole point: on an int stream, sum() returns int and an
    //   array of large values would wrap silently. Same O(n) work as the plain loop.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long sumStream(int[] arr) {
        return Arrays.stream(arr).asLongStream().sum();
    }

    public static void main(String[] args) {
        int[] a = {4, -1, 7, 2};
        System.out.println("Loop  : " + sumLoop(a));   // 12
        System.out.println("Stream: " + sumStream(a)); // 12
    }
}
