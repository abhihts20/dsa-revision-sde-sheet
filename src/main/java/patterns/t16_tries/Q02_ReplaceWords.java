package patterns.t16_tries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q02 Replace Words                         PATTERN: shortest prefix match in a trie
 * (LeetCode 648)
 * =====================================================================================
 *
 * PROBLEM
 *   Replace each word in a sentence by its SHORTEST dictionary root that is a prefix of it.
 *     roots [cat, bat, rat], "the cattle was rattled by the battery"
 *       -> "the cat was rat by the bat"
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Which stored strings are PREFIXES of this query?" Walk the query down the trie; the
 * first node marked as an end is the shortest root. Stop as soon as the path breaks.
 *
 * | Approach                                              | Time                | Space |
 * |-------------------------------------------------------|---------------------|-------|
 * | Brute: for each word, test every root with startsWith | O(W * R * L)        | O(1)  |
 * | Better: HashSet of roots, test each prefix length     | O(W * L^2) (hashing substrings) | O(R L) |
 * | Optimal: trie walk per word                           | O(total chars)      | O(R L * 26) |
 * =====================================================================================
 */
public class Q02_ReplaceWords {

    // * APPROACH 1 — brute
    static String brute(List<String> roots, String sentence) {
        StringBuilder sb = new StringBuilder();
        for (String w : sentence.split(" ")) {
            String best = w;
            for (String r : roots) if (w.startsWith(r) && r.length() < best.length()) best = r;
            if (sb.length() > 0) sb.append(' ');
            sb.append(best);
        }
        return sb.toString();
    }

    // * APPROACH 2 — HashSet, shortest prefix first
    static String hashSet(List<String> roots, String sentence) {
        Set<String> set = new HashSet<>(roots);
        StringBuilder sb = new StringBuilder();
        for (String w : sentence.split(" ")) {
            String rep = w;
            for (int len = 1; len <= w.length(); len++) if (set.contains(w.substring(0, len))) { rep = w.substring(0, len); break; }
            if (sb.length() > 0) sb.append(' ');
            sb.append(rep);
        }
        return sb.toString();
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: trie
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Insert all roots. For each word, walk the trie character by character: the
    // ?    first node with end = true gives the shortest root, so append that prefix. If the
    // ?    path breaks first, keep the word. Each character is processed once:
    // ?    O(total characters)."
    // * DRY RUN ("cattle"): c -> a -> t (end) -> "cat"
    // * COMPLEXITY: Time O(sum of lengths), Space O(roots chars * 26).
    // =================================================================================
    static String optimal(List<String> roots, String sentence) {
        PatternGuide.Node root = new PatternGuide.Node();
        for (String r : roots) PatternGuide.insert(root, r);
        StringBuilder sb = new StringBuilder();
        for (String w : sentence.split(" ")) {
            if (sb.length() > 0) sb.append(' ');
            PatternGuide.Node cur = root;
            String rep = w;
            for (int i = 0; i < w.length(); i++) {
                cur = cur.next[w.charAt(i) - 'a'];
                if (cur == null) break;               // no root is a prefix
                if (cur.end) { rep = w.substring(0, i + 1); break; }   // shortest root found
            }
            sb.append(rep);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        List<String> roots = List.of("cat", "bat", "rat");
        String s = "the cattle was rattled by the battery";
        System.out.println(brute(roots, s) + "\n" + hashSet(roots, s) + "\n" + optimal(roots, s));
        System.out.println(optimal(List.of("a", "aa", "aaa"), "aadsfasf absbs bbab cadsfafs"));   // a a bbab cadsfafs
    }
}
