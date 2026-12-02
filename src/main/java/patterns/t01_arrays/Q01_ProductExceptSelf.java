package patterns.t01_arrays;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q01 Product of Array Except Self          PATTERN: prefix / suffix aggregates
 * (LeetCode 238)
 * =====================================================================================
 *
 * PROBLEM
 *   ans[i] = product of all elements except nums[i], WITHOUT division, in O(n).
 *     [1, 2, 3, 4]  ->  [24, 12, 8, 6]
 *     [-1, 1, 0, -3, 3] -> [0, 0, 9, 0, 0]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "For each index, aggregate of everything EXCEPT i" is the prefix/suffix signal: the
 * answer = (product of everything left of i) x (product of everything right of i).
 * Division is banned (and breaks with zeros), so the invertible prefix trick is out.
 *
 * | Approach                         | Time   | Space        |
 * |----------------------------------|--------|--------------|
 * | Brute: multiply all j != i       | O(n^2) | O(1)         |
 * | Better: prefix[] and suffix[]    | O(n)   | O(n)         |
 * | Optimal: output array + 1 var    | O(n)   | O(1) extra   |
 * =====================================================================================
 */
public class Q01_ProductExceptSelf {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For every i, loop over all j != i and multiply. O(n^2)."
    // ! BOTTLENECK -> NEXT STEP: the left products of i and i+1 differ by one element, so we
    // !   recompute almost everything. Precompute them.
    // =================================================================================
    static int[] brute(int[] a) {
        int n = a.length;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            int p = 1;
            for (int j = 0; j < n; j++) if (j != i) p *= a[j];
            res[i] = p;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: separate prefix and suffix product arrays
    // =================================================================================
    // ? INTUITION: left[i] = a[0]*...*a[i-1], right[i] = a[i+1]*...*a[n-1], ans = left*right.
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build left products in one pass and right products in another, then multiply
    // ?    them per index. O(n) time, O(n) extra space."
    // * DRY RUN [1,2,3,4]: left = [1,1,2,6], right = [24,12,4,1] -> [24,12,8,6]
    // =================================================================================
    static int[] better(int[] a) {
        int n = a.length;
        int[] left = new int[n], right = new int[n], res = new int[n];
        left[0] = 1;
        for (int i = 1; i < n; i++) left[i] = left[i - 1] * a[i - 1];
        right[n - 1] = 1;
        for (int i = n - 2; i >= 0; i--) right[i] = right[i + 1] * a[i + 1];
        for (int i = 0; i < n; i++) res[i] = left[i] * right[i];
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: prefix in the output array, suffix as a running variable
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I write the left products straight into the answer array. Then I sweep from the
    // ?    right keeping a single running suffix product, multiplying it into ans[i] and
    // ?    then updating it with a[i]. The output array doesn't count as extra space, so
    // ?    this is O(n) time, O(1) extra."
    //
    // * ALGORITHM
    //   1. ans[0] = 1 ; ans[i] = ans[i-1] * a[i-1]           (left products)
    //   2. suffix = 1 ; for i = n-1..0: ans[i] *= suffix ; suffix *= a[i]
    //
    // * DRY RUN [1,2,3,4]
    //   after pass 1: ans = [1, 1, 2, 6]
    //   i=3: ans3 = 6*1 = 6,  suffix = 4
    //   i=2: ans2 = 2*4 = 8,  suffix = 12
    //   i=1: ans1 = 1*12 = 12, suffix = 24
    //   i=0: ans0 = 1*24 = 24                -> [24, 12, 8, 6]
    //
    // WHY IT WORKS: when ans[i] is multiplied by suffix, suffix holds exactly a[i+1..n-1].
    // ! EDGE CASES: one zero -> only that index is non-zero ; two zeros -> all zeros. Both
    // !   are handled automatically, with no special-casing (unlike the division approach).
    // * COMPLEXITY: Time O(n), Space O(1) extra.
    // =================================================================================
    static int[] optimal(int[] a) {
        int n = a.length;
        int[] ans = new int[n];
        ans[0] = 1;
        for (int i = 1; i < n; i++) ans[i] = ans[i - 1] * a[i - 1];   // left products
        int suffix = 1;
        for (int i = n - 1; i >= 0; i--) {
            ans[i] *= suffix;                         // combine left * right
            suffix *= a[i];                           // extend the suffix to include a[i]
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4}, b = {-1, 1, 0, -3, 3};
        System.out.println(Arrays.toString(brute(a)) + Arrays.toString(better(a)) + Arrays.toString(optimal(a)));   // [24,12,8,6] x3
        System.out.println(Arrays.toString(brute(b)) + Arrays.toString(better(b)) + Arrays.toString(optimal(b)));   // [0,0,9,0,0] x3
    }
}
