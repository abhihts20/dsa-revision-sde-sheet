package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #144 Find Nth root of a number
 * https://takeuforward.org/practice/dsa/find-nth-root-of-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Return integer X such that X^N = M, or -1 if the N-th root of M is not an integer.
 *     Input : N = 4, M = 81  ->  Output: 3
 *     Input : N = 3, M = 30  ->  Output: -1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Answer space: X in [1, M]; predicate X^N vs M is monotonic in X.
 * 2. The OVERFLOW trap (say it): "mid^N can overflow even a long for large N. Compute the
 *    power step by step and stop early as soon as it exceeds M. Return a 3-way result:
 *    less than, equal to, or greater than M."
 * 3. Approaches at a glance:
 *    | Approach                       | Time            | Space |
 *    |--------------------------------|-----------------|-------|
 *    | Try X = 1..M                   | O(M * N)        | O(1)  |
 *    | Binary search + capped power   | O(N * log M)    | O(1)  |
 * =====================================================================================
 */
public class P144_NthRoot {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every X from 1 while X^N <= M
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Try X = 1, 2, 3, ... and compute X^N with an early-exit power function. If it
    // ?    equals M, return X; once it exceeds M, return -1. Up to M^(1/N) tries, each O(N)."
    //
    // * DRY RUN (N = 4, M = 81)
    //    x | x^4 | compare(x, 4, 81) | action
    //    1 |   1 | 1 < 81  -> cmp<0  | too small, try the next x
    //    2 |  16 | 16 < 81 -> cmp<0  | too small, try the next x
    //    3 |  81 | 81 == 81 -> cmp=0 | exact root -> return 3
    //   (N = 3, M = 30: x=1 -> 1, x=2 -> 8, x=3 -> 27, x=4 -> 64 > 30, so cmp>0 and we
    //   return -1. Overshooting is the only stop condition, since x^N only grows.)
    //
    // * COMPLEXITY: Time O(M^(1/N) * N), Space O(1).
    // =================================================================================
    static int nthRootLinear(int n, int m) {
        for (int x = 1; ; x++) {
            int cmp = compare(x, n, m);
            if (cmp == 0) return x;
            if (cmp > 0) return -1;                  // overshot: no integer root
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on X with an overflow-safe comparison
    // =================================================================================
    // ? INTUITION
    // ?   compare(mid, n, m) returns:
    // ?     0  if mid^n == m  -> found
    // ?    -1  if mid^n <  m  -> need a bigger mid  (low = mid + 1)
    // ?    +1  if mid^n >  m  -> need a smaller mid (high = mid - 1)
    // ?   The power loop multiplies n times but returns +1 as soon as the product exceeds
    // ?   m, so it never overflows.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I binary search X in [1, M]. For each mid I compute mid^N, but carefully: I
    // ?    multiply one factor at a time and stop as soon as the product exceeds M, which
    // ?    prevents overflow. If mid^N equals M I return mid; if it's smaller I go right;
    // ?    if it's larger I go left. If the search ends, there's no integer root, so I
    // ?    return -1. Each check is O(N) and there are O(log M) checks: O(N log M)."
    //
    // * DRY RUN (N = 4, M = 81)
    //   low high mid | mid^4      | vs 81 | action
    //    1   81  41  | >81 (early)|  >    | high = 40
    //    1   40  20  | >81        |  >    | high = 19
    //    1   19  10  | >81        |  >    | high = 9
    //    1    9   5  | 625        |  >    | high = 4
    //    1    4   2  | 16         |  <    | low = 3
    //    3    4   3  | 81         |  ==   | return 3
    //
    // * COMPLEXITY: Time O(N log M), Space O(1).
    // =================================================================================
    static int nthRoot(int n, int m) {
        int low = 1, high = m;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = compare(mid, n, m);
            if (cmp == 0) return mid;
            if (cmp < 0) low = mid + 1;              // mid^n too small
            else high = mid - 1;                     // mid^n too large
        }
        return -1;
    }

    // Returns -1 / 0 / +1 for x^n compared with m, without overflowing.
    private static int compare(long x, int n, int m) {
        long prod = 1;
        for (int i = 0; i < n; i++) {
            prod *= x;
            if (prod > m) return 1;                  // early exit: already too big
        }
        return prod == m ? 0 : -1;
    }

    public static void main(String[] args) {
        System.out.println("Linear: " + nthRootLinear(4, 81) + " " + nthRootLinear(3, 30)); // 3 -1
        System.out.println("Binary: " + nthRoot(4, 81) + " " + nthRoot(3, 30) + " " + nthRoot(3, 27)); // 3 -1 3
    }
}
