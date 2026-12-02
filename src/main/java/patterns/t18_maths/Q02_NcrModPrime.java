package patterns.t18_maths;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q02 nCr mod prime (many queries)          PATTERN: factorials + modular inverses
 * (classic: counting paths/arrangements mod 1e9+7)
 * =====================================================================================
 *
 * PROBLEM
 *   Answer Q queries C(n, r) mod 1e9+7 with n up to 10^6.
 *     C(5,2) = 10, C(10,3) = 120, C(1000,500) mod p = 159835829
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * C(n,r) = n! / (r! (n-r)!). Division mod p means multiplying by modular INVERSES (Fermat:
 * x^(p-2), since p is prime). Precompute fact[] and invFact[] once, then each query is
 * O(1). Trick: compute invFact[N] by Fermat, then go DOWN: invFact[i-1] = invFact[i] * i.
 *
 * | Approach                                   | Prep      | Per query   |
 * |--------------------------------------------|-----------|-------------|
 * | Brute: Pascal's triangle DP                | O(N^2)    | O(1)        |
 * | Better: multiplicative formula + inverse   | -         | O(r + log p)|
 * | Optimal: factorial + inverse factorial     | O(N)      | O(1)        |
 * =====================================================================================
 */
public class Q02_NcrModPrime {

    static final long P = 1_000_000_007L;

    // * APPROACH 1 — Pascal (C(n,r) = C(n-1,r-1) + C(n-1,r)), only for small N
    static long[][] pascal(int N) {
        long[][] c = new long[N + 1][N + 1];
        for (int n = 0; n <= N; n++) {
            c[n][0] = 1;
            for (int r = 1; r <= n; r++) c[n][r] = (c[n - 1][r - 1] + c[n - 1][r]) % P;
        }
        return c;
    }

    // * APPROACH 2 — multiplicative with an inverse of r!
    static long multiplicative(int n, int r) {
        if (r < 0 || r > n) return 0;
        r = Math.min(r, n - r);
        long num = 1, den = 1;
        for (int i = 0; i < r; i++) {
            num = num * (n - i) % P;
            den = den * (i + 1) % P;
        }
        return num * PatternGuide.inverse(den, P) % P;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: precomputed factorials
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "fact[i] = i! mod p. invFact[N] = fact[N]^(p-2) by Fermat, then
    // ?    invFact[i-1] = invFact[i] * i (since 1/(i-1)! = i/i!). A query is
    // ?    fact[n] * invFact[r] * invFact[n-r], three multiplications. Only valid because p
    // ?    is prime and n < p."
    // * COMPLEXITY: O(N + log p) prep, O(1) per query, O(N) space.
    // =================================================================================
    static final class Binomial {
        final long[] fact, invFact;

        Binomial(int N) {
            fact = new long[N + 1];
            invFact = new long[N + 1];
            fact[0] = 1;
            for (int i = 1; i <= N; i++) fact[i] = fact[i - 1] * i % P;
            invFact[N] = PatternGuide.inverse(fact[N], P);
            for (int i = N; i > 0; i--) invFact[i - 1] = invFact[i] * i % P;
        }

        long C(int n, int r) {
            if (r < 0 || r > n) return 0;
            return fact[n] * invFact[r] % P * invFact[n - r] % P;
        }
    }

    public static void main(String[] args) {
        long[][] pas = pascal(1000);
        Binomial b = new Binomial(1_000_000);
        int[][] q = {{5, 2}, {10, 3}, {1000, 500}};
        for (int[] x : q) System.out.print(pas[x[0]][x[1]] + "/" + multiplicative(x[0], x[1]) + "/" + b.C(x[0], x[1]) + " ");
        System.out.println();
        System.out.println(Arrays.toString(new long[]{b.C(1_000_000, 1), b.C(7, 9)}));   // [1000000, 0]
    }
}
