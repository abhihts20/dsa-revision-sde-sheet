package patterns.t17_stringalgorithms;

/**
 * =====================================================================================
 * Q01 Repeated Substring Pattern            PATTERN: KMP periodicity (or the doubling trick)
 * (LeetCode 459)
 * =====================================================================================
 *
 * PROBLEM
 *   Can s be built by repeating one of its substrings (at least twice)?
 *     "abab" -> true    "aba" -> false    "abcabcabcabc" -> true
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Repetition = PERIODICITY. KMP's last LPS value gives the longest border, so the smallest
 * period is p = n - lps[n-1]; s is a repetition iff lps[n-1] > 0 and n % p == 0.
 * Alternative trick: s is a repetition iff s occurs in (s + s) with its first and last
 * characters removed.
 *
 * | Approach                                        | Time            | Space |
 * |-------------------------------------------------|-----------------|-------|
 * | Brute: try every divisor length, compare blocks | O(n * d(n))     | O(1)  |
 * | Doubling trick (s+s).substring(1, 2n-1).contains(s) | O(n) with KMP; O(n^2) naive | O(n) |
 * | Optimal: KMP prefix function                    | O(n)            | O(n)  |
 * =====================================================================================
 */
public class Q01_RepeatedSubstringPattern {

    // * APPROACH 1 — brute over divisors
    static boolean brute(String s) {
        int n = s.length();
        for (int len = 1; len <= n / 2; len++) {
            if (n % len != 0) continue;
            boolean ok = true;
            for (int i = len; i < n && ok; i++) if (s.charAt(i) != s.charAt(i - len)) ok = false;   // periodic with period len
            if (ok) return true;
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — Doubling trick
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "If s = t^k, then s + s contains s at offsets len(t),
    // ?   2len(t), ..., so s appears in (s+s) without its first and last characters. If s
    // ?   isn't periodic, the only occurrences are at 0 and n, which the trimming removes."
    // =================================================================================
    static boolean doubling(String s) {
        String t = s + s;
        return t.substring(1, t.length() - 1).contains(s);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: KMP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Compute LPS. L = lps[n-1], the longest proper prefix that is also a suffix. The
    // ?    string then has period p = n - L. If L > 0 and p divides n, the prefix of length p
    // ?    tiles the string. O(n)."
    // * DRY RUN ("abcabcabcabc"): L = 9 -> p = 3, 12 % 3 == 0 -> true ; ("aba"): L = 1, p = 2, 3 % 2 != 0 -> false
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean optimal(String s) {
        int n = s.length(), L = PatternGuide.lps(s)[n - 1];
        return L > 0 && n % (n - L) == 0;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"abab", "aba", "abcabcabcabc", "a", "abac"})
            System.out.print(brute(s) + "/" + doubling(s) + "/" + optimal(s) + " ");   // true false true false false
        System.out.println();
    }
}
