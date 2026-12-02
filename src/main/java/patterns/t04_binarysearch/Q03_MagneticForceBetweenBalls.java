package patterns.t04_binarysearch;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q03 Magnetic Force Between Two Balls      PATTERN: binary search on answer (max-min)
 * (LeetCode 1552)
 * =====================================================================================
 *
 * PROBLEM
 *   Place m balls in baskets at the given positions to MAXIMISE the minimum distance
 *   between any two balls.
 *     position = [1,2,3,4,7], m = 3  ->  3   (balls at 1, 4, 7)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Maximise the minimum" is the textbook binary-search-on-answer signal (same as Aggressive
 * Cows, sheet #151). feasible(d) = "can I place m balls pairwise >= d apart?", checked
 * greedily (always place at the earliest basket that is far enough). If d is feasible,
 * every smaller d is too: monotonic (T T T F F), so find the LAST true.
 *
 * | Approach                                   | Time                 | Space |
 * |--------------------------------------------|----------------------|-------|
 * | Brute: try every d from 1 upwards          | O(n * range)         | O(1)  |
 * | Optimal: binary search d + greedy check    | O(n log n + n log range) | O(1) |
 * =====================================================================================
 */
public class Q03_MagneticForceBetweenBalls {

    // greedy feasibility: place the first ball at p[0], then each next one as early as possible
    static boolean canPlace(int[] p, int m, int d) {
        int placed = 1, last = p[0];
        for (int i = 1; i < p.length && placed < m; i++)
            if (p[i] - last >= d) { placed++; last = p[i]; }
        return placed >= m;
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: increase d until infeasible
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Sort, then try d = 1, 2, ... while it's feasible; the
    // ?   last feasible d is the answer. O(n * (max - min))."
    // =================================================================================
    static int brute(int[] position, int m) {
        int[] p = position.clone();
        Arrays.sort(p);
        int d = 1;
        while (canPlace(p, m, d + 1)) d++;
        return d;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search the largest feasible d
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort the positions. The answer lies in [1, (max-min)/(m-1)]. For mid, the greedy
    // ?    check places balls left to right whenever the gap >= mid. Greedy is optimal because
    // ?    placing a ball earlier never hurts later placements. If feasible, try larger
    // ?    (lo = mid), else smaller (hi = mid - 1). I use the upper mid to avoid an infinite
    // ?    loop. O(n log n) sort + O(n log range)."
    //
    // * DRY RUN ([1,2,3,4,7], m=3): range [1, 3]
    //   mid 2: place 1, 3, 7 -> ok -> lo 2 ; mid 3: place 1, 4, 7 -> ok -> lo 3 -> answer 3
    // * COMPLEXITY: Time O(n log n + n log(range)), Space O(1).
    // =================================================================================
    static int optimal(int[] position, int m) {
        int[] p = position.clone();
        Arrays.sort(p);
        int lo = 1, hi = (p[p.length - 1] - p[0]) / (m - 1);
        while (lo < hi) {
            int mid = lo + (hi - lo + 1) / 2;         // upper mid for "last true"
            if (canPlace(p, m, mid)) lo = mid;
            else hi = mid - 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        System.out.println(brute(new int[]{1, 2, 3, 4, 7}, 3) + " " + optimal(new int[]{1, 2, 3, 4, 7}, 3));                          // 3 3
        System.out.println(optimal(new int[]{5, 4, 3, 2, 1, 1000000000}, 2));   // 999999999 (brute would take ~1e9 steps here)
    }
}
