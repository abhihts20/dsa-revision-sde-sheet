package patterns.t16_tries;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * =====================================================================================
 * Q03 Word Search II                        PATTERN: trie + grid backtracking (prefix pruning)
 * (LeetCode 212)
 * =====================================================================================
 *
 * PROBLEM
 *   Find all dictionary words present in the board (adjacent cells, each cell used once
 *   per word).
 *     board [[o,a,a,n],[e,t,a,e],[i,h,k,r],[i,f,l,v]], words [oath,pea,eat,rain] -> [eat, oath]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Word Search I (sheet #187) per word costs O(W * cells * 4^L). With MANY words, search them
 * ALL AT ONCE: put them in a trie and DFS the board while walking the trie. A path that
 * isn't a prefix of any word dies immediately. Store the word at its end node so it can be
 * collected (then clear it to avoid duplicates).
 *
 * | Approach                                         | Time                     | Space |
 * |--------------------------------------------------|--------------------------|-------|
 * | Brute: Word Search I for each word               | O(W * R*C * 4^L)         | O(L)  |
 * | Optimal: one trie-guided DFS from every cell     | O(R*C * 4 * 3^(L-1)) worst, far less in practice | O(total chars) |
 * =====================================================================================
 */
public class Q03_WordSearchII {

    static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — BRUTE: independent search per word
    // =================================================================================
    static List<String> brute(char[][] b, String[] words) {
        TreeSet<String> res = new TreeSet<>();
        for (String w : words) {
            boolean found = false;
            for (int i = 0; i < b.length && !found; i++)
                for (int j = 0; j < b[0].length && !found; j++) found = exist(b, w, i, j, 0);
            if (found) res.add(w);
        }
        return new ArrayList<>(res);
    }

    private static boolean exist(char[][] b, String w, int r, int c, int k) {
        if (k == w.length()) return true;
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(k)) return false;
        char saved = b[r][c];
        b[r][c] = '#';                                // mark as used on this path
        boolean ok = false;
        for (int d = 0; d < 4 && !ok; d++) ok = exist(b, w, r + DR[d], c + DC[d], k + 1);
        b[r][c] = saved;
        return ok;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: trie-guided DFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Insert all words; each end node stores its word. From every cell, DFS while moving
    // ?    in the trie: if the cell's letter has no trie child, stop (pruning). When a node
    // ?    has a word, record it and null it out (no duplicates, and later visits skip it).
    // ?    Mark the cell '#' during the DFS and restore it afterwards. Words sharing prefixes
    // ?    share all the work."
    //
    // * DRY RUN: from (0,0) 'o' -> trie o -> a (0,1) -> t (1,1) -> h (2,1): "oath" recorded ;
    //   from (1,3) 'e' -> a -> t: "eat" recorded ; "pea" and "rain" are never completed
    // * COMPLEXITY: Time O(R*C * 3^L) worst case, Space O(sum of word lengths).
    // =================================================================================
    static List<String> optimal(char[][] b, String[] words) {
        PatternGuide.Node root = new PatternGuide.Node();
        for (String w : words) PatternGuide.insert(root, w);
        List<String> res = new ArrayList<>();
        for (int i = 0; i < b.length; i++)
            for (int j = 0; j < b[0].length; j++) dfs(b, i, j, root, res);
        res.sort(null);
        return res;
    }

    private static void dfs(char[][] b, int r, int c, PatternGuide.Node parent, List<String> res) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] == '#') return;
        PatternGuide.Node node = parent.next[b[r][c] - 'a'];
        if (node == null) return;                     // no word continues this way: prune
        if (node.word != null) { res.add(node.word); node.word = null; }   // found (once)
        char saved = b[r][c];
        b[r][c] = '#';
        for (int d = 0; d < 4; d++) dfs(b, r + DR[d], c + DC[d], node, res);
        b[r][c] = saved;
    }

    public static void main(String[] args) {
        char[][] b = {{'o', 'a', 'a', 'n'}, {'e', 't', 'a', 'e'}, {'i', 'h', 'k', 'r'}, {'i', 'f', 'l', 'v'}};
        String[] w = {"oath", "pea", "eat", "rain"};
        System.out.println(brute(b, w) + " " + optimal(b, w));   // [eat, oath] x2
    }
}
