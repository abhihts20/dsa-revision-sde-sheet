package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #143 Find square root of a number
 * https://takeuforward.org/practice/dsa/find-square-root-of-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Return floor(sqrt(n)) for a positive integer n.
 *     Input : 30  ->  Output: 5   (5*5 = 25 <= 30 < 36 = 6*6)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW — "Binary Search on Answers" intro
 * -------------------------------------------------------------------------------------
 * 1. The pattern (say this, it applies to the whole section):
 *    "When the ANSWER lies in a known range [lo, hi] and a check(x) is monotonic
 *     (true, true, ..., true, false, false ...), binary search over the answer space
 *     instead of over an array."
 *    Here: check(x) = (x * x <= n) is true for x = 0..floor(sqrt n), then false.
 *    We want the LAST true.
 *
 * 2. Progression: "Linear try x = 1, 2, ... until x*x > n: O(sqrt n). Binary search on x
 *    in [1, n]: O(log n). Mention Math.sqrt, but interviewers want the algorithm."
 *
 * 3. Overflow: use long for mid * mid.
 *
 * 4. Approaches at a glance:
 *    | Approach              | Time       | Space |
 *    |-----------------------|------------|-------|
 *    | Linear                | O(√n)      | O(1)  |
 *    | Binary search on x    | O(log n)   | O(1)  |
 *    | Newton's method       | O(log log n)-ish | O(1) |
 * =====================================================================================
 */
public class P143_SquareRoot {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try x = 1, 2, 3 ... while x*x <= n
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I try every x from 1 upward while x squared is at most n; the last such x is the
    // ?    floor of the square root. That's O(sqrt n) iterations."
    // * DRY RUN (30): 1,2,3,4,5 ok ; 6*6=36 > 30 stop -> 5
    // * COMPLEXITY: Time O(√n), Space O(1).
    // =================================================================================
    static long sqrtLinear(long n) {
        long x = 0;
        while ((x + 1) * (x + 1) <= n) x++;
        return x;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the answer
    // =================================================================================
    // ? INTUITION
    // ?   x*x <= n is true for small x and false beyond floor(sqrt n): a monotonic
    // ?   predicate. Find the LAST x where it is true. Whenever mid*mid <= n, mid is a
    // ?   valid answer: record it and try bigger. Otherwise try smaller.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The answer is between 1 and n, and the condition 'x squared is at most n' is
    // ?    true up to some point and false after. So I binary search on x. If mid squared is
    // ?    at most n, mid is a possible answer, so I store it and search the right half for
    // ?    a larger one; otherwise I search the left half. I compute mid squared in long to
    // ?    avoid overflow. O(log n) time, O(1) space."
    //
    // * DRY RUN (n = 30)                            ans = 0
    //   low high mid | mid^2 | <= 30? | action
    //    1   30  15  |  225  |  no    | high = 14
    //    1   14   7  |   49  |  no    | high = 6
    //    1    6   3  |    9  |  yes   | ans = 3, low = 4
    //    4    6   5  |   25  |  yes   | ans = 5, low = 6
    //    6    6   6  |   36  |  no    | high = 5
    //   return 5
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static long sqrtBinary(long n) {
        long low = 1, high = n, ans = 0;
        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (mid <= n / mid) {                    // same as mid*mid <= n, but overflow-proof
                ans = mid;                           // valid; look for a larger one
                low = mid + 1;
            } else {
                high = mid - 1;                      // too big
            }
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 3 — Newton's method (bonus talking point)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Newton's iteration x = (x + n/x) / 2 converges quadratically to sqrt(n). With
    // ?    integer division, starting from x = n, it decreases until x*x <= n. Very fast in
    // ?    practice."
    //
    // * DRY RUN (n = 30)
    //   The update is x = (x + n/x) / 2 — the average of a guess and n/guess, which
    //   straddle the true root, so the average lands closer to it every step.
    //    x  | n/x | x > n/x ? (i.e. x*x > n) | next x = (x + n/x) / 2
    //    30 |  1  | 30 > 1  -> yes           | (30 + 1) / 2  = 15
    //    15 |  2  | 15 > 2  -> yes           | (15 + 2) / 2  = 8
    //     8 |  3  |  8 > 3  -> yes           | (8 + 3) / 2   = 5
    //     5 |  6  |  5 > 6  -> no            | loop ends -> return 5
    //   Three iterations, against the ~5 a binary search over [1, 30] would take; the
    //   gap widens fast as n grows, because each step roughly doubles the correct digits.
    //
    // * COMPLEXITY: Time ~O(log n) iterations worst, much faster near the root. Space O(1).
    // =================================================================================
    static long sqrtNewton(long n) {
        if (n < 2) return n;
        long x = n;
        while (x > n / x) {                          // while x*x > n
            x = (x + n / x) / 2;
        }
        return x;
    }

    public static void main(String[] args) {
        System.out.println("Linear: " + sqrtLinear(30));                               // 5
        System.out.println("Binary: " + sqrtBinary(30) + " " + sqrtBinary(2147395599L)); // 5 46339
        System.out.println("Newton: " + sqrtNewton(30) + " " + sqrtNewton(2147395599L)); // 5 46339
    }
}
