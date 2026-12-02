package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #263 Shortest Job First
 * https://takeuforward.org/practice/dsa/shortest-job-first
 * =====================================================================================
 *
 * PROBLEM
 *   Process burst times (all arriving at time 0) scheduled by Shortest Job First (SJF,
 *   non-preemptive). Return the AVERAGE WAITING TIME, floored to an integer.
 *     bt = [3, 1, 2]  ->  order 1, 2, 3 -> waits 0, 1, 3 -> 4 / 3 = 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Waiting time of a job = sum of burst times of all jobs run BEFORE it.
 * 2. KEY INSIGHT (why SJF is optimal for average waiting time): "A job's burst time is
 *    added to the waiting time of every job after it. Running short jobs first means the
 *    numbers added the most times are the smallest." (Exchange argument: swapping two
 *    adjacent jobs where the longer is first strictly reduces total waiting time.)
 * 3. Approaches at a glance:
 *    | Approach                           | Time       | Space |
 *    |------------------------------------|------------|-------|
 *    | Sort + running prefix sum          | O(n log n) | O(n)  |
 *    | Sort + weighted formula (n-1-i)    | O(n log n) | O(n)  |
 * =====================================================================================
 */
public class P263_ShortestJobFirst {

    // =================================================================================
    // * APPROACH 1 — Sort, accumulate waiting time with a running clock
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the burst times ascending. I keep a clock t starting at 0. For each job,
    // ?    its waiting time is the current t, which I add to the total, and then t increases
    // ?    by its burst. The average is total / n, using integer division for the floor.
    // ?    Sorting is O(n log n)."
    //
    // * DRY RUN (bt = [3, 1, 2] -> sorted [1, 2, 3])
    //   job 1: wait 0, t = 1
    //   job 2: wait 1, t = 3
    //   job 3: wait 3, t = 6
    //   total wait = 4 -> 4 / 3 = 1
    //
    // * COMPLEXITY: Time O(n log n), Space O(n) for the sorted copy.
    // =================================================================================
    static long averageWaitingTime(int[] bt) {
        int[] a = bt.clone();
        Arrays.sort(a);                              // shortest job first
        long t = 0, totalWait = 0;
        for (int burst : a) {
            totalWait += t;                          // this job waited for everything before it
            t += burst;
        }
        return totalWait / a.length;                 // floor of the average
    }

    // =================================================================================
    // * APPROACH 2 — Closed formula after sorting
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Equivalently, after sorting, job i's burst is counted in the waiting time of every
    // ?    job after it, which is n - 1 - i jobs. So total wait = sum of a[i] * (n-1-i). That
    // ?    formula is also the proof that sorting ascending minimises the sum."
    // * DRY RUN: sorted [1,2,3]: 1*2 + 2*1 + 3*0 = 4 -> 4/3 = 1
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static long averageWaitingTimeFormula(int[] bt) {
        int[] a = bt.clone();
        Arrays.sort(a);
        int n = a.length;
        long total = 0;
        for (int i = 0; i < n; i++) total += (long) a[i] * (n - 1 - i);
        return total / n;
    }

    public static void main(String[] args) {
        System.out.println(averageWaitingTime(new int[]{3, 1, 2}) + " " + averageWaitingTimeFormula(new int[]{3, 1, 2})); // 1 1
        System.out.println(averageWaitingTime(new int[]{4, 3, 7, 1, 2}));                                                  // 4
    }
}
