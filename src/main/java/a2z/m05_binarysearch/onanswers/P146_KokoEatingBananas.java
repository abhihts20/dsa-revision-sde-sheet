package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #146 Koko eating bananas
 * https://takeuforward.org/practice/dsa/koko-eating-bananas
 * =====================================================================================
 *
 * PROBLEM
 *   Piles of bananas and h hours. Each hour Koko picks ONE pile and eats up to k bananas
 *   from it (if fewer remain, she finishes the pile and waits). Find the minimum speed k
 *   to finish all piles within h hours.
 *     Input : piles = [3, 6, 7, 11], h = 8  ->  Output: 4
 *       k = 4: 1 + 2 + 2 + 3 = 8 hours ✓ ; k = 3: 1 + 2 + 3 + 4 = 10 hours ✗
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Model: hours(k) = sum(ceil(pile / k)). Same shape as #145.
 * 2. Range: k in [1, max(pile)]. At k = max, each pile takes 1 hour (n hours, and the
 *    problem guarantees h >= n). Faster than max gains nothing.
 * 3. Monotonic: larger k -> fewer (or equal) hours. Want the SMALLEST k with
 *    hours(k) <= h.
 * 4. Approaches at a glance:
 *    | Approach              | Time              | Space |
 *    |-----------------------|-------------------|-------|
 *    | Try k = 1..max        | O(max * n)        | O(1)  |
 *    | Binary search on k    | O(n * log max)    | O(1)  |
 * =====================================================================================
 */
public class P146_KokoEatingBananas {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every speed
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each speed k from 1 to the largest pile, compute total hours as the sum of
    // ?    ceil(pile / k), and return the first k that fits within h. O(max * n)."
    //
    // * DRY RUN (piles = [3, 6, 7, 11], h = 8)
    //    k | ceil(3/k)+ceil(6/k)+ceil(7/k)+ceil(11/k) | hours | hours <= 8 ?
    //    1 |         3 + 6 + 7 + 11                   |  27   | no
    //    2 |         2 + 3 + 4 + 6                    |  15   | no
    //    3 |         1 + 2 + 3 + 4                    |  10   | no
    //    4 |         1 + 2 + 2 + 3                    |   8   | YES -> return 4
    //   Speeds 1..3 are all too slow and 4..max are all fast enough, so the answers
    //   form the pattern [no, no, no, YES, YES, ...] that binary search needs.
    //
    // * COMPLEXITY: Time O(max * n), Space O(1).
    // =================================================================================
    static int minSpeedLinear(int[] piles, int h) {
        int max = 0;
        for (int p : piles) max = Math.max(max, p);
        for (int k = 1; k <= max; k++) {
            if (hours(piles, k) <= h) return k;
        }
        return max;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on speed
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The answer lies between 1 and the largest pile. If Koko can finish at speed k,
    // ?    she can also finish at any faster speed, so feasibility is monotonic. I binary
    // ?    search for the smallest feasible k: if hours(mid) <= h, I record mid and try
    // ?    slower; otherwise I go faster. Each feasibility check is O(n), giving
    // ?    O(n log max). I sum hours in a long since it can be large at slow speeds."
    //
    // * DRY RUN (piles = [3, 6, 7, 11], h = 8)          ans = 11
    //   low high mid | hours                       | <= 8? | action
    //    1   11   6  | 1+1+2+2 = 6                 | yes   | ans=6, high=5
    //    1    5   3  | 1+2+3+4 = 10                | no    | low=4
    //    4    5   4  | 1+2+2+3 = 8                 | yes   | ans=4, high=3
    //   return 4
    //
    // * COMPLEXITY: Time O(n log max), Space O(1).
    // =================================================================================
    static int minSpeed(int[] piles, int h) {
        int max = 0;
        for (int p : piles) max = Math.max(max, p);
        int low = 1, high = max, ans = max;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (hours(piles, mid) <= h) {
                ans = mid;                           // feasible; try slower
                high = mid - 1;
            } else {
                low = mid + 1;                       // too slow
            }
        }
        return ans;
    }

    private static long hours(int[] piles, int k) {
        long total = 0;
        for (int p : piles) total += (p + k - 1) / k;   // ceil(p / k) hours for this pile
        return total;
    }

    public static void main(String[] args) {
        int[] a = {3, 6, 7, 11};
        System.out.println("Linear: " + minSpeedLinear(a, 8)); // 4
        System.out.println("Binary: " + minSpeed(a, 8));       // 4
    }
}
