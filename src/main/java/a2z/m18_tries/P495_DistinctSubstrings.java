package a2z.m18_tries;

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #495 Number of distinct substrings in a string
 * https://takeuforward.org/practice/dsa/number-of-distinct-substrings-in-a-string
 * =====================================================================================
 *
 * PROBLEM
 *   Count distinct substrings INCLUDING the empty string.
 *     "aba"  ->  6   ("", a, b, ab, ba, aba)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: put all O(n^2) substrings in a HashSet: O(n^3) time (hashing each substring),
 *   O(n^3) space.
 * TRIE: insert every SUFFIX s[i..] into a trie char by char. Every distinct substring is a
 *   prefix of some suffix, i.e. exactly one trie node. So count the newly created nodes
 *   (+1 for the empty string / root). O(n^2) time and up to O(n^2) nodes.
 * (Suffix automaton / suffix array + LCP give O(n), worth a mention only.)
 * =====================================================================================
 */
public class P495_DistinctSubstrings {

    // =================================================================================
    // * APPROACH 1 — BRUTE: HashSet of substrings
    // =================================================================================
    static int brute(String s) {
        Set<String> set = new HashSet<>();
        for (int i = 0; i < s.length(); i++)
            for (int j = i + 1; j <= s.length(); j++) set.add(s.substring(i, j));
        return set.size() + 1;                       // + empty string
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Trie of suffixes, count new nodes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, walk from the root adding s[i], s[i+1], ...; whenever a child
    // ?    doesn't exist I create it and count +1, because that's a substring never seen
    // ?    before. The answer is count + 1 for the empty string. O(n^2)."
    //
    // * DRY RUN ("aba"): i=0: a, ab, aba (3 new) ; i=1: b, ba (2 new) ; i=2: a exists (0) -> 5 + 1 = 6
    // =================================================================================
    static int optimal(String s) {
        P492_TrieImplementation.Trie.Node root = new P492_TrieImplementation.Trie.Node();
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            P492_TrieImplementation.Trie.Node cur = root;
            for (int j = i; j < s.length(); j++) {
                int c = s.charAt(j) - 'a';
                if (cur.next[c] == null) {
                    cur.next[c] = new P492_TrieImplementation.Trie.Node();
                    count++;                         // new distinct substring s[i..j]
                }
                cur = cur.next[c];
            }
        }
        return count + 1;
    }

    public static void main(String[] args) {
        System.out.println(brute("aba") + " " + optimal("aba"));       // 6 6
        System.out.println(brute("abcab") + " " + optimal("abcab"));   // 13 13
    }
}
