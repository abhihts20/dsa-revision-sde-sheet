package a2z.m03_arrays.medium;

/**
 * =====================================================================================
 * #106 Pascal's Triangle I  (value at a given row and column)
 * https://takeuforward.org/practice/dsa/pascals-triangle-i
 * =====================================================================================
 *
 * PROBLEM
 *   Return the value at row r, column c (both 1-based) of Pascal's triangle.
 *     Input : r = 5, c = 3
 *     Output: 6
 *          row1:        1
 *          row2:       1 1
 *          row3:      1 2 1
 *          row4:     1 3 3 1
 *          row5:    1 4 6 4 1     <- column 3 = 6
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "1-based or 0-based?" (1-based here.)
 *    - "How large can r be?" (Determines overflow handling: long or modulo.)
 *
 * 2. Progression:
 *    "I could build the triangle row by row until row r, which is O(r^2). But there's
 *     a direct formula: the value at (r, c) is the binomial coefficient C(r-1, c-1).
 *     Computing it with factorials overflows quickly, so I compute it multiplicatively
 *     in O(c) time with no overflow of intermediate factorials."
 *
 * 3. KEY INSIGHT:
 *    "Pascal's triangle IS the table of binomial coefficients: element (r, c) =
 *     C(r-1, c-1). And C(n, k) can be built incrementally as a running product
 *     (n/1) * ((n-1)/2) * ... * ((n-k+1)/k)."
 *
 * 4. Approaches at a glance:
 *    | Approach                  | Time           | Space |
 *    |---------------------------|----------------|-------|
 *    | Build triangle            | O(r^2)         | O(r)  |
 *    | Factorial formula         | O(r) (overflow)| O(1)  |
 *    | Multiplicative nCr        | O(min(c, r-c)) | O(1)  |
 * =====================================================================================
 */
public class P106_PascalsTriangleI {

    // =================================================================================
    // * APPROACH 1 — BRUTE: build rows until row r
    // =================================================================================
    // ? INTUITION
    // ?   Each inner element is the sum of the two elements just above it; edges are 1.
    // ?   Generate rows one at a time and read off column c of row r.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The most direct way is to generate the triangle using its definition: every
    // ?    inner number is the sum of the two above it. I only need the previous row to
    // ?    build the next, so I keep one row at a time. After building row r I return
    // ?    its (c-1)th element. That's O(r^2) time and O(r) space. But if I only need a
    // ?    single value, building every row is wasteful."
    //
    // * DRY RUN  (r=5, c=3)
    //   [1] -> [1,1] -> [1,2,1] -> [1,3,3,1] -> [1,4,6,4,1]  -> index 2 = 6
    //
    // * COMPLEXITY
    //   Time : O(r^2) — row i takes O(i) to build.
    //   Space: O(r)   — two rows at a time.
    // =================================================================================
    static long valueByBuilding(int r, int c) {
        long[] row = {1};                                   // row 1
        for (int i = 2; i <= r; i++) {                      // build rows 2..r
            long[] next = new long[i];
            next[0] = next[i - 1] = 1;                      // edges are always 1
            for (int j = 1; j < i - 1; j++) {
                next[j] = row[j - 1] + row[j];              // sum of the two above
            }
            row = next;
        }
        return row[c - 1];                                  // 1-based column
    }

    // =================================================================================
    // * APPROACH 2 — FORMULA WITH FACTORIALS (shown to explain why we need approach 3)
    // =================================================================================
    // ? INTUITION
    // ?   value(r, c) = C(n, k) with n = r-1, k = c-1, and C(n, k) = n! / (k! (n-k)!).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each entry is a binomial coefficient: C(r-1, c-1). Using factorials directly
    // ?    works for small inputs, but 21! already overflows a long, even when the final
    // ?    answer is small. So I'd rather compute nCr without materialising factorials."
    //
    // * COMPLEXITY: Time O(r), Space O(1), but it overflows for r > 21.
    // =================================================================================
    static long valueByFactorial(int r, int c) {
        int n = r - 1, k = c - 1;
        return fact(n) / (fact(k) * fact(n - k));
    }

    private static long fact(int x) {
        long f = 1;
        for (int i = 2; i <= x; i++) f *= i;
        return f;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: multiplicative nCr
    // =================================================================================
    // ? INTUITION
    // ?   C(n, k) = [n * (n-1) * ... * (n-k+1)] / [1 * 2 * ... * k]
    // ?   Interleave the multiply and divide steps: after step i the running value equals
    // ?   C(n, i+1), which is always an integer, so each division is exact. Since
    // ?   C(n, k) = C(n, n-k), use the smaller k to minimise steps.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "C(n, k) is the product of k fractions: n/1 times (n-1)/2 up to (n-k+1)/k. I
    // ?    keep a running result, multiply by (n - i), then divide by (i + 1). After each
    // ?    step the result is exactly C(n, i+1), so the division never leaves a remainder
    // ?    and I never build huge factorials. I also use k = min(k, n-k) since the
    // ?    triangle is symmetric. That's O(k) time and O(1) space."
    //
    // * DRY RUN  (r=5, c=3 -> n=4, k=2)
    //   i | res * (n-i)   | / (i+1) | res (= C(4, i+1))
    //   0 | 1 * 4 = 4     |   / 1   | 4   (C(4,1))
    //   1 | 4 * 3 = 12    |   / 2   | 6   (C(4,2))  -> answer 6
    //
    // WHY DIVISION IS EXACT
    //   res before dividing = C(n, i) * (n - i), and C(n, i+1) = C(n, i) * (n-i)/(i+1)
    //   is an integer, so (i+1) divides that product exactly.
    //
    // * COMPLEXITY
    //   Time : O(min(k, n-k)).
    //   Space: O(1).
    //
    // ! EDGE CASES
    // !   - c = 1 or c = r -> loop runs 0 times -> 1.
    // !   - Very large r -> the result itself may overflow a long; ask about modulo.
    // =================================================================================
    static long nCr(int n, int k) {
        k = Math.min(k, n - k);                     // symmetry: fewer iterations
        long res = 1;
        for (int i = 0; i < k; i++) {
            res = res * (n - i);                    // multiply next numerator term
            res = res / (i + 1);                    // divide next denominator term (exact)
        }
        return res;
    }

    static long value(int r, int c) {
        return nCr(r - 1, c - 1);                   // convert 1-based (r, c) to C(n, k)
    }

    public static void main(String[] args) {
        System.out.println("Build    : " + valueByBuilding(5, 3));   // 6
        System.out.println("Factorial: " + valueByFactorial(5, 3));  // 6
        System.out.println("nCr      : " + value(5, 3));             // 6
        System.out.println("Big      : " + value(31, 16));           // 155117520
    }
}
