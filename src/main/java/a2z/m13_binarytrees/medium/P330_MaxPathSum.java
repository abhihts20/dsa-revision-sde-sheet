package a2z.m13_binarytrees.medium;

/**
 * =====================================================================================
 * #330 Maximum path sum
 * https://takeuforward.org/practice/dsa/maximum-path-sum-
 * =====================================================================================
 *
 * PROBLEM
 *   Maximum sum of node values along any path (any start/end, each node used once).
 *     [-10, 9, 20, null, null, 15, 7]  ->  42   (15 -> 20 -> 7)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Same skeleton as Diameter, with sums instead of heights:
 *    - gain(node) = the best sum of a DOWNWARD path starting at node (it can only
 *      continue into ONE child) = node.val + max(0, gain(left), gain(right)).
 *    - The best path that TURNS at node = node.val + max(0, gain(left)) + max(0, gain(right)).
 *    - Answer = the max turning-path over all nodes.
 * 2. Why max(0, ...): "A negative branch only lowers the sum, so drop it."
 * 3. Brute: for every node, compute its best downward gains from scratch, O(n^2).
 * 4. Approaches at a glance:
 *    | Approach                     | Time   | Space |
 *    |------------------------------|--------|-------|
 *    | Recompute gains per node     | O(n^2) | O(h)  |
 *    | Single postorder pass        | O(n)   | O(h)  |
 * =====================================================================================
 */
public class P330_MaxPathSum {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: for each node, compute the best path turning there
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every path has a top-most node. For each node I compute, from scratch, the best
    // ?    downward gain into its left and right subtrees, clamped at zero, and form
    // ?    val + leftGain + rightGain. The maximum over all nodes is the answer. Gains are
    // ?    recomputed for each ancestor: O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(h).
    // =================================================================================
    static int maxPathSumBrute(TreeNode root) {
        if (root == null) return Integer.MIN_VALUE;
        int through = root.val + Math.max(0, down(root.left)) + Math.max(0, down(root.right));
        return Math.max(through, Math.max(maxPathSumBrute(root.left), maxPathSumBrute(root.right)));
    }

    private static int down(TreeNode n) {           // best downward path sum starting at n
        if (n == null) return 0;
        return n.val + Math.max(0, Math.max(down(n.left), down(n.right)));
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one pass returning downward gain, tracking the global best
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In one postorder pass, each call returns the best sum of a path that starts at
    // ?    this node and goes down one side, so the parent can extend it. Negative child gains
    // ?    are replaced by zero, meaning I don't take that branch. At each node I also
    // ?    consider the path that goes through it and uses both sides: val + left + right,
    // ?    and update a global maximum with it. That covers paths that don't pass through
    // ?    the root. O(n) time, O(h) space."
    //
    // * DRY RUN ([-10, 9, 20, null, null, 15, 7])
    //   node 9 : gains (0,0) -> through 9   -> best 9  ; return 9
    //   node 15: return 15 (best 15) ; node 7: return 7
    //   node 20: through 20 + 15 + 7 = 42 -> best 42 ; return 20 + 15 = 35
    //   node -10: through -10 + 9 + 35 = 34 (< 42) ; return 25
    //   answer 42
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int maxPathSum(TreeNode root) {
        int[] best = {Integer.MIN_VALUE};
        gain(root, best);
        return best[0];
    }

    private static int gain(TreeNode n, int[] best) {
        if (n == null) return 0;
        int left = Math.max(0, gain(n.left, best));      // ignore negative branches
        int right = Math.max(0, gain(n.right, best));
        best[0] = Math.max(best[0], n.val + left + right);   // path turning at n
        return n.val + Math.max(left, right);            // extendable to the parent: one side only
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
        TreeNode root = build(-10, 9, 20, null, null, 15, 7);
        System.out.println(maxPathSumBrute(root) + " " + maxPathSum(root));   // 42 42
        TreeNode neg = build(-3);
        System.out.println(maxPathSumBrute(neg) + " " + maxPathSum(neg));     // -3 -3
    }
}
