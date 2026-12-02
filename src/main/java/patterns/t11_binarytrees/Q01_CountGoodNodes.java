package patterns.t11_binarytrees;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q01 Count Good Nodes in Binary Tree       PATTERN: top-down DFS (carry the max so far)
 * (LeetCode 1448)
 * =====================================================================================
 *
 * PROBLEM
 *   A node is good if no node on the path from the root to it has a greater value.
 *     [3,1,4,3,null,1,5]  ->  4   (3, 3, 4, 5)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A node's status depends on its ANCESTORS, so information flows DOWN: pass the maximum
 * seen so far as a parameter.
 *
 * | Approach                                     | Time   | Space |
 * |----------------------------------------------|--------|-------|
 * | Brute: for each node, re-walk its path       | O(n h) | O(h)  |
 * | Optimal: DFS carrying maxSoFar (recursive)   | O(n)   | O(h)  |
 * | Optimal: iterative stack of (node, max)      | O(n)   | O(h)  |
 * =====================================================================================
 */
public class Q01_CountGoodNodes {

    // =================================================================================
    // * APPROACH 1 — BRUTE: keep the explicit path and scan it at every node
    // =================================================================================
    static int brute(TreeNode root) {
        return bruteDfs(root, new java.util.ArrayList<>());
    }

    private static int bruteDfs(TreeNode n, java.util.List<Integer> path) {
        if (n == null) return 0;
        boolean good = true;
        for (int v : path) if (v > n.val) { good = false; break; }   // O(h) per node
        path.add(n.val);
        int c = (good ? 1 : 0) + bruteDfs(n.left, path) + bruteDfs(n.right, path);
        path.remove(path.size() - 1);
        return c;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: carry the max
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Only the MAXIMUM on the path matters, not the whole path. dfs(node, maxSoFar):
    // ?    the node is good if node.val >= maxSoFar; recurse to the children with
    // ?    max(maxSoFar, node.val). O(n) time, O(h) stack."
    //
    // * DRY RUN: 3 (max -inf) good ; 1 (max 3) no ; 3 (max 3) good ; 4 good ; 1 (max 4) no ;
    //   5 good -> 4
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int optimal(TreeNode root) {
        return dfs(root, Integer.MIN_VALUE);
    }

    private static int dfs(TreeNode n, int maxSoFar) {
        if (n == null) return 0;
        int good = n.val >= maxSoFar ? 1 : 0;
        int m = Math.max(maxSoFar, n.val);
        return good + dfs(n.left, m) + dfs(n.right, m);
    }

    // =================================================================================
    // * APPROACH 3 — Iterative (no recursion-depth risk on skewed trees)
    // =================================================================================
    static int iterative(TreeNode root) {
        if (root == null) return 0;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, Integer.MIN_VALUE});
        int count = 0;
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0];
            int mx = (Integer) top[1];
            if (n.val >= mx) count++;
            int m = Math.max(mx, n.val);
            if (n.left != null) st.push(new Object[]{n.left, m});
            if (n.right != null) st.push(new Object[]{n.right, m});
        }
        return count;
    }

    public static void main(String[] args) {
        TreeNode t = TreeNode.of(3, 1, 4, 3, null, 1, 5);
        System.out.println(brute(t) + " " + optimal(t) + " " + iterative(t));   // 4 4 4
    }
}
