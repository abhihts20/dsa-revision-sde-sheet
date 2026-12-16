package a2z.m16_graphs.hard2;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #430 Number of islands II (online)
 * https://takeuforward.org/practice/dsa/number-of-islands-ii
 * =====================================================================================
 *
 * PROBLEM
 *   n x m grid, all water. Each operation turns one cell into land; after each, report the
 *   number of islands (4-directional).
 *     n = 3, m = 3, ops [[0,0],[0,1],[2,2],[1,1]]  ->  [1, 1, 2, 2]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: after each operation recount islands with BFS: O(k * n * m).
 * OPTIMAL: DSU over cells (id = r * m + c). When a cell becomes land: count++, then for
 *   each land neighbour in a DIFFERENT set: union and count--. O(k α(nm)).
 * Edge case: the same cell added twice. Skip it and report the same count.
 *
 * KEY INSIGHT: "Edges are only ever ADDED, which is exactly what DSU is built for
 * (dynamic connectivity without deletions)."
 * =====================================================================================
 */
public class P430_NumberOfIslandsII {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — BRUTE: recount after every operation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Mark the cell, then flood-fill count all islands. O(k*n*m)."
    //
    // * DRY RUN (3x3 grid, operations (0,0), (0,1), (2,2), (1,1))
    //   After EVERY operation the whole grid is re-flooded from scratch.
    //    after adding | islands found                     | count
    //      (0,0)      | {(0,0)}                           |   1
    //      (0,1)      | {(0,0),(0,1)}                     |   1
    //      (2,2)      | {(0,0),(0,1)}, {(2,2)}            |   2
    //      (1,1)      | {(0,0),(0,1),(1,1)}, {(2,2)}      |   2
    //   -> [1, 1, 2, 2].
    //   The last operation is the interesting one: (1,1) joins the first island
    //   through (0,1) directly above it, since the flood is 4-directional — it does
    //   not reach (0,0) or (2,2) diagonally.
    //   The cost is the recount: k operations each cost O(n*m), so O(k*n*m) overall.
    //   DSU does it incrementally — a new cell starts as its own component and unions
    //   with whichever of its up-to-4 neighbours are already land, so each operation is
    //   near-constant.
    //
    // =================================================================================
    static List<Integer> islandsBrute(int n, int m, int[][] ops) {
        boolean[][] land = new boolean[n][m];
        List<Integer> res = new ArrayList<>();
        for (int[] op : ops) {
            land[op[0]][op[1]] = true;
            boolean[][] vis = new boolean[n][m];
            int cnt = 0;
            for (int i = 0; i < n; i++)
                for (int j = 0; j < m; j++)
                    if (land[i][j] && !vis[i][j]) { cnt++; fill(land, vis, i, j); }
            res.add(cnt);
        }
        return res;
    }

    private static void fill(boolean[][] land, boolean[][] vis, int r, int c) {
        if (r < 0 || c < 0 || r >= land.length || c >= land[0].length || !land[r][c] || vis[r][c]) return;
        vis[r][c] = true;
        for (int d = 0; d < 4; d++) fill(land, vis, r + DR[d], c + DC[d]);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: DSU on cell ids
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each cell is a DSU node r*m + c. Adding a new land cell creates a new island
    // ?    (count++). Then for each of its 4 neighbours that is already land, if their roots
    // ?    differ I union them and do count--, because two islands merged. I append count
    // ?    after each operation. Near O(1) per operation."
    //
    // * DRY RUN
    //   (0,0): count 1 -> [1]
    //   (0,1): count 2, neighbour (0,0) different root -> union -> 1 -> [1,1]
    //   (2,2): count 2 -> [1,1,2]
    //   (1,1): count 3, neighbour (0,1) -> union -> 2 ; (2,1),(1,0),(1,2) water -> [1,1,2,2]
    //
    // * COMPLEXITY: Time O(n*m + k α(nm)), Space O(n*m).
    // =================================================================================
    static List<Integer> islands(int n, int m, int[][] ops) {
        int[] p = new int[n * m];
        for (int i = 0; i < n * m; i++) p[i] = i;
        boolean[][] land = new boolean[n][m];
        List<Integer> res = new ArrayList<>();
        int count = 0;
        for (int[] op : ops) {
            int r = op[0], c = op[1];
            if (land[r][c]) { res.add(count); continue; }   // duplicate operation
            land[r][c] = true;
            count++;
            int id = r * m + c;
            for (int d = 0; d < 4; d++) {
                int nr = r + DR[d], nc = c + DC[d];
                if (nr < 0 || nc < 0 || nr >= n || nc >= m || !land[nr][nc]) continue;
                int a = find(p, id), b = find(p, nr * m + nc);
                if (a != b) { p[a] = b; count--; }  // two islands merged
            }
            res.add(count);
        }
        return res;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    public static void main(String[] args) {
        int[][] ops = {{0, 0}, {0, 1}, {2, 2}, {1, 1}};
        System.out.println(islandsBrute(3, 3, ops) + " " + islands(3, 3, ops));   // [1, 1, 2, 2]
    }
}
