package patterns.t09_greedy;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * PATTERN GUIDE — GREEDY
 * =====================================================================================
 *
 * Greedy = make the locally best choice and never revisit it. It's correct only if you can
 * PROVE it, usually by one of:
 *   - EXCHANGE ARGUMENT: take any optimal solution that differs from greedy's first choice;
 *     swapping in the greedy choice doesn't make it worse, so some optimal solution agrees
 *     with greedy, and you repeat.
 *   - "STAYS AHEAD": after each step, greedy's partial solution is at least as good as any
 *     other's.
 * If you can't argue it, suspect DP (e.g. coin change with arbitrary denominations).
 *
 * | # | Pattern                              | Signal / rule                                       |
 * |---|--------------------------------------|-----------------------------------------------------|
 * | 1 | Interval scheduling (sort by END)    | max non-overlapping intervals, min arrows/removals  |
 * | 2 | Interval merging (sort by START)     | merge / insert intervals, covering                  |
 * | 3 | Sort + two pointers pairing          | pair heaviest with lightest (boats, cookies)        |
 * | 4 | Running balance / reset point        | gas station, jump game: track the reach / deficit   |
 * | 5 | Greedy + heap ("best available now") | IPO, task scheduler, course schedule III, meetings  |
 * | 6 | Last-occurrence / farthest reach     | partition labels, jump game II                      |
 *
 * WHERE THESE APPEAR IN THE SHEET: #259-#272 (cookies, lemonade, fractional knapsack,
 *   jump games, job sequencing, meetings, intervals, platforms, candy).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Minimum Arrows to Burst Balloons  -> sort by end
 *   Q02 Partition Labels                  -> last occurrence / farthest reach
 *   Q03 Gas Station                       -> running balance with reset
 *   Q04 Boats to Save People              -> sort + two pointers pairing
 *   Q05 IPO (maximise capital)            -> greedy + heap
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // * PATTERN 1 — INTERVAL SCHEDULING: max number of non-overlapping intervals
    // =================================================================================
    // RULE: sort by END time; take an interval if it starts after the last taken end.
    // WHY: the interval that ends first leaves the most room for the rest (exchange
    //   argument: swapping any optimal first pick for the earliest-ending one keeps it
    //   valid).
    // =================================================================================
    static int maxNonOverlapping(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[1], y[1]));
        int count = 0;
        long lastEnd = Long.MIN_VALUE;
        for (int[] x : a) if (x[0] >= lastEnd) { count++; lastEnd = x[1]; }
        return count;
    }

    // =================================================================================
    // * PATTERN 4 — RUNNING REACH (jump game I)
    // =================================================================================
    // Track the farthest index reachable so far; if i passes it, we're stuck.
    // =================================================================================
    static boolean canJump(int[] a) {
        int reach = 0;
        for (int i = 0; i < a.length; i++) {
            if (i > reach) return false;
            reach = Math.max(reach, i + a[i]);
        }
        return true;
    }

    // =================================================================================
    // * PATTERN 5 — GREEDY + HEAP: min meeting rooms (always reuse the room freeing earliest)
    // =================================================================================
    static int minRooms(int[][] iv) {
        int[][] a = iv.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] x : a) {
            if (!ends.isEmpty() && ends.peek() <= x[0]) ends.poll();   // reuse a free room
            ends.add(x[1]);
        }
        return ends.size();
    }

    public static void main(String[] args) {
        System.out.println(maxNonOverlapping(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}));   // 3
        System.out.println(canJump(new int[]{2, 3, 1, 1, 4}) + " " + canJump(new int[]{3, 2, 1, 0, 4}));   // true false
        System.out.println(minRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}}));                // 2
    }
}
