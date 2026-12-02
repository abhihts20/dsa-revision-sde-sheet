package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #264 Job sequencing Problem
 * https://takeuforward.org/practice/dsa/job-sequencing-problem
 * =====================================================================================
 *
 * PROBLEM
 *   Each job = [id, deadline, profit], takes 1 unit of time; one job at a time; profit
 *   counts only if finished by its deadline. Return [jobs done, max profit].
 *     Jobs = [[1,2,100], [2,1,19], [3,2,27], [4,1,25], [5,1,15]]  ->  [2, 127]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Consider jobs in DECREASING profit. Schedule each one as LATE as
 *    possible (in the latest free slot <= its deadline). Doing it late keeps earlier slots
 *    open for jobs with tighter deadlines."
 * 2. Progression in slot-finding:
 *    - Linear scan backwards from the deadline for a free slot: O(n * maxDeadline).
 *    - Disjoint Set Union "next free slot" (find(d) returns the latest free slot <= d):
 *      nearly O(n log n) overall (dominated by sorting).
 * 3. Approaches at a glance:
 *    | Approach                         | Time                   | Space        |
 *    |----------------------------------|------------------------|--------------|
 *    | Sort by profit + linear slot scan| O(n log n + n * maxD)  | O(maxD)      |
 *    | Sort by profit + DSU free slots  | O(n log n + n α(n))    | O(maxD)      |
 * =====================================================================================
 */
public class P264_JobSequencing {

    // =================================================================================
    // * APPROACH 1 — Greedy: highest profit first, latest free slot by linear scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort jobs by profit descending. I keep a slot array of size maxDeadline. For
    // ?    each job, I look for a free slot starting at its deadline and going backwards; if
    // ?    I find one, I book it and add the profit. Placing it as late as possible leaves
    // ?    earlier slots for jobs whose deadlines are earlier. Worst case O(n * maxDeadline)."
    //
    // * DRY RUN (sorted by profit: (1,d2,100) (3,d2,27) (4,d1,25) (2,d1,19) (5,d1,15))
    //   job1 d2: slot2 free -> take (100)
    //   job3 d2: slot2 taken, slot1 free -> take (127)
    //   job4 d1: slot1 taken -> skip ; job2, job5: skip
    //   -> [2, 127]
    //
    // * COMPLEXITY: Time O(n log n + n * maxD), Space O(maxD).
    // =================================================================================
    static int[] jobScheduling(int[][] jobs) {
        int[][] js = jobs.clone();
        Arrays.sort(js, (a, b) -> b[2] - a[2]);      // highest profit first
        int maxD = 0;
        for (int[] j : js) maxD = Math.max(maxD, j[1]);
        boolean[] slot = new boolean[maxD + 1];      // slot[t] = time t (1-based) booked?
        int count = 0, profit = 0;
        for (int[] j : js) {
            for (int t = j[1]; t >= 1; t--) {        // latest free slot <= deadline
                if (!slot[t]) {
                    slot[t] = true;
                    count++;
                    profit += j[2];
                    break;
                }
            }
        }
        return new int[]{count, profit};
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: DSU "latest free slot" structure
    // =================================================================================
    // ? INTUITION
    // ?   parent[t] points to the latest free slot <= t. find(t) == 0 means no free slot.
    // ?   After booking slot s, set parent[s] = s - 1 (the next free slot to its left).
    // ?   Path compression makes repeated searches nearly O(1).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid scanning slots, I use a disjoint-set where each slot points to the
    // ?    latest free slot at or before it. For a job with deadline d, find(d) gives that
    // ?    slot directly; if it's 0, no slot is free. When I book slot s, I union it with
    // ?    s - 1, so future searches skip it. With path compression, each find is almost
    // ?    constant, so the total is dominated by sorting: O(n log n)."
    //
    // * COMPLEXITY: Time O(n log n + n α(n)), Space O(maxD).
    // =================================================================================
    static int[] jobSchedulingDsu(int[][] jobs) {
        int[][] js = jobs.clone();
        Arrays.sort(js, (a, b) -> b[2] - a[2]);
        int maxD = 0;
        for (int[] j : js) maxD = Math.max(maxD, j[1]);
        int[] parent = new int[maxD + 1];
        for (int i = 0; i <= maxD; i++) parent[i] = i;   // every slot initially free
        int count = 0, profit = 0;
        for (int[] j : js) {
            int s = find(parent, Math.min(j[1], maxD));
            if (s > 0) {                             // a free slot exists
                parent[s] = s - 1;                   // book it; point to the slot before
                count++;
                profit += j[2];
            }
        }
        return new int[]{count, profit};
    }

    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];           // path halving
            x = parent[x];
        }
        return x;
    }

    public static void main(String[] args) {
        int[][] jobs = {{1, 2, 100}, {2, 1, 19}, {3, 2, 27}, {4, 1, 25}, {5, 1, 15}};
        System.out.println(Arrays.toString(jobScheduling(jobs)) + " " + Arrays.toString(jobSchedulingDsu(jobs))); // [2, 127] x2
    }
}
