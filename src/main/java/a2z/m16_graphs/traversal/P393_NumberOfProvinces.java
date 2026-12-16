package a2z.m16_graphs.traversal;

/**
 * =====================================================================================
 * #393 Number of provinces
 * https://takeuforward.org/practice/dsa/number-of-provinces
 * =====================================================================================
 *
 * PROBLEM
 *   Adjacency MATRIX of cities; count provinces (connected groups).
 *     [[1,1,0],[1,1,0],[0,0,1]]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Exactly 'connected components', with the graph given as a matrix. DFS from each
 *  unvisited city scanning its matrix row: O(V^2) (the matrix has V^2 entries). DSU over
 *  all pairs (i, j) with adj[i][j] = 1 also works."
 * =====================================================================================
 */
public class P393_NumberOfProvinces {

    // =================================================================================
    // * APPROACH 1 — DFS on the matrix
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each city not yet visited, I start a new province and DFS: from city u, I look
    // ?    at row u of the matrix and recurse into every connected, unvisited city v. The
    // ?    number of DFS starts is the number of provinces. Reading the matrix is O(V^2)."
    //
    // * DRY RUN: start 0 -> visits 0, 1 (row 0 has 1 at col 1) -> province 1 ; start 2 -> province 2
    // * COMPLEXITY: Time O(V^2), Space O(V).
    // =================================================================================
    static int provincesDfs(int[][] adj) {
        int n = adj.length, count = 0;
        boolean[] vis = new boolean[n];
        for (int i = 0; i < n; i++) {
            if (!vis[i]) {
                count++;
                dfs(adj, i, vis);
            }
        }
        return count;
    }

    private static void dfs(int[][] adj, int u, boolean[] vis) {
        vis[u] = true;
        for (int v = 0; v < adj.length; v++) {
            if (adj[u][v] == 1 && !vis[v]) dfs(adj, v, vis);
        }
    }

    // =================================================================================
    // * APPROACH 2 — Disjoint Set Union over the upper triangle
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Start with n provinces; for each pair i < j that is connected, union them and
    // ?    decrement the count when they were in different sets. O(V^2 α(V))."
    //
    // * DRY RUN (adj = [[1,1,0], [1,1,0], [0,0,1]], an adjacency MATRIX)
    //   count starts at n = 3 and drops once per successful union.
    //   Only the upper triangle is scanned (j starts at i + 1), because the matrix is
    //   symmetric and the diagonal is the self-edge every city has.
    //    (i, j) | adj[i][j] | roots   | action            | count
    //    (0, 1) |     1     | 0 and 1 | p[0] = 1          |   2
    //    (0, 2) |     0     | —       | no edge           |   2
    //    (1, 2) |     0     | —       | no edge           |   2
    //   -> 2 provinces: {0,1} and {2}.
    //   Skipping the lower triangle halves the work and is purely an optimisation —
    //   unioning (1,0) after (0,1) would find equal roots and be skipped anyway. The
    //   diagonal must be skipped though: adj[i][i] == 1 for every city, and a self-union
    //   finds the same root twice, so it would be harmless here but is noise.
    //
    // * COMPLEXITY: Time O(V^2 α(V)), Space O(V).
    // =================================================================================
    static int provincesDsu(int[][] adj) {
        int n = adj.length, count = n;
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (adj[i][j] == 1) {
                    int a = find(p, i), b = find(p, j);
                    if (a != b) { p[a] = b; count--; }
                }
            }
        }
        return count;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    public static void main(String[] args) {
        int[][] adj = {{1, 1, 0}, {1, 1, 0}, {0, 0, 1}};
        System.out.println(provincesDfs(adj) + " " + provincesDsu(adj));   // 2 2
    }
}
