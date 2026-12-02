package patterns.t01_arrays;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q02 Car Pooling                           PATTERN: difference array (sweep line)
 * (LeetCode 1094)
 * =====================================================================================
 *
 * PROBLEM
 *   trips[i] = [passengers, from, to] on a road (0..1000). The car has 'capacity' seats
 *   and drives east only. Passengers board at 'from' and leave at 'to'. Can every trip
 *   be served?
 *     [[2,1,5],[3,3,7]], capacity 4 -> false   (km 3..4 carries 5 people)
 *     [[2,1,5],[3,3,7]], capacity 5 -> true
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Many intervals each ADD a value over a range, then ask about the maximum load at any
 * point." That's a range-increment + single read = difference array. Equivalently, a sweep
 * line over +p / -p events.
 *
 * | Approach                          | Time               | Space          |
 * |-----------------------------------|--------------------|----------------|
 * | Brute: add to every km per trip   | O(n * L)           | O(L)           |
 * | Better: sort events / min-heap    | O(n log n)         | O(n)           |
 * | Optimal: difference array         | O(n + L)           | O(L)           |
 * =====================================================================================
 */
public class Q02_CarPooling {

    // =================================================================================
    // * APPROACH 1 — BRUTE: simulate the load at every kilometre
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each trip add p to load[from..to-1] (they leave AT
    // ?   'to'), then check the max. O(n * L) with L = road length."
    // =================================================================================
    static boolean brute(int[][] trips, int cap) {
        int[] load = new int[1001];
        for (int[] t : trips)
            for (int x = t[1]; x < t[2]; x++) load[x] += t[0];
        for (int v : load) if (v > cap) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sort by start + min-heap of drop-offs (no road-length bound)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Process trips in order of pickup. Before boarding a trip, pop every trip whose
    // ?    drop-off <= this pickup and free its seats. Then board and check the capacity.
    // ?    O(n log n), and it works even when coordinates are huge (no array of size L)."
    // =================================================================================
    static boolean better(int[][] trips, int cap) {
        int[][] t = trips.clone();
        Arrays.sort(t, (x, y) -> x[1] - y[1]);
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> x[2] - y[2]);   // by drop-off
        int load = 0;
        for (int[] trip : t) {
            while (!pq.isEmpty() && pq.peek()[2] <= trip[1]) load -= pq.poll()[0];   // drop-offs first
            load += trip[0];
            if (load > cap) return false;
            pq.add(trip);
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: difference array
    // =================================================================================
    // ? INTUITION
    // ?   A trip changes the load only at two points: +p at 'from' and -p at 'to'. Record just
    // ?   those, then a prefix sum reconstructs the load at every km.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "diff[from] += p and diff[to] -= p for every trip, in O(1) each. Then I sweep
    // ?    kilometres keeping a running sum, which is the number of passengers in the car.
    // ?    If it ever exceeds the capacity, return false. O(n + L)."
    //
    // * DRY RUN (cap 4): diff[1] += 2, diff[5] -= 2, diff[3] += 3, diff[7] -= 3
    //   running: km1 2, km2 2, km3 5 > 4 -> false
    //
    // WHY IT WORKS: the prefix sum of the difference array equals the sum of all active
    //   trips at that km. Note 'to' gets -p (not to+1) because they leave AT 'to'.
    // ! EDGE CASES: a trip ending where another starts (from == to of the other) -> no overlap.
    // * COMPLEXITY: Time O(n + L), Space O(L).
    // =================================================================================
    static boolean optimal(int[][] trips, int cap) {
        int[] diff = new int[1002];
        for (int[] t : trips) {
            diff[t[1]] += t[0];                       // board
            diff[t[2]] -= t[0];                       // alight
        }
        int load = 0;
        for (int d : diff) {
            load += d;
            if (load > cap) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        int[][] t = {{2, 1, 5}, {3, 3, 7}};
        System.out.println(brute(t, 4) + " " + better(t, 4) + " " + optimal(t, 4));   // false x3
        System.out.println(brute(t, 5) + " " + better(t, 5) + " " + optimal(t, 5));   // true x3
    }
}
