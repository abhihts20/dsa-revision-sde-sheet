package a2z.m09_bitmanipulation;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #252 Single Number - I
 * https://takeuforward.org/practice/dsa/single-number---i
 * =====================================================================================
 *
 * PROBLEM
 *   Every element appears TWICE except one. Return that one.
 *     Input : [4, 1, 2, 1, 2]  ->  Output: 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: count each element with a nested loop, O(n^2). Hash map counts:
 *    O(n) time and O(n) space. XOR of everything: O(n) time and O(1) space."
 * 2. KEY INSIGHT: "XOR is commutative and associative, x ^ x = 0 and x ^ 0 = x. XOR-ing all
 *    elements cancels every pair, leaving the single element."
 * 3. Approaches at a glance:
 *    | Approach        | Time   | Space |
 *    |-----------------|--------|-------|
 *    | Nested count    | O(n^2) | O(1)  |
 *    | HashMap count   | O(n)   | O(n)  |
 *    | XOR all         | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P252_SingleNumberI {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count each element
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each element I count occurrences; the one with count 1 is the answer. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int singleBrute(int[] nums) {
        for (int x : nums) {
            int cnt = 0;
            for (int y : nums) if (y == x) cnt++;
            if (cnt == 1) return x;
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: HashMap frequency
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Count frequencies in one pass, then find the key with count 1. O(n) time, O(n) space."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int singleHash(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) if (e.getValue() == 1) return e.getKey();
        return -1;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: XOR of all elements
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I XOR all numbers together, each value that appears twice cancels itself,
    // ?    because x ^ x is 0, and the order doesn't matter since XOR is commutative and
    // ?    associative. What's left is the number that appears once. One pass, O(1) space."
    //
    // * DRY RUN ([4, 1, 2, 1, 2])
    //   0^4 = 4 ; 4^1 = 5 ; 5^2 = 7 ; 7^1 = 6 ; 6^2 = 4  -> 4
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int single(int[] nums) {
        int x = 0;
        for (int v : nums) x ^= v;                   // pairs cancel out
        return x;
    }

    public static void main(String[] args) {
        int[] a = {4, 1, 2, 1, 2};
        System.out.println(singleBrute(a) + " " + singleHash(a) + " " + single(a)); // 4 4 4
    }
}
