package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #116 Next Permutation
 * https://takeuforward.org/practice/dsa/next-permutation
 * =====================================================================================
 *
 * PROBLEM
 *   Rearrange nums into the next lexicographically greater permutation. If it is
 *   already the largest, rearrange it into the smallest (ascending) order. In place.
 *     Input : [1, 3, 2]   ->  Output: [2, 1, 3]
 *     Input : [3, 2, 1]   ->  Output: [1, 2, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Duplicates possible?" (Yes. The algorithm handles them with >= / <= checks.)
 *    - "In place, O(1) extra memory?" (Yes.)
 *
 * 2. Progression:
 *    "Brute force: generate all permutations in sorted order, find the current one and
 *     return the next. That's O(n! * n), impossible beyond tiny n. Optimal: a 3-step
 *     O(n) algorithm based on how dictionary order works."
 *
 * 3. KEY INSIGHT (explain with a dictionary/odometer analogy):
 *    "To get the next bigger arrangement, change the RIGHTMOST position possible, and
 *     by the smallest amount. A descending suffix is already at its maximum, so the
 *     position to change is just before the longest descending suffix (the 'breakpoint').
 *     Bump it to the next larger value from the suffix, then make the suffix as small
 *     as possible (ascending)."
 *
 * 4. Approaches at a glance:
 *    | Approach                  | Time       | Space      |
 *    |---------------------------|------------|------------|
 *    | Generate all permutations | O(n! * n)  | O(n! * n)  |
 *    | 3-step algorithm          | O(n)       | O(1)       |
 * =====================================================================================
 */
public class P116_NextPermutation {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: list all permutations in order, pick the next one
    // =================================================================================
    // ? INTUITION
    // ?   Generate every distinct permutation in lexicographic order (recursion on a
    // ?   sorted copy), find the current array among them, and return the following one.
    // ?   After the last one, wrap around to the first.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The brute force is to generate all permutations in sorted order with
    // ?    recursion, linearly search for the given one, and return the next, wrapping to
    // ?    the first if it's the last. There are n! permutations of length n, so this is
    // ?    O(n! * n) time and space. That's infeasible for n above about 10, so I need to
    // ?    compute the next permutation directly."
    //
    // * COMPLEXITY: Time O(n! * n), Space O(n! * n).
    // =================================================================================
    static void nextPermutationBrute(int[] nums) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        List<int[]> all = new ArrayList<>();
        permute(sorted, new boolean[sorted.length], new int[sorted.length], 0, all);
        for (int i = 0; i < all.size(); i++) {
            if (Arrays.equals(all.get(i), nums)) {
                int[] next = all.get((i + 1) % all.size());     // wrap around after the last
                System.arraycopy(next, 0, nums, 0, nums.length);
                return;
            }
        }
    }

    // Generates distinct permutations of sorted array a in lexicographic order.
    private static void permute(int[] a, boolean[] used, int[] cur, int pos, List<int[]> out) {
        if (pos == a.length) {
            out.add(cur.clone());
            return;
        }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;  // skip duplicate branches
            used[i] = true;
            cur[pos] = a[i];
            permute(a, used, cur, pos + 1, out);
            used[i] = false;
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: the 3-step algorithm
    // =================================================================================
    // ? INTUITION
    // ?   Think of an odometer: to get the next number you increase the rightmost digit
    // ?   that CAN be increased, then reset everything to its right to the smallest state.
    //
    //   Step 1 — find the breakpoint i:
    //     Scan from the right for the first index i with nums[i] < nums[i+1].
    //     Everything after i is in non-increasing order, which is already the largest
    //     arrangement of those elements, so no change inside the suffix alone can make
    //     the array bigger. Position i is the rightmost position that can be increased.
    //     If there's no such i, the whole array is descending (the last permutation),
    //     so reverse it to get the first.
    //   Step 2 — pick the replacement:
    //     Swap nums[i] with the SMALLEST suffix element that is still > nums[i]. The
    //     suffix is descending, so scanning from the right, the first element > nums[i]
    //     is that one.
    //   Step 3 — minimise the suffix:
    //     After the swap the suffix is STILL descending (the swap keeps the order), so
    //     reversing it makes it ascending, its smallest arrangement.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The next permutation should share the longest possible prefix with the current
    // ?    one, so I want to change the rightmost element I can. Scanning from the right,
    // ?    as long as the array keeps increasing, that suffix is already at its maximum
    // ?    arrangement. The first index i where nums[i] < nums[i+1] is my breakpoint.
    // ?    If there's no breakpoint the array is fully descending, so I just reverse it.
    // ?    Otherwise, I swap nums[i] with the smallest element on its right that is
    // ?    larger than it. Since the suffix is descending, that's the first element larger
    // ?    than nums[i] when I scan from the end. Finally, I reverse the suffix after i so
    // ?    it becomes the smallest possible arrangement. Each step is at most one pass,
    // ?    so it's O(n) time and O(1) space."
    //
    // * DRY RUN  (nums = [2, 1, 5, 4, 3, 0, 0])
    //   Step 1: from the right: 0>=0, 3>=0, 4>=3, 5>=4, 1<5 -> breakpoint i=1 (value 1)
    //           suffix after i: [5, 4, 3, 0, 0] (descending)
    //   Step 2: scan from right for first value > 1: 0,0 no; 3 yes -> j=4. swap ->
    //           [2, 3, 5, 4, 1, 0, 0]
    //   Step 3: reverse suffix [5,4,1,0,0] -> [0,0,1,4,5] -> [2, 3, 0, 0, 1, 4, 5]
    //
    //   (nums = [1, 3, 2]): breakpoint i=0 (1<3); first > 1 from the right is 2 (j=2);
    //   swap -> [2, 3, 1]; reverse [3,1] -> [2, 1, 3]
    //
    //   (nums = [3, 2, 1]): no breakpoint -> reverse all -> [1, 2, 3]
    //
    // WHY IT'S THE *NEXT* ONE (not just a bigger one)
    //   - The prefix before i is unchanged, the longest common prefix possible.
    //   - Position i increases by the smallest possible amount.
    //   - The suffix is the smallest arrangement possible.
    //   Nothing can lie strictly between the old and new arrays in lexicographic order.
    //
    // * COMPLEXITY
    //   Time : O(n) — each of the 3 steps is at most one linear scan.
    //   Space: O(1).
    //
    // ! EDGE CASES
    // !   - Duplicates [1, 5, 1] -> using >= in step 1 and <= in step 2 -> [5, 1, 1].
    // !   - Single element -> unchanged.
    // =================================================================================
    static void nextPermutation(int[] nums) {
        int n = nums.length;
        int i = n - 2;
        while (i >= 0 && nums[i] >= nums[i + 1]) i--;   // Step 1: find breakpoint
        if (i >= 0) {                                    // a breakpoint exists
            int j = n - 1;
            while (nums[j] <= nums[i]) j--;              // Step 2: smallest element > nums[i] in suffix
            swap(nums, i, j);
        }
        reverse(nums, i + 1, n - 1);                     // Step 3: suffix -> ascending (whole array if i == -1)
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    private static void reverse(int[] a, int l, int r) {
        while (l < r) swap(a, l++, r--);
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 2}, b = {1, 3, 2}, c = {2, 1, 5, 4, 3, 0, 0}, d = {3, 2, 1}, e = {1, 5, 1};
        nextPermutationBrute(a);
        nextPermutation(b);
        nextPermutation(c);
        nextPermutation(d);
        nextPermutation(e);
        System.out.println("Brute   [1,3,2]         -> " + Arrays.toString(a)); // [2, 1, 3]
        System.out.println("Optimal [1,3,2]         -> " + Arrays.toString(b)); // [2, 1, 3]
        System.out.println("Optimal [2,1,5,4,3,0,0] -> " + Arrays.toString(c)); // [2, 3, 0, 0, 1, 4, 5]
        System.out.println("Optimal [3,2,1]         -> " + Arrays.toString(d)); // [1, 2, 3]
        System.out.println("Optimal [1,5,1]         -> " + Arrays.toString(e)); // [5, 1, 1]
    }
}
