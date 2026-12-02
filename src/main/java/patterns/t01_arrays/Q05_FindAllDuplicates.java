package patterns.t01_arrays;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q05 Find All Duplicates in an Array       PATTERN: index marking (sign flip)
 * (LeetCode 442)
 * =====================================================================================
 *
 * PROBLEM
 *   1 <= a[i] <= n; each value appears once or twice. Return all values appearing twice,
 *   in O(n) time and O(1) extra space.
 *     [4,3,2,7,8,2,3,1]  ->  [2, 3]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Values in [1..n] + O(1) space means index tricks. We only need a "seen" bit per value,
 * and the SIGN of a[v-1] can store that bit for free (all values are positive).
 *
 * | Approach                    | Time       | Space |
 * |-----------------------------|------------|-------|
 * | Brute: count each value     | O(n^2)     | O(1)  |
 * | Better: sort / count array  | O(n log n) / O(n) | O(1) / O(n) |
 * | Optimal: negate a[v-1]      | O(n)       | O(1)  |
 * =====================================================================================
 */
public class Q05_FindAllDuplicates {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static List<Integer> brute(int[] a) {
        List<Integer> res = new ArrayList<>();
        for (int v = 1; v <= a.length; v++) {
            int c = 0;
            for (int x : a) if (x == v) c++;
            if (c == 2) res.add(v);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: frequency array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "count[v]++, then collect v with count 2. O(n) time,
    // ?   O(n) space."
    // =================================================================================
    static List<Integer> better(int[] a) {
        int[] cnt = new int[a.length + 1];
        List<Integer> res = new ArrayList<>();
        for (int x : a) if (++cnt[x] == 2) res.add(x);
        res.sort(null);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sign marking
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each value v = |a[i]|, I look at index v-1. If a[v-1] is already negative, I've
    // ?    seen v before, so it's a duplicate. Otherwise I negate a[v-1] to mark v as seen. I
    // ?    take the abs because an earlier step may have negated a[i] itself. One pass, O(1)
    // ?    extra (I can restore the signs afterwards if the input must be preserved)."
    //
    // * DRY RUN [4,3,2,7,8,2,3,1]
    //   4 -> neg idx3 ; 3 -> neg idx2 ; 2 -> neg idx1 ; 7 -> neg idx6 ; 8 -> neg idx7 ;
    //   2 -> idx1 already negative -> dup 2 ; 3 -> idx2 negative -> dup 3 ; 1 -> neg idx0
    //   -> [2, 3]
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static List<Integer> optimal(int[] input) {
        int[] a = input.clone();
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            int v = Math.abs(a[i]);
            if (a[v - 1] < 0) res.add(v);            // seen before
            else a[v - 1] = -a[v - 1];                // mark seen
        }
        res.sort(null);
        return res;
    }

    public static void main(String[] args) {
        int[] a = {4, 3, 2, 7, 8, 2, 3, 1};
        System.out.println(brute(a) + " " + better(a) + " " + optimal(a) + " " + Arrays.toString(a));   // [2,3] x3
    }
}
