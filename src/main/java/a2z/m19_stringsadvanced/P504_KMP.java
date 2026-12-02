package a2z.m19_stringsadvanced;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #504 KMP Algorithm or LPS array
 * https://takeuforward.org/practice/dsa/kmp-algorithm-or-lps-array
 * =====================================================================================
 *
 * PROBLEM
 *     text = "ababcababc", pattern = "abc"  ->  [2, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Brute force restarts the comparison from scratch after a mismatch: O(n*m). KMP never
 *  moves the text pointer backward. The LPS array (longest proper prefix that is also a
 *  suffix) of the PATTERN tells me how much of the pattern is still matched after a
 *  mismatch: fall back to j = lps[j-1] instead of 0.
 *  LPS construction: O(m). Search: O(n). Total O(n + m), space O(m)."
 *
 * LPS example: "aabaaab" -> [0,1,0,1,2,2,3]
 * =====================================================================================
 */
public class P504_KMP {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static List<Integer> brute(String t, String p) {
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i + p.length() <= t.length(); i++) {
            int j = 0;
            while (j < p.length() && t.charAt(i + j) == p.charAt(j)) j++;
            if (j == p.length()) res.add(i);
        }
        return res;
    }

    // =================================================================================
    // LPS (prefix function)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "len = current matched prefix length. For i from 1: if p[i] == p[len], len++ and
    // ?    lps[i] = len. Else if len > 0, fall back len = lps[len-1] and retry (don't advance
    // ?    i). Else lps[i] = 0 and advance. Amortised O(m), since len rises at most m times."
    // =================================================================================
    static int[] lps(String p) {
        int m = p.length();
        int[] lps = new int[m];
        int len = 0, i = 1;
        while (i < m) {
            if (p.charAt(i) == p.charAt(len)) lps[i++] = ++len;
            else if (len > 0) len = lps[len - 1];   // try a shorter border
            else lps[i++] = 0;
        }
        return lps;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: KMP search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "i over the text, j over the pattern. Match -> both advance; if j == m, record
    // ?    i - m and set j = lps[m-1] to continue (allows overlaps). Mismatch with j > 0 ->
    // ?    j = lps[j-1] (keep i). Mismatch with j == 0 -> i++."
    //
    // * DRY RUN: lps("abc") = [0,0,0]. "ab|a" mismatch at text index 2 -> j = lps[1] = 0 ;
    //   re-compare text[2] 'a' -> ... match "abc" ending at text index 4 -> start 2 ; later 7
    // =================================================================================
    static List<Integer> kmp(String t, String p) {
        int[] lps = lps(p);
        List<Integer> res = new ArrayList<>();
        int i = 0, j = 0, n = t.length(), m = p.length();
        while (i < n) {
            if (t.charAt(i) == p.charAt(j)) {
                i++;
                j++;
                if (j == m) {
                    res.add(i - m);
                    j = lps[m - 1];                  // continue for overlapping matches
                }
            } else if (j > 0) {
                j = lps[j - 1];                      // text pointer stays
            } else {
                i++;
            }
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println(brute("ababcababc", "abc") + " " + kmp("ababcababc", "abc"));   // [2, 7] x2
        System.out.println(Arrays.toString(lps("aabaaab")));                              // [0,1,0,1,2,2,3]
        System.out.println(kmp("aaaa", "aa"));                                            // [0, 1, 2]
    }
}
