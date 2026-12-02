package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #266 Non-overlapping Intervals
 * https://takeuforward.org/practice/dsa/non-overlapping-intervals
 * =====================================================================================
 *
 * PROBLEM
 *   Return the minimum number of intervals to REMOVE so the rest don't overlap
 *   (touching at an endpoint is fine).
 *     [[1,2], [1,2], [1,2]]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Minimum removals = n - (maximum number of non-overlapping intervals
 * kept). Keeping the maximum is exactly N-Meetings / Activity Selection: sort by END and
 * greedily keep intervals that start at or after the last kept end."
 * (Here touching is allowed, so the condition is start >= lastEnd instead of >.)
 * Complexity: O(n log n).
 * =====================================================================================
 */
public class P266_NonOverlappingIntervals {

    // =================================================================================
    // * APPROACH 1 — DP-style: sort by start, LIS of compatible intervals (O(n^2))
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A DP approach: sort by start; keep[i] = max number of non-overlapping intervals
    // ?    ending with interval i = 1 + max keep[j] over j < i with end[j] <= start[i]. The
    // ?    answer is n minus the max keep. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int eraseDp(int[][] intervals) {
        int n = intervals.length;
        if (n == 0) return 0;
        int[][] a = intervals.clone();
        Arrays.sort(a, (x, y) -> x[0] - y[0]);
        int[] keep = new int[n];
        int best = 0;
        for (int i = 0; i < n; i++) {
            keep[i] = 1;
            for (int j = 0; j < i; j++) {
                if (a[j][1] <= a[i][0]) keep[i] = Math.max(keep[i], keep[j] + 1);
            }
            best = Math.max(best, keep[i]);
        }
        return n - best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: greedy by earliest end
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of counting removals directly, I maximise how many intervals I keep.
    // ?    That's the activity-selection greedy: sort by end time, keep the first, then keep
    // ?    each next interval whose start is at least the last kept end, since touching is
    // ?    allowed. Every interval I don't keep is removed, so the answer is n - kept.
    // ?    O(n log n)."
    //
    // * DRY RUN ([[1,2],[1,2],[1,2]])
    //   sorted by end: same ; keep [1,2] lastEnd=2 ; [1,2]: 1 < 2 remove ; [1,2] remove
    //   kept = 1 -> removed = 3 - 1 = 2
    //
    // * DRY RUN ([[1,2],[2,3],[3,4],[1,3]]): sorted by end: [1,2] [2,3] [1,3] [3,4]
    //   keep [1,2] ; [2,3] 2>=2 keep ; [1,3] 1<3 remove ; [3,4] keep -> kept 3 -> remove 1
    //
    // * COMPLEXITY: Time O(n log n), Space O(1) (sorting a copy here).
    // =================================================================================
    static int eraseOverlapIntervals(int[][] intervals) {
        if (intervals.length == 0) return 0;
        int[][] a = intervals.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[1], y[1]));   // by end time
        int kept = 1, lastEnd = a[0][1];
        for (int i = 1; i < a.length; i++) {
            if (a[i][0] >= lastEnd) {                // no overlap (touching allowed)
                kept++;
                lastEnd = a[i][1];
            }
        }
        return a.length - kept;
    }

    public static void main(String[] args) {
        int[][] a = {{1, 2}, {1, 2}, {1, 2}}, b = {{1, 2}, {2, 3}, {3, 4}, {1, 3}};
        System.out.println(eraseDp(a) + " " + eraseOverlapIntervals(a));   // 2 2
        System.out.println(eraseDp(b) + " " + eraseOverlapIntervals(b));   // 1 1
    }
}
