package a2z.m13_binarytrees.medium;

/**
 * =====================================================================================
 * #328 Check for balanced binary tree
 * https://takeuforward.org/practice/dsa/check-for-balanced-binary-tree
 * =====================================================================================
 *
 * PROBLEM
 *   True if for EVERY node the heights of its left and right subtrees differ by <= 1.
 *     [1, 2, 2, 3, 3, null, null, 4, 4]  ->  false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: at every node compute both heights from scratch and recurse,
 *    O(n^2) on skewed trees. Optimal: compute heights bottom-up ONCE; return -1 as a
 *    sentinel as soon as any subtree is unbalanced. O(n)."
 * 2. KEY INSIGHT: "The height function already visits every node; let it also report
 *    'unbalanced' so I never recompute heights."
 * 3. Approaches at a glance:
 *    | Approach                  | Time    | Space |
 *    |---------------------------|---------|-------|
 *    | Height at every node      | O(n^2)  | O(h)  |
 *    | Height with -1 sentinel   | O(n)    | O(h)  |
 * =====================================================================================
 */
public class P328_BalancedBinaryTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: compute heights separately at every node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each node I compute the height of its left and right subtrees and check the
    // ?    difference, then recurse into both children. Height is O(n) per call and is
    // ?    recomputed for every ancestor, so O(n^2) in the worst case."
    // * COMPLEXITY: Time O(n^2), Space O(h).
    // =================================================================================
    static boolean isBalancedBrute(TreeNode root) {
        if (root == null) return true;
        if (Math.abs(height(root.left) - height(root.right)) > 1) return false;
        return isBalancedBrute(root.left) && isBalancedBrute(root.right);
    }

    private static int height(TreeNode n) {
        return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: height with an "unbalanced" sentinel (-1)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I write one function that returns the height of a subtree, or -1 if it's already
    // ?    unbalanced. For a node, I get the left height; if it's -1 I return -1 immediately.
    // ?    Same for the right. If the two heights differ by more than 1, I return -1;
    // ?    otherwise 1 + max. The tree is balanced if the root's result isn't -1. Each node is
    // ?    visited once: O(n)."
    //
    // * DRY RUN ([1, 2, 2, 3, 3, null, null, 4, 4])
    //   leaves 4, 4 -> height 1 ; node 3 (with 4,4) -> 2 ; other 3 -> 1
    //   node 2 (left) -> |2 - 1| = 1 ok -> 3 ; right 2 -> 1
    //   root: |3 - 1| = 2 > 1 -> -1 -> false
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static boolean isBalanced(TreeNode root) {
        return check(root) != -1;
    }

    private static int check(TreeNode n) {
        if (n == null) return 0;
        int lh = check(n.left);
        if (lh == -1) return -1;                     // left already unbalanced
        int rh = check(n.right);
        if (rh == -1) return -1;
        if (Math.abs(lh - rh) > 1) return -1;        // this node is unbalanced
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
        TreeNode a = build(1, 2, 2, 3, 3, null, null, 4, 4), b = build(3, 9, 20, null, null, 15, 7);
        System.out.println(isBalancedBrute(a) + " " + isBalanced(a));   // false false
        System.out.println(isBalancedBrute(b) + " " + isBalanced(b));   // true true
    }
}
