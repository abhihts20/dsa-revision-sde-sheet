package patterns.t05_strings;

/**
 * =====================================================================================
 * Q01 Palindromic Substrings (count)        PATTERN: expand around centre
 * (LeetCode 647)
 * =====================================================================================
 *
 * PROBLEM
 *   Count substrings (by position) that are palindromes.
 *     "abc" -> 3      "aaa" -> 6   (a, a, a, aa, aa, aaa)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Palindromic SUBSTRINGS (contiguous) means centres. Each successful expansion step from a
 * centre is exactly one new palindrome, so count the steps.
 * (Palindromic SUBSEQUENCES would be DP, see sheet #483.)
 *
 * | Approach                         | Time   | Space  |
 * |----------------------------------|--------|--------|
 * | Brute: check every substring     | O(n^3) | O(1)   |
 * | Better: DP isPal[i][j]           | O(n^2) | O(n^2) |
 * | Optimal: expand around 2n-1 centres | O(n^2) | O(1) |
 * =====================================================================================
 */
public class Q01_PalindromicSubstrings {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++)
            for (int j = i; j < s.length(); j++) {
                int l = i, r = j;
                while (l < r && s.charAt(l) == s.charAt(r)) { l++; r--; }
                if (l >= r) count++;
            }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: interval DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "isPal[i][j] = s[i]==s[j] && (length <= 2 || isPal[i+1][j-1]).
    // ?   Fill i from the back and count trues. O(n^2) time and space."
    // =================================================================================
    static int better(String s) {
        int n = s.length(), count = 0;
        boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++) {
                pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
                if (pal[i][j]) count++;
            }
        return count;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: expand around centres
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every palindrome is determined by its centre and radius. For each of the 2n-1
    // ?    centres (n characters plus n-1 gaps), I expand outwards while the ends match;
    // ?    each successful step is one more palindrome. O(n^2) worst case ("aaaa"), O(1)
    // ?    space."
    //
    // * DRY RUN ("aaa"): centres a0 (1), gap01 (1: "aa"), a1 (2: "a", "aaa"), gap12 (1), a2 (1) -> 6
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int optimal(String s) {
        int count = 0;
        for (int c = 0; c < 2 * s.length() - 1; c++) {
            int l = c / 2, r = l + c % 2;             // even c: char centre ; odd c: gap
            while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
                count++;                              // s[l..r] is a palindrome
                l--;
                r++;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"abc", "aaa", "abba"})
            System.out.print(brute(s) + "/" + better(s) + "/" + optimal(s) + " ");   // 3 6 6
        System.out.println();
    }
}
