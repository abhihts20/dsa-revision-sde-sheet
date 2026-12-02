package a2z.m16_graphs.hard2;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #432 Most stones removed with same row or column
 * https://takeuforward.org/practice/dsa/most-stones-removed-with-same-row-or-column
 * =====================================================================================
 *
 * PROBLEM
 *   A stone can be removed if another remaining stone shares its row or column. Maximise
 *   the number of removals.
 *     [[0,0],[0,2],[1,1],[2,0],[2,2]]  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Connect stones sharing a row or column. Within a connected component of
 * size s I can always remove s - 1 stones (remove leaves of a spanning tree first, until
 * one remains). So answer = stones - (number of components)."
 *
 * Building components:
 *   1. Stone graph: compare all pairs, O(n^2), then DFS.
 *   2. DSU on ROWS and COLUMNS as nodes: each stone unions row r with column node
 *      (c + offset). Components = distinct roots among the used row/column nodes.
 *      O(n α(n)).
 *
 * DRY RUN: the 4 corner stones connect through rows 0, 2 and cols 0, 2 -> 1 component ;
 *   (1,1) alone -> 2 components -> 5 - 2 = 3
 * =====================================================================================
 */
public class P432_MostStonesRemoved {

    // =================================================================================
    // * APPROACH 1 — Pairwise graph + DFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Stones i, j are adjacent if they share a row or column.
    // ?   Count components with DFS; answer n - components. O(n^2)."
    // =================================================================================
    static int removeStonesDfs(int[][] stones) {
        int n = stones.length, comps = 0;
        boolean[] vis = new boolean[n];
        for (int i = 0; i < n; i++) if (!vis[i]) { comps++; dfs(i, stones, vis); }
        return n - comps;
    }

    private static void dfs(int i, int[][] s, boolean[] vis) {
        vis[i] = true;
        for (int j = 0; j < s.length; j++)
            if (!vis[j] && (s[i][0] == s[j][0] || s[i][1] == s[j][1])) dfs(j, s, vis);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: DSU over row/column nodes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of comparing stones, I treat each row and each column as a node. A stone at
    // ?    (r, c) unions node r with node c + 10001 (offset so they don't collide). Stones in
    // ?    one component share their row/col nodes. The number of components = distinct roots
    // ?    among the nodes that were used. The answer is n - components. I use a HashMap-based
    // ?    DSU so only used nodes exist. O(n α(n))."
    // * COMPLEXITY: Time O(n α(n)), Space O(n).
    // =================================================================================
    static int removeStones(int[][] stones) {
        Map<Integer, Integer> parent = new HashMap<>();
        for (int[] s : stones) union(parent, s[0], s[1] + 10001);   // row node ~ col node
        int comps = 0;
        for (int key : parent.keySet()) if (find(parent, key) == key) comps++;
        return stones.length - comps;
    }

    private static int find(Map<Integer, Integer> p, int x) {
        p.putIfAbsent(x, x);
        int root = x;
        while (p.get(root) != root) root = p.get(root);
        while (p.get(x) != root) { int nx = p.get(x); p.put(x, root); x = nx; }   // compress
        return root;
    }

    private static void union(Map<Integer, Integer> p, int a, int b) {
        int ra = find(p, a), rb = find(p, b);
        if (ra != rb) p.put(ra, rb);
    }

    public static void main(String[] args) {
        int[][] s = {{0, 0}, {0, 2}, {1, 1}, {2, 0}, {2, 2}};
        System.out.println(removeStonesDfs(s) + " " + removeStones(s));   // 3 3
    }
}
