package patterns.t11_binarytrees;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * PATTERN GUIDE — BINARY TREES
 * =====================================================================================
 *
 * Nearly every tree question is one of two DFS shapes, or BFS:
 *
 * | # | Pattern                          | Information flow            | Signal                       |
 * |---|----------------------------------|-----------------------------|------------------------------|
 * | 1 | BOTTOM-UP DFS (post-order)       | children RETURN info to the | height, diameter, balanced,  |
 * |   |                                  | parent                      | max path sum, LCA, subtree   |
 * |   |                                  |                             | sums                         |
 * | 2 | TOP-DOWN DFS (pre-order)         | parent PASSES state down    | root-to-leaf paths, depth,   |
 * |   | (carry parameters)               |                             | "good nodes", path numbers   |
 * | 3 | BFS level order                  | queue, process level by     | level averages/max, views,   |
 * |   |                                  | level (size snapshot)       | zigzag, min depth, width     |
 * | 4 | Path prefix-sum on a tree        | top-down prefix map +       | count downward paths with    |
 * |   |                                  | backtracking                | sum K                        |
 * | 5 | Tree DP (return a tuple)         | return (take, skip) or      | house robber III, cameras,   |
 * |   |                                  | (state0, state1, ...)       | max independent set          |
 *
 * DECIDING BETWEEN 1 AND 2: "does a node's answer depend on its SUBTREES?" -> bottom-up.
 * "Does it depend on its ANCESTORS / the path from the root?" -> top-down.
 * A "global answer updated at every node" (diameter, max path sum) is bottom-up where
 * each node returns the best DOWNWARD chain but updates the global with a THROUGH-path
 * (left + right).
 *
 * WHERE THESE APPEAR IN THE SHEET: #321-#351 (traversals, depth, diameter, max path sum,
 *   views, LCA, width, burn tree, construction, Morris).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Count Good Nodes                  -> top-down (carry max so far)
 *   Q02 Sum Root to Leaf Numbers          -> top-down (carry number so far)
 *   Q03 Find Largest Value in Each Row    -> BFS level order
 *   Q04 Path Sum III                      -> prefix sums on root paths
 *   Q05 House Robber III                  -> tree DP returning (rob, skip)
 *   Q06 Binary Tree Cameras               -> tree DP with 3 states (greedy post-order)
 * =====================================================================================
 */
public class PatternGuide {

    // * PATTERN 1 — bottom-up: height, and the diameter as a global through-path
    private static int diameter;

    static int height(TreeNode n) {
        if (n == null) return 0;
        int l = height(n.left), r = height(n.right);
        diameter = Math.max(diameter, l + r);         // path THROUGH n (edges)
        return 1 + Math.max(l, r);                    // best DOWNWARD chain for the parent
    }

    // * PATTERN 2 — top-down: collect root-to-leaf paths
    static void paths(TreeNode n, List<Integer> path, List<List<Integer>> out) {
        if (n == null) return;
        path.add(n.val);
        if (n.left == null && n.right == null) out.add(new ArrayList<>(path));
        paths(n.left, path, out);
        paths(n.right, path, out);
        path.remove(path.size() - 1);                 // backtrack
    }

    // * PATTERN 3 — BFS: snapshot the queue size to process exactly one level
    static List<List<Integer>> levels(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            for (int sz = q.size(); sz > 0; sz--) {
                TreeNode n = q.poll();
                level.add(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            res.add(level);
        }
        return res;
    }

    public static void main(String[] args) {
        TreeNode t = TreeNode.of(1, 2, 3, 4, 5);
        diameter = 0;
        System.out.println(height(t) + " " + diameter);   // 3 3
        List<List<Integer>> out = new ArrayList<>();
        paths(t, new ArrayList<>(), out);
        System.out.println(out);                          // [[1, 2, 4], [1, 2, 5], [1, 3]]
        System.out.println(levels(t));                    // [[1], [2, 3], [4, 5]]
        System.out.println(TreeNode.str(t));              // [1, 2, 3, 4, 5]
    }
}
