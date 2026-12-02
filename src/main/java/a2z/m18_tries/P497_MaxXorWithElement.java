package a2z.m18_tries;

import java.util.Arrays;

/**
 * =====================================================================================
 * #497 Maximum Xor with an element from an array (offline queries)
 * https://takeuforward.org/practice/dsa/maximum-xor-with-an-element-from-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   For each query [x, m]: max x ^ nums[j] over nums[j] <= m, or -1 if none.
 *     nums = [0,1,2,3,4], queries [[3,1],[1,3],[5,6]]  ->  [3, 3, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: per query scan all nums: O(Q * N).
 * OPTIMAL (OFFLINE): "The constraint nums[j] <= m changes per query. Sort nums ascending
 * and the queries by m ascending (remembering original indices). Sweep: before answering
 * a query, insert all nums <= m into the binary trie. Then the trie contains exactly the
 * allowed numbers, and the max-XOR walk applies. If the trie is empty, -1."
 * O(N log N + Q log Q + 31 (N + Q)).
 * =====================================================================================
 */
public class P497_MaxXorWithElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int[] brute(int[] nums, int[][] queries) {
        int[] res = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int best = -1;
            for (int x : nums) if (x <= queries[q][1]) best = Math.max(best, x ^ queries[q][0]);
            res[q] = best;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: offline sort + incremental binary trie
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort nums. Sort query indices by m. Pointer p over nums: while nums[p] <= m, insert
    // ?    it. If p == 0, the answer is -1; otherwise trie.maxXor(x). Write the answer at the
    // ?    query's original index."
    //
    // * DRY RUN: queries by m: [3,1] (m1), [1,3] (m3), [5,6] (m6)
    //   m=1: insert 0, 1 -> 3^0=3, 3^1=2 -> 3
    //   m=3: insert 2, 3 -> 1^2 = 3 -> 3
    //   m=6: insert 4 -> 5^2 = 7 -> 7      => [3, 3, 7]
    // =================================================================================
    static int[] optimal(int[] nums, int[][] queries) {
        int[] a = nums.clone();
        Arrays.sort(a);
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (x, y) -> Integer.compare(queries[x][1], queries[y][1]));
        P496_MaximumXorTwoNumbers.BitTrie trie = new P496_MaximumXorTwoNumbers.BitTrie();
        int[] res = new int[queries.length];
        int p = 0;
        for (int qi : order) {
            int x = queries[qi][0], m = queries[qi][1];
            while (p < a.length && a[p] <= m) trie.insert(a[p++]);   // admit allowed numbers
            res[qi] = p == 0 ? -1 : trie.maxXor(x);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] nums = {0, 1, 2, 3, 4};
        int[][] q = {{3, 1}, {1, 3}, {5, 6}};
        System.out.println(Arrays.toString(brute(nums, q)) + " " + Arrays.toString(optimal(nums, q)));   // [3, 3, 7] x2
    }
}
