package patterns.t11_binarytrees;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * Q02 Sum Root to Leaf Numbers              PATTERN: top-down DFS (carry the number so far)
 * (LeetCode 129)
 * =====================================================================================
 *
 * PROBLEM
 *   Each root-to-leaf path of digits forms a number; return the sum of all of them.
 *     [4,9,0,5,1]  ->  495 + 491 + 40 = 1026
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The value at a leaf depends on the whole PATH (ancestors), so it's top-down: carry
 * cur = cur * 10 + digit. Add it at the leaves.
 *
 * | Approach                                  | Time       | Space |
 * |-------------------------------------------|------------|-------|
 * | Brute: collect path strings, parse them   | O(n * h)   | O(n h)|
 * | Optimal: DFS carrying the number          | O(n)       | O(h)  |
 * | BFS carrying (node, number)               | O(n)       | O(w)  |
 * =====================================================================================
 */
public class Q02_SumRootToLeafNumbers {

    // =================================================================================
    // * APPROACH 1 — BRUTE: build the path strings
    // =================================================================================
    static int brute(TreeNode root) {
        List<List<Integer>> paths = new ArrayList<>();
        PatternGuide.paths(root, new ArrayList<>(), paths);
        int sum = 0;
        for (List<Integer> p : paths) {
            StringBuilder sb = new StringBuilder();
            for (int d : p) sb.append(d);
            sum += Integer.parseInt(sb.toString());
        }
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: DFS with the number so far
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dfs(node, cur): cur = cur * 10 + node.val. At a leaf, return cur; otherwise return
    // ?    dfs(left) + dfs(right). Null children contribute 0. Each node is visited once."
    // * DRY RUN: 4 -> 49 -> 495 (leaf), 491 (leaf) ; 4 -> 40 (leaf) -> 1026
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int optimal(TreeNode root) {
        return dfs(root, 0);
    }

    private static int dfs(TreeNode n, int cur) {
        if (n == null) return 0;
        cur = cur * 10 + n.val;
        if (n.left == null && n.right == null) return cur;   // leaf: the number is complete
        return dfs(n.left, cur) + dfs(n.right, cur);
    }

    // =================================================================================
    // * APPROACH 3 — BFS variant
    // =================================================================================
    static int bfs(TreeNode root) {
        if (root == null) return 0;
        Queue<Object[]> q = new ArrayDeque<>();
        q.add(new Object[]{root, root.val});
        int sum = 0;
        while (!q.isEmpty()) {
            Object[] e = q.poll();
            TreeNode n = (TreeNode) e[0];
            int cur = (Integer) e[1];
            if (n.left == null && n.right == null) sum += cur;
            if (n.left != null) q.add(new Object[]{n.left, cur * 10 + n.left.val});
            if (n.right != null) q.add(new Object[]{n.right, cur * 10 + n.right.val});
        }
        return sum;
    }

    public static void main(String[] args) {
        TreeNode t = TreeNode.of(4, 9, 0, 5, 1);
        System.out.println(brute(t) + " " + optimal(t) + " " + bfs(t));   // 1026 x3
    }
}
