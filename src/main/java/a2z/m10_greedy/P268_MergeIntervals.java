package a2z.m10_greedy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #268 Merge Intervals
 * https://takeuforward.org/practice/dsa/merge-intervals
 * =====================================================================================
 *
 * PROBLEM
 *   Merge all overlapping (inclusive) intervals.
 *     [[1, 4], [4, 5], [7, 9]]  ->  [[1, 5], [7, 9]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: for each interval, extend its end by scanning all later
 *    (sorted) intervals that overlap, skipping those already absorbed: O(n^2). Optimal:
 *    sort by start, then one sweep comparing with the LAST merged interval:
 *    O(n log n)."
 * 2. KEY INSIGHT: "After sorting by start, an interval can only overlap the most recent
 *    merged interval. If cur.start <= last.end, extend last.end = max(last.end, cur.end);
 *    else start a new merged interval."
 * 3. Approaches at a glance:
 *    | Approach                    | Time       | Space |
 *    |-----------------------------|------------|-------|
 *    | Sort + nested absorb        | O(n^2)     | O(n)  |
 *    | Sort + single sweep         | O(n log n) | O(n)  |
 * =====================================================================================
 */
public class P268_MergeIntervals {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort, then for each start absorb all overlapping later ones
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After sorting by start, I take interval i as a new group, then scan forward,
    // ?    absorbing every interval that starts within the group's current end. I skip i if
    // ?    it's already inside the last added group. The nested scan is O(n^2) in the worst
    // ?    case."
    // * COMPLEXITY: Time O(n log n + n^2), Space O(n).
    // =================================================================================
    static int[][] mergeBrute(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, (x, y) -> x[0] - y[0]);
        List<int[]> res = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            int s = a[i][0], e = a[i][1];
            if (!res.isEmpty() && e <= res.get(res.size() - 1)[1]) continue;   // already covered
            for (int j = i + 1; j < a.length; j++) {
                if (a[j][0] <= e) e = Math.max(e, a[j][1]);   // overlaps -> extend
                else break;
            }
            res.add(new int[]{s, e});
        }
        return res.toArray(new int[0][]);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort by start, single sweep
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort intervals by start. Then I go through them: if the result is empty, or the
    // ?    current interval starts after the last merged interval ends, it starts a new
    // ?    group, so I append it. Otherwise it overlaps, and I extend the last interval's
    // ?    end to the max of both ends. The sort is O(n log n) and the sweep O(n)."
    //
    // * DRY RUN ([[1,4],[4,5],[7,9]])
    //   [1,4] -> res [[1,4]]
    //   [4,5] : 4 <= 4 overlap -> end = max(4,5) -> [[1,5]]
    //   [7,9] : 7 > 5 new      -> [[1,5],[7,9]]
    //
    // * COMPLEXITY: Time O(n log n), Space O(n) for the output.
    // =================================================================================
    static int[][] merge(int[][] intervals) {
        int[][] a = intervals.clone();
        Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
        List<int[]> res = new ArrayList<>();
        for (int[] cur : a) {
            if (res.isEmpty() || res.get(res.size() - 1)[1] < cur[0]) {
                res.add(new int[]{cur[0], cur[1]});  // no overlap -> new interval
            } else {
                int[] last = res.get(res.size() - 1);
                last[1] = Math.max(last[1], cur[1]); // overlap -> extend
            }
        }
        return res.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        int[][] iv = {{1, 4}, {4, 5}, {7, 9}}, iv2 = {{1, 3}, {8, 10}, {2, 6}, {15, 18}};
        System.out.println(Arrays.deepToString(mergeBrute(iv)) + " " + Arrays.deepToString(merge(iv)));    // [[1,5],[7,9]]
        System.out.println(Arrays.deepToString(mergeBrute(iv2)) + " " + Arrays.deepToString(merge(iv2)));  // [[1,6],[8,10],[15,18]]
    }
}
