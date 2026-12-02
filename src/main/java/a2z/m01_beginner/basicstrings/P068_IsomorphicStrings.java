package a2z.m01_beginner.basicstrings;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #68 Isomorphic Strings
 * https://takeuforward.org/practice/dsa/isomorphic-string
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if the characters of s can be replaced, consistently and one-to-one,
 *   to obtain t.
 *     "paper","title" -> true   (p->t, a->i, e->l, r->e)
 *     "foo","bar"     -> false  (o would map to both a and r)
 *     "badc","baba"   -> false  (b->b and d->b: two chars map to the same char)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The trap: "Checking only s -> t consistency is NOT enough ('badc' vs 'baba'). The
 *    mapping must be a BIJECTION, so check t -> s as well."
 * 2. Progression: "Brute: compare equality patterns of all pairs, O(n^2). Two hash
 *    maps (s->t and t->s): O(n). Optimal (Striver): 'last seen index' arrays, O(n)
 *    with a fixed 256-size array."
 * 3. KEY INSIGHT (optimal): "Two strings are isomorphic iff at every position, s[i] and
 *    t[i] were last seen at the same earlier position (or both never seen)."
 * 4. Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | Pairwise pattern      | O(n^2) | O(1)  |
 *    | Two HashMaps          | O(n)   | O(k)  |
 *    | Last-seen arrays      | O(n)   | O(1)  |  (256 ints)
 * =====================================================================================
 */
public class P068_IsomorphicStrings {

    // =================================================================================
    // * APPROACH 1 — BRUTE: equal-pattern check on every pair of positions
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Isomorphic means both strings have the same 'equality pattern': positions i and
    // ?    j hold the same character in s exactly when they do in t. I check that for every
    // ?    pair (i, j). It's O(n^2), but it captures the definition precisely."
    //
    // * DRY RUN ("foo","bar"): i=1,j=2: s: 'o'=='o' true, t: 'a'=='r' false -> mismatch -> false
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static boolean isIsomorphicBrute(String s, String t) {
        if (s.length() != t.length()) return false;
        for (int i = 0; i < s.length(); i++) {
            for (int j = i + 1; j < s.length(); j++) {
                boolean sameInS = s.charAt(i) == s.charAt(j);
                boolean sameInT = t.charAt(i) == t.charAt(j);
                if (sameInS != sameInT) return false;       // patterns differ
            }
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: two hash maps (s->t and t->s)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep two maps: what each s-character maps to, and which s-character each
    // ?    t-character came from. At every position, if a is already mapped to something
    // ?    other than b, or b is already claimed by something other than a, it fails.
    // ?    Otherwise I record both directions. Checking both directions is what enforces
    // ?    one-to-one. O(n) time, O(k) space."
    //
    // * DRY RUN ("badc","baba")
    //   b->b ✓ ; a->a ✓ ; d->b ? b is already claimed by 'b' (ts[b]=b != d) -> false
    //
    // * COMPLEXITY: Time O(n), Space O(k) distinct characters.
    // =================================================================================
    static boolean isIsomorphicMaps(String s, String t) {
        if (s.length() != t.length()) return false;
        Map<Character, Character> st = new HashMap<>(), ts = new HashMap<>();
        for (int i = 0; i < s.length(); i++) {
            char a = s.charAt(i), b = t.charAt(i);
            if (st.containsKey(a) && st.get(a) != b) return false;   // a maps elsewhere
            if (ts.containsKey(b) && ts.get(b) != a) return false;   // b already taken
            st.put(a, b);
            ts.put(b, a);
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (Striver): last-seen index arrays
    // =================================================================================
    // ? INTUITION
    // ?   lastS[c] = (last index where c appeared in s) + 1, with 0 meaning "never seen".
    // ?   Same for lastT. If s and t are isomorphic, s[i] and t[i] must share the exact
    // ?   same history: both new, or both last seen at the same index. A mismatch in
    // ?   history means the mapping is inconsistent in one direction or the other.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "An elegant way: for each position I compare when s[i] was last seen in s with
    // ?    when t[i] was last seen in t. If the strings are isomorphic those must always be
    // ?    equal, both new or both last seen at the same index. I store index+1 so that 0
    // ?    means unseen. Then I update both to the current index. A fixed 256-int array per
    // ?    string gives O(n) time and O(1) space."
    //
    // * DRY RUN ("paper","title")   values are lastSeen (index+1)
    //   i | s[i] t[i] | lastS[s[i]] lastT[t[i]] | equal? | then set both to i+1
    //   0 |  p    t   |      0          0       |  ✓     | 1
    //   1 |  a    i   |      0          0       |  ✓     | 2
    //   2 |  p    t   |      1          1       |  ✓     | 3
    //   3 |  e    l   |      0          0       |  ✓     | 4
    //   4 |  r    e   |      0          0       |  ✓     | 5    -> true
    //
    // * COMPLEXITY: Time O(n), Space O(256) = O(1).
    // =================================================================================
    static boolean isIsomorphic(String s, String t) {
        if (s.length() != t.length()) return false;
        int[] lastS = new int[256], lastT = new int[256];
        for (int i = 0; i < s.length(); i++) {
            char a = s.charAt(i), b = t.charAt(i);
            if (lastS[a] != lastT[b]) return false;  // different histories -> inconsistent mapping
            lastS[a] = i + 1;                        // +1 so 0 means "never seen"
            lastT[b] = i + 1;
        }
        return true;
    }

    public static void main(String[] args) {
        String[][] tests = {{"paper", "title"}, {"foo", "bar"}, {"badc", "baba"}, {"egg", "add"}};
        for (String[] p : tests) {
            System.out.println(p[0] + "," + p[1] + " -> brute=" + isIsomorphicBrute(p[0], p[1])
                    + " maps=" + isIsomorphicMaps(p[0], p[1]) + " lastSeen=" + isIsomorphic(p[0], p[1]));
        }
    }
}
