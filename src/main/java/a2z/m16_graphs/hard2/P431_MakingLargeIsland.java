package a2z.m16_graphs.hard2;

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #431 Making a large island
 * https://takeuforward.org/practice/dsa/making-a-large-island
 * =====================================================================================
 *
 * PROBLEM
 *   Flip at most one 0 to 1 in an n x n binary grid. Return the largest possible island.
 *     [[1,1],[1,0]]  ->  4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: flip each 0, BFS the island size, unflip: O(n^2 * n^2) = O(n^4).
 * OPTIMAL: label every island ONCE with an id and its size (DSU with sizes, or DFS
 *   labelling). Then for each 0, the new island size = 1 + the sum of sizes of the
 *   DISTINCT islands among its 4 neighbours. A set de-duplicates neighbours that belong to
 *   the same island. O(n^2).
 * Edge case: the grid is all 1s -> no 0 to flip -> answer n^2.
 * =====================================================================================
 */
public class P431_MakingLargeIsland {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every flip
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each 0, set it to 1, DFS its island size, restore it.
    // ?   Also handle the no-zero case. O(n^4)."
    //
    // * DRY RUN (grid = [[1,0], [0,1]])
    //   Every 0 is flipped to 1 in turn, the island containing it is measured, and the
    //   flip is undone.
    //    flip  | resulting island               | size
    //    (0,1) | (0,0), (0,1), (1,1)            |  3
    //    (1,0) | (0,0), (1,0), (1,1)            |  3
    //   -> 3.
    //   ([[1,1],[1,0]] has one zero; flipping it gives the full 2x2 -> 4. [[1,1],[1,1]]
    //   has no zero at all, which is what the hasZero flag catches: with nothing to
    //   flip, the answer is the whole grid, n*n = 4. Without that flag the method would
    //   return 0 for an all-land grid.)
    //   The waste is measuring the same islands repeatedly: each flip re-walks both
    //   neighbouring islands in full. The efficient version labels every island once
    //   with its size, then for each 0 simply sums the sizes of the DISTINCT labels
    //   around it and adds 1 — the distinctness matters, since two neighbours may belong
    //   to the same island and must not be counted twice.
    //
    // =================================================================================
    static int largestBrute(int[][] grid) {
        int n = grid.length, best = 0;
        boolean hasZero = false;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (grid[i][j] == 0) {
                    hasZero = true;
                    grid[i][j] = 1;
                    best = Math.max(best, size(grid, i, j, new boolean[n][n]));
                    grid[i][j] = 0;
                }
        return hasZero ? best : n * n;
    }

    private static int size(int[][] g, int r, int c, boolean[][] vis) {
        if (r < 0 || c < 0 || r >= g.length || c >= g.length || vis[r][c] || g[r][c] == 0) return 0;
        vis[r][c] = true;
        int s = 1;
        for (int d = 0; d < 4; d++) s += size(g, r + DR[d], c + DC[d], vis);
        return s;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: DSU with sizes, then evaluate each 0
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Step 1: union every land cell with its land neighbours, using DSU by size.
    // ?    Step 2: for each 0 cell, collect the ROOTS of its land neighbours in a set (so the
    // ?    same island isn't counted twice), and the candidate is 1 + sum of size[root]. Track
    // ?    the max. Also take the max over existing islands in case there are no zeros.
    // ?    O(n^2 α)."
    //
    // * DRY RUN ([[1,1],[1,0]]): the three 1s form one island of size 3 ; the 0 at (1,1) has
    //   neighbours (0,1) and (1,0), the same root -> 1 + 3 = 4
    //
    // * COMPLEXITY: Time O(n^2), Space O(n^2).
    // =================================================================================
    static int largest(int[][] grid) {
        int n = grid.length;
        int[] p = new int[n * n], sz = new int[n * n];
        for (int i = 0; i < n * n; i++) { p[i] = i; sz[i] = 1; }
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                if (grid[r][c] == 0) continue;
                for (int d = 0; d < 4; d++) {
                    int nr = r + DR[d], nc = c + DC[d];
                    if (nr >= 0 && nc >= 0 && nr < n && nc < n && grid[nr][nc] == 1) union(p, sz, r * n + c, nr * n + nc);
                }
            }
        int best = 0;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                if (grid[r][c] == 1) continue;
                Set<Integer> roots = new HashSet<>();
                for (int d = 0; d < 4; d++) {
                    int nr = r + DR[d], nc = c + DC[d];
                    if (nr >= 0 && nc >= 0 && nr < n && nc < n && grid[nr][nc] == 1) roots.add(find(p, nr * n + nc));
                }
                int total = 1;                       // the flipped cell
                for (int root : roots) total += sz[root];
                best = Math.max(best, total);
            }
        for (int i = 0; i < n * n; i++)              // grid with no zeros
            if (grid[i / n][i % n] == 1) best = Math.max(best, sz[find(p, i)]);
        return best;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    private static void union(int[] p, int[] sz, int a, int b) {
        a = find(p, a);
        b = find(p, b);
        if (a == b) return;
        if (sz[a] < sz[b]) { int t = a; a = b; b = t; }
        p[b] = a;
        sz[a] += sz[b];
    }

    public static void main(String[] args) {
        int[][] g = {{1, 1}, {1, 0}};
        int[][] g2 = {{1, 0}, {0, 1}};
        int[][] g3 = {{1, 1}, {1, 1}};
        System.out.println(largestBrute(g) + " " + largest(g));     // 4 4
        System.out.println(largestBrute(g2) + " " + largest(g2));   // 3 3
        System.out.println(largestBrute(g3) + " " + largest(g3));   // 4 4
    }
}
