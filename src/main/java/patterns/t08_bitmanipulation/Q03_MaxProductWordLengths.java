package patterns.t08_bitmanipulation;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q03 Maximum Product of Word Lengths       PATTERN: bitmask as a set of letters
 * (LeetCode 318)
 * =====================================================================================
 *
 * PROBLEM
 *   max len(w1) * len(w2) over pairs sharing NO common letter (0 if none).
 *     ["abcw","baz","foo","bar","xtfn","abcdef"] -> 16   ("abcw" x "xtfn")
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Do these two sets intersect?" over a small universe (26 letters) means encoding each
 * set as a 26-bit int. Then the disjointness check is (m1 & m2) == 0, which is O(1).
 * Optimisation: words with the same letter set only need the LONGEST length per mask.
 *
 * | Approach                                     | Time              | Space |
 * |----------------------------------------------|-------------------|-------|
 * | Brute: compare letters of each pair          | O(n^2 * L)        | O(1)  |
 * | Better: boolean[26] per word                 | O(n^2 * 26)       | O(26n)|
 * | Optimal: bitmask per word (dedup by mask)    | O(nL + m^2)       | O(n)  |
 * =====================================================================================
 */
public class Q03_MaxProductWordLengths {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(String[] w) {
        int best = 0;
        for (int i = 0; i < w.length; i++)
            for (int j = i + 1; j < w.length; j++) {
                boolean share = false;
                for (char c : w[i].toCharArray()) if (w[j].indexOf(c) >= 0) { share = true; break; }
                if (!share) best = Math.max(best, w[i].length() * w[j].length());
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: precomputed boolean sets
    // =================================================================================
    static int better(String[] w) {
        boolean[][] has = new boolean[w.length][26];
        for (int i = 0; i < w.length; i++) for (char c : w[i].toCharArray()) has[i][c - 'a'] = true;
        int best = 0;
        for (int i = 0; i < w.length; i++)
            for (int j = i + 1; j < w.length; j++) {
                boolean share = false;
                for (int c = 0; c < 26 && !share; c++) share = has[i][c] && has[j][c];
                if (!share) best = Math.max(best, w[i].length() * w[j].length());
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: 26-bit masks, keep the longest word per mask
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "mask |= 1 << (c - 'a') for each letter. Two words share no letter iff
    // ?    (m1 & m2) == 0, an O(1) check. Many words map to the same mask ("ab", "aabb"), so
    // ?    I store only the max length per mask, then compare all mask pairs. O(total chars
    // ?    + m^2), where m = number of distinct masks."
    //
    // * DRY RUN: abcw -> {a,b,c,w} ; xtfn -> {x,t,f,n} ; AND = 0 -> 4 * 4 = 16
    // * COMPLEXITY: Time O(sum L + m^2), Space O(m).
    // =================================================================================
    static int optimal(String[] w) {
        Map<Integer, Integer> longest = new HashMap<>();
        for (String s : w) {
            int mask = 0;
            for (char c : s.toCharArray()) mask |= 1 << (c - 'a');
            longest.merge(mask, s.length(), Math::max);
        }
        int best = 0;
        for (Map.Entry<Integer, Integer> a : longest.entrySet())
            for (Map.Entry<Integer, Integer> b : longest.entrySet())
                if ((a.getKey() & b.getKey()) == 0) best = Math.max(best, a.getValue() * b.getValue());
        return best;
    }

    public static void main(String[] args) {
        String[] w = {"abcw", "baz", "foo", "bar", "xtfn", "abcdef"};
        System.out.println(brute(w) + " " + better(w) + " " + optimal(w));   // 16 16 16
        String[] z = {"a", "aa", "aaa"};
        System.out.println(brute(z) + " " + better(z) + " " + optimal(z));   // 0 0 0
    }
}
