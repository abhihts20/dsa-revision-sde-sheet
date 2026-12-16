package a2z.m17_dp.lis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #469 Largest Divisible Subset
 * https://takeuforward.org/practice/dsa/largest-divisible-subset
 * =====================================================================================
 *
 * PROBLEM
 *   Largest subset where for every pair, one divides the other.
 *     [1, 2, 4, 8, 3]  ->  [1, 2, 4, 8]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "After SORTING, a set is pairwise-divisible iff each element divides the
 * next (a chain), because divisibility is transitive: a | b and b | c imply a | c. So it
 * becomes 'Print LIS' with the condition a[i] % a[j] == 0 instead of a[j] < a[i]."
 * Subset means order doesn't matter, so sorting is allowed.
 * BRUTE: check all 2^n subsets. OPTIMAL: sort + LIS-style dp with parents, O(n^2).
 * =====================================================================================
 */
public class P469_LargestDivisibleSubset {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all subsets
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Generate every subset of the sorted array and keep the
    // ?   largest that is a divisibility chain. O(2^n * n)."
    //
    // * DRY RUN (nums = [1, 2, 4, 8, 3], sorted to [1, 2, 3, 4, 8])
    //   Sorting first is what makes the check one-directional: in a divisible subset
    //   every element divides the next, so it is enough to test each new element
    //   against the LAST one kept rather than against all of them.
    //   All 2^5 = 32 masks are generated; 18 of them form valid chains:
    //    mask      | elements picked | valid ?                  | best so far
    //    00000     | (empty)         | yes, trivially           | []
    //    00001     | [1]             | yes                      | [1]
    //    00011     | [1, 2]          | 2 % 1 == 0               | [1, 2]
    //    01011     | [1, 2, 4]       | 4 % 2 == 0               | [1, 2, 4]
    //    11011     | [1, 2, 4, 8]    | 8 % 4 == 0               | [1, 2, 4, 8]
    //    00101     | [1, 3]          | 3 % 1 == 0               | (shorter)
    //    01101     | [1, 3, 4]       | 4 % 3 != 0 -> rejected    | —
    //    11111     | [1,2,3,4,8]     | 3 % 2 != 0 -> rejected    | —
    //   -> [1, 2, 4, 8], length 4.
    //   Transitivity is doing quiet work here: because 8 % 4 == 0 and 4 % 2 == 0, the
    //   mask never has to check 8 % 2. That is exactly the property the O(n^2) DP
    //   relies on when it extends the best chain ending at each element.
    //
    // =================================================================================
    static List<Integer> brute(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<Integer> best = new ArrayList<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> cur = new ArrayList<>();
            boolean ok = true;
            for (int i = 0; i < a.length && ok; i++)
                if ((mask >> i & 1) == 1) {
                    if (!cur.isEmpty() && a[i] % cur.get(cur.size() - 1) != 0) ok = false;
                    cur.add(a[i]);
                }
            if (ok && cur.size() > best.size()) best = cur;
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort + LIS dp with parent pointers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort. dp[i] = largest chain ending at a[i]; for j < i, if a[i] % a[j] == 0, extend.
    // ?    Track the parent to rebuild the chain. O(n^2) time, O(n) space."
    //
    // * DRY RUN (sorted [1,2,3,4,8]): dp = [1,2,2,3,4], parents 8->4->2->1 -> [1,2,4,8]
    // =================================================================================
    static List<Integer> optimal(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int n = a.length, best = 0, last = 0;
        int[] dp = new int[n], parent = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            parent[i] = i;
            for (int j = 0; j < i; j++)
                if (a[i] % a[j] == 0 && dp[j] + 1 > dp[i]) { dp[i] = dp[j] + 1; parent[i] = j; }
            if (dp[i] > best) { best = dp[i]; last = i; }
        }
        List<Integer> res = new ArrayList<>();
        res.add(a[last]);
        while (parent[last] != last) { last = parent[last]; res.add(a[last]); }
        Collections.reverse(res);
        return res;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 4, 8, 3};
        System.out.println(brute(a) + " " + optimal(a));   // [1, 2, 4, 8] x2
    }
}
