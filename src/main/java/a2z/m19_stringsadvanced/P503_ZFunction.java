package a2z.m19_stringsadvanced;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #503 Z function
 * https://takeuforward.org/practice/dsa/z-function
 * =====================================================================================
 *
 * PROBLEM
 *   Using the Z-function, all start indices of pattern in text.
 *     text = "abab", pattern = "ab"  ->  [0, 2]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Z[i] = length of the longest substring starting at i that is also a PREFIX of the
 *  string. For matching, build S = pattern + '$' + text; any position with Z[i] == m is
 *  a match at i - m - 1. ('$' must not occur in either string; it stops Z from crossing.)
 *  Naive Z is O(n^2). The linear algorithm keeps the rightmost matched window [L, R]: for
 *  i inside it, Z[i] starts at min(R - i + 1, Z[i - L]) (we already know those
 *  characters match), then extends naively. R only moves right, so O(n) total."
 * =====================================================================================
 */
public class P503_ZFunction {

    // =================================================================================
    // * APPROACH 1 — Naive Z array: O(n^2)
    // =================================================================================
    static int[] zNaive(String s) {
        int n = s.length();
        int[] z = new int[n];
        for (int i = 1; i < n; i++)
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
        return z;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: linear Z algorithm with the [L, R] window
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Maintain [L, R], the window with the largest R such that s[L..R] matches a prefix.
    // ?    For i <= R, s[i..R] equals s[i-L..R-L], so Z[i] >= min(Z[i-L], R-i+1). Start from
    // ?    that, extend while chars match, and if i + Z[i] - 1 > R, move the window to
    // ?    [i, i+Z[i]-1]. Each extension moves R right, so O(n)."
    //
    // * DRY RUN (S = "ab$abab"): Z = [0,0,0,2,0,2,0] -> Z == 2 at i = 3, 5 -> text indices 0, 2
    // =================================================================================
    static int[] z(String s) {
        int n = s.length();
        int[] z = new int[n];
        int L = 0, R = 0;
        for (int i = 1; i < n; i++) {
            if (i < R) z[i] = Math.min(R - i, z[i - L]);   // reuse known matches (R exclusive here)
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > R) { L = i; R = i + z[i]; }
        }
        return z;
    }

    static List<Integer> search(String text, String pat, boolean naive) {
        String s = pat + "$" + text;
        int[] z = naive ? zNaive(s) : z(s);
        List<Integer> res = new ArrayList<>();
        int m = pat.length();
        for (int i = m + 1; i < s.length(); i++) if (z[i] == m) res.add(i - m - 1);
        return res;
    }

    public static void main(String[] args) {
        System.out.println(search("abab", "ab", true) + " " + search("abab", "ab", false));   // [0, 2] x2
        System.out.println(search("aaaa", "aa", true) + " " + search("aaaa", "aa", false));   // [0, 1, 2] x2
    }
}
