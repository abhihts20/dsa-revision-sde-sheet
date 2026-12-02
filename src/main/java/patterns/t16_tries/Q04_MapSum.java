package patterns.t16_tries;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q04 Map Sum Pairs                         PATTERN: aggregate values stored on trie nodes
 * (LeetCode 677)
 * =====================================================================================
 *
 * PROBLEM
 *   insert(key, val) (overwrites an existing key) ; sum(prefix) = the sum of the values of
 *   all keys starting with prefix.
 *     insert(apple, 3) ; sum(ap) = 3 ; insert(app, 2) ; sum(ap) = 5 ; insert(apple, 1) ; sum(ap) = 3
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Aggregate over all keys with a prefix" means storing the aggregate ON each trie node
 * (like prefix counts in #493). An overwrite must apply only the DELTA: remember old values
 * in a map, and add (new - old) along the path.
 *
 * | Approach                                     | insert   | sum            |
 * |----------------------------------------------|----------|----------------|
 * | Brute: HashMap, scan all keys on sum         | O(L)     | O(N * L)       |
 * | Better: trie, DFS the subtree on sum         | O(L)     | O(L + subtree) |
 * | Optimal: trie with node sums + delta updates | O(L)     | O(L)           |
 * =====================================================================================
 */
public class Q04_MapSum {

    // * APPROACH 1 — brute
    static class MapSumBrute {
        private final Map<String, Integer> map = new HashMap<>();

        void insert(String k, int v) { map.put(k, v); }

        int sum(String p) {
            int s = 0;
            for (var e : map.entrySet()) if (e.getKey().startsWith(p)) s += e.getValue();
            return s;
        }
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: per-node sums with delta updates
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each node keeps the total value of the keys passing through it. insert(key, val):
    // ?    delta = val - (the old value of key, or 0) ; add delta to every node on the path
    // ?    (and the root). sum(prefix) = walk to the prefix node and return its sum, or 0 if
    // ?    the path doesn't exist. Both O(L)."
    // * DRY RUN: apple=3 -> nodes a,p,p,l,e += 3 ; app=2 -> a,p,p += 2 (ap node = 5) ;
    //   apple=1 -> delta -2 along apple -> ap node = 3
    // =================================================================================
    static class MapSum {
        private final PatternGuide.Node root = new PatternGuide.Node();
        private final Map<String, Integer> vals = new HashMap<>();

        void insert(String key, int val) {
            int delta = val - vals.getOrDefault(key, 0);
            vals.put(key, val);
            PatternGuide.Node cur = root;
            for (char ch : key.toCharArray()) {
                int c = ch - 'a';
                if (cur.next[c] == null) cur.next[c] = new PatternGuide.Node();
                cur = cur.next[c];
                cur.sum += delta;                     // every prefix of key gains delta
            }
        }

        int sum(String prefix) {
            PatternGuide.Node cur = root;
            for (char ch : prefix.toCharArray()) {
                cur = cur.next[ch - 'a'];
                if (cur == null) return 0;
            }
            return cur.sum;
        }
    }

    public static void main(String[] args) {
        MapSum m = new MapSum();
        MapSumBrute b = new MapSumBrute();
        m.insert("apple", 3); b.insert("apple", 3);
        int s1 = m.sum("ap"), t1 = b.sum("ap");
        m.insert("app", 2); b.insert("app", 2);
        int s2 = m.sum("ap"), t2 = b.sum("ap");
        m.insert("apple", 1); b.insert("apple", 1);
        System.out.println(s1 + " " + s2 + " " + m.sum("ap") + " | " + t1 + " " + t2 + " " + b.sum("ap"));   // 3 5 3 | 3 5 3
    }
}
