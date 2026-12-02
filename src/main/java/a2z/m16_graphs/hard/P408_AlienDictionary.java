package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #408 Alien Dictionary
 * https://takeuforward.org/practice/dsa/alient-dictionary
 * =====================================================================================
 *
 * PROBLEM
 *   Words are sorted in an alien language that uses the first K lowercase letters.
 *   Return a valid order of those letters ("" if the input is inconsistent).
 *     ["baa","abcd","abca","cab","cad"], K = 4  ->  "bdac"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Only ADJACENT words give information, and only at their FIRST differing
 * character: if w1[i] != w2[i], then w1[i] comes before w2[i] in the alphabet. Each such
 * fact is a directed edge; the alphabet is a topological sort of these edges."
 *
 * EDGE CASES to raise:
 *   - Prefix violation: "abc" before "ab" is invalid (a longer word can't precede its own
 *     prefix), so return "".
 *   - A cycle in the letter graph means inconsistent order, so return "".
 *   - Letters with no constraints can go anywhere.
 *
 * Steps: build the graph from N - 1 adjacent pairs (O(total chars)), then Kahn's over K
 * letters: O(K + E).
 * =====================================================================================
 */
public class P408_AlienDictionary {

    // =================================================================================
    // * APPROACH — Build edges from adjacent pairs + Kahn's topological sort
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each adjacent pair, I scan to the first position where they differ and add an
    // ?    edge from w1's char to w2's char, then stop (later characters tell nothing). If
    // ?    there's no difference and w1 is longer, the input is invalid. Then I run Kahn's
    // ?    algorithm over the K letters. If I output fewer than K letters there's a cycle, so
    // ?    return "". O(total characters + K)."
    //
    // * DRY RUN
    //   baa  vs abcd -> b < a      abcd vs abca -> d < a
    //   abca vs cab  -> a < c      cab  vs cad  -> b < d
    //   indeg: a=2, b=0, c=1, d=1 -> q [b] -> b (d freed, a=1) -> d (a freed) -> a (c freed) -> c
    //   => "bdac"
    //
    // WHY IT WORKS: sorted order means the first mismatch decides the comparison, so that
    //   letter pair must be ordered. Any topological order respects all such constraints.
    // * COMPLEXITY: Time O(C + K) (C = total chars), Space O(K + E).
    // =================================================================================
    static String findOrder(String[] words, int K) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < K; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[K];
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int len = Math.min(a.length(), b.length()), j = 0;
            while (j < len && a.charAt(j) == b.charAt(j)) j++;
            if (j == len) {
                if (a.length() > b.length()) return "";   // prefix violation
                continue;
            }
            int u = a.charAt(j) - 'a', v = b.charAt(j) - 'a';
            adj.get(u).add(v);                       // u before v
            indeg[v]++;
        }
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < K; i++) if (indeg[i] == 0) q.add(i);
        StringBuilder sb = new StringBuilder();
        while (!q.isEmpty()) {
            int u = q.poll();
            sb.append((char) ('a' + u));
            for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v);
        }
        return sb.length() == K ? sb.toString() : "";   // cycle -> inconsistent
    }

    public static void main(String[] args) {
        System.out.println(findOrder(new String[]{"baa", "abcd", "abca", "cab", "cad"}, 4));   // bdac
        System.out.println("[" + findOrder(new String[]{"abc", "ab"}, 3) + "]");                // []
    }
}
