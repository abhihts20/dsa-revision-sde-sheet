package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #407 Course Schedule II
 * https://takeuforward.org/practice/dsa/course-schedule-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Return a valid order to take all N courses ([a, b] = b before a), or [] if impossible.
 *     N = 4, [[1,0],[2,0],[3,1],[3,2]]  ->  [0, 1, 2, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is Course Schedule I, but I return the topological order itself. Kahn's algorithm
 *  gives the order directly; if it has fewer than N courses, there's a cycle, so I return
 *  an empty array. DFS post-order reversed also works. O(N + P)."
 * =====================================================================================
 */
public class P407_CourseScheduleII {

    // =================================================================================
    // * APPROACH 1 — Kahn's algorithm
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Edges b -> a, compute in-degrees, enqueue the zero ones, and append to the order as
    // ?    I pop. Return the order if its size is N, else []."
    //
    // * DRY RUN: indeg [0,1,1,2] -> 0 -> (1,2 freed) -> 1 -> 2 -> (3 freed) -> 3 => [0,1,2,3]
    // * COMPLEXITY: Time O(N + P), Space O(N + P).
    // =================================================================================
    static int[] findOrder(int N, int[][] prereq) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < N; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[N];
        for (int[] p : prereq) { adj.get(p[1]).add(p[0]); indeg[p[0]]++; }
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < N; i++) if (indeg[i] == 0) q.add(i);
        int[] order = new int[N];
        int idx = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            order[idx++] = u;
            for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v);
        }
        return idx == N ? order : new int[0];
    }

    // =================================================================================
    // * APPROACH 2 — DFS post-order (reversed), with cycle check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "DFS with 3 states; on finishing a course push it. If a
    // ?   back edge is found, return []. Reverse the finish order. O(N + P)."
    //
    // * DRY RUN (N = 4, prereq = [[1,0], [2,0], [3,1], [3,2]], so adj = {0:[1,2],
    //            1:[3], 2:[3], 3:[]})
    //   A vertex is appended to `post` only once ALL of its descendants are finished, so
    //   the post-order lists dependents before their prerequisites. Reversing it fixes
    //   that.
    //    vertex | finishes when            | post so far
    //      3    | nothing to explore       | [3]
    //      1    | after 3                  | [3, 1]
    //      2    | after 3 (already done)   | [3, 1, 2]
    //      0    | after 1 and 2            | [3, 1, 2, 0]
    //   reversed -> [0, 2, 1, 3].
    //   That is a different valid order from Kahn's [0, 1, 2, 3] — both satisfy every
    //   prerequisite, and the problem accepts any.
    //   The cycle check rides along in the same traversal: the three-state array returns
    //   false the moment a vertex already on the current path is reached, and the caller
    //   turns that into an empty array.
    //
    // =================================================================================
    static int[] findOrderDfs(int N, int[][] prereq) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < N; i++) adj.add(new ArrayList<>());
        for (int[] p : prereq) adj.get(p[1]).add(p[0]);
        int[] state = new int[N];
        List<Integer> post = new ArrayList<>();
        for (int i = 0; i < N; i++) if (state[i] == 0 && !dfs(i, adj, state, post)) return new int[0];
        int[] res = new int[N];
        for (int i = 0; i < N; i++) res[i] = post.get(N - 1 - i);
        return res;
    }

    private static boolean dfs(int u, List<List<Integer>> adj, int[] state, List<Integer> post) {
        state[u] = 1;
        for (int v : adj.get(u)) {
            if (state[v] == 1) return false;
            if (state[v] == 0 && !dfs(v, adj, state, post)) return false;
        }
        state[u] = 2;
        post.add(u);
        return true;
    }

    public static void main(String[] args) {
        int[][] p = {{1, 0}, {2, 0}, {3, 1}, {3, 2}};
        System.out.println(Arrays.toString(findOrder(4, p)) + " " + Arrays.toString(findOrderDfs(4, p)));   // [0,1,2,3] [0,2,1,3]
        System.out.println(Arrays.toString(findOrder(2, new int[][]{{0, 1}, {1, 0}})));                        // []
    }
}
