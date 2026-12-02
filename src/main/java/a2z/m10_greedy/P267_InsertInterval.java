package a2z.m10_greedy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #267 Insert Interval
 * https://takeuforward.org/practice/dsa/insert-interval
 * =====================================================================================
 *
 * PROBLEM
 *   Insert newInterval into a SORTED list of non-overlapping intervals, merging as needed.
 *     intervals = [[1,2],[3,5],[6,7],[8,10]], newInterval = [4,8]
 *     ->  [[1,2],[3,10]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: append newInterval, re-sort, run Merge Intervals (#268):
 *    O(n log n). Optimal: one pass in three phases: O(n)."
 * 2. KEY INSIGHT (3 phases):
 *    (a) intervals ending BEFORE newInterval starts -> copy as is
 *    (b) intervals overlapping newInterval -> absorb: new.start = min, new.end = max
 *    (c) intervals starting AFTER newInterval ends -> copy as is
 * 3. Approaches at a glance:
 *    | Approach                 | Time       | Space |
 *    |--------------------------|------------|-------|
 *    | Append + sort + merge    | O(n log n) | O(n)  |
 *    | Three-phase linear scan  | O(n)       | O(n) output |
 * =====================================================================================
 */
public class P267_InsertInterval {

    // =================================================================================
    // * APPROACH 1 — Append, sort, merge
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can just add the new interval to the list, sort by start, and run the standard
    // ?    merge-intervals sweep. O(n log n) because of the sort; it ignores that the input
    // ?    is already sorted."
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int[][] insertBrute(int[][] intervals, int[] newInterval) {
        List<int[]> all = new ArrayList<>(Arrays.asList(intervals));
        all.add(newInterval);
        all.sort((a, b) -> a[0] - b[0]);
        List<int[]> res = new ArrayList<>();
        for (int[] cur : all) {
            if (res.isEmpty() || res.get(res.size() - 1)[1] < cur[0]) res.add(cur.clone());
            else res.get(res.size() - 1)[1] = Math.max(res.get(res.size() - 1)[1], cur[1]);
        }
        return res.toArray(new int[0][]);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: single pass, three phases
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the intervals are sorted and disjoint, one pass works. Phase one: copy every
    // ?    interval that ends before the new one starts. Phase two: while intervals start at
    // ?    or before the new interval's end, they overlap, so I expand the new interval to
    // ?    cover them with min of starts and max of ends. Then I add the merged interval.
    // ?    Phase three: copy the rest. Each interval is touched once: O(n)."
    //
    // * DRY RUN (intervals [[1,2],[3,5],[6,7],[8,10]], new [4,8])
    //   phase a: [1,2] ends 2 < 4 -> copy
    //   phase b: [3,5] start 3 <= 8 -> new = [3,8] ; [6,7] -> [3,8] ; [8,10] 8 <= 8 -> [3,10]
    //            add [3,10]
    //   phase c: nothing left
    //   -> [[1,2],[3,10]]
    //
    // * COMPLEXITY: Time O(n), Space O(n) for the result.
    // =================================================================================
    static int[][] insert(int[][] intervals, int[] newInterval) {
        List<int[]> res = new ArrayList<>();
        int i = 0, n = intervals.length;
        int s = newInterval[0], e = newInterval[1];
        while (i < n && intervals[i][1] < s) res.add(intervals[i++]);   // (a) fully left
        while (i < n && intervals[i][0] <= e) {                         // (b) overlapping
            s = Math.min(s, intervals[i][0]);
            e = Math.max(e, intervals[i][1]);
            i++;
        }
        res.add(new int[]{s, e});
        while (i < n) res.add(intervals[i++]);                          // (c) fully right
        return res.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        int[][] iv = {{1, 2}, {3, 5}, {6, 7}, {8, 10}};
        System.out.println(Arrays.deepToString(insertBrute(iv, new int[]{4, 8})));   // [[1, 2], [3, 10]]
        System.out.println(Arrays.deepToString(insert(iv, new int[]{4, 8})));        // [[1, 2], [3, 10]]
        System.out.println(Arrays.deepToString(insert(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5})));   // [[1, 5], [6, 9]]
    }
}
