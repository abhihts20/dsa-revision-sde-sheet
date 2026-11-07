package patterns.t16_tries;

/**
 * =====================================================================================
 * PATTERN GUIDE — TRIES
 * =====================================================================================
 *
 * A trie stores strings by shared prefixes: each edge is a character. Its superpower:
 * work proportional to the QUERY length, independent of how many words are stored, and
 * natural support for PREFIX operations, which HashSets can't do.
 *
 * | # | Pattern                        | Signal                                                   |
 * |---|--------------------------------|----------------------------------------------------------|
 * | 1 | Prefix lookup / counting       | startsWith, autocomplete, count words with prefix        |
 * | 2 | Wildcard / pattern search      | '.' matches any letter -> DFS over all children at '.'   |
 * | 3 | Shortest/longest prefix match  | replace words by roots, longest word built char by char  |
 * | 4 | Trie + backtracking on a board | find many words in a grid at once (prune by prefix)      |
 * | 5 | Binary (bit) trie              | maximum XOR pairs / queries (greedy opposite bits)       |
 * | 6 | Values on nodes                | map-sum (prefix sums), counters for erase                |
 *
 * NODE LAYOUT: Node[26] children (fast, fixed alphabet) or HashMap<Character, Node>
 * (sparse / large alphabets), plus an end marker (boolean, count or the word itself).
 *
 * COMPLEXITY: insert/search O(L) ; space O(total characters * alphabet) worst case.
 *
 * WHERE THESE APPEAR IN THE SHEET: #492-#497 (implementation, counts, longest word with all
 *   prefixes, distinct substrings, max XOR).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Design Add and Search Words (wildcard '.')   -> DFS on the trie
 *   Q02 Replace Words                                -> shortest prefix match
 *   Q03 Word Search II                               -> trie + grid backtracking
 *   Q04 Map Sum Pairs                                -> values stored on nodes
 * =====================================================================================
 */
public class PatternGuide {

    static class Node {
        Node[] next = new Node[26];
        boolean end;
        String word;                                  // handy for Word Search II
        int sum;                                      // handy for Map Sum
    }

    static void insert(Node root, String w) {
        Node cur = root;
        for (char ch : w.toCharArray()) {
            int c = ch - 'a';
            if (cur.next[c] == null) cur.next[c] = new Node();
            cur = cur.next[c];
        }
        cur.end = true;
        cur.word = w;
    }

    static boolean search(Node root, String w, boolean prefixOnly) {
        Node cur = root;
        for (char ch : w.toCharArray()) {
            cur = cur.next[ch - 'a'];
            if (cur == null) return false;
        }
        return prefixOnly || cur.end;
    }

    public static void main(String[] args) {
        Node root = new Node();
        for (String w : new String[]{"apple", "app", "bat"}) insert(root, w);
        System.out.println(search(root, "app", false) + " " + search(root, "ap", false) + " " + search(root, "ap", true) + " " + search(root, "cat", true));   // true false true false
    }
}
