package a2z.m18_tries;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #494 Longest Word with All Prefixes
 * https://takeuforward.org/practice/dsa/longest-word-with-all-prefixes
 * =====================================================================================
 *
 * PROBLEM
 *   Longest word whose every prefix is also in the array (lexicographically smallest on
 *   ties), or "None".
 *     ["a","ap","app","apl","apple"]  ->  "apl"   ("apple" fails: "appl" is missing)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: HashSet; for each word check all its prefixes: O(N * L^2) (substring hashing).
 * OPTIMAL: insert all words in a Trie; a word qualifies iff EVERY node along its path has
 *   isEnd = true. The check is O(L) per word, O(total chars) overall.
 * Tie-break: longer wins; equal length -> lexicographically smaller.
 * =====================================================================================
 */
public class P494_LongestWordAllPrefixes {

    // =================================================================================
    // * APPROACH 1 — HashSet prefix checks
    // =================================================================================
    static String brute(String[] words) {
        Set<String> set = new HashSet<>(Arrays.asList(words));
        String best = "";
        for (String w : words) {
            boolean ok = true;
            for (int len = 1; len < w.length() && ok; len++) if (!set.contains(w.substring(0, len))) ok = false;
            if (ok && better(w, best)) best = w;
        }
        return best.isEmpty() ? "None" : best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Trie with "all prefixes are words" check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Insert everything. For each word, walk its path and require isEnd at every node
    // ?    (each prefix is a complete word). Keep the best by (length desc, lexicographic asc).
    // ?    O(total chars)."
    //
    // * DRY RUN: "app": a(end) p(end) p(end) -> ok ; "apl": a, p, l all ends -> ok ;
    //   "apple": a p p l(no word "appl") -> fail ; best of app/apl (len 3) -> "apl"
    // =================================================================================
    static String optimal(String[] words) {
        P492_TrieImplementation.Trie.Node root = new P492_TrieImplementation.Trie.Node();
        for (String w : words) {
            P492_TrieImplementation.Trie.Node cur = root;
            for (char ch : w.toCharArray()) {
                int c = ch - 'a';
                if (cur.next[c] == null) cur.next[c] = new P492_TrieImplementation.Trie.Node();
                cur = cur.next[c];
            }
            cur.isEnd = true;
        }
        String best = "";
        for (String w : words) {
            P492_TrieImplementation.Trie.Node cur = root;
            boolean ok = true;
            for (char ch : w.toCharArray()) {
                cur = cur.next[ch - 'a'];
                if (!cur.isEnd) { ok = false; break; }   // some prefix is not a word
            }
            if (ok && better(w, best)) best = w;
        }
        return best.isEmpty() ? "None" : best;
    }

    private static boolean better(String w, String best) {
        return w.length() > best.length() || (w.length() == best.length() && w.compareTo(best) < 0);
    }

    public static void main(String[] args) {
        String[] w = {"a", "ap", "app", "apl", "apple"};
        System.out.println(brute(w) + " " + optimal(w));   // apl apl
        String[] none = {"ab", "bc"};
        System.out.println(brute(none) + " " + optimal(none));   // None None
    }
}
