package patterns.t04_binarysearch;

/**
 * =====================================================================================
 * Q04 Minimum Speed to Arrive on Time       PATTERN: binary search on answer (minimise)
 * (LeetCode 1870)
 * =====================================================================================
 *
 * PROBLEM
 *   Take n trains in order with distances dist[i] at a common integer speed. Every train
 *   except the last departs only at an integer hour (so you wait: ceil). Minimum speed to
 *   arrive within 'hour' (a double), or -1. Speed is capped at 10^7.
 *     dist = [1,3,2], hour = 6    ->  1
 *     dist = [1,3,2], hour = 2.7  ->  3
 *     dist = [1,3,2], hour = 1.9  -> -1
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Minimum speed such that the total time <= hour": higher speed never increases the time,
 * so feasibility is monotonic (F F F T T T). Binary search the first feasible speed in
 * [1, 10^7].
 *   time(s) = sum over i < n-1 of ceil(d_i / s)  +  d_{n-1} / s   (the last leg is not rounded)
 * Quick impossibility check: you need at least n-1 full hours plus something, so if
 * hour <= n - 1, return -1.
 *
 * | Approach                          | Time               | Space |
 * |-----------------------------------|--------------------|-------|
 * | Brute: try speeds 1, 2, 3, ...    | O(n * 10^7)        | O(1)  |
 * | Optimal: binary search the speed  | O(n log 10^7)      | O(1)  |
 * =====================================================================================
 */
public class Q04_MinSpeedToArriveOnTime {

    static final int MAX = 10_000_000;

    static boolean onTime(int[] d, double hour, int s) {
        double t = 0;
        for (int i = 0; i < d.length - 1; i++) t += (d[i] + s - 1) / s;   // integer ceil
        t += (double) d[d.length - 1] / s;                                 // last leg is exact
        return t <= hour + 1e-9;
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE (with an early cap for the demo)
    // =================================================================================
    static int brute(int[] d, double hour) {
        for (int s = 1; s <= MAX; s++) if (onTime(d, hour, s)) return s;
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: first feasible speed
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If hour <= n-1 it's impossible, since the first n-1 legs take at least one full
    // ?    hour each, plus a positive last leg. Otherwise binary search speed in [1, 10^7]
    // ?    with the half-open 'first true' template. The check is O(n) using an integer
    // ?    ceil for the waited legs. O(n log 10^7)."
    //
    // * DRY RUN (hour 2.7): speed 3 -> ceil(1/3) + ceil(3/3) + 2/3 = 1 + 1 + 0.67 = 2.67 <= 2.7 ok ;
    //   speed 2 -> 1 + 2 + 1 = 4 > 2.7 -> answer 3
    // ! EDGE CASES: floating error with values like 2.01 -> compare with a small epsilon.
    // * COMPLEXITY: Time O(n log 10^7), Space O(1).
    // =================================================================================
    static int optimal(int[] d, double hour) {
        if (hour <= d.length - 1) return -1;
        int ans = PatternGuide.firstTrue(1, MAX + 1, s -> onTime(d, hour, s));
        return ans > MAX ? -1 : ans;
    }

    public static void main(String[] args) {
        int[] d = {1, 3, 2};
        System.out.println(brute(d, 6) + " " + optimal(d, 6));       // 1 1
        System.out.println(brute(d, 2.7) + " " + optimal(d, 2.7));   // 3 3
        System.out.println(optimal(d, 1.9));                         // -1
    }
}
