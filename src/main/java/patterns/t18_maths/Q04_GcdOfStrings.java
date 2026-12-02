package patterns.t18_maths;

/**
 * =====================================================================================
 * Q04 Greatest Common Divisor of Strings    PATTERN: GCD (Euclid) on lengths
 * (LeetCode 1071)
 * =====================================================================================
 *
 * PROBLEM
 *   Largest string x such that both s1 and s2 are x repeated some number of times.
 *     "ABCABC", "ABC" -> "ABC"      "ABABAB", "ABAB" -> "AB"      "LEET", "CODE" -> ""
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * KEY FACT: a common divisor string exists iff s1 + s2 == s2 + s1 (both are powers of the
 * same base string, so concatenation commutes). If it exists, the LARGEST one has length
 * gcd(len1, len2). It's the integer GCD in disguise.
 *
 * | Approach                                        | Time                 | Space |
 * |-------------------------------------------------|----------------------|-------|
 * | Brute: try every common-divisor length, largest first | O(min * (n + m)) | O(n+m) |
 * | Optimal: commutation check + gcd of lengths     | O(n + m)             | O(n+m)|
 * =====================================================================================
 */
public class Q04_GcdOfStrings {

    static boolean divides(String s, String x) {      // is s = x^k ?
        if (s.length() % x.length() != 0) return false;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) != x.charAt(i % x.length())) return false;
        return true;
    }

    // * APPROACH 1 — brute
    static String brute(String a, String b) {
        for (int len = Math.min(a.length(), b.length()); len >= 1; len--) {
            if (a.length() % len != 0 || b.length() % len != 0) continue;
            String x = a.substring(0, len);
            if (divides(a, x) && divides(b, x)) return x;
        }
        return "";
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If a + b != b + a, no common base exists, so return "". Otherwise both are
    // ?    repetitions of a common base t, and the largest divisor is the prefix of length
    // ?    gcd(|a|, |b|), by the same argument as Euclid's algorithm on the repetition
    // ?    counts. O(n + m) for the concatenation check."
    // * DRY RUN ("ABABAB", "ABAB"): equal concatenations ; gcd(6, 4) = 2 -> "AB"
    // * COMPLEXITY: Time O(n + m), Space O(n + m).
    // =================================================================================
    static String optimal(String a, String b) {
        if (!(a + b).equals(b + a)) return "";
        return a.substring(0, (int) PatternGuide.gcd(a.length(), b.length()));
    }

    public static void main(String[] args) {
        String[][] t = {{"ABCABC", "ABC"}, {"ABABAB", "ABAB"}, {"LEET", "CODE"}};
        for (String[] x : t) System.out.print("[" + brute(x[0], x[1]) + "|" + optimal(x[0], x[1]) + "] ");   // ABC AB ""
        System.out.println();
    }
}
