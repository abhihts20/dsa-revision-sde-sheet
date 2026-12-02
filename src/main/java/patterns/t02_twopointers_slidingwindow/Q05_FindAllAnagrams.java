package patterns.t02_twopointers_slidingwindow;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q05 Find All Anagrams in a String         PATTERN: fixed-size sliding window
 * (LeetCode 438)
 * =====================================================================================
 *
 * PROBLEM
 *   Start indices of all substrings of s that are anagrams of p.
 *     s = "cbaebabacd", p = "abc"  ->  [0, 6]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Every candidate has length |p| exactly, so it's a FIXED window. An anagram means equal
 * character frequencies. Slide the window, updating a 26-count in O(1). Then either
 * compare 26 counts per step, or keep a "matches" counter for O(1) per step.
 *
 * | Approach                                  | Time        | Space |
 * |-------------------------------------------|-------------|-------|
 * | Brute: sort every window                  | O(n m log m)| O(m)  |
 * | Better: sliding counts, compare 26        | O(26 n)     | O(1)  |
 * | Optimal: sliding counts + matched counter | O(n)        | O(1)  |
 * =====================================================================================
 */
public class Q05_FindAllAnagrams {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static List<Integer> brute(String s, String p) {
        List<Integer> res = new ArrayList<>();
        char[] target = p.toCharArray();
        Arrays.sort(target);
        for (int i = 0; i + p.length() <= s.length(); i++) {
            char[] w = s.substring(i, i + p.length()).toCharArray();
            Arrays.sort(w);
            if (Arrays.equals(w, target)) res.add(i);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: slide counts, compare arrays
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Maintain the 26-count of the current window; when the
    // ?   window has size m compare it with p's counts (26 ops). O(26 n)."
    // =================================================================================
    static List<Integer> better(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length();
        int[] need = new int[26], win = new int[26];
        for (char c : p.toCharArray()) need[c - 'a']++;
        for (int i = 0; i < s.length(); i++) {
            win[s.charAt(i) - 'a']++;                          // enter
            if (i >= m) win[s.charAt(i - m) - 'a']--;          // leave
            if (i >= m - 1 && Arrays.equals(win, need)) res.add(i - m + 1);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: "remaining need" + count of satisfied letters
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "need[c] = how many more c's the window still needs (starts as p's counts; it goes
    // ?    negative for surplus). 'missing' = total characters still needed, initially m.
    // ?    When a char enters: if need[c] > 0 it fulfils a need, so missing--; then need[c]--.
    // ?    When a char leaves: need[c]++; if need[c] > 0 afterwards, it was a needed char, so
    // ?    missing++. The window is an anagram exactly when missing == 0 and its size is m.
    // ?    O(1) per step: O(n)."
    //
    // * DRY RUN (s = "cbaebabacd", p = "abc")
    //   i=0..2 "cba": each fulfils a need -> missing 0 -> record 0
    //   ... "bac" at i=6..8 -> missing 0 -> record 6        => [0, 6]
    // * COMPLEXITY: Time O(n + m), Space O(26).
    // =================================================================================
    static List<Integer> optimal(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length(), missing = m;
        int[] need = new int[26];
        for (char c : p.toCharArray()) need[c - 'a']++;
        for (int i = 0; i < s.length(); i++) {
            if (need[s.charAt(i) - 'a']-- > 0) missing--;            // entering char was needed
            if (i >= m && ++need[s.charAt(i - m) - 'a'] > 0) missing++;   // leaving char was needed
            if (missing == 0) res.add(i - m + 1);
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println(brute("cbaebabacd", "abc") + " " + better("cbaebabacd", "abc") + " " + optimal("cbaebabacd", "abc"));   // [0, 6] x3
        System.out.println(brute("abab", "ab") + " " + better("abab", "ab") + " " + optimal("abab", "ab"));                         // [0, 1, 2] x3
    }
}
