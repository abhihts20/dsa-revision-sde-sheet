package a2z.m18_tries;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #493 Trie Implementation and Advanced Operations
 * https://takeuforward.org/practice/dsa/trie-implementation-and-advanced-operations
 * =====================================================================================
 *
 * PROBLEM
 *   insert(word) (duplicates allowed), countWordsEqualTo(word),
 *   countWordsStartingWith(prefix), erase(word).
 *     insert ab, insert ab, insert abc, countEq(ab), countPrefix(ab), erase(ab), countEq(ab)
 *       -> [.., 2, 3, .., 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Replace the boolean END flag with two counters per node:
 *    cntPrefix = how many inserted words pass through this node
 *    cntEnd    = how many inserted words end exactly here
 *  insert increments cntPrefix along the path and cntEnd at the last node; erase
 *  decrements the same counters (assuming the word exists). All ops O(L)."
 * BRUTE: HashMap word -> count; prefix counting scans all keys, O(N*L).
 * =====================================================================================
 */
public class P493_TrieAdvanced {

    // =================================================================================
    // * APPROACH 1 — BRUTE: HashMap<word, count>
    // =================================================================================
    static class MapTrie {
        private final Map<String, Integer> cnt = new HashMap<>();

        void insert(String w) { cnt.merge(w, 1, Integer::sum); }

        int countWordsEqualTo(String w) { return cnt.getOrDefault(w, 0); }

        int countWordsStartingWith(String p) {
            int total = 0;
            for (Map.Entry<String, Integer> e : cnt.entrySet()) if (e.getKey().startsWith(p)) total += e.getValue();
            return total;
        }

        void erase(String w) { cnt.computeIfPresent(w, (k, v) -> v == 1 ? null : v - 1); }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Trie with prefix/end counters
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each node stores cntPrefix and cntEnd. insert: walk/create, cntPrefix++ on every
    // ?    node visited, cntEnd++ at the end. countEq: walk, return cntEnd (or 0 if the path
    // ?    breaks). countPrefix: walk, return cntPrefix. erase: walk and decrement cntPrefix
    // ?    on each node and cntEnd at the end. O(L) each."
    //
    // * DRY RUN: insert ab x2, abc -> node 'a' prefix 3 ; node 'b' prefix 3, end 2 ; node 'c'
    //   prefix 1, end 1 ; countEq(ab) = 2 ; countPrefix(ab) = 3 ; erase(ab) -> b.end = 1
    // =================================================================================
    static class Trie {
        static class Node {
            Node[] next = new Node[26];
            int cntPrefix, cntEnd;
        }

        private final Node root = new Node();

        void insert(String w) {
            Node cur = root;
            for (char ch : w.toCharArray()) {
                int c = ch - 'a';
                if (cur.next[c] == null) cur.next[c] = new Node();
                cur = cur.next[c];
                cur.cntPrefix++;                     // one more word passes here
            }
            cur.cntEnd++;
        }

        int countWordsEqualTo(String w) {
            Node n = walk(w);
            return n == null ? 0 : n.cntEnd;
        }

        int countWordsStartingWith(String p) {
            Node n = walk(p);
            return n == null ? 0 : n.cntPrefix;
        }

        void erase(String w) {
            if (countWordsEqualTo(w) == 0) return;  // nothing to erase
            Node cur = root;
            for (char ch : w.toCharArray()) {
                cur = cur.next[ch - 'a'];
                cur.cntPrefix--;
            }
            cur.cntEnd--;
        }

        private Node walk(String s) {
            Node cur = root;
            for (char ch : s.toCharArray()) {
                cur = cur.next[ch - 'a'];
                if (cur == null) return null;
            }
            return cur;
        }
    }

    public static void main(String[] args) {
        Trie t = new Trie();
        t.insert("ab"); t.insert("ab"); t.insert("abc");
        int a = t.countWordsEqualTo("ab"), b = t.countWordsStartingWith("ab");
        t.erase("ab");
        System.out.println(a + " " + b + " " + t.countWordsEqualTo("ab"));   // 2 3 1
        MapTrie m = new MapTrie();
        m.insert("ab"); m.insert("ab"); m.insert("abc");
        int c = m.countWordsEqualTo("ab"), d = m.countWordsStartingWith("ab");
        m.erase("ab");
        System.out.println(c + " " + d + " " + m.countWordsEqualTo("ab"));   // 2 3 1
    }
}
