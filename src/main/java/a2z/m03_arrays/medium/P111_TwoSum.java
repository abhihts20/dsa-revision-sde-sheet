package a2z.m03_arrays.medium;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #111 Two Sum
 * https://takeuforward.org/practice/dsa/two-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Return the 0-based indices of the two elements that add up to target. Exactly one
 *   solution exists and the same element can't be used twice.
 *     Input : nums = [3, 8, 11, 5], target = 13
 *     Output: [1, 3]   (8 + 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Return indices or values? Or just yes/no?" (Indices. The yes/no variant allows
 *      the in-place two-pointer solution.)
 *    - "Is the array sorted?" (No. If it were, two pointers would be O(n), O(1).)
 *    - "Exactly one answer? Duplicates allowed?" ([3, 3], target 6 -> [0, 1])
 *
 * 2. Progression:
 *    "Brute force checks every pair, O(n^2). For each element x, I'm really searching
 *     for target - x, and a hash map makes that search O(1), which gives O(n) time and
 *     O(n) space. If only a yes/no is needed, sorting + two pointers gives O(n log n)
 *     time with O(1) extra space."
 *
 * 3. KEY INSIGHT:
 *    "Turn 'find a pair' into 'for each x, have I already seen target - x?' and
 *     answer that lookup in O(1) with a hash map."
 *
 * 4. Pattern recognition:
 *    "Complement lookup in a hash map" is the basis of: Count subarrays with sum K
 *    (prefix sums), Longest subarray with sum K, 4-Sum II, and pair-difference problems.
 *    Two pointers on a sorted array is the basis of 3-Sum and 4-Sum.
 *
 * 5. Approaches at a glance:
 *    | Approach                 | Time       | Space |
 *    |--------------------------|------------|-------|
 *    | Brute (all pairs)        | O(n^2)     | O(1)  |
 *    | HashMap complement       | O(n)       | O(n)  |
 *    | Sort + two pointers      | O(n log n) | O(n)* |  (*O(1) for yes/no variant)
 * =====================================================================================
 */
