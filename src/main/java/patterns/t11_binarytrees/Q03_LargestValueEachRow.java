package patterns.t11_binarytrees;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * Q03 Find Largest Value in Each Tree Row   PATTERN: BFS level order (or DFS with depth)
 * (LeetCode 515)
 * =====================================================================================
 *
 * PROBLEM
 *     [1,3,2,5,3,null,9]  ->  [1, 3, 9]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Per row / per level" means BFS with a size snapshot. Alternative: DFS passing the depth,
 * writing into result[depth] (a list grows when a new depth is first seen).
 *
 * | Approach                                  | Time | Space |
 * |-------------------------------------------|------|-------|
 * | Collect all levels, then max each         | O(n) | O(n)  |
 * | BFS with running max per level            | O(n) | O(w)  |
 * | DFS with a depth index                    | O(n) | O(h)  |
 * =====================================================================================
 */
public class Q03_LargestValueEachRow {

    // =================================================================================
    // * APPROACH 1 — Collect all levels, then take each max
    // =================================================================================
    static List<Integer> collect(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        for (List<Integer> level : PatternGuide.levels(root)) res.add(level.stream().max(Integer::compare).get());
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BFS with a running max
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Standard BFS: snapshot the size, track the max of that
    // ?   many polls, append it. O(n) time, O(max width) space."
    // =================================================================================
    static List<Integer> bfs(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            int mx = Integer.MIN_VALUE;
            for (int sz = q.size(); sz > 0; sz--) {
                TreeNode n = q.poll();
                mx = Math.max(mx, n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            res.add(mx);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — DFS with depth
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dfs(node, depth): if depth == res.size(), this is the
    // ?   first node seen at that depth, so append it; else res[depth] = max. O(n) time,
    // ?   O(h) space, which beats BFS on wide trees."
    // =================================================================================
    static List<Integer> dfs(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, 0, res);
        return res;
    }

    private static void dfs(TreeNode n, int d, List<Integer> res) {
        if (n == null) return;
        if (d == res.size()) res.add(n.val);
        else res.set(d, Math.max(res.get(d), n.val));
        dfs(n.left, d + 1, res);
        dfs(n.right, d + 1, res);
    }

    public static void main(String[] args) {
        TreeNode t = TreeNode.of(1, 3, 2, 5, 3, null, 9);
        System.out.println(collect(t) + " " + bfs(t) + " " + dfs(t));   // [1, 3, 9] x3
    }
}
