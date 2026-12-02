package a2z.m09_bitmanipulation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * #254 Single Number - III
 * https://takeuforward.org/practice/dsa/single-number---iii
 * =====================================================================================
 *
 * PROBLEM
 *   Exactly TWO elements appear once; all others appear twice. Return the two in
 *   ascending order.
 *     Input : [4, 7, 4, 2, 9, 2]  ->  Output: [7, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "HashMap counts: O(n) time and space. Optimal: XOR everything to get
 *    a ^ b, use a set bit of it to split the numbers into two groups, and XOR each
 *    group. O(n) time, O(1) space."
 * 2. KEY INSIGHT: "a != b, so a ^ b has at least one set bit, a position where a and b
 *    differ. Grouping all numbers by that bit puts a and b in DIFFERENT groups, while
 *    each pair stays together (equal numbers have equal bits). Each group is then
 *    'Single Number I'."
 * 3. Rightmost set bit: xr & -xr. Careful with Integer.MIN_VALUE: (xr & (xr - 1)) ^ xr
 *    also works.
 * 4. Approaches at a glance:
 *    | Approach              | Time | Space |
 *    |-----------------------|------|-------|
 *    | HashMap counts        | O(n) | O(n)  |
 *    | XOR + bit partition   | O(n) | O(1)  |
 * =====================================================================================
 */
public class P254_SingleNumberIII {

    // =================================================================================
    // * APPROACH 1 — HashMap frequency
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Count every value; collect those with count 1; sort the two. O(n) time and space."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] singleHash(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        List<Integer> res = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) if (e.getValue() == 1) res.add(e.getKey());
        int a = res.get(0), b = res.get(1);
        return new int[]{Math.min(a, b), Math.max(a, b)};
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: XOR, split by the rightmost differing bit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "XOR of all numbers leaves a ^ b, since every pair cancels. I take its rightmost
    // ?    set bit with xr & -xr; a and b differ at that bit. Then I XOR all numbers that
    // ?    have this bit set into one bucket and all others into another. Pairs land in the
    // ?    same bucket and cancel, so one bucket ends up as a and the other as b. O(n) time,
    // ?    O(1) space."
    //
    // * DRY RUN ([4, 7, 4, 2, 9, 2])
    //   xr = 7 ^ 9 = 0111 ^ 1001 = 1110 (14)
    //   rightmost set bit = 0010 (2)
    //   bit set   : 7 (0111), 2, 2   -> 7 ^ 2 ^ 2 = 7
    //   bit clear : 4, 4, 9 (1001)   -> 4 ^ 4 ^ 9 = 9
    //   -> [7, 9]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int[] single(int[] nums) {
        int xr = 0;
        for (int x : nums) xr ^= x;                  // = a ^ b
        int bit = xr & -xr;                          // rightmost set bit (a, b differ here)
        int b1 = 0, b2 = 0;
        for (int x : nums) {
            if ((x & bit) != 0) b1 ^= x;             // group with the bit set
            else b2 ^= x;                            // group with the bit clear
        }
        return new int[]{Math.min(b1, b2), Math.max(b1, b2)};
    }

    public static void main(String[] args) {
        int[] a = {4, 7, 4, 2, 9, 2};
        System.out.println(Arrays.toString(singleHash(a)) + " " + Arrays.toString(single(a))); // [7, 9] [7, 9]
    }
}
