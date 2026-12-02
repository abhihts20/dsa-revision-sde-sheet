package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #406 Course Schedule I
 * https://takeuforward.org/practice/dsa/course-schedule-i
 * =====================================================================================
 *
 * PROBLEM
 *   N courses; pair [a, b] means b must be taken before a. Can all courses be finished?
 *     N = 2, [[1,0],[0,1]]  ->  false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Model courses as vertices with an edge b -> a (prerequisite before course). All courses
 *  can be finished iff the graph is a DAG, i.e. it has no cycle. I'll use Kahn's algorithm:
 *  if every course gets popped, the answer is yes. DFS cycle detection works equally well.
 *  O(V + E)."
 * =====================================================================================
 */
public class P406_CourseScheduleI {

    // =================================================================================
    // * APPROACH 1 — Kahn's algorithm (BFS topological sort)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Build edges b -> a and in-degrees. Start with courses that have no prerequisites.
    // ?    Taking a course decrements the in-degree of courses depending on it; when one hits
    // ?    zero it becomes takeable. If I end up taking all N, return true."
    //
    // * DRY RUN ([[1,0],[0,1]]): indeg [1,1] -> no zero-in-degree start -> taken 0 < 2 -> false
    // * COMPLEXITY: Time O(N + P), Space O(N + P).
    // =================================================================================
    static boolean canFinish(int N, int[][] prereq) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < N; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[N];
        for (int[] p : prereq) { adj.get(p[1]).add(p[0]); indeg[p[0]]++; }
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < N; i++) if (indeg[i] == 0) q.add(i);
        int taken = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            taken++;
            for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v);
        }
        return taken == N;
    }

    // =================================================================================
    // * APPROACH 2 — DFS cycle detection
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Same graph; a DFS with an on-path state finds a back edge
    // ?   iff there's a cyclic dependency. Return !hasCycle. O(N + P)."
    // =================================================================================
    static boolean canFinishDfs(int N, int[][] prereq) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < N; i++) adj.add(new ArrayList<>());
        for (int[] p : prereq) adj.get(p[1]).add(p[0]);
        int[] state = new int[N];
        for (int i = 0; i < N; i++) if (state[i] == 0 && cyc(i, adj, state)) return false;
        return true;
    }

    private static boolean cyc(int u, List<List<Integer>> adj, int[] state) {
        state[u] = 1;
        for (int v : adj.get(u)) {
            if (state[v] == 1) return true;
            if (state[v] == 0 && cyc(v, adj, state)) return true;
        }
        state[u] = 2;
        return false;
    }

    public static void main(String[] args) {
        System.out.println(canFinish(2, new int[][]{{1, 0}, {0, 1}}) + " " + canFinishDfs(2, new int[][]{{1, 0}, {0, 1}}));   // false false
        System.out.println(canFinish(2, new int[][]{{1, 0}}) + " " + canFinishDfs(2, new int[][]{{1, 0}}));                   // true true
    }
}
