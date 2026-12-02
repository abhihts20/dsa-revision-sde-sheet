package patterns.t09_greedy;

/**
 * =====================================================================================
 * Q03 Gas Station                           PATTERN: running balance with reset point
 * (LeetCode 134)
 * =====================================================================================
 *
 * PROBLEM
 *   Circular route: station i gives gas[i], driving to i+1 costs cost[i]. Starting with an
 *   empty tank, return the unique start index that completes the circuit, or -1.
 *     gas = [1,2,3,4,5], cost = [3,4,5,1,2]  ->  3
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * TWO FACTS make this a one-pass greedy:
 *   1. If sum(gas) < sum(cost), it's impossible. Otherwise a solution exists.
 *   2. If starting at s, the tank first goes negative at station j, then NO station in
 *      [s..j] can be a start: each of them reaches j with at most the fuel s had (s
 *      arrived at each with fuel >= 0). So jump the candidate start to j + 1.
 *
 * | Approach                                 | Time   | Space |
 * |------------------------------------------|--------|-------|
 * | Brute: simulate from every start         | O(n^2) | O(1)  |
 * | Optimal: one pass with a reset           | O(n)   | O(1)  |
 * =====================================================================================
 */
public class Q03_GasStation {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] gas, int[] cost) {
        int n = gas.length;
        for (int s = 0; s < n; s++) {
            int tank = 0, k = 0;
            for (; k < n; k++) {
                int i = (s + k) % n;
                tank += gas[i] - cost[i];
                if (tank < 0) break;
            }
            if (k == n) return s;
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I track total = the overall surplus, and tank = the surplus since the current
    // ?    candidate start. If tank drops below 0 at i, no start in [start..i] works (fact 2),
    // ?    so start = i + 1 and tank = 0. At the end, if total >= 0 the candidate is valid
    // ?    (fact 1); else -1. O(n), O(1)."
    //
    // * DRY RUN: diffs [-2,-2,-2,3,3]
    //   i0 tank -2 -> start 1 ; i1 -2 -> start 2 ; i2 -2 -> start 3 ; i3 3 ; i4 6 ; total 0 >= 0 -> 3
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] gas, int[] cost) {
        int total = 0, tank = 0, start = 0;
        for (int i = 0; i < gas.length; i++) {
            int d = gas[i] - cost[i];
            total += d;
            tank += d;
            if (tank < 0) {                           // can't reach i+1 from start
                start = i + 1;
                tank = 0;
            }
        }
        return total >= 0 ? start : -1;
    }

    public static void main(String[] args) {
        System.out.println(brute(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}) + " " + optimal(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}));   // 3 3
        System.out.println(brute(new int[]{2, 3, 4}, new int[]{3, 4, 3}) + " " + optimal(new int[]{2, 3, 4}, new int[]{3, 4, 3}));                         // -1 -1
    }
}
