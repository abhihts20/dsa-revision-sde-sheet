package patterns.t16_tries;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q01 Design Add and Search Words Data Structure   PATTERN: trie + DFS for wildcards
 * (LeetCode 211)
 * =====================================================================================
 *
 * PROBLEM
 *   addWord(word) ; search(pattern) where '.' matches any single letter.
 *     add bad, dad, mad ; search pad -> false, bad -> true, .ad -> true, b.. -> true
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Exact search walks one path. A '.' means "branch into ALL children", so DFS over the
 * trie. Letters still prune to a single child, so the cost is far below scanning every
 * word, unless the pattern is all dots.
 *
 * | Approach                                   | Time per search          | Space |
 * |--------------------------------------------|--------------------------|-------|
 * | Brute: list of words, match each           | O(N * L)                 | O(NL) |
 * | Optimal: trie + DFS                        | O(L) without dots ; O(26^dots * L) worst | O(NL*26) |
 * =====================================================================================
 */
public class Q01_AddAndSearchWord {

    // =================================================================================
    // * APPROACH 1 — BRUTE: list scan
    // =================================================================================
    static class ListDictionary {
        private final List<String> words = new ArrayList<>();

        void addWord(String w) { words.add(w); }

        boolean search(String p) {
            for (String w : words) {
                if (w.length() != p.length()) continue;
                boolean ok = true;
                for (int i = 0; i < w.length() && ok; i++) if (p.charAt(i) != '.' && p.charAt(i) != w.charAt(i)) ok = false;
                if (ok) return true;
            }
            return false;
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: trie + DFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "addWord is a normal trie insert. search(p) = dfs(node, i): if i == p.length,
    // ?    return node.end. If p[i] is a letter, go to that child (fail if it's missing). If
    // ?    it's '.', try every non-null child and return true if any succeeds."
    //
    // * DRY RUN (".ad"): root '.' -> children b, d, m ; b -> a -> d (end) -> true
    // * COMPLEXITY: add O(L) ; search O(L) without dots, up to O(26^d * L) with d dots.
    // =================================================================================
    static class WordDictionary {
        private final PatternGuide.Node root = new PatternGuide.Node();

        void addWord(String w) { PatternGuide.insert(root, w); }

        boolean search(String p) { return dfs(root, p, 0); }

        private boolean dfs(PatternGuide.Node node, String p, int i) {
            if (i == p.length()) return node.end;
            char ch = p.charAt(i);
            if (ch == '.') {
                for (PatternGuide.Node child : node.next)
                    if (child != null && dfs(child, p, i + 1)) return true;   // try every letter
                return false;
            }
            PatternGuide.Node child = node.next[ch - 'a'];
            return child != null && dfs(child, p, i + 1);
        }
    }

    public static void main(String[] args) {
        WordDictionary wd = new WordDictionary();
        ListDictionary ld = new ListDictionary();
        for (String w : new String[]{"bad", "dad", "mad"}) { wd.addWord(w); ld.addWord(w); }
        for (String p : new String[]{"pad", "bad", ".ad", "b..", "b."})
            System.out.print(ld.search(p) + "/" + wd.search(p) + " ");   // false true true true false
        System.out.println();
    }
}
