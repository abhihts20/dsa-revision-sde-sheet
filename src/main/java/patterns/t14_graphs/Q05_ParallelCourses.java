package patterns.t14_graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * Q05 Parallel Courses (minimum semesters)  PATTERN: topological sort by levels / DAG longest path
 * (LeetCode 1136)
 * =====================================================================================
 *
 * PROBLEM
 *   n courses, relations [prev, next]. Any number of courses per semester if all their
 *   prerequisites are done. Minimum semesters, or -1 on a cycle.
 *     n = 3, [[1,3],[2,3]]  ->  2
 *     n = 3, [[1,2],[2,3],[3,1]] -> -1
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Prerequisites mean a DAG and topological order. "Unlimited per semester" means every
 * course with in-degree 0 can be taken NOW, so Kahn's BFS processed LEVEL BY LEVEL; the
 * number of levels is the answer. Equivalently, it's the longest path (in nodes) in the
 * DAG. A cycle means not all courses get processed.
 *
 * | Approach                                        | Time        | Space |
 * |-------------------------------------------------|-------------|-------|
 * | Brute: simulate semesters, rescanning all courses | O(n * (n + E)) | O(n) |
 * | Optimal: Kahn level-order                        | O(n + E)    | O(n + E) |
 * | Optimal: DFS longest path with memo + cycle check | O(n + E)   | O(n + E) |
 * =====================================================================================
 */
public class Q05_ParallelCourses {

    // =================================================================================
    // * APPROACH 1 — BRUTE: each semester, take every course whose prerequisites are all done
    // =================================================================================
    static int brute(int n, int[][] rel) {
        boolean[] done = new boolean[n + 1];
        int taken = 0, sem = 0;
        while (taken < n) {
            List<Integer> now = new ArrayList<>();
            for (int c = 1; c <= n; c++) {
                if (done[c]) continue;
                boolean ok = true;
                for (int[] r : rel) if (r[1] == c && !done[r[0]]) { ok = false; break; }
                if (ok) now.add(c);
            }
            if (now.isEmpty()) return -1;             // stuck: a cycle
            for (int c : now) done[c] = true;
            taken += now.size();
            sem++;
        }
        return sem;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Kahn's algorithm, counting levels
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Compute in-degrees and enqueue all zero in-degree courses: that's semester 1. Process
    // ?    the queue one LEVEL at a time (size snapshot); each level is one semester, and
    // ?    finishing a course decrements its dependants' in-degrees, enqueuing those that hit
    // ?    zero for the next level. If the processed count < n, there's a cycle: -1.
    // ?    O(n + E)."
    //
    // * DRY RUN (n=3, [[1,3],[2,3]]): level 1 = {1, 2} ; then 3's in-degree hits 0 -> level 2 = {3} -> 2
    // * COMPLEXITY: Time O(n + E), Space O(n + E).
    // =================================================================================
    static int kahn(int n, int[][] rel) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[n + 1];
        for (int[] r : rel) { adj.get(r[0]).add(r[1]); indeg[r[1]]++; }
        Queue<Integer> q = new ArrayDeque<>();
        for (int c = 1; c <= n; c++) if (indeg[c] == 0) q.add(c);
        int sem = 0, taken = 0;
        while (!q.isEmpty()) {
            sem++;                                    // one semester = one BFS level
            for (int sz = q.size(); sz > 0; sz--) {
                int u = q.poll();
                taken++;
                for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v);
            }
        }
        return taken == n ? sem : -1;
    }

    // =================================================================================
    // * APPROACH 3 — DFS longest path (memo) with 3-colour cycle detection
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "depth(u) = 1 + max depth(v) over the courses depending
    // ?   on u. Memoise; a back edge (state 'visiting') means a cycle. The answer is the max
    // ?   over all u."
    // =================================================================================
    static int dfs(int n, int[][] rel) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] r : rel) adj.get(r[0]).add(r[1]);
        int[] memo = new int[n + 1], state = new int[n + 1];
        int best = 0;
        for (int c = 1; c <= n; c++) {
            int d = depth(c, adj, memo, state);
            if (d < 0) return -1;
            best = Math.max(best, d);
        }
        return best;
    }

    private static int depth(int u, List<List<Integer>> adj, int[] memo, int[] state) {
        if (state[u] == 2) return memo[u];
        if (state[u] == 1) return -1;                 // back edge -> cycle
        state[u] = 1;
        int best = 1;
        for (int v : adj.get(u)) {
            int d = depth(v, adj, memo, state);
            if (d < 0) return -1;
            best = Math.max(best, 1 + d);
        }
        state[u] = 2;
        return memo[u] = best;
    }

    public static void main(String[] args) {
        int[][] a = {{1, 3}, {2, 3}}, b = {{1, 2}, {2, 3}, {3, 1}}, c = {{1, 2}, {2, 3}, {1, 4}};
        System.out.println(brute(3, a) + " " + kahn(3, a) + " " + dfs(3, a));   // 2 2 2
        System.out.println(brute(3, b) + " " + kahn(3, b) + " " + dfs(3, b));   // -1 x3
        System.out.println(brute(4, c) + " " + kahn(4, c) + " " + dfs(4, c));   // 3 3 3
    }
}
