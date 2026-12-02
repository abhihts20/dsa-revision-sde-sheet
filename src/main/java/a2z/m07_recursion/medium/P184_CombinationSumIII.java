package a2z.m07_recursion.medium;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #184 Combination Sum III
 * https://takeuforward.org/practice/dsa/combination-sum-iii
 * =====================================================================================
 *
 * PROBLEM
 *   Return all combinations of k DISTINCT numbers from 1..9 that sum to n.
 *     Input : k = 3, n = 9  ->  Output: [[1, 2, 6], [1, 3, 5], [2, 3, 4]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: check all 2^9 = 512 subsets of 1..9 (bitmask), keeping those
 *    with size k and sum n. Backtracking: choose numbers in increasing order, prune
 *    when the sum is exceeded or the size reaches k."
 * 2. The search space is tiny (at most C(9, k) <= 126 combinations), so both are fast.
 *    The point is the pruning pattern.
 * 3. Approaches at a glance:
 *    | Approach                       | Time            | Space |
 *    |--------------------------------|-----------------|-------|
 *    | Bitmask over 2^9 subsets       | O(2^9 * 9)      | O(1)  |
 *    | Backtracking with pruning      | O(C(9,k) * k)   | O(k)  |
 * =====================================================================================
 */
public class P184_CombinationSumIII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every subset of {1..9} as a 9-bit mask
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are only 512 subsets of 1..9, so I can check each bitmask: if it has
    // ?    exactly k bits set and the chosen numbers sum to n, it's an answer. Iterating
    // ?    bits from low to high produces each combination in increasing order."
    // * COMPLEXITY: Time O(2^9 * 9), Space O(1) extra.
    // =================================================================================
    static List<List<Integer>> combinationSum3Bitmask(int k, int n) {
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << 9); mask++) {
            if (Integer.bitCount(mask) != k) continue;
            List<Integer> comb = new ArrayList<>();
            int sum = 0;
            for (int b = 0; b < 9; b++) {
                if ((mask >> b & 1) == 1) {
                    comb.add(b + 1);                 // bit b represents the number b + 1
                    sum += b + 1;
                }
            }
            if (sum == n) res.add(comb);
        }
        res.sort((x, y) -> {
            for (int i = 0; i < x.size(); i++) if (!x.get(i).equals(y.get(i))) return x.get(i) - y.get(i);
            return 0;
        });
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: backtracking in increasing order with pruning
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I pick numbers in increasing order starting from 'start', so each combination is
    // ?    built once and numbers are distinct. When I have k numbers, I record them only if
    // ?    the remaining sum is exactly 0. Inside the loop, if the current number exceeds
    // ?    the remaining sum, I break, because larger numbers won't fit either. The search
    // ?    is bounded by C(9, k) combinations."
    //
    // * DRY RUN (k = 3, n = 9)
    //   [1] rem 8 -> [1,2] rem 6 -> [1,2,6] rem 0 ✓ ; [1,3] rem 5 -> [1,3,5] ✓ ;
    //   [1,4] rem 4 -> 5 > 4 break ...
    //   [2] rem 7 -> [2,3] rem 4 -> [2,3,4] ✓ ...
    //
    // * COMPLEXITY: Time O(C(9,k) * k), Space O(k) recursion.
    // =================================================================================
    static List<List<Integer>> combinationSum3(int k, int n) {
        List<List<Integer>> res = new ArrayList<>();
        backtrack(k, n, 1, new ArrayList<>(), res);
        return res;
    }

    private static void backtrack(int k, int rem, int start, List<Integer> cur, List<List<Integer>> res) {
        if (cur.size() == k) {
            if (rem == 0) res.add(new ArrayList<>(cur));   // exactly k numbers summing to n
            return;
        }
        for (int x = start; x <= 9; x++) {
            if (x > rem) break;                      // larger numbers can't fit either
            cur.add(x);
            backtrack(k, rem - x, x + 1, cur, res);  // x + 1: numbers stay distinct & increasing
            cur.remove(cur.size() - 1);
        }
    }

    public static void main(String[] args) {
        System.out.println("Bitmask  : " + combinationSum3Bitmask(3, 9)); // [[1,2,6],[1,3,5],[2,3,4]]
        System.out.println("Backtrack: " + combinationSum3(3, 9));        // [[1,2,6],[1,3,5],[2,3,4]]
    }
}
