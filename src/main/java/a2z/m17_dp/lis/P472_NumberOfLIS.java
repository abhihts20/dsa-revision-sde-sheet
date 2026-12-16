package a2z.m17_dp.lis;

/**
 * =====================================================================================
 * #472 Number of Longest Increasing Subsequences
 * https://takeuforward.org/practice/dsa/number-of-longest-increasing-subsequences
 * =====================================================================================
 *
 * PROBLEM
 *     [2, 2, 2, 2]  ->  4   (each single element is an LIS of length 1)
 *     [1, 3, 5, 4, 7]  ->  2   (1,3,5,7 and 1,3,4,7)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Augment the O(n^2) LIS: alongside len[i] keep cnt[i] = number of LIS of length len[i]
 *  ending at i. For j < i with a[j] < a[i]:
 *    len[j] + 1 >  len[i] -> len[i] = len[j] + 1, cnt[i] = cnt[j]   (new best; inherit)
 *    len[j] + 1 == len[i] -> cnt[i] += cnt[j]                       (another way)
 *  The answer is the sum of cnt[i] over i with len[i] == maxLen. Same shape as 'number of
 *  shortest paths' in Dijkstra."
 * BRUTE: enumerate all subsequences, O(2^n * n). OPTIMAL here: O(n^2). (An O(n log n)
 * version exists with segment trees / BITs, worth mentioning only.)
 * =====================================================================================
 */
public class P472_NumberOfLIS {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all subsequences
    //
    // * DRY RUN (a = [1, 3, 5, 4, 7])
    //   Every non-empty mask is tested for strict increase, the longest length is
    //   tracked, and the number of masks achieving it is counted.
    //    mask (indices) | subsequence     | strictly increasing ? | length
    //    0,1,2,4        | [1, 3, 5, 7]    | yes                   |  4
    //    0,1,3,4        | [1, 3, 4, 7]    | yes                   |  4
    //    0,1,2,3,4      | [1, 3, 5, 4, 7] | 4 <= 5 -> no          |  —
    //    0,1,2          | [1, 3, 5]       | yes                   |  3
    //   -> bestLen = 4 and count = 2: [1,3,5,7] and [1,3,4,7].
    //   The counter resets rather than accumulates when a longer length appears
    //   (count = 1, not count++), which is the line to get right — accumulating would
    //   leave the shorter subsequences counted alongside the longer ones.
    //   ([2,2,2,2] gives 4: no pair is strictly increasing, so the longest length is 1
    //   and each of the four single elements is its own LIS. A common wrong answer here
    //   is 1, from treating equal values as one subsequence.)
    //   O(2^n * n) masks, which the O(n^2) count-and-length DP replaces.
    //
    // =================================================================================
    static int brute(int[] a) {
        int n = a.length, bestLen = 0, count = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            int prev = Integer.MIN_VALUE, len = 0;
            boolean ok = true;
            for (int i = 0; i < n && ok; i++)
                if ((mask >> i & 1) == 1) {
                    if (a[i] <= prev) ok = false;
                    prev = a[i];
                    len++;
                }
            if (!ok) continue;
            if (len > bestLen) { bestLen = len; count = 1; }
            else if (len == bestLen) count++;
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: len[] + cnt[]
    // =================================================================================
    // * DRY RUN ([1,3,5,4,7])
    //   len = [1,2,3,3,4], cnt = [1,1,1,1, (from 5:1)+(from 4:1)=2] -> maxLen 4 -> 2
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int optimal(int[] a) {
        int n = a.length, maxLen = 0, ans = 0;
        int[] len = new int[n], cnt = new int[n];
        for (int i = 0; i < n; i++) {
            len[i] = 1;
            cnt[i] = 1;
            for (int j = 0; j < i; j++) {
                if (a[j] >= a[i]) continue;
                if (len[j] + 1 > len[i]) { len[i] = len[j] + 1; cnt[i] = cnt[j]; }   // inherit
                else if (len[j] + 1 == len[i]) cnt[i] += cnt[j];                      // accumulate
            }
            maxLen = Math.max(maxLen, len[i]);
        }
        for (int i = 0; i < n; i++) if (len[i] == maxLen) ans += cnt[i];
        return ans;
    }

    public static void main(String[] args) {
        System.out.println(brute(new int[]{2, 2, 2, 2}) + " " + optimal(new int[]{2, 2, 2, 2}));         // 4 4
        System.out.println(brute(new int[]{1, 3, 5, 4, 7}) + " " + optimal(new int[]{1, 3, 5, 4, 7}));   // 2 2
    }
}
