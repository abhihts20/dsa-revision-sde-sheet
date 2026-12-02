package a2z.m07_recursion.subsequences;

/**
 * =====================================================================================
 * #177 Check if there exists a subsequence with sum K
 * https://takeuforward.org/practice/dsa/check-if-there-exists-a-subsequence-with-sum-k
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if some subsequence of nums has sum exactly k.
 *     Input : nums = [4, 2, 9], k = 6  ->  Output: true   ([4, 2])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Pattern: "Pick / not-pick recursion. For a YES/NO question, return a boolean and
 *    STOP EXPLORING as soon as one branch returns true (short-circuit)."
 * 2. Progression: "Enumerate all 2^n subsets (pick / not-pick): O(2^n). Add pruning when
 *    all numbers are positive. The optimal for moderate k is DP subset-sum, O(n*k)
 *    (covered in the DP module, #456)."
 * 3. Approaches at a glance:
 *    | Approach                           | Time      | Space   |
 *    |------------------------------------|-----------|---------|
 *    | Pick/not-pick with early return    | O(2^n)    | O(n)    |
 *    | DP (memo / tabulation)             | O(n * k)  | O(n*k) -> O(k) |
 * =====================================================================================
 */
public class P177_SubsequenceWithSumK {

    // =================================================================================
    // * APPROACH 1 — Pick / Not-pick recursion with short-circuit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "My recursive function takes the index and the sum still needed. If the needed
    // ?    sum is 0, I found a subsequence, so I return true. If I've run out of elements,
    // ?    I return false. Otherwise I try picking nums[i], reducing the remaining sum, and
    // ?    if that returns true I stop immediately; else I try not picking it. In the worst
    // ?    case it's O(2^n), but it stops at the first success. With positive numbers I can
    // ?    also prune when the remaining sum goes negative."
    //
    // * DRY RUN (nums = [4, 2, 9], k = 6)
    //   f(0, 6): pick 4 -> f(1, 2): pick 2 -> f(2, 0) -> rem == 0 -> TRUE (stop)
    //
    // * COMPLEXITY: Time O(2^n) worst, Space O(n) recursion.
    // =================================================================================
    static boolean existsRecursive(int[] nums, int k) {
        return solve(nums, 0, k);
    }

    private static boolean solve(int[] nums, int i, long rem) {
        if (rem == 0) return true;                   // found a subsequence with the sum
        if (i == nums.length) return false;          // no elements left
        if (solve(nums, i + 1, rem - nums[i])) return true;   // pick nums[i]
        return solve(nums, i + 1, rem);                       // not pick nums[i]
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL for non-negative numbers & moderate k: subset-sum DP
    // =================================================================================
    // ? INTUITION
    // ?   can[s] = true if some subsequence of the processed prefix sums to s.
    // ?   For each x, update s from k down to x: can[s] |= can[s - x]. Iterating s downward
    // ?   ensures each element is used at most once.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The recursion revisits the same (index, remaining sum) states, so it can be
    // ?    memoised into a DP. With a one-dimensional boolean array of size k + 1, can[0] is
    // ?    true, and for each number I update sums from high to low, so each number is used
    // ?    at most once. O(n * k) time, O(k) space. This is the classic subset-sum DP."
    //
    // * DRY RUN (nums = [4, 2, 9], k = 6)
    //   start can = {0}
    //   x=4 -> {0,4}
    //   x=2 -> {0,2,4,6}   -> can[6] = true
    //
    // * COMPLEXITY: Time O(n * k), Space O(k).
    // =================================================================================
    static boolean existsDp(int[] nums, int k) {
        boolean[] can = new boolean[k + 1];
        can[0] = true;                               // empty subsequence
        for (int x : nums) {
            for (int s = k; s >= x; s--) {           // downward: each x used at most once
                if (can[s - x]) can[s] = true;
            }
        }
        return can[k];
    }

    public static void main(String[] args) {
        int[] a = {4, 2, 9};
        System.out.println("Recursion: " + existsRecursive(a, 6) + " " + existsRecursive(a, 5)); // true false
        System.out.println("DP       : " + existsDp(a, 6) + " " + existsDp(a, 5));               // true false
    }
}
