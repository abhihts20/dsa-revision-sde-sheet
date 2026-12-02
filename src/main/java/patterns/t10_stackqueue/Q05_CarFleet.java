package patterns.t10_stackqueue;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q05 Car Fleet                             PATTERN: sort + monotonic stack of arrival times
 * (LeetCode 853)
 * =====================================================================================
 *
 * PROBLEM
 *   Cars at position[i] with speed[i] drive to target on a one-lane road. A faster car
 *   that catches up joins the slower car's fleet (moving at the slower speed). How many
 *   fleets arrive?
 *     target 12, pos [10,8,0,5,3], speed [2,4,1,1,3]  ->  3
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Process cars from CLOSEST to target backwards. Each car's solo arrival time is
 * t = (target - pos) / speed. A car behind with t <= the fleet ahead's time catches up and
 * merges; a car with a larger t forms a new, slower fleet. The fleet leaders' times form an
 * increasing stack.
 *
 * | Approach                                | Time       | Space |
 * |-----------------------------------------|------------|-------|
 * | Simulation with time steps (brute)      | O(n * T) imprecise | O(n) |
 * | Optimal: sort by position + stack       | O(n log n) | O(n)  |
 * | Optimal': same, keep only the last time | O(n log n) | O(1) extra |
 * =====================================================================================
 */
public class Q05_CarFleet {

    // =================================================================================
    // * APPROACH 1 — Stack of fleet arrival times
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort cars by position descending. For each car compute its time. If the stack is
    // ?    empty or time > top, it can't catch the fleet ahead: push (a new fleet). Otherwise
    // ?    it merges and inherits the fleet's time, so don't push. The answer is the stack
    // ?    size. O(n log n) for the sort."
    //
    // * DRY RUN: by position desc: 10 (t=1), 8 (t=1), 5 (t=7), 3 (t=3), 0 (t=12)
    //   10 push [1] ; 8: 1 <= 1 merge ; 5: 7 > 1 push [1,7] ; 3: 3 <= 7 merge ; 0: 12 push -> 3
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int withStack(int target, int[] pos, int[] speed) {
        int n = pos.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> pos[b] - pos[a]);   // closest to target first
        Deque<Double> st = new ArrayDeque<>();
        for (int i : idx) {
            double t = (double) (target - pos[i]) / speed[i];
            if (st.isEmpty() || t > st.peek()) st.push(t);   // slower than the fleet ahead -> new fleet
        }
        return st.size();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: only the last fleet's time matters
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Only the top is compared, so keep a single variable
    // ?   lastTime and count the pushes."
    // =================================================================================
    static int optimal(int target, int[] pos, int[] speed) {
        int n = pos.length;
        int[][] cars = new int[n][];
        for (int i = 0; i < n; i++) cars[i] = new int[]{pos[i], speed[i]};
        Arrays.sort(cars, (a, b) -> b[0] - a[0]);
        int fleets = 0;
        double lastTime = 0;
        for (int[] c : cars) {
            double t = (double) (target - c[0]) / c[1];
            if (t > lastTime) { fleets++; lastTime = t; }
        }
        return fleets;
    }

    public static void main(String[] args) {
        int[] pos = {10, 8, 0, 5, 3}, sp = {2, 4, 1, 1, 3};
        System.out.println(withStack(12, pos, sp) + " " + optimal(12, pos, sp));   // 3 3
        System.out.println(withStack(100, new int[]{0, 2, 4}, new int[]{4, 2, 1}) + " " + optimal(100, new int[]{0, 2, 4}, new int[]{4, 2, 1}));   // 1 1
    }
}
