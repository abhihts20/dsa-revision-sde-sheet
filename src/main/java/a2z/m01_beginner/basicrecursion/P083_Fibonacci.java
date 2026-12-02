package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #83 Fibonacci Number
 * https://takeuforward.org/practice/dsa/fibonacci-number
 * =====================================================================================
 *
 * PROBLEM
 *   F(0) = 0, F(1) = 1, F(n) = F(n-1) + F(n-2). Return F(n).
 *     Input : 7  ->  Output: 13     (0 1 1 2 3 5 8 13)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. This is THE gateway problem from recursion to Dynamic Programming. Say the
 *    progression clearly:
 *    "Plain recursion is exponential because of overlapping subproblems -> memoize them
 *     (top-down DP) -> fill a table bottom-up -> notice only 2 previous values are
 *     needed (space optimisation) -> matrix exponentiation for O(log n)."
 * 2. KEY INSIGHT: "The recursion tree recomputes F(k) many times. Caching each F(k)
 *    once turns 2^n into n."
 * 3. Approaches at a glance:
 *    | Approach              | Time     | Space          |
 *    |-----------------------|----------|----------------|
 *    | Plain recursion       | O(2^n)   | O(n) stack     |
 *    | Memoization           | O(n)     | O(n) + O(n)    |
 *    | Iterative 2 variables | O(n)     | O(1)           |
 *    | Matrix exponentiation | O(log n) | O(1)           |
 * =====================================================================================
 */
public class P083_Fibonacci {

    // =================================================================================
    // * APPROACH 1 — BRUTE: plain recursion (multiple recursion calls)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Directly from the definition: fib(n) = fib(n-1) + fib(n-2), with fib(0) = 0 and
    // ?    fib(1) = 1. Each call spawns two more, so the recursion tree has roughly 2^n
    // ?    nodes: exponential time. The depth is n, so O(n) stack. The problem is that
    // ?    fib(n-2) is computed inside fib(n-1) and again separately."
    //
    // * DRY RUN — recursion tree for fib(4) (note fib(2) computed twice, fib(1) 3 times)
    //                 f(4)
    //               /      \
    //            f(3)       f(2)
    //           /    \      /   \
    //        f(2)   f(1)  f(1)  f(0)
    //        /  \
    //     f(1)  f(0)
    //
    // * COMPLEXITY: Time O(2^n) (more precisely O(phi^n), phi ≈ 1.618), Space O(n) stack.
    // =================================================================================
    static long fibRecursive(int n) {
        if (n <= 1) return n;                       // F(0)=0, F(1)=1
        return fibRecursive(n - 1) + fibRecursive(n - 2);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: memoization (top-down DP)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the same subproblems repeat, I store each computed fib(k) in an array.
    // ?    Before computing, I check the cache. Now each value is computed once, so O(n)
    // ?    time, with O(n) for the memo and O(n) stack."
    //
    // * DRY RUN (n = 4): f(4) -> f(3) -> f(2) -> f(1)=1, f(0)=0 -> memo[2]=1 ;
    //   f(3) uses f(1) -> memo[3]=2 ; f(4) uses memo[2] (cache hit) -> 3
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static long fibMemo(int n, long[] memo) {
        if (n <= 1) return n;
        if (memo[n] != 0) return memo[n];           // already computed (F(n) > 0 for n >= 1)
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (typical constraints): iterative with two variables
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Bottom-up, F(i) only depends on the previous two values, so I don't need an
    // ?    array at all. I keep prev2 = F(i-2) and prev1 = F(i-1), compute the current
    // ?    value, then slide the window forward. O(n) time, O(1) space. This 'keep only
    // ?    the last few states' trick is the standard DP space optimisation."
    //
    // * DRY RUN (n = 7)
    //   i | prev2 | prev1 | cur
    //   2 |   0   |   1   |  1
    //   3 |   1   |   1   |  2
    //   4 |   1   |   2   |  3
    //   5 |   2   |   3   |  5
    //   6 |   3   |   5   |  8
    //   7 |   5   |   8   | 13   -> answer 13
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long fibIterative(int n) {
        if (n <= 1) return n;
        long prev2 = 0, prev1 = 1;                  // F(0), F(1)
        for (int i = 2; i <= n; i++) {
            long cur = prev1 + prev2;               // F(i)
            prev2 = prev1;                          // slide the window
            prev1 = cur;
        }
        return prev1;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL for huge n: matrix exponentiation
    // =================================================================================
    // ? INTUITION
    // ?   [F(n+1) F(n)  ]   =  [1 1]^n
    // ?   [F(n)   F(n-1)]      [1 0]
    // ?   Raise the matrix to the n-th power with fast exponentiation (square & multiply):
    // ?   O(log n) 2x2 multiplications.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If n is huge, like 10^18 with a modulo, I'd use matrix exponentiation. The
    // ?    matrix [[1,1],[1,0]] raised to n has F(n) in its corner. With binary
    // ?    exponentiation, squaring the base and multiplying it into the result when the
    // ?    current bit of n is 1, that's O(log n) multiplications of 2x2 matrices."
    //
    // * DRY RUN (n = 5 = 101b): result = I ; bit0=1 -> result = M ; base = M^2 ;
    //   bit1=0 -> skip ; base = M^4 ; bit2=1 -> result = M * M^4 = M^5 -> F(5) = 5
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static long fibMatrix(int n) {
        long[][] result = {{1, 0}, {0, 1}};         // identity matrix
        long[][] base = {{1, 1}, {1, 0}};
        while (n > 0) {
            if ((n & 1) == 1) result = mul(result, base);   // current bit set -> include base
            base = mul(base, base);                          // square for the next bit
            n >>= 1;
        }
        return result[0][1];                        // F(n)
    }

    private static long[][] mul(long[][] a, long[][] b) {
        return new long[][]{
                {a[0][0] * b[0][0] + a[0][1] * b[1][0], a[0][0] * b[0][1] + a[0][1] * b[1][1]},
                {a[1][0] * b[0][0] + a[1][1] * b[1][0], a[1][0] * b[0][1] + a[1][1] * b[1][1]}};
    }

    public static void main(String[] args) {
        int n = 7;
        System.out.println("Recursive: " + fibRecursive(n));             // 13
        System.out.println("Memo     : " + fibMemo(n, new long[n + 1])); // 13
        System.out.println("Iterative: " + fibIterative(n));             // 13
        System.out.println("Matrix   : " + fibMatrix(n));                // 13
        System.out.println("F(90)    : " + fibIterative(90) + " = " + fibMatrix(90));
    }
}