public class P111_TwoSum {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: check every pair
    // =================================================================================
    // ? INTUITION
    // ?   An answer is a pair (i, j) with i < j. Enumerate all pairs and test the sum.
    // ?   Starting j at i+1 avoids reusing the same element and checking a pair twice.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The brute force is to try all pairs: for each i, for each j after i, check
    // ?    whether nums[i] + nums[j] equals target. j starts from i+1, so I never use an
    // ?    element twice or look at the same pair twice. That's O(n^2) time and O(1) space.
    // ?    The inner loop is really searching for the value target - nums[i], and a hash
    // ?    map can do that search in O(1)."
    //
    // * DRY RUN  (nums = [3, 8, 11, 5], target = 13)
    //   i=0 (3): 3+8=11, 3+11=14, 3+5=8          no
    //   i=1 (8): 8+11=19, 8+5=13  -> return [1, 3]
    //
    // * COMPLEXITY: Time O(n^2) — n(n-1)/2 pairs. Space O(1).
    // =================================================================================
    static int[] twoSumBrute(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {      // j > i: no reuse, no repeats
                if (nums[i] + nums[j] == target) {
                    return new int[]{i, j};
                }
            }
        }
        return new int[]{-1, -1};                            // no pair (not expected)
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (for returning indices): HashMap of value -> index
    // =================================================================================
    // ? INTUITION
    // ?   When I'm at element x, the only partner that works is need = target - x. If
    // ?   need appeared EARLIER in the array, I've found the pair. So while scanning, I
    // ?   store every value I pass in a map (value -> index) and query it in O(1).
    // ?   Check BEFORE inserting the current element. That guarantees the partner is a
    // ?   different index, and it handles duplicates like [3, 3] with target 6.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll scan once, keeping a HashMap from value to index for everything I've seen
    // ?    so far. For the current element I compute need = target - nums[i]. If need is
    // ?    already in the map, I return its index and i. Otherwise I put nums[i] into the
    // ?    map and continue. I check before I insert, so an element can never pair with
    // ?    itself. One pass: O(n) average time and O(n) space for the map."
    //
    // * DRY RUN  (nums = [3, 8, 11, 5], target = 13)
    //   i | nums[i] | need | map before          | found?
    //   0 |    3    |  10  | {}                  | no -> put 3:0
    //   1 |    8    |   5  | {3:0}               | no -> put 8:1
    //   2 |   11    |   2  | {3:0, 8:1}          | no -> put 11:2
    //   3 |    5    |   8  | {3:0, 8:1, 11:2}    | YES -> [map[8], 3] = [1, 3]
    //
    // * COMPLEXITY
    //   Time : O(n) average — each lookup/insert is O(1) average (O(n log n) worst with
    //          Java 8+ treeified buckets; mention that a TreeMap gives O(n log n) guaranteed).
    //   Space: O(n) — the map.
    //
    // ! EDGE CASES
    // !   - Duplicates [3, 3], target 6 -> at i=1, need=3 is in map (index 0) -> [0, 1].
    // !   - Negative numbers work the same way.
    // =================================================================================
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> idx = new HashMap<>();         // value -> index where we saw it
        for (int i = 0; i < nums.length; i++) {
            int need = target - nums[i];                     // the partner we need
            if (idx.containsKey(need)) {                     // partner seen earlier?
                return new int[]{idx.get(need), i};
            }
            idx.put(nums[i], i);                             // remember current for future elements
        }
        return new int[]{-1, -1};
    }

    // =================================================================================
    // * APPROACH 3 — SORT + TWO POINTERS (optimal space for the yes/no variant)
    // =================================================================================
    // ? INTUITION
    // ?   In a SORTED array, put l at the smallest and r at the largest element.
    // ?     sum < target -> the only way to increase the sum is to move l right.
    // ?     sum > target -> the only way to decrease it is to move r left.
    // ?   Each move discards an element that can't be part of any answer, so the scan is
    // ?   linear. Sorting destroys indices, so for the index version sort (value, index)
    // ?   pairs instead.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I'm allowed to sort, I can avoid the hash map. With the array sorted, I put
    // ?    one pointer at each end. If the sum is too small I move the left pointer right
    // ?    to increase it; if it's too large I move the right pointer left. When I discard
    // ?    the left element, it's because even paired with the largest remaining element
    // ?    the sum is too small, so it can't be in any pair. That makes it O(n) after an
    // ?    O(n log n) sort. To return original indices I sort value-index pairs, which
    // ?    costs O(n) space. For a pure yes/no answer I could sort in place with O(1)
    // ?    extra space."
    //
    // * DRY RUN  (nums = [3, 8, 11, 5], target = 13)
    //   sorted pairs: (3,0) (5,3) (8,1) (11,2)
    //   l=0,r=3: 3+11=14 > 13 -> r--
    //   l=0,r=2: 3+8 =11 < 13 -> l++
    //   l=1,r=2: 5+8 =13 == 13 -> indices {3, 1} -> [1, 3]
    //
    // WHY IT'S SAFE TO DISCARD
    //   If a[l] + a[r] < target, then a[l] + a[k] < target for every k <= r, so a[l] has
    //   no partner left. Symmetric argument for discarding a[r].
    //
    // * COMPLEXITY
    //   Time : O(n log n) for sorting + O(n) scan.
    //   Space: O(n) for (value, index) pairs; O(1) for the yes/no variant.
    // =================================================================================
    static int[] twoSumTwoPointers(int[] nums, int target) {
        int n = nums.length;
        int[][] pairs = new int[n][2];                       // [value, original index]
        for (int i = 0; i < n; i++) pairs[i] = new int[]{nums[i], i};
        Arrays.sort(pairs, (a, b) -> Integer.compare(a[0], b[0]));  // sort by value
        int l = 0, r = n - 1;
        while (l < r) {
            int sum = pairs[l][0] + pairs[r][0];
            if (sum == target) {
                int a = pairs[l][1], b = pairs[r][1];
                return new int[]{Math.min(a, b), Math.max(a, b)};   // report in index order
            } else if (sum < target) {
                l++;                                         // need a bigger sum
            } else {
                r--;                                         // need a smaller sum
            }
        }
        return new int[]{-1, -1};
    }

    public static void main(String[] args) {
        int[] a = {3, 8, 11, 5};
        System.out.println("Brute       : " + Arrays.toString(twoSumBrute(a, 13)));       // [1, 3]
        System.out.println("HashMap     : " + Arrays.toString(twoSum(a, 13)));            // [1, 3]
        System.out.println("Two pointers: " + Arrays.toString(twoSumTwoPointers(a, 13))); // [1, 3]
        System.out.println("Duplicates  : " + Arrays.toString(twoSum(new int[]{3, 3}, 6))); // [0, 1]
    }
}
