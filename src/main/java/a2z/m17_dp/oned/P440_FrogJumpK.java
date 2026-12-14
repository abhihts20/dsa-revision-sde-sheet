package a2z.m17_dp.oned;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #440 Frog jump with K distances
 * https://takeuforward.org/practice/dsa/frog-jump-with-k-distances
 * =====================================================================================
 *
 * PROBLEM
 *   Like Frog Jump, but from i you may jump to any of i+1 .. i+k.
 *     [10, 30, 40, 50, 20], k = 3  ->  30   (0 -> 1 -> 4: 20 + 10)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * f(i) = min over j in 1..k with i-j >= 0 of f(i-j) + |h[i] - h[i-j]|
 * Recursion O(k^n) -> memo/tabulation O(n*k) time, O(n) space.
 * Space optimisation to O(k) is possible (a ring buffer of the last k values), but the
 * standard answer is O(n*k) / O(n).
 * (Note: a monotonic-deque speedup does NOT apply directly, because the cost depends on
 * both i and j through |h[i]-h[j]|.)
 * =====================================================================================
 */
public class P440_FrogJumpK {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Try all k previous positions; O(k^n)."
    //
    // * DRY RUN (h = [10, 30, 40, 50, 20], k = 3, called as rec(4))
    //   Each call tries all k jump lengths back and keeps the cheapest arrival.
    //    state  | options (jump j, from index, cost)                   | result
    //   rec(1)  | j=1 from 0: 0 + |30-10| = 20                         | 20
    //   rec(2)  | j=1 from 1: 20 + |40-30| = 30 ; j=2 from 0: 0 + 30   | 30
    //   rec(3)  | j=1 from 2: 30 + 10 = 40 ; j=2 from 1: 20 + 20 = 40  |
    //           | j=3 from 0: 0 + |50-10| = 40                         | 40
    //   rec(4)  | j=1 from 3: 40 + |20-50| = 70                        |
    //           | j=2 from 2: 30 + |20-40| = 50                        |
    //           | j=3 from 1: 20 + |20-30| = 30                        | 30
    //   -> 30, taking the three-step jump from stone 1 straight to stone 4.
    //   The tree is far worse than the two-jump version: every state spawns up to k
    //   children, so the plain recursion is O(k^n). rec(1) alone is reached from
    //   rec(2), rec(3) and rec(4).
    //
    // =================================================================================
    static int recursion(int[] h, int k) {
        return rec(h.length - 1, h, k);
    }

    private static int rec(int i, int[] h, int k) {
        if (i == 0) return 0;
        int best = Integer.MAX_VALUE;
        for (int j = 1; j <= k && i - j >= 0; j++) best = Math.min(best, rec(i - j, h, k) + Math.abs(h[i] - h[i - j]));
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "n states, each loops k: O(n*k) time, O(n) space."
    //
    // * DRY RUN (h = [10, 30, 40, 50, 20], k = 3, dp filled with -1)
    //   Identical recursion, but each index is solved once and then served from dp.
    //    call   | dp[i] on entry | work                                   | dp after
    //   memo(4) |      -1        | needs memo(3), memo(2), memo(1)        |
    //   memo(3) |      -1        | needs memo(2), memo(1), memo(0)        |
    //   memo(2) |      -1        | needs memo(1), memo(0)                 |
    //   memo(1) |      -1        | 0 + |30-10| = 20                       | dp[1] = 20
    //   memo(2) |  resumes       | min(20 + 10, 0 + 30) = 30              | dp[2] = 30
    //   memo(3) |  resumes       | min(30+10, 20+20, 0+40) = 40           | dp[3] = 40
    //   memo(4) |  resumes       | min(40+30, 30+20, 20+10) = 30          | dp[4] = 30
    //   Every later reference to memo(1) and memo(2) is a CACHE HIT returning at once.
    //   -> 30, with dp = [-1, 20, 30, 40, 30].
    //   n states, each costing O(k) to fill, gives O(n*k) time against the O(k^n) of
    //   plain recursion.
    //
    // =================================================================================
    static int memo(int[] h, int k) {
        int[] dp = new int[h.length];
        Arrays.fill(dp, -1);
        return memo(h.length - 1, h, k, dp);
    }

    private static int memo(int i, int[] h, int k, int[] dp) {
        if (i == 0) return 0;
        if (dp[i] != -1) return dp[i];
        int best = Integer.MAX_VALUE;
        for (int j = 1; j <= k && i - j >= 0; j++) best = Math.min(best, memo(i - j, h, k, dp) + Math.abs(h[i] - h[i - j]));
        return dp[i] = best;
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[0] = 0; for i, dp[i] = min over the last k. O(n*k)."
    // * DRY RUN: dp0=0, dp1=20, dp2=min(20+10, 0+30)=30, dp3=min(30+10,20+20,0+40)=40,
    //          dp4=min(40+30, 30+20, 20+10)=30 -> 30
    // * COMPLEXITY: Time O(n*k), Space O(n).
    // =================================================================================
    static int tabulation(int[] h, int k) {
        int n = h.length;
        int[] dp = new int[n];
        for (int i = 1; i < n; i++) {
            dp[i] = Integer.MAX_VALUE;
            for (int j = 1; j <= k && i - j >= 0; j++) dp[i] = Math.min(dp[i], dp[i - j] + Math.abs(h[i] - h[i - j]));
        }
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 4 — O(k) space with a window of the last k dp values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[i] uses only dp[i-k..i-1], so I keep a deque of
    // ?   (index, value) for the last k states. O(n*k) time, O(k) space."
    //
    // * DRY RUN (h = [10, 30, 40, 50, 20], k = 3)
    //   Only the last k dp values can ever be read, so a deque holds exactly those as
    //   (index, dp) pairs and the oldest is dropped once it falls out of reach.
    //    i | window (index, dp) | candidates                        | cur | window after
    //    1 | (0,0)              | 0 + |30-10| = 20                  | 20  | (0,0) (1,20)
    //    2 | (0,0) (1,20)       | 0+30 = 30 ; 20+10 = 30            | 30  | (0,0) (1,20) (2,30)
    //    3 | (0,0) (1,20) (2,30)| 0+40 ; 20+20 ; 30+10 -> all 40     | 40  | drop (0,0):
    //      |                    |                                   |     | (1,20) (2,30) (3,40)
    //    4 | (1,20) (2,30) (3,40)| 20+10 = 30 ; 30+20 = 50 ; 40+30=70| 30  | drop (1,20)
    //   -> 30.
    //   The index must be stored alongside the value: the cost term |h[i] - h[j]| needs
    //   to know WHICH stone each dp value belongs to, which a bare queue of numbers
    //   could not tell it. Space falls from O(n) to O(k).
    //
    // =================================================================================
    static int spaceOptimised(int[] h, int k) {
        Deque<int[]> window = new ArrayDeque<>();    // (index, dp) of the last k states
        window.addLast(new int[]{0, 0});
        int cur = 0;
        for (int i = 1; i < h.length; i++) {
            cur = Integer.MAX_VALUE;
            for (int[] st : window) cur = Math.min(cur, st[1] + Math.abs(h[i] - h[st[0]]));
            window.addLast(new int[]{i, cur});
            if (window.size() > k) window.pollFirst();
        }
        return cur;
    }

    public static void main(String[] args) {
        int[] h = {10, 30, 40, 50, 20};
        System.out.println(recursion(h, 3) + " " + memo(h, 3) + " " + tabulation(h, 3) + " " + spaceOptimised(h, 3));   // 30 x4
    }
}
