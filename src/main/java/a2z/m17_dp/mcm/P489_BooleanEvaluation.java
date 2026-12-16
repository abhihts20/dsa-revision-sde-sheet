package a2z.m17_dp.mcm;

/**
 * =====================================================================================
 * #489 Different Ways to Evaluate a Boolean Expression
 * https://takeuforward.org/practice/dsa/different-ways-to-evaluate-a-boolean-expression
 * =====================================================================================
 *
 * PROBLEM
 *   Expression of T/F with operators & | ^. Count the parenthesisations evaluating to
 *   TRUE (mod 1e9+7).
 *     "T^F&T"  ->  2   ((T^F)&T = T, T^(F&T) = T)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Partition DP where each subrange must report BOTH counts: ways to be True and ways to be
 *  False, because e.g. XOR = true needs (T, F) or (F, T).
 *  f(i, j, wantTrue): split at every operator k (odd positions) between i and j:
 *    LT, LF = f(i, k-1, T/F) ; RT, RF = f(k+1, j, T/F)
 *    &: true = LT*RT ;                false = total - true
 *    |: true = LT*RT + LT*RF + LF*RT ; false = LF*RF
 *    ^: true = LT*RF + LF*RT ;        false = LT*RT + LF*RF
 *  States O(n^2 * 2), each O(n): O(n^3)."
 * =====================================================================================
 */
public class P489_BooleanEvaluation {

    static final long MOD = 1_000_000_007L;

    // =================================================================================
    // * APPROACH 1 — Memoisation with a [i][j][isTrue] table
    //
    // * DRY RUN (expression = "T^F&T")
    //   Operands sit at even indices and operators at odd ones, so k steps by 2. The
    //   state carries `want`: how many ways the range evaluates to TRUE, and separately
    //   to FALSE — both are needed, since an operator combines them in four pairings.
    //   For '&': true = lt*rt, false = lt*rf + lf*rt + lf*rf
    //   For '|': true = lt*rt + lt*rf + lf*rt, false = lf*rf
    //   For '^': true = lt*rf + lf*rt, false = lt*rt + lf*rf
    //   States completed:
    //    (i, j, want) | value | meaning
    //    (0, 2, 1)    |   1   | "T^F" is true one way
    //    (0, 2, 0)    |   0   | "T^F" is never false
    //    (2, 4, 1)    |   0   | "F&T" is never true
    //    (2, 4, 0)    |   1   | "F&T" is false one way
    //    (0, 4, 1)    |   2   | the whole expression
    //   -> 2, the two parenthesisations that evaluate true:
    //     (T^F)&T -> T&T -> T    and    T^(F&T) -> T^F -> T
    //   Keeping both counts is the thing to explain: a sub-expression's FALSE count is
    //   useless on its own but essential to the parent, which is why the state has a
    //   third dimension rather than just returning the true count.
    //   ("T|T&F^T" gives 4.)
    //
    // =================================================================================
    static int memo(String e) {
        int n = e.length();
        Long[][][] dp = new Long[n][n][2];
        return (int) f(0, n - 1, 1, e, dp);
    }

    private static long f(int i, int j, int want, String e, Long[][][] dp) {
        if (i == j) {                                // single operand
            boolean v = e.charAt(i) == 'T';
            return (want == 1) == v ? 1 : 0;
        }
        if (dp[i][j][want] != null) return dp[i][j][want];
        long ways = 0;
        for (int k = i + 1; k < j; k += 2) {         // operators at odd offsets
            long lt = f(i, k - 1, 1, e, dp), lf = f(i, k - 1, 0, e, dp);
            long rt = f(k + 1, j, 1, e, dp), rf = f(k + 1, j, 0, e, dp);
            char op = e.charAt(k);
            long t, fl;
            if (op == '&') { t = lt * rt; fl = lt * rf + lf * rt + lf * rf; }
            else if (op == '|') { t = lt * rt + lt * rf + lf * rt; fl = lf * rf; }
            else { t = lt * rf + lf * rt; fl = lt * rt + lf * rf; }
            ways = (ways + (want == 1 ? t : fl)) % MOD;
        }
        return dp[i][j][want] = ways;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (iterative): two tables T[i][j], F[i][j]
    // =================================================================================
    // * DRY RUN ("T^F&T"): T(0,2) = "T^F" -> 1 ; F(0,2) = 0 ; T(2,4) = "F&T" -> 0, F(2,4) = 1
    //   whole: split at ^: LT=1, LF=0 ; R="F&T": RT=0, RF=1 -> true += 1*1 = 1
    //          split at &: L="T^F": LT=1 ; R="T": RT=1 -> true += 1 -> total 2
    // =================================================================================
    static int tabulation(String e) {
        int n = e.length();
        long[][] T = new long[n][n], F = new long[n][n];
        for (int i = 0; i < n; i += 2) {
            T[i][i] = e.charAt(i) == 'T' ? 1 : 0;
            F[i][i] = e.charAt(i) == 'F' ? 1 : 0;
        }
        for (int len = 3; len <= n; len += 2)
            for (int i = 0; i + len - 1 < n; i += 2) {
                int j = i + len - 1;
                for (int k = i + 1; k < j; k += 2) {
                    long lt = T[i][k - 1], lf = F[i][k - 1], rt = T[k + 1][j], rf = F[k + 1][j];
                    char op = e.charAt(k);
                    if (op == '&') { T[i][j] += lt * rt; F[i][j] += lt * rf + lf * rt + lf * rf; }
                    else if (op == '|') { T[i][j] += lt * rt + lt * rf + lf * rt; F[i][j] += lf * rf; }
                    else { T[i][j] += lt * rf + lf * rt; F[i][j] += lt * rt + lf * rf; }
                    T[i][j] %= MOD;
                    F[i][j] %= MOD;
                }
            }
        return (int) T[0][n - 1];
    }

    public static void main(String[] args) {
        System.out.println(memo("T^F&T") + " " + tabulation("T^F&T"));       // 2 2
        System.out.println(memo("T|T&F^T") + " " + tabulation("T|T&F^T"));   // 4 4
    }
}
