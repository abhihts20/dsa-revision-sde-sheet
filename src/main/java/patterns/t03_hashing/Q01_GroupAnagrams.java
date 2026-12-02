package patterns.t03_hashing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * Q01 Group Anagrams                        PATTERN: canonical key -> HashMap of groups
 * (LeetCode 49)
 * =====================================================================================
 *
 * PROBLEM
 *     ["eat","tea","tan","ate","nat","bat"] -> [["eat","tea","ate"],["tan","nat"],["bat"]]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Group items that are equivalent under some relation": find a KEY that's equal iff the
 * items are equivalent. For anagrams, either the sorted string (O(L log L)) or the
 * 26-count signature (O(L)).
 *
 * | Approach                                | Time            | Space   |
 * |-----------------------------------------|-----------------|---------|
 * | Brute: compare every pair (isAnagram)   | O(n^2 L)        | O(n)    |
 * | Better: key = sorted string             | O(n L log L)    | O(n L)  |
 * | Optimal: key = 26-count signature       | O(n L)          | O(n L)  |
 * =====================================================================================
 */
public class Q01_GroupAnagrams {

    // =================================================================================
    // * APPROACH 1 — BRUTE: pairwise comparison
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each unused word start a group and pull in every
    // ?   later unused word that's an anagram of it. O(n^2 L)."
    // =================================================================================
    static List<List<String>> brute(String[] words) {
        boolean[] used = new boolean[words.length];
        List<List<String>> res = new ArrayList<>();
        for (int i = 0; i < words.length; i++) {
            if (used[i]) continue;
            List<String> g = new ArrayList<>(List.of(words[i]));
            for (int j = i + 1; j < words.length; j++)
                if (!used[j] && PatternGuide.isAnagram(words[i], words[j])) { used[j] = true; g.add(words[j]); }
            res.add(g);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sorted-string key
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Anagrams have the same sorted form, so the sorted word is
    // ?   the map key. O(n L log L)."
    // * DRY RUN: eat/tea/ate -> "aet" ; tan/nat -> "ant" ; bat -> "abt"
    // =================================================================================
    static List<List<String>> better(String[] words) {
        Map<String, List<String>> groups = new HashMap<>();
        for (String w : words) {
            char[] c = w.toCharArray();
            Arrays.sort(c);
            groups.computeIfAbsent(new String(c), k -> new ArrayList<>()).add(w);
        }
        return new ArrayList<>(groups.values());
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: count-signature key
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Counting letters is O(L), cheaper than sorting. I serialise the 26 counts with
    // ?    separators (so counts 1,11 and 11,1 don't collide) and use that as the key.
    // ?    O(n L) time (n*26 to build the keys)."
    // * COMPLEXITY: Time O(n * (L + 26)), Space O(n L).
    // =================================================================================
    static List<List<String>> optimal(String[] words) {
        Map<String, List<String>> groups = new HashMap<>();
        for (String w : words) groups.computeIfAbsent(PatternGuide.countKey(w), k -> new ArrayList<>()).add(w);
        return new ArrayList<>(groups.values());
    }

    static List<List<String>> normalise(List<List<String>> g) {   // for stable printing
        for (List<String> x : g) x.sort(null);
        g.sort((a, b) -> a.get(0).compareTo(b.get(0)));
        return g;
    }

    public static void main(String[] args) {
        String[] w = {"eat", "tea", "tan", "ate", "nat", "bat"};
        System.out.println(normalise(brute(w)));
        System.out.println(normalise(better(w)));
        System.out.println(normalise(optimal(w)));   // [[ate, eat, tea], [bat], [nat, tan]]
    }
}
