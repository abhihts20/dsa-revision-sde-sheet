package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #397 Rotten Oranges
 * https://takeuforward.org/practice/dsa/rotten-oranges
 * =====================================================================================
 *
 * PROBLEM
 *   0 empty, 1 fresh, 2 rotten. Each minute, fresh oranges 4-adjacent to rotten ones rot.
 *   Return the minutes until no fresh orange remains, or -1 if that's impossible.
 *     [[2,1,1],[1,1,0],[0,1,1]]  ->  4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * CLARIFY: No fresh oranges at all -> 0 minutes. Several rotten oranges spread
 *   simultaneously.
 *
 * BRUTE: simulate minute by minute: each minute scan the whole grid, rot fresh neighbours
 *   of rotten cells (using a snapshot), and stop when nothing changes. O((n*m)^2) worst
 *   case (a long snake of oranges rots one cell per minute).
 * OPTIMAL: MULTI-SOURCE BFS. All initially rotten oranges are level 0; BFS levels are
 *   exactly minutes. O(n*m).
 *
 * KEY INSIGHT: "Simultaneous spreading from several sources = BFS that starts with all
 * sources in the queue. The time when a cell rots = its BFS distance to the nearest
 * source."
 *
 * | Approach              | Time        | Space  |
 * |-----------------------|-------------|--------|
 * | Minute simulation     | O((n*m)^2)  | O(n*m) |
 * | Multi-source BFS      | O(n*m)      | O(n*m) |
 * =====================================================================================
 */
public class P397_RottenOranges {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — BRUTE: simulate each minute with a full-grid scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each minute I copy the grid, and for every rotten cell rot its fresh neighbours in
    // ?    the copy. If nothing changed, I stop. Then if a fresh orange remains, return -1.
    // ?    Up to n*m minutes times n*m per scan."
    // ! BOTTLENECK -> NEXT STEP: rescanning cells that rotted long ago. Process only the
    // !   frontier, which is a BFS queue.
    //
    // * DRY RUN (grid = [[2,1,1], [1,1,0], [0,1,1]])
    //   Each minute rescans the WHOLE grid for rotten oranges and spreads from every one
    //   of them into a fresh copy. The copy matters: without it an orange rotted this
    //   minute would immediately rot its own neighbour in the same pass.
    //    minute | rots           | grid after
    //      1    | (0,1), (1,0)   | [[2,2,1],[2,1,0],[0,1,1]]
    //      2    | (0,2), (1,1)   | [[2,2,2],[2,2,0],[0,1,1]]
    //      3    | (2,1)          | [[2,2,2],[2,2,0],[0,2,1]]
    //      4    | (2,2)          | [[2,2,2],[2,2,0],[0,2,2]]
    //      5    | nothing changed -> loop breaks
    //   No fresh oranges remain, so -> 4.
    //   The cost is that minute 4 rescans all 9 cells to find the single frontier cell
    //   (2,1), and every cell rotted in minutes 1-3 is examined again each time. BFS
    //   keeps only the frontier in a queue, so each cell is touched once overall.
    //   ([[2,1,1],[0,1,1],[1,0,1]] returns -1: the loop stops changing while the 1 at
    //   (2,0) is still fresh and unreachable.)
    //
    // =================================================================================
    static int orangesBrute(int[][] grid) {
        int n = grid.length, m = grid[0].length, minutes = 0;
        int[][] g = new int[n][];
        for (int i = 0; i < n; i++) g[i] = grid[i].clone();
        while (true) {
            int[][] next = new int[n][];
            for (int i = 0; i < n; i++) next[i] = g[i].clone();
            boolean changed = false;
            for (int i = 0; i < n; i++)
                for (int j = 0; j < m; j++)
                    if (g[i][j] == 2)
                        for (int d = 0; d < 4; d++) {
                            int r = i + DR[d], c = j + DC[d];
                            if (r >= 0 && c >= 0 && r < n && c < m && g[r][c] == 1 && next[r][c] == 1) {
                                next[r][c] = 2;
                                changed = true;
                            }
                        }
            if (!changed) break;
            g = next;
            minutes++;
        }
        for (int[] row : g) for (int v : row) if (v == 1) return -1;
        return minutes;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: multi-source BFS, level = minute
    // =================================================================================
    // ? INTUITION
    // ?   Think of all rotten oranges as one "super source". Rot spreads one ring per minute,
    // ?   which is exactly what BFS layers are.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I enqueue every rotten orange with time 0 and count the fresh ones. Then I BFS:
    // ?    for each popped cell with time t, every fresh 4-neighbour becomes rotten. I mark it
    // ?    2 immediately so it's not enqueued twice, decrement the fresh count, and enqueue it
    // ?    with time t + 1. The answer is the largest time seen. If fresh is still positive
    // ?    at the end, some orange was unreachable, so -1. Each cell is processed once:
    // ?    O(n*m)."
    //
    // * ALGORITHM
    //   1. Queue <- all (r, c, 0) with value 2 ; fresh <- count of 1s.
    //   2. While the queue is non-empty: pop (r, c, t); ans = max(ans, t); for fresh
    //      neighbours: rot them, fresh--, push (nr, nc, t + 1).
    //   3. Return fresh == 0 ? ans : -1.
    //
    // * DRY RUN ([[2,1,1],[1,1,0],[0,1,1]])
    //   t=0: (0,0)            -> rots (0,1), (1,0)
    //   t=1: (0,1), (1,0)     -> rots (0,2), (1,1)
    //   t=2: (0,2), (1,1)     -> rots (2,1)
    //   t=3: (2,1)            -> rots (2,2)
    //   t=4: (2,2)            -> nothing; fresh = 0 -> answer 4
    //
    // WHY IT WORKS: BFS from multiple sources yields, for every cell, its shortest distance
    //   to the NEAREST source, which is exactly the minute it rots.
    // ! EDGE CASES: no fresh -> 0 ; fresh but no rotten -> -1 ; an isolated fresh -> -1.
    // * COMPLEXITY: Time O(n*m), Space O(n*m).
    // =================================================================================
    static int oranges(int[][] grid) {
        int n = grid.length, m = grid[0].length, fresh = 0, ans = 0;
        int[][] g = new int[n][];
        for (int i = 0; i < n; i++) g[i] = grid[i].clone();
        Queue<int[]> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (g[i][j] == 2) q.add(new int[]{i, j, 0});   // all sources at time 0
                else if (g[i][j] == 1) fresh++;
            }
        }
        while (!q.isEmpty()) {
            int[] c = q.poll();
            ans = Math.max(ans, c[2]);
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && g[r][cc] == 1) {
                    g[r][cc] = 2;                    // rot now (also the visited mark)
                    fresh--;
                    q.add(new int[]{r, cc, c[2] + 1});
                }
            }
        }
        return fresh == 0 ? ans : -1;
    }

    public static void main(String[] args) {
        int[][] g = {{2, 1, 1}, {1, 1, 0}, {0, 1, 1}};
        int[][] bad = {{2, 1, 1}, {0, 1, 1}, {1, 0, 1}};
        System.out.println(orangesBrute(g) + " " + oranges(g));       // 4 4
        System.out.println(orangesBrute(bad) + " " + oranges(bad));   // -1 -1
    }
}
