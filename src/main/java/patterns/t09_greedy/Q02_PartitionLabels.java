package patterns.t09_greedy;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q02 Partition Labels                      PATTERN: last occurrence / farthest reach
 * (LeetCode 763)
 * =====================================================================================
 *
 * PROBLEM
 *   Split s into as many parts as possible so each letter appears in at most one part.
 *   Return the part sizes.
 *     "ababcbacadefegdehijhklij"  ->  [9, 7, 8]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A part that contains letter c must extend to c's LAST occurrence. While scanning, keep
 * the farthest last-occurrence of the letters seen in the current part; when i reaches
 * it, the part can close. It's the same "farthest reach" idea as Jump Game II.
 *
 * | Approach                                        | Time   | Space |
 * |-------------------------------------------------|--------|-------|
 * | Brute: for each cut, check no letter crosses it | O(n^2) | O(1)  |
 * | Optimal: last-occurrence array + one pass       | O(n)   | O(26) |
 * =====================================================================================
 */
public class Q02_PartitionLabels {

    // =================================================================================
    // * APPROACH 1 — BRUTE: extend the part while any letter inside appears later
    // =================================================================================
    static List<Integer> brute(String s) {
        List<Integer> res = new ArrayList<>();
        int start = 0;
        while (start < s.length()) {
            int end = start;
            for (int i = start; i <= end; i++) end = Math.max(end, s.lastIndexOf(s.charAt(i)));   // O(n) each
            res.add(end - start + 1);
            start = end + 1;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Precompute last[c]. Scan with start and end: end = max(end, last[s[i]]). When
    // ?    i == end, every letter seen since start has its last occurrence inside [start, end],
    // ?    so I cut here (size end - start + 1) and start a new part. Cutting as early as
    // ?    possible maximises the number of parts. O(n)."
    //
    // * DRY RUN: first part: a's last = 8, b's 5, c's 7 -> end 8 -> i reaches 8 -> size 9 ; ...
    // * COMPLEXITY: Time O(n), Space O(26).
    // =================================================================================
    static List<Integer> optimal(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
        List<Integer> res = new ArrayList<>();
        int start = 0, end = 0;
        for (int i = 0; i < s.length(); i++) {
            end = Math.max(end, last[s.charAt(i) - 'a']);
            if (i == end) {                           // nothing in this part appears later
                res.add(end - start + 1);
                start = i + 1;
            }
        }
        return res;
    }

    public static void main(String[] args) {
        String s = "ababcbacadefegdehijhklij";
        System.out.println(brute(s) + " " + optimal(s));             // [9, 7, 8] x2
        System.out.println(brute("eccbbbbdec") + " " + optimal("eccbbbbdec"));   // [10] x2
    }
}
