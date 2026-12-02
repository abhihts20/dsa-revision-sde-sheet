package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #265 N meetings in one room
 * https://takeuforward.org/practice/dsa/n-meetings-in-one-room
 * =====================================================================================
 *
 * PROBLEM
 *   Given meeting start and end times and ONE room, return the maximum number of meetings
 *   that can be held. A meeting can't start at the same time another ends (strict: s > end).
 *     start = [1, 3, 0, 5], end = [2, 4, 6, 7]  ->  3   (meetings 1, 2, 4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW (Activity Selection)
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Always pick the meeting that ENDS EARLIEST among those that can still
 *    be held. Finishing early leaves the most time for the rest."
 * 2. Why not 'earliest start' or 'shortest duration'? Counter-examples:
 *      earliest start: [0, 10] blocks [1, 2], [3, 4]
 *      shortest:       [5, 7] overlaps both [1, 6] and [6.5, 10], blocking 2 meetings
 * 3. Exchange argument: replacing the first meeting of any optimal schedule with the
 *    earliest-ending meeting keeps it valid and the same size.
 * Complexity: O(n log n) for sorting + O(n) scan.
 * =====================================================================================
 */
public class P265_NMeetingsOneRoom {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try all subsets (for understanding only)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The brute force checks every subset of meetings for compatibility and takes the
    // ?    largest valid one: O(2^n * n log n). Greedy by earliest end time solves it
    // ?    optimally in O(n log n)."
    // * COMPLEXITY: Time O(2^n * n log n), Space O(n).
    // =================================================================================
    static int maxMeetingsBrute(int[] start, int[] end) {
        int n = start.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            int[][] chosen = new int[Integer.bitCount(mask)][];
            int k = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) chosen[k++] = new int[]{start[i], end[i]};
            Arrays.sort(chosen, (a, b) -> a[1] - b[1]);
            boolean ok = true;
            for (int i = 1; i < chosen.length && ok; i++) if (chosen[i][0] <= chosen[i - 1][1]) ok = false;
            if (ok) best = Math.max(best, chosen.length);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort by end time, pick greedily
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort meetings by end time. I always take the first one and remember its end
    // ?    time. Then for each next meeting, if it starts strictly after the last chosen end,
    // ?    I take it and update the end; otherwise I skip it. Choosing the earliest-ending
    // ?    meeting leaves the most room for later ones. Sorting is O(n log n), the scan
    // ?    O(n)."
    //
    // * DRY RUN (start [1,3,0,5], end [2,4,6,7])
    //   sorted by end: (1,2) (3,4) (0,6) (5,7)
    //   take (1,2) lastEnd=2 ; (3,4): 3 > 2 take, lastEnd=4 ; (0,6): 0 <= 4 skip ;
    //   (5,7): 5 > 4 take -> 3 meetings
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int maxMeetings(int[] start, int[] end) {
        int n = start.length;
        int[][] m = new int[n][2];
        for (int i = 0; i < n; i++) m[i] = new int[]{start[i], end[i]};
        Arrays.sort(m, (a, b) -> a[1] - b[1]);       // earliest finishing first
        int count = 0, lastEnd = Integer.MIN_VALUE;
        for (int[] mt : m) {
            if (mt[0] > lastEnd) {                   // strictly after the previous meeting
                count++;
                lastEnd = mt[1];
            }
        }
        return count;
    }

    public static void main(String[] args) {
        int[] s = {1, 3, 0, 5}, e = {2, 4, 6, 7};
        System.out.println(maxMeetingsBrute(s, e) + " " + maxMeetings(s, e));   // 3 3
        System.out.println(maxMeetings(new int[]{1, 3, 0, 5, 8, 5}, new int[]{2, 4, 6, 7, 9, 9}));   // 4
    }
}
