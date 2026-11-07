package patterns.t01_arrays;

import java.util.Arrays;

/**
 * =====================================================================================
 * PATTERN GUIDE — ARRAYS
 * =====================================================================================
 *
 * The array patterns below cover most "medium" array questions. In an interview, first
 * NAME the pattern ("this is a prefix-sum problem because..."); it shows structured
 * thinking and gives you a template to fill in.
 *
 * | # | Pattern                     | Signal in the problem statement                         | Typical cost      |
 * |---|-----------------------------|---------------------------------------------------------|-------------------|
 * | 1 | Prefix / suffix aggregates  | "sum/product of a range", "everything except i",        | O(n) build, O(1)  |
 * |   |                             | many range queries on a static array                    | per query         |
 * | 2 | Difference array            | many "add v to every element in [l, r]" updates, then   | O(1) per update,  |
 * |   |                             | read the final array once                               | O(n) to rebuild   |
 * | 3 | Kadane (best subarray)      | "maximum/minimum sum (or product) of a contiguous       | O(n), O(1)        |
 * |   |                             | subarray", circular variants                            |                   |
 * | 4 | Cyclic sort / index marking | values are in range [1..n] or [0..n]; "missing",        | O(n), O(1) extra  |
 * |   |                             | "duplicate", "first missing positive"                   |                   |
 * | 5 | Matrix traversal by layers  | spiral / rotate / diagonal walks over a grid            | O(n*m)            |
 *
 * WHERE THESE APPEAR IN THE SHEET (a2z package):
 *   Prefix sums -> #126-#129 (with hashing), #305 ; Kadane -> #115, #121, #450 ;
 *   Index tricks -> #99, #118 ; Matrix layers -> #105, #109, #110
 *
 * PRACTICE QUESTIONS IN THIS FOLDER (new, not in the sheet):
 *   Q01 Product of Array Except Self   -> prefix/suffix
 *   Q02 Car Pooling                    -> difference array
 *   Q03 Maximum Sum Circular Subarray  -> Kadane variant
 *   Q04 First Missing Positive         -> cyclic sort
 *   Q05 Find All Duplicates            -> index marking (sign flip)
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // PATTERN 1 — PREFIX / SUFFIX AGGREGATES
    // =================================================================================
    // WHAT IT IS
    //   pre[i] = a[0] + ... + a[i-1] (pre[0] = 0). Then sum(l..r) = pre[r+1] - pre[l].
    //   The same idea works for any INVERTIBLE operation (sum, xor), and for products if
    //   there are no zeros. For non-invertible ops (min, max, product with zeros) compute a
    //   prefix array AND a suffix array and combine them: "everything except i" =
    //   prefix[i-1] (op) suffix[i+1].
    //
    // RECOGNISE IT WHEN
    //   - repeated range-sum queries on an array that does not change
    //   - "for each index, aggregate of all OTHER elements"
    //   - "count subarrays with sum/xor = K": prefix sums + a hashmap (see t03_hashing)
    //
    // WHY IT WORKS: a range is the difference of two prefixes, sum(l..r) = S(r) - S(l-1).
    // PITFALLS: off-by-one (use an n+1 sized array with pre[0] = 0) ; overflow -> long.
    // COMPLEXITY: O(n) to build, O(1) per query.
    // =================================================================================
    static long[] prefixSums(int[] a) {
        long[] pre = new long[a.length + 1];         // pre[0] = 0 = empty prefix
        for (int i = 0; i < a.length; i++) pre[i + 1] = pre[i] + a[i];
        return pre;
    }

    static long rangeSum(long[] pre, int l, int r) { // inclusive l..r
        return pre[r + 1] - pre[l];
    }

    // 2D version: P[i][j] = sum of the rectangle (0,0)..(i-1,j-1) ; inclusion-exclusion
    static long[][] prefix2D(int[][] g) {
        int n = g.length, m = g[0].length;
        long[][] P = new long[n + 1][m + 1];
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++)
                P[i][j] = g[i - 1][j - 1] + P[i - 1][j] + P[i][j - 1] - P[i - 1][j - 1];
        return P;
    }

    static long rectSum(long[][] P, int r1, int c1, int r2, int c2) {
        return P[r2 + 1][c2 + 1] - P[r1][c2 + 1] - P[r2 + 1][c1] + P[r1][c1];
    }

    // =================================================================================
    // PATTERN 2 — DIFFERENCE ARRAY (the inverse of prefix sums)
    // =================================================================================
    // WHAT IT IS
    //   To add v to every element in [l, r]: diff[l] += v, diff[r+1] -= v. After all
    //   updates, the prefix sum of diff gives the final array. Each update is O(1) instead
    //   of O(r - l + 1).
    //
    // RECOGNISE IT WHEN: many range-increment updates followed by ONE read (bookings,
    //   car pooling, flights, "how many intervals cover point x", sweep line).
    // WHY IT WORKS: a prefix sum "turns on" +v at l and the -v at r+1 "turns it off".
    // PITFALLS: size diff as n+1 so r+1 never goes out of bounds.
    // COMPLEXITY: O(1) per update, O(n) to materialise.
    // =================================================================================
    static int[] applyRangeAdds(int n, int[][] updates) {   // updates: [l, r, v]
        int[] diff = new int[n + 1];
        for (int[] u : updates) {
            diff[u[0]] += u[2];                       // start adding v at l
            diff[u[1] + 1] -= u[2];                   // stop after r
        }
        int[] res = new int[n];
        int run = 0;
        for (int i = 0; i < n; i++) res[i] = run += diff[i];
        return res;
    }

    // =================================================================================
    // PATTERN 3 — KADANE (best subarray ending here)
    // =================================================================================
    // WHAT IT IS
    //   bestEndingHere = max(a[i], bestEndingHere + a[i]): either extend the previous
    //   subarray or start fresh at i. The global answer is the max of bestEndingHere.
    //   It is really a 1D DP whose state is "best subarray that ENDS at i".
    //
    // RECOGNISE IT WHEN: "maximum (or minimum) sum contiguous subarray", and its variants:
    //   - circular array -> max(normal Kadane, total - minimum subarray)
    //   - product        -> track max AND min ending here (negatives swap them)
    //   - "at most one deletion" -> two states (deleted / not deleted)
    //
    // WHY IT WORKS: a negative running prefix can never help a future subarray, so drop it.
    // PITFALLS: all-negative arrays (initialise with a[0], not 0, unless empty is allowed).
    // COMPLEXITY: O(n), O(1).
    // =================================================================================
    static int kadane(int[] a) {
        int cur = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = Math.max(a[i], cur + a[i]);         // extend or restart
            best = Math.max(best, cur);
        }
        return best;
    }

    // =================================================================================
    // PATTERN 4 — CYCLIC SORT / INDEX AS HASH
    // =================================================================================
    // WHAT IT IS
    //   If the values are in [1..n], value v "belongs" at index v-1. Swap each element into
    //   its home until every position holds its own value or a value that can't be placed
    //   (duplicate / out of range). Then one scan finds the missing or duplicate numbers.
    //   Alternative: "mark" index v-1 by negating it (sign flip), so the array doubles as a
    //   boolean visited set.
    //
    // RECOGNISE IT WHEN: "numbers from 1 to n", "find missing/duplicate", with an
    //   O(1)-extra-space requirement.
    // WHY IT WORKS: each swap places at least one element permanently, so at most n swaps.
    // PITFALLS: use a while loop (not if) when swapping ; guard duplicates
    //   (a[a[i]-1] != a[i]) to avoid infinite loops ; the input is modified.
    // COMPLEXITY: O(n) time, O(1) extra.
    // =================================================================================
    static void cyclicSort(int[] a) {                // values 1..n, may have dups/out-of-range
        int i = 0;
        while (i < a.length) {
            int home = a[i] - 1;
            if (a[i] >= 1 && a[i] <= a.length && a[home] != a[i]) {
                int t = a[i]; a[i] = a[home]; a[home] = t;   // place a[i] at home, re-check i
            } else {
                i++;                                 // already home / unplaceable
            }
        }
    }

    // =================================================================================
    // PATTERN 5 — MATRIX TRAVERSAL BY LAYERS / BOUNDARIES
    // =================================================================================
    // WHAT IT IS
    //   Keep four boundaries top, bottom, left, right. Walk one side, then shrink that
    //   boundary. For rotation, transpose and then reverse each row (90 degrees clockwise).
    // RECOGNISE IT WHEN: spiral order, rotate image, print in waves or diagonals.
    // PITFALLS: re-check top <= bottom and left <= right before the 3rd and 4th side
    //   (single row/column).
    // COMPLEXITY: O(n*m).
    // =================================================================================
    static int[] spiral(int[][] g) {
        int top = 0, bottom = g.length - 1, left = 0, right = g[0].length - 1, k = 0;
        int[] out = new int[g.length * g[0].length];
        while (top <= bottom && left <= right) {
            for (int j = left; j <= right; j++) out[k++] = g[top][j];
            top++;
            for (int i = top; i <= bottom; i++) out[k++] = g[i][right];
            right--;
            if (top <= bottom) { for (int j = right; j >= left; j--) out[k++] = g[bottom][j]; bottom--; }
            if (left <= right) { for (int i = bottom; i >= top; i--) out[k++] = g[i][left]; left++; }
        }
        return out;
    }

    public static void main(String[] args) {
        long[] pre = prefixSums(new int[]{2, 4, 1, 3});
        System.out.println("rangeSum(1..2) = " + rangeSum(pre, 1, 2));                       // 5
        long[][] P = prefix2D(new int[][]{{1, 2}, {3, 4}});
        System.out.println("rectSum = " + rectSum(P, 0, 0, 1, 1));                            // 10
        System.out.println(Arrays.toString(applyRangeAdds(5, new int[][]{{1, 3, 2}, {2, 4, 3}})));   // [0, 2, 5, 5, 3]
        System.out.println("kadane = " + kadane(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}));   // 6
        int[] c = {3, 4, -1, 1};
        cyclicSort(c);
        System.out.println(Arrays.toString(c));                                               // [1, -1, 3, 4]
        System.out.println(Arrays.toString(spiral(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}})));   // [1,2,3,6,9,8,7,4,5]
    }
}
