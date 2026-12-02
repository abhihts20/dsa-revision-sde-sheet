package a2z.m19_stringsadvanced;

/**
 * =====================================================================================
 * #505 Shortest Palindrome
 * https://takeuforward.org/practice/dsa/shortest-palindrome
 * =====================================================================================
 *
 * PROBLEM
 *   Shortest palindrome formed by adding characters only at the FRONT.
 *     "abcd"  ->  "dcbabcd"       "aacecaaa" -> "aaacecaaa"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Find the longest palindromic PREFIX s[0..k). The rest s[k..] must be
 * mirrored in front: answer = reverse(s[k..]) + s."
 * BRUTE: try k from n down and test whether s[0..k) is a palindrome: O(n^2).
 * OPTIMAL (KMP): the longest palindromic prefix of s = the longest prefix of s that equals
 *   a suffix of reverse(s). Build T = s + '#' + rev(s); lps[last] is exactly that length.
 *   O(n).
 * =====================================================================================
 */
public class P505_ShortestPalindrome {

    // =================================================================================
    // * APPROACH 1 — BRUTE: longest palindromic prefix by checking
    // =================================================================================
    static String brute(String s) {
        int k = s.length();
        while (k > 0 && !isPal(s, 0, k - 1)) k--;
        return new StringBuilder(s.substring(k)).reverse() + s;
    }

    private static boolean isPal(String s, int l, int r) {
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: KMP LPS on s + '#' + reverse(s)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In T = s#rev, the LPS of the last position is the longest prefix of s that is
    // ?    also a suffix of rev(s), i.e. the longest palindromic prefix. The '#' stops the
    // ?    match from overrunning s. O(n)."
    //
    // * DRY RUN ("abcd"): T = "abcd#dcba" ; lps[last] = 1 ("a") -> prepend rev("bcd") = "dcb" -> "dcbabcd"
    // =================================================================================
    static String optimal(String s) {
        String rev = new StringBuilder(s).reverse().toString();
        int[] lps = P504_KMP.lps(s + "#" + rev);
        int k = lps[lps.length - 1];                 // longest palindromic prefix length
        return new StringBuilder(s.substring(k)).reverse() + s;
    }

    public static void main(String[] args) {
        System.out.println(brute("abcd") + " " + optimal("abcd"));               // dcbabcd x2
        System.out.println(brute("aacecaaa") + " " + optimal("aacecaaa"));       // aaacecaaa x2
    }
}
