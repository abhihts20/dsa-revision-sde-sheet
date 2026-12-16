package a2z.m13_binarytrees.medium;

/**
 * =====================================================================================
 * #329 Diameter of Binary Tree
 * https://takeuforward.org/practice/dsa/diameter-of-binary-tree
 * =====================================================================================
 *
 * PROBLEM
 *   Number of EDGES on the longest path between any two nodes.
 *     [1, 2, 3, 4, 5]  ->  3   (4 -> 2 -> 1 -> 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Every path has a highest node (its 'turning point'). The longest path
 *    turning at node X has length height(X.left) + height(X.right). The diameter is the
 *    max of that over all X." The path need NOT pass through the root.
 * 2. Progression: "Brute: compute heights at every node, O(n^2). Optimal: compute height
 *    bottom-up and update a global max in the same pass, O(n)."
 * 3. Approaches at a glance:
 *    | Approach                 | Time   | Space |
 *    |--------------------------|--------|-------|
 *    | Heights at every node    | O(n^2) | O(h)  |
 *    | Single height pass + max | O(n)   | O(h)  |
 * =====================================================================================
 */
public class P329_DiameterOfBinaryTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every node as the turning point
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every node I compute leftHeight + rightHeight, the longest path bending at that
    // ?    node, and take the maximum over all nodes. Computing heights repeatedly is O(n) per
    // ?    node: O(n^2)."
    //
    // * DRY RUN (tree [1, 2, 3, 4, 5]: 1 with children 2 and 3, and 2 with 4 and 5)
    //   `through` is the longest path that TURNS at this node: height(left) +
    //   height(right), counted in edges.
    //    node     | h(left) | h(right) | through | best so far
    //    root (1) |    2    |    1     |    3    | 3
    //    2        |    1    |    1     |    2    | 3
    //    4        |    0    |    0     |    0    | 3
    //    5        |    0    |    0     |    0    | 3
    //    3        |    0    |    0     |    0    | 3
    //   -> 3, the path 4 -> 2 -> 1 -> 3 (three edges).
    //   The answer need not pass through the root in general, which is why every node is
    //   tried; here it happens to.
    //   Same inefficiency as the balanced-tree brute force: height() is recomputed at
    //   every node, giving O(n^2). Returning the height from the same recursion that
    //   tracks the best diameter collapses it to O(n) — the standard "compute and
    //   compare on the way up" pattern.
    //
    // * COMPLEXITY: Time O(n^2), Space O(h).
    // =================================================================================
    static int diameterBrute(TreeNode root) {
        if (root == null) return 0;
        int through = height(root.left) + height(root.right);
        return Math.max(through, Math.max(diameterBrute(root.left), diameterBrute(root.right)));
    }

    private static int height(TreeNode n) {
        return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one postorder pass returning height, tracking the max
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compute heights bottom-up. At each node, after getting the left and right
    // ?    heights, I update the best diameter with left + right, the edges of the longest
    // ?    path that turns here, and return 1 + max(left, right) to the parent. One traversal:
    // ?    O(n) time, O(h) space."
    //
    // * DRY RUN ([1, 2, 3, 4, 5])
    //   node 4: (0,0) -> best 0, h=1 ; node 5: h=1
    //   node 2: (1,1) -> best 2, h=2 ; node 3: h=1
    //   node 1: (2,1) -> best 3, h=3        -> diameter 3
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int diameter(TreeNode root) {
        int[] best = new int[1];
        heightAndUpdate(root, best);
        return best[0];
    }

    private static int heightAndUpdate(TreeNode n, int[] best) {
        if (n == null) return 0;
        int lh = heightAndUpdate(n.left, best);
        int rh = heightAndUpdate(n.right, best);
        best[0] = Math.max(best[0], lh + rh);        // longest path bending at n
        return 1 + Math.max(lh, rh);
    }

    // Builds a tree from level-order values (null = missing child), LeetCode style.
    static TreeNode build(Integer... vals) {
        if (vals.length == 0 || vals[0] == null) return null;
        TreeNode root = new TreeNode(vals[0]);
        java.util.Queue<TreeNode> q = new java.util.ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty() && i < vals.length) {
            TreeNode cur = q.poll();
            if (i < vals.length && vals[i] != null) { cur.left = new TreeNode(vals[i]); q.add(cur.left); }
            i++;
            if (i < vals.length && vals[i] != null) { cur.right = new TreeNode(vals[i]); q.add(cur.right); }
            i++;
        }
        return root;
    }

    // Level-order string with trailing nulls trimmed, e.g. [1, 2, 3, null, 4].
    static String levelString(TreeNode root) {
        java.util.List<String> out = new java.util.ArrayList<>();
        java.util.Queue<TreeNode> q = new java.util.LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode t = q.poll();
            if (t == null) { out.add("null"); continue; }
            out.add(String.valueOf(t.val));
            q.add(t.left);
            q.add(t.right);
        }
        while (!out.isEmpty() && out.get(out.size() - 1).equals("null")) out.remove(out.size() - 1);
        return out.toString();
    }

    // Finds the node with the given value (values assumed unique).
    static TreeNode find(TreeNode root, int v) {
        if (root == null || root.val == v) return root;
        TreeNode l = find(root.left, v);
        return l != null ? l : find(root.right, v);
    }

    public static void main(String[] args) {
        TreeNode root = build(1, 2, 3, 4, 5);
        System.out.println(diameterBrute(root) + " " + diameter(root));   // 3 3
    }
}
