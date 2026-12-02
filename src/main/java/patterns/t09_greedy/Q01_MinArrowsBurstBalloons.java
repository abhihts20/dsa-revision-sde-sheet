package patterns.t09_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q01 Minimum Number of Arrows to Burst Balloons   PATTERN: interval scheduling (sort by end)
 * (LeetCode 452)
 * =====================================================================================
 *
 * PROBLEM
 *   Balloons are intervals [xstart, xend]. A vertical arrow at x bursts every balloon with
 *   xstart <= x <= xend. Minimum arrows to burst all.
 *     [[10,16],[2,8],[1,6],[7,12]]  ->  2   (arrows at 6 and 12)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Minimum points that stab all intervals" is dual to the max non-overlapping intervals:
 * same greedy. Sort by END; shoot at the end of the first unburst balloon (as far right as
 * possible while still hitting it, which maximises how many later ones it also hits).
 * PITFALL: coordinates can be Integer.MIN/MAX, so compare with Integer.compare, not
 * subtraction.
 *
 * | Approach                                     | Time       | Space |
 * |----------------------------------------------|------------|-------|
 * | Brute: shoot at an endpoint, remove hit, repeat | O(n^2)  | O(n)  |
 * | Optimal: sort by end, one pass               | O(n log n) | O(1)  |
 * =====================================================================================
 */
public class Q01_MinArrowsBurstBalloons {

    // =================================================================================
    // * APPROACH 1 — BRUTE: repeatedly shoot at the smallest remaining end
    // =================================================================================
    static int brute(int[][] p) {
        boolean[] burst = new boolean[p.length];
        int arrows = 0, left = p.length;
        while (left > 0) {
            long x = Long.MAX_VALUE;
            for (int i = 0; i < p.length; i++) if (!burst[i]) x = Math.min(x, p[i][1]);
            arrows++;
            for (int i = 0; i < p.length; i++)
                if (!burst[i] && p[i][0] <= x && x <= p[i][1]) { burst[i] = true; left--; }
        }
        return arrows;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort by end. Shoot the first arrow at the first balloon's end. Every later balloon
    // ?    starting <= that x is burst by it; the first balloon starting after x needs a new
    // ?    arrow at ITS end. The earliest end is the best position: any arrow bursting the
    // ?    first balloon is at <= its end, and moving it right up to the end only hits more.
    // ?    O(n log n)."
    //
    // * DRY RUN: sorted by end [1,6],[2,8],[7,12],[10,16]
    //   arrow at 6 (bursts [1,6],[2,8]) ; [7,12] starts > 6 -> arrow at 12 (bursts [10,16]) -> 2
    // * COMPLEXITY: Time O(n log n), Space O(1) (excluding the sort).
    // =================================================================================
    static int optimal(int[][] points) {
        int[][] p = points.clone();
        Arrays.sort(p, (a, b) -> Integer.compare(a[1], b[1]));
        int arrows = 1;
        int x = p[0][1];
        for (int i = 1; i < p.length; i++) {
            if (p[i][0] > x) {                        // not reached by the current arrow
                arrows++;
                x = p[i][1];
            }
        }
        return arrows;
    }

    public static void main(String[] args) {
        int[][] p = {{10, 16}, {2, 8}, {1, 6}, {7, 12}};
        System.out.println(brute(p) + " " + optimal(p));   // 2 2
        int[][] q = {{1, 2}, {3, 4}, {5, 6}, {7, 8}};
        System.out.println(brute(q) + " " + optimal(q));   // 4 4
        int[][] r = {{-2147483646, -2147483645}, {2147483646, 2147483647}};
        System.out.println(brute(r) + " " + optimal(r));   // 2 2
    }
}
