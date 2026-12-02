package patterns.t06_recursion_backtracking;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q03 Restore IP Addresses                  PATTERN: segmentation backtracking
 * (LeetCode 93)
 * =====================================================================================
 *
 * PROBLEM
 *   Insert 3 dots into a digit string to form all valid IPv4 addresses (each part 0..255,
 *   no leading zeros except "0").
 *     "25525511135" -> ["255.255.11.135", "255.255.111.35"]
 *     "0000"        -> ["0.0.0.0"]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Split a string into pieces that each satisfy a rule" means segmentation (like
 * Palindrome Partitioning, sheet #186). Choose the END of the next piece (length 1..3).
 * PRUNE: the remaining characters must fit the remaining parts (between parts and
 * 3*parts characters).
 *
 * | Approach                                  | Time               | Space |
 * |-------------------------------------------|--------------------|-------|
 * | Brute: three nested loops for dot spots   | O(n^3) checks      | O(1)  |
 * | Optimal: backtracking with length prune   | O(3^4) = O(1) for valid lengths | O(1) |
 * (The input length is at most 12 when valid, so both are effectively constant; the
 *  backtracking version generalises to any "split into k parts" problem.)
 * =====================================================================================
 */
public class Q03_RestoreIPAddresses {

    static boolean validPart(String p) {
        if (p.isEmpty() || p.length() > 3) return false;
        if (p.length() > 1 && p.charAt(0) == '0') return false;   // leading zero
        return Integer.parseInt(p) <= 255;
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every placement of three dots
    // =================================================================================
    static List<String> brute(String s) {
        List<String> res = new ArrayList<>();
        int n = s.length();
        for (int i = 1; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++) {
                    String a = s.substring(0, i), b = s.substring(i, j), c = s.substring(j, k), d = s.substring(k);
                    if (validPart(a) && validPart(b) && validPart(c) && validPart(d)) res.add(a + "." + b + "." + c + "." + d);
                }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: backtracking over segment ends
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "bt(start, parts): if 4 parts are used, record if all characters are consumed.
    // ?    Otherwise try piece lengths 1..3; skip a piece that's invalid (leading zero or
    // ?    > 255). Prune when the remaining length can't fit the remaining parts. The depth
    // ?    is 4 and the branching factor 3, so at most 81 leaves."
    //
    // * DRY RUN ("0000"): only length-1 pieces are valid ("00" has a leading zero) -> 0.0.0.0
    // * COMPLEXITY: Time O(3^4 * n), Space O(1) (depth 4).
    // =================================================================================
    static List<String> optimal(String s) {
        List<String> res = new ArrayList<>();
        bt(s, 0, new ArrayList<>(), res);
        return res;
    }

    private static void bt(String s, int start, List<String> parts, List<String> res) {
        int remain = s.length() - start, partsLeft = 4 - parts.size();
        if (remain < partsLeft || remain > 3 * partsLeft) return;   // can't fit: prune
        if (partsLeft == 0) { res.add(String.join(".", parts)); return; }
        for (int len = 1; len <= 3 && start + len <= s.length(); len++) {
            String p = s.substring(start, start + len);
            if (!validPart(p)) continue;
            parts.add(p);
            bt(s, start + len, parts, res);
            parts.remove(parts.size() - 1);
        }
    }

    public static void main(String[] args) {
        System.out.println(brute("25525511135") + " " + optimal("25525511135"));
        System.out.println(brute("0000") + " " + optimal("0000"));
        System.out.println(optimal("101023"));   // [1.0.10.23, 1.0.102.3, 10.1.0.23, 10.10.2.3, 101.0.2.3]
    }
}
