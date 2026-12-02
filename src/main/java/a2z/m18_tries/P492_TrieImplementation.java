package a2z.m18_tries;

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #492 Trie Implementation and Operations
 * https://takeuforward.org/practice/dsa/trie-implementation-and-operations
 * =====================================================================================
 *
 * PROBLEM
 *   Implement insert(word), search(word) and startsWith(prefix).
 *     insert("apple"), search("apple"), search("app"), startsWith("app")
 *       -> [null, true, false, true]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: keep a HashSet of words. search is O(L) (hashing), but startsWith must scan
 *   every word: O(N * L).
 * TRIE: a tree where each edge is a character and each node has up to 26 children plus an
 *   END flag. A path from the root spells a prefix, so words sharing a prefix share
 *   nodes.
 *   insert O(L), search O(L), startsWith O(L), independent of the number of words.
 *   Space O(total chars * 26) in the worst case.
 * KEY INSIGHT: "search and startsWith walk the same path; the only difference is that
 * search additionally requires the END flag at the last node."
 * =====================================================================================
 */
public class P492_TrieImplementation {

    // =================================================================================
    // * APPROACH 1 — BRUTE: HashSet of words
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "search is set.contains O(L); startsWith loops over all
    // ?   words: O(N*L). Fine for few queries, slow for many prefix queries."
    // =================================================================================
    static class SetTrie {
        private final Set<String> words = new HashSet<>();

        void insert(String w) { words.add(w); }

        boolean search(String w) { return words.contains(w); }

        boolean startsWith(String p) {
            for (String w : words) if (w.startsWith(p)) return true;
            return false;
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Trie with a 26-array of children
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Node = children[26] + isEnd. insert: from the root, for each char create the child
    // ?    if it's missing and move down; mark isEnd at the end. search: walk down; if any
    // ?    child is missing, return false; at the end return isEnd. startsWith: same walk,
    // ?    return true if the walk completes. All O(L)."
    //
    // * DRY RUN: insert "apple" builds a-p-p-l-e, with e.isEnd = true
    //   search "app" -> reaches the second p, isEnd false -> false
    //   startsWith "app" -> the path exists -> true
    //
    // * COMPLEXITY: Time O(L) per op, Space O(26 * total chars).
    // =================================================================================
    static class Trie {
        static class Node {
            Node[] next = new Node[26];
            boolean isEnd;
        }

        private final Node root = new Node();

        void insert(String word) {
            Node cur = root;
            for (char ch : word.toCharArray()) {
                int c = ch - 'a';
                if (cur.next[c] == null) cur.next[c] = new Node();   // create the edge if missing
                cur = cur.next[c];
            }
            cur.isEnd = true;                        // a word ends here
        }

        boolean search(String word) {
            Node n = walk(word);
            return n != null && n.isEnd;
        }

        boolean startsWith(String prefix) {
            return walk(prefix) != null;
        }

        private Node walk(String s) {
            Node cur = root;
            for (char ch : s.toCharArray()) {
                cur = cur.next[ch - 'a'];
                if (cur == null) return null;        // path breaks
            }
            return cur;
        }
    }

    public static void main(String[] args) {
        Trie t = new Trie();
        t.insert("apple");
        System.out.println(t.search("apple") + " " + t.search("app") + " " + t.startsWith("app"));   // true false true
        SetTrie s = new SetTrie();
        s.insert("apple");
        System.out.println(s.search("apple") + " " + s.search("app") + " " + s.startsWith("app"));   // true false true
    }
}
