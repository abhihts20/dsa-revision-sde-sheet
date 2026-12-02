package a2z.m19_stringsadvanced;

/**
 * =====================================================================================
 * #506 Longest happy prefix
 * https://takeuforward.org/practice/dsa/longest-happy-prefix
 * =====================================================================================
 *
 * PROBLEM
 *   Longest PROPER prefix that is also a suffix ("" if none).
 *     "level"  ->  "l"        "ababab" -> "abab"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is literally the definition of the LPS value at the LAST index. KMP's prefix
 *  function gives it in O(n). Brute: for len from n-1 down, compare the prefix and suffix:
 *  O(n^2). Rolling hash: compare the prefix and suffix hashes for every len in O(1) each:
 *  O(n) expected."
 * =====================================================================================
 */
public class P506_LongestHappyPrefix {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static String brute(String s) {
        for (int len = s.length() - 1; len > 0; len--)
            if (s.startsWith(s.substring(s.length() - len))) return s.substring(0, len);
        return "";
    }

    // =================================================================================
    // * APPROACH 2 — Rolling hash (prefix hash grows left->right, suffix hash grows right->left)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "prefixHash = prefixHash*B + s[i] ; suffixHash =
    // ?   s[n-1-i]*B^i + suffixHash. When equal (and verified), record i+1. O(n)."
    // =================================================================================
    static String hashing(String s) {
        final long B = 131, M = 1_000_000_007L;
        long pre = 0, suf = 0, pw = 1;
        int n = s.length(), best = 0;
        for (int i = 0; i < n - 1; i++) {
            pre = (pre * B + s.charAt(i)) % M;
            suf = (s.charAt(n - 1 - i) * pw + suf) % M;
            pw = pw * B % M;
            if (pre == suf && s.regionMatches(0, s, n - 1 - i, i + 1)) best = i + 1;
        }
        return s.substring(0, best);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: KMP LPS
    // =================================================================================
    // * DRY RUN ("level"): lps = [0,0,0,0,1] -> "l"
    // =================================================================================
    static String optimal(String s) {
        int[] lps = P504_KMP.lps(s);
        return s.substring(0, lps[s.length() - 1]);
    }

    public static void main(String[] args) {
        System.out.println(brute("level") + " " + hashing("level") + " " + optimal("level"));      // l l l
        System.out.println(brute("ababab") + " " + hashing("ababab") + " " + optimal("ababab"));   // abab x3
    }
}
