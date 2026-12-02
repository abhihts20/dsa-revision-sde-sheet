package patterns.t17_stringalgorithms;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * =====================================================================================
 * Q02 Repeated DNA Sequences                PATTERN: rolling hash / bit-encoding of a fixed window
 * (LeetCode 187)
 * =====================================================================================
 *
 * PROBLEM
 *   All 10-letter substrings occurring more than once in a DNA string (letters ACGT).
 *     "AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT" -> [AAAAACCCCC, CCCCCAAAAA]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Fixed-length windows compared for equality means hashing. Storing substrings costs O(10)
 * each to hash. Better: a 4-letter alphabet needs 2 bits per char, so a 10-char window fits
 * in 20 bits, an EXACT (collision-free) rolling hash: shift left 2, OR in the new char,
 * mask to 20 bits.
 *
 * | Approach                                | Time          | Space  |
 * |-----------------------------------------|---------------|--------|
 * | Brute: compare all pairs of windows     | O(n^2 * 10)   | O(1)   |
 * | Better: HashSet of substrings           | O(n * 10)     | O(n*10)|
 * | Optimal: 2-bit rolling encoding         | O(n)          | O(n)   |
 * =====================================================================================
 */
public class Q02_RepeatedDNASequences {

    // * APPROACH 1 — brute
    static List<String> brute(String s) {
        TreeSet<String> res = new TreeSet<>();
        for (int i = 0; i + 10 <= s.length(); i++)
            for (int j = i + 1; j + 10 <= s.length(); j++)
                if (s.regionMatches(i, s, j, 10)) res.add(s.substring(i, i + 10));
        return new ArrayList<>(res);
    }

    // * APPROACH 2 — set of substrings
    static List<String> better(String s) {
        Set<String> seen = new HashSet<>();
        TreeSet<String> res = new TreeSet<>();
        for (int i = 0; i + 10 <= s.length(); i++) {
            String w = s.substring(i, i + 10);
            if (!seen.add(w)) res.add(w);
        }
        return new ArrayList<>(res);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: 20-bit rolling code
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Map A,C,G,T to 0..3. Keep code = the last 10 chars packed into 20 bits:
    // ?    code = ((code << 2) | val(c)) & 0xFFFFF. Once 10 chars are read, check the code in a
    // ?    'seen' set; if it's already there, add the substring to the answer (a second set
    // ?    avoids duplicates). The code is unique per window: no collisions, no verification.
    // ?    O(n)."
    // * COMPLEXITY: Time O(n), Space O(n) (or a 2^20 bitset).
    // =================================================================================
    static List<String> optimal(String s) {
        int[] val = new int[128];
        val['C'] = 1; val['G'] = 2; val['T'] = 3;
        Set<Integer> seen = new HashSet<>(), added = new HashSet<>();
        TreeSet<String> res = new TreeSet<>();
        int code = 0;
        for (int i = 0; i < s.length(); i++) {
            code = ((code << 2) | val[s.charAt(i)]) & 0xFFFFF;   // keep only the last 10 chars
            if (i < 9) continue;
            if (!seen.add(code) && added.add(code)) res.add(s.substring(i - 9, i + 1));
        }
        return new ArrayList<>(res);
    }

    public static void main(String[] args) {
        String s = "AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT";
        System.out.println(brute(s) + " " + better(s) + " " + optimal(s));
        System.out.println(optimal("AAAAAAAAAAAAA"));   // [AAAAAAAAAA]
    }
}
