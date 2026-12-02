package patterns.t09_greedy;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q05 IPO                                   PATTERN: greedy + heap ("best affordable now")
 * (LeetCode 502)
 * =====================================================================================
 *
 * PROBLEM
 *   Start with capital w. Project i needs capital[i] to start and adds profits[i] (the
 *   capital isn't consumed). Do at most k projects; maximise the final capital.
 *     k=2, w=0, profits=[1,2,3], capital=[0,1,1]  ->  4   (do 0 -> w=1, then 2 -> w=4)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Each step, among the projects we CAN afford, take the one with the max profit. Capital
 * only grows, so affordability only expands, and taking the biggest profit now never hurts
 * later options (it only unlocks more). Implementation: sort projects by capital and
 * stream newly affordable ones into a MAX-heap of profits.
 *
 * | Approach                                       | Time            | Space |
 * |------------------------------------------------|-----------------|-------|
 * | Brute: each round scan all for the best affordable | O(k * n)    | O(n)  |
 * | Optimal: sort by capital + max-heap            | O(n log n + k log n) | O(n) |
 * =====================================================================================
 */
public class Q05_IPO {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int k, int w, int[] profits, int[] capital) {
        boolean[] done = new boolean[profits.length];
        for (int r = 0; r < k; r++) {
            int best = -1;
            for (int i = 0; i < profits.length; i++)
                if (!done[i] && capital[i] <= w && (best == -1 || profits[i] > profits[best])) best = i;
            if (best == -1) break;                    // nothing affordable
            done[best] = true;
            w += profits[best];
        }
        return w;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort project indices by required capital. A pointer pushes every project with
    // ?    capital <= w into a max-heap of profits. Each of the k rounds: push the newly
    // ?    affordable ones, then pop the max profit and add it to w. If the heap is empty,
    // ?    stop early. O(n log n + k log n)."
    //
    // * DRY RUN: sorted by capital: p0(c0), p1(c1), p2(c1)
    //   round 1 (w=0): push p0 -> take 1 -> w=1
    //   round 2 (w=1): push p1, p2 -> take 3 -> w=4
    // * COMPLEXITY: Time O((n + k) log n), Space O(n).
    // =================================================================================
    static int optimal(int k, int w, int[] profits, int[] capital) {
        int n = profits.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Integer.compare(capital[a], capital[b]));
        PriorityQueue<Integer> maxProfit = new PriorityQueue<>((a, b) -> b - a);
        int p = 0;
        for (int r = 0; r < k; r++) {
            while (p < n && capital[idx[p]] <= w) maxProfit.add(profits[idx[p++]]);   // newly affordable
            if (maxProfit.isEmpty()) break;
            w += maxProfit.poll();
        }
        return w;
    }

    public static void main(String[] args) {
        System.out.println(brute(2, 0, new int[]{1, 2, 3}, new int[]{0, 1, 1}) + " " + optimal(2, 0, new int[]{1, 2, 3}, new int[]{0, 1, 1}));   // 4 4
        System.out.println(brute(3, 0, new int[]{1, 2, 3}, new int[]{0, 1, 2}) + " " + optimal(3, 0, new int[]{1, 2, 3}, new int[]{0, 1, 2}));   // 6 6
    }
}
