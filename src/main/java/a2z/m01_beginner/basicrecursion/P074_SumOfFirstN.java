package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #74 Sum of First N Numbers
 * https://takeuforward.org/practice/dsa/sum-of-first-n-numbers
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion, return 1 + 2 + ... + N.
 *     Input : 6  ->  Output: 21
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW (recursion fundamentals)
 * -------------------------------------------------------------------------------------
 * 1. Every recursive solution needs three things. Say them explicitly:
 *    - BASE CASE      : the smallest input answered directly (N = 0 -> 0).
 *    - RECURSIVE CASE : express the problem through a SMALLER version of itself.
 *    - PROGRESS       : each call moves toward the base case (N -> N-1).
 *
 * 2. Two styles of recursion (the point of this problem):
 *    - PARAMETERISED : carry the partial result DOWN as an argument; the answer is
 *                      ready at the base case.  f(i, sum) -> f(i-1, sum+i)
 *    - FUNCTIONAL    : the function RETURNS the answer for its input and the caller
 *                      builds on it on the way back UP.  f(n) = n + f(n-1)
 *
 * 3. Approaches at a glance:
 *    | Approach              | Time | Space (stack) |
 *    |-----------------------|------|---------------|
 *    | Parameterised         | O(N) | O(N)          |
 *    | Functional            | O(N) | O(N)          |
 *    | Formula N(N+1)/2      | O(1) | O(1)          |
 * =====================================================================================
 */
public class P074_SumOfFirstN {

    // =================================================================================
    // * APPROACH 1 — Parameterised recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In the parameterised style I pass the running sum down. sumParam(i, sum) adds i
    // ?    to sum and calls itself with i-1. When i reaches 0, sum already holds the total,
    // ?    so I return it. It makes N calls, so O(N) time and O(N) stack space."
    //
    // * DRY RUN (N = 3) — calls going DOWN
    //   f(3, 0) -> f(2, 3) -> f(1, 5) -> f(0, 6) -> returns 6
    //
    // * COMPLEXITY: Time O(N), Space O(N) stack.
    // =================================================================================
    static long sumParam(int i, long sum) {
        if (i == 0) return sum;                     // base case: everything already added
        return sumParam(i - 1, sum + i);            // add i now, recurse on the rest
    }

    // =================================================================================
    // * APPROACH 2 — Functional recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In the functional style, sum(n) returns the answer for n. I trust that sum(n-1)
    // ?    correctly returns 1 + ... + (n-1), and add n to it. The base case sum(0) = 0.
    // ?    The additions happen as the calls return. Same O(N) time and stack."
    //
    // * DRY RUN (N = 3) — results coming back UP
    //   f(3) = 3 + f(2)
    //          f(2) = 2 + f(1)
    //                 f(1) = 1 + f(0) = 1 + 0 = 1
    //          f(2) = 2 + 1 = 3
    //   f(3) = 3 + 3 = 6
    //
    // * COMPLEXITY: Time O(N), Space O(N) stack.
    // =================================================================================
    static long sumFunctional(int n) {
        if (n == 0) return 0;                       // base case
        return n + sumFunctional(n - 1);            // build answer on the way back up
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (non-recursive): Gauss formula
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Outside the recursion requirement, the optimal answer is N(N+1)/2. Pair 1 with
    // ?    N, 2 with N-1, and so on: each pair sums to N+1 and there are N/2 pairs. O(1).
    // ?    I'd use long to avoid overflow."
    //
    // * DRY RUN (n = 6)
    //   Gauss's formula: sum of 1..n = n * (n + 1) / 2, where n is the largest term.
    //   Why: pair the first term with the last, the second with the second-last, and
    //   so on — every pair sums to n + 1, and there are n/2 such pairs:
    //     1 + 6 = 7, 2 + 5 = 7, 3 + 4 = 7   -> 3 pairs of 7 = 21
    //   By the formula: 6 * (6 + 1) / 2 = 6 * 7 / 2 = 42 / 2 = 21. Matches.
    //   The multiplication happens in long before the divide, so n = 100000 gives
    //   100000 * 100001 / 2 = 5000050000 instead of wrapping an int.
    //
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static long sumFormula(int n) {
        return (long) n * (n + 1) / 2;
    }

    public static void main(String[] args) {
        System.out.println("Parameterised: " + sumParam(6, 0));  // 21
        System.out.println("Functional   : " + sumFunctional(6)); // 21
        System.out.println("Formula      : " + sumFormula(6));    // 21
    }
}
