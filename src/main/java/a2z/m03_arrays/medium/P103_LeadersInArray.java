package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #103 Leaders in an Array
 * https://takeuforward.org/practice/dsa/leaders-in-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   An element is a LEADER if it is strictly greater than every element to its right.
 *   The last element is always a leader. Return leaders in their original order.
 *     Input : [16, 17, 4, 3, 5, 2]
 *     Output: [17, 5, 2]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Strictly greater, or greater-or-equal?" (Strictly. With [5, 5] only the last
 *      5 is a leader.)
 *    - "Output order: original order, or the order found?" (Original.)
 *
 * 2. Progression:
 *    "Brute force checks each element against everything on its right, O(n^2).
 *     The condition 'greater than everything on the right' is just 'greater than the
 *     MAXIMUM on the right'. Scanning from the right, I can maintain that maximum in
 *     O(1), which gives O(n)."
 *
 * 3. KEY INSIGHT:
 *    "Greater than ALL elements to the right" == "greater than max(right side)".
 *    Replace a for-all check with one running maximum.
 *
 * 4. Pattern recognition:
 *    The "suffix max / prefix min" trick also appears in Best Time to Buy and Sell
 *    Stock, Trapping Rain Water (prefix and suffix max arrays) and Next Greater Element.
 *
 * 5. Approaches at a glance:
 *    | Approach                  | Time   | Space        |
 *    |---------------------------|--------|--------------|
 *    | Brute (check right side)  | O(n^2) | O(1) extra   |
 *    | Right-to-left running max | O(n)   | O(1) extra   |
 * =====================================================================================
 */
public class P103_LeadersInArray {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: compare with every element on the right
    // =================================================================================
    // ? INTUITION
    // ?   Apply the definition literally. For index i, look at every j > i. If any
    // ?   nums[j] >= nums[i], i is not a leader.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each element I'll scan everything to its right. If I find anything greater
    // ?    than or equal to it, it's not a leader; otherwise I add it to the answer.
    // ?    Because I visit elements left to right, the output is already in the original
    // ?    order. This is O(n^2). The repeated work is that I keep re-scanning the right
    // ?    side, but all I really need from it is its maximum."
    //
    // * ALGORITHM
    //   1. For i = 0..n-1:
    //        leader = true
    //        for j = i+1..n-1: if nums[j] >= nums[i] -> leader = false, break
    //        if leader -> add nums[i]
    //
    // * DRY RUN  ([16, 17, 4, 3, 5, 2])
    //   i | nums[i] | right side         | blocked by | leader?
    //   0 |   16    | 17,4,3,5,2         | 17         | no
    //   1 |   17    | 4,3,5,2            | -          | YES
    //   2 |    4    | 3,5,2              | 5          | no
    //   3 |    3    | 5,2                | 5          | no
    //   4 |    5    | 2                  | -          | YES
    //   5 |    2    | (empty)            | -          | YES
    //   -> [17, 5, 2]
    //
    // * COMPLEXITY
    //   Time : O(n^2) — the inner loop runs up to n-1-i times for each i.
    //   Space: O(1) extra (output list not counted).
    // =================================================================================
    static List<Integer> leadersBrute(int[] nums) {
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < nums.length; i++) {
            boolean leader = true;                  // assume leader until disproved
            for (int j = i + 1; j < nums.length; j++) {
                if (nums[j] >= nums[i]) {           // something on the right is not smaller
                    leader = false;
                    break;                          // no need to look further
                }
            }
            if (leader) res.add(nums[i]);           // left-to-right -> original order
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: scan from the right, keep the maximum seen so far
    // =================================================================================
    // ? INTUITION
    // ?   If I walk from the END of the array, the "right side" of the current element
    // ?   is exactly what I've already visited, so I can keep its maximum in one
    // ?   variable. The element is a leader iff it beats that maximum. Leaders come out
    // ?   in reverse order, so I reverse once at the end.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Being greater than everything on the right is the same as being greater than
    // ?    the maximum on the right. So I'll traverse from right to left with a variable
    // ?    maxRight, starting at minus infinity. If the current element is strictly
    // ?    greater than maxRight, it's a leader; I record it and update maxRight. Since I
    // ?    collect leaders right to left, I reverse the list at the end. One pass: O(n)
    // ?    time, O(1) extra space."
    //
    // * ALGORITHM
    //   1. maxRight = -inf, res = [].
    //   2. For i = n-1 down to 0:
    //        if nums[i] > maxRight: res.add(nums[i]); maxRight = nums[i]
    //   3. Reverse res.
    //
    // * DRY RUN  ([16, 17, 4, 3, 5, 2])
    //   i | nums[i] | maxRight before | leader? | maxRight after | res
    //   5 |    2    |      -inf       |  YES    |       2        | [2]
    //   4 |    5    |        2        |  YES    |       5        | [2,5]
    //   3 |    3    |        5        |  no     |       5        | [2,5]
    //   2 |    4    |        5        |  no     |       5        | [2,5]
    //   1 |   17    |        5        |  YES    |      17        | [2,5,17]
    //   0 |   16    |       17        |  no     |      17        | [2,5,17]
    //   reverse -> [17, 5, 2]
    //
    // WHY IT WORKS
    //   At index i, maxRight is exactly max(nums[i+1..n-1]) because it was updated with
    //   every larger value seen so far. That's precisely the leader condition.
    //
    // * COMPLEXITY
    //   Time : O(n) for the scan + O(k) for the reverse (k leaders) = O(n).
    //   Space: O(1) extra.
    //
    // ! EDGE CASES
    // !   - Single element -> it's a leader.
    // !   - Duplicates [5, 5] -> only the last 5 (strict >).
    // !   - Strictly decreasing array -> every element is a leader.
    // =================================================================================
    static List<Integer> leaders(int[] nums) {
        List<Integer> res = new ArrayList<>();
        int maxRight = Integer.MIN_VALUE;           // max of nums[i+1..n-1]; nothing seen yet
        for (int i = nums.length - 1; i >= 0; i--) {
            if (nums[i] > maxRight) {               // beats everything to its right
                res.add(nums[i]);
                maxRight = nums[i];                 // it's the new right-side maximum
            }
        }
        Collections.reverse(res);                   // collected right-to-left -> fix order
        return res;
    }

    public static void main(String[] args) {
        int[] a = {16, 17, 4, 3, 5, 2};
        System.out.println("Brute  : " + leadersBrute(a));   // [17, 5, 2]
        System.out.println("Optimal: " + leaders(a));        // [17, 5, 2]
        System.out.println("Dupes  : " + leaders(new int[]{5, 5}));  // [5]
    }
}
