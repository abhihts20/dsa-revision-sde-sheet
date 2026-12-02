package patterns.t15_dp;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q01 Decode Ways                           PATTERN: linear DP (counting, Fibonacci-like)
 * (LeetCode 91)
 * =====================================================================================
 *
 * PROBLEM
 *   'A'..'Z' map to "1".."26". Count the ways to decode a digit string.
 *     "12" -> 2 (AB, L)      "226" -> 3 (BZ, VF, BBF)      "06" -> 0
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Let f(i) = the number of ways to decode the suffix s[i..n-1]. At position i we take
 * ONE digit (valid if s[i] != '0') or TWO digits (valid if the number s[i]s[i+1] is in
 * 10..26), and the rest is a smaller instance of the same problem:
 *   f(i) = (s[i] != '0'          ? f(i+1) : 0)      // decode one digit, continue at i+1
 *        + (10 <= s[i..i+1] <= 26 ? f(i+2) : 0)     // decode two digits, continue at i+2
 *   f(n) = 1   (the empty suffix has exactly one decoding: nothing left to decode)
 * Example "226": f(3) = 1 ; f(2) = f(3) = 1 ("6") ; f(1) = f(2) + f(3) = 2 ("2","6" or "26") ;
 * f(0) = f(1) + f(2) = 3 ("2"+..., or "22"+...).
 * Exactly climbing stairs with validity checks, so only two previous values are needed.
 *
 * | Approach                   | Time    | Space |
 * |----------------------------|---------|-------|
 * | Recursion                  | O(2^n)  | O(n)  |
 * | Memoisation                | O(n)    | O(n)  |
 * | Tabulation                 | O(n)    | O(n)  |
 * | Two variables              | O(n)    | O(1)  |
 * =====================================================================================
 */
public class Q01_DecodeWays {

    static boolean twoOk(String s, int i) {
        if (i + 1 >= s.length()) return false;
        int v = (s.charAt(i) - '0') * 10 + (s.charAt(i + 1) - '0');
        return v >= 10 && v <= 26;
    }

    // * APPROACH 1 — recursion
    static int recursion(String s) { return rec(s, 0); }

    private static int rec(String s, int i) {
        if (i == s.length()) return 1;                // a full decoding
        if (s.charAt(i) == '0') return 0;             // no letter starts with 0
        return rec(s, i + 1) + (twoOk(s, i) ? rec(s, i + 2) : 0);
    }

    // * APPROACH 2 — memoisation
    static int memo(String s) {
        int[] dp = new int[s.length() + 1];
        Arrays.fill(dp, -1);
        return memo(s, 0, dp);
    }

    private static int memo(String s, int i, int[] dp) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        if (dp[i] != -1) return dp[i];
        return dp[i] = memo(s, i + 1, dp) + (twoOk(s, i) ? memo(s, i + 2, dp) : 0);
    }

    // =================================================================================
    // * APPROACH 3 — tabulation from the right
    // =================================================================================
    // * DRY RUN ("226"): dp[3]=1 ; dp[2] ('6') = 1 ; dp[1] ('2', "26" ok) = 1 + 1 = 2 ;
    //   dp[0] ('2', "22" ok) = 2 + 1 = 3
    // =================================================================================
    static int tabulation(String s) {
        int n = s.length();
        int[] dp = new int[n + 1];
        dp[n] = 1;
        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '0') continue;         // dp[i] = 0
            dp[i] = dp[i + 1] + (twoOk(s, i) ? dp[i + 2] : 0);
        }
        return dp[0];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: O(1) space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "f(i) needs only f(i+1) and f(i+2), so I keep next1 and next2 while scanning from
    // ?    the right. Zeros are the main edge case: a '0' can't start a code (f = 0), but can
    // ?    end a two-digit code like '10' or '20'. O(n), O(1)."
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(String s) {
        int next1 = 1, next2 = 0;                     // f(i+1), f(i+2) starting at i = n-1
        for (int i = s.length() - 1; i >= 0; i--) {
            int cur = s.charAt(i) == '0' ? 0 : next1 + (twoOk(s, i) ? next2 : 0);
            next2 = next1;
            next1 = cur;
        }
        return next1;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"12", "226", "06", "11106", "10"})
            System.out.print(recursion(s) + "/" + memo(s) + "/" + tabulation(s) + "/" + optimal(s) + " ");   // 2 3 0 2 1
        System.out.println();
    }
}
