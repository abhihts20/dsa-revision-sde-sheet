package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #113 4 Sum
 * https://takeuforward.org/practice/dsa/4-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Return all UNIQUE quadruplets (distinct indices) whose sum equals target.
 *     Input : nums = [2, 2, 2, 2, 2], target = 8
 *     Output: [[2, 2, 2, 2]]
 *     Input : nums = [1, 0, -1, 0, -2, 2], target = 0
 *     Output: [[-2,-1,1,2], [-2,0,0,2], [-1,0,0,1]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Unique by values?" (Yes.)
 *    - "Value range?" Four ints can overflow an int, so the sum must be a long.
 *      Say this explicitly; it's a classic trap.
 *
 * 2. Progression:
 *    "This is 3-Sum with one more loop. Brute: four loops plus a set, O(n^4).
 *     Better: three loops plus a hash lookup for the 4th, O(n^3). Optimal: sort, fix
 *     two elements with two loops, and two-pointer the remaining pair, skipping
 *     duplicates at every level: O(n^3) time and O(1) extra space, with no set."
 *
 * 3. KEY INSIGHT:
 *    "k-Sum reduces to (k-2) nested fixed elements + a sorted two-pointer 2-Sum.
 *     Sorting gives both the pointer movement rule and cheap duplicate skipping."
 *
 * 4. Approaches at a glance:
 *    | Approach                           | Time   | Space        |
 *    |------------------------------------|--------|--------------|
 *    | 4 loops + set                      | O(n^4) | O(#quads)    |
 *    | 3 loops + hash lookup + set        | O(n^3) | O(n)+O(#q)   |
 *    | Sort + 2 loops + two pointers      | O(n^3) | O(1) extra   |
 * =====================================================================================
 */
public class P113_FourSum {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: four nested loops + Set of sorted quadruplets
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The brute force tries every i < j < k < l, adds the four values as a long to
    // ?    avoid overflow, and if the sum matches, sorts the quadruplet and puts it in a
    // ?    HashSet to remove duplicates. That's O(n^4). As in 3-Sum, the last loop is just
    // ?    a lookup for one specific value, which hashing can do in O(1)."
    //
    // * DRY RUN ([2,2,2,2,2], 8): every choice of 4 indices sums to 8, and all sort to
    //   [2,2,2,2], so the set keeps one copy.
    //
    // * COMPLEXITY: Time O(n^4), Space O(#unique quadruplets).
    // =================================================================================
    static List<List<Integer>> fourSumBrute(int[] nums, int target) {
        Set<List<Integer>> set = new HashSet<>();
        int n = nums.length;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++)
                    for (int l = k + 1; l < n; l++) {
                        long sum = (long) nums[i] + nums[j] + nums[k] + nums[l]; // long: no overflow
                        if (sum == target) {
                            List<Integer> q = Arrays.asList(nums[i], nums[j], nums[k], nums[l]);
                            q.sort(null);           // canonical order for dedupe
                            set.add(q);
                        }
                    }
        return new ArrayList<>(set);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: fix i, j, k and look up the 4th value in a HashSet
    // =================================================================================
    // ? INTUITION
    // ?   For fixed i < j and a moving k, the 4th value must be target - (a[i]+a[j]+a[k]).
    // ?   Keep a HashSet of the values strictly between j and k. Same trick as 3-Sum's
    // ?   hashing approach, one level deeper.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll fix i and j, then sweep k. For each k the missing value is
    // ?    target - nums[i] - nums[j] - nums[k]. A hash set of the elements between j and
    // ?    k tells me in O(1) whether it exists at another index. Then I add nums[k] to the
    // ?    set. That's O(n^3) time, but I still need a set for uniqueness plus O(n) extra
    // ?    space. Sorting removes both."
    //
    // * COMPLEXITY: Time O(n^3), Space O(n) + O(#quads).
    // =================================================================================
    static List<List<Integer>> fourSumHash(int[] nums, int target) {
        Set<List<Integer>> set = new HashSet<>();
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                Set<Long> between = new HashSet<>();      // values strictly between j and k
                for (int k = j + 1; k < n; k++) {
                    long fourth = (long) target - nums[i] - nums[j] - nums[k];
                    if (between.contains(fourth)) {
                        List<Integer> q = Arrays.asList(nums[i], nums[j], nums[k], (int) fourth);
                        q.sort(null);
                        set.add(q);
                    }
                    between.add((long) nums[k]);
                }
            }
        }
        return new ArrayList<>(set);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sort, fix i and j, two pointers for k and l
    // =================================================================================
    // ? INTUITION
    // ?   After sorting:
    // ?     - loop i over first elements, skipping a value equal to the previous i;
    // ?     - loop j > i over second elements, skipping a value equal to the previous j
    // ?       (only when j > i+1, so the very first j is always allowed);
    // ?     - two pointers k = j+1, l = n-1: sum too small -> k++, too big -> l--, equal ->
    // ?       record, then move k and l past duplicates.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the array and fix the first two elements with two loops. For the
    // ?    remaining two I use the sorted two-pointer technique. I compute the sum as a
    // ?    long to avoid overflow. To avoid duplicate quadruplets I skip any i or j whose
    // ?    value equals the previous one at the same level, and after a match I move k
    // ?    and l past equal values. Sorting is O(n log n), and the loops plus two
    // ?    pointers are O(n^3). No hash set needed, so extra space is O(1)."
    //
    // * DRY RUN  (nums = [1, 0, -1, 0, -2, 2], target = 0)
    //   sorted a = [-2, -1, 0, 0, 1, 2]
    //   i=0 (-2):
    //     j=1 (-1): k=2,l=5: -2-1+0+2=-1 <0 k++ ; k=3: -1 k++ ; k=4: -2-1+1+2=0 ✓ [-2,-1,1,2]
    //     j=2 (0) : k=3,l=5: -2+0+0+2=0 ✓ [-2,0,0,2] ; k=4,l=4 stop
    //     j=3 (0) : same as a[2] at the j level -> skip
    //     j=4 (1) : k=5,l=5 -> no room
    //   i=1 (-1):
    //     j=2 (0) : k=3,l=5: -1+0+0+2=1 >0 l-- ; l=4: -1+0+0+1=0 ✓ [-1,0,0,1]
    //     j=3 (0) : skip (dupe)
    //   i=2 (0), i=3 dupe skip, ... no more
    //   Result: [[-2,-1,1,2], [-2,0,0,2], [-1,0,0,1]]
    //
    // * COMPLEXITY
    //   Time : O(n^3).
    //   Space: O(1) extra (besides the output).
    // =================================================================================
    static List<List<Integer>> fourSum(int[] nums, int target) {
        List<List<Integer>> res = new ArrayList<>();
        int[] a = nums.clone();
        Arrays.sort(a);
        int n = a.length;
        for (int i = 0; i < n; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;              // dedupe first element
            for (int j = i + 1; j < n; j++) {
                if (j > i + 1 && a[j] == a[j - 1]) continue;      // dedupe second element
                int k = j + 1, l = n - 1;
                while (k < l) {
                    long sum = (long) a[i] + a[j] + a[k] + a[l];  // long avoids overflow
                    if (sum < target) {
                        k++;                                      // need bigger
                    } else if (sum > target) {
                        l--;                                      // need smaller
                    } else {
                        res.add(Arrays.asList(a[i], a[j], a[k], a[l]));
                        k++;
                        l--;
                        while (k < l && a[k] == a[k - 1]) k++;     // dedupe third element
                        while (k < l && a[l] == a[l + 1]) l--;     // dedupe fourth element
                    }
                }
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {2, 2, 2, 2, 2}, b = {1, 0, -1, 0, -2, 2};
        System.out.println("Brute  : " + fourSumBrute(a, 8));
        System.out.println("Hash   : " + fourSumHash(a, 8));
        System.out.println("Optimal: " + fourSum(a, 8));
        System.out.println("Example 2: " + fourSum(b, 0));
    }
}
