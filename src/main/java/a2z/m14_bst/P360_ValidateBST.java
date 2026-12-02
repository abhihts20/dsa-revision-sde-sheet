package a2z.m14_bst;

/**
 * =====================================================================================
 * #360 Check if a tree is a BST or not
 * https://takeuforward.org/practice/dsa/check-if-a-tree-is-a-bst-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   True if the tree is a valid BST (left subtree strictly smaller, right strictly larger,
 *   recursively).
 *     [5, 1, 4, null, null, 3, 6]  ->  false   (4 is in 5's right subtree but 4 < 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The COMMON BUG (say it): "Checking only node.left < node < node.right is not
 *    enough. Every node in the right subtree must exceed the node, not just the child."
 *    [5, 4, 6, null, null, 3, 7] passes the child check but 3 < 5 is in the right subtree.
 * 2. Approaches:
 *    - Inorder must be STRICTLY increasing: O(n), tracking only the previous value.
 *    - Range method: each node must lie in an open interval (low, high) inherited from
 *      its ancestors: left child gets (low, node), right child gets (node, high). O(n).
 * Use long bounds so Integer.MIN_VALUE / MAX_VALUE nodes work.
 * =====================================================================================
 */
public class P360_ValidateBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Inorder must be strictly increasing
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A tree is a BST exactly when its inorder traversal is strictly increasing. I do an
    // ?    inorder traversal while remembering the previous value; if the current value isn't
    // ?    larger, it's invalid. O(n) time, O(h) space."
    //
    // * DRY RUN ([5, 1, 4, null, null, 3, 6]): inorder 1, 5, 3 -> 3 <= 5 -> false
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    private static long prev;

    static boolean isValidInorder(TreeNode root) {
        prev = Long.MIN_VALUE;
        return inorder(root);
    }

    private static boolean inorder(TreeNode n) {
        if (n == null) return true;
        if (!inorder(n.left)) return false;
        if (n.val <= prev) return false;             // not strictly increasing
        prev = n.val;
        return inorder(n.right);
    }

    // =================================================================================
    // * APPROACH 2 — Valid range (low, high) passed down
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each node must lie strictly between bounds set by its ancestors. The root's range
    // ?    is (-inf, +inf). Going left, the upper bound becomes the node's value; going right,
    // ?    the lower bound becomes the node's value. If any node falls outside its range, the
    // ?    tree is not a BST. O(n) time, O(h) space."
    //
    // * DRY RUN ([5, 1, 4, null, null, 3, 6])
    //   5 in (-inf, inf) ✓ ; 1 in (-inf, 5) ✓ ; 4 in (5, inf) ✗ -> false
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static boolean isValidBST(TreeNode root) {
        return check(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static boolean check(TreeNode n, long low, long high) {
        if (n == null) return true;
        if (n.val <= low || n.val >= high) return false;
        return check(n.left, low, n.val) && check(n.right, n.val, high);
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
        TreeNode a = build(5, 1, 4, null, null, 3, 6), b = build(5, 4, 6, null, null, 3, 7), c = build(2, 1, 3);
        System.out.println(isValidInorder(a) + " " + isValidBST(a));   // false false
        System.out.println(isValidInorder(b) + " " + isValidBST(b));   // false false (child-only check would say true)
        System.out.println(isValidInorder(c) + " " + isValidBST(c));   // true true
    }
}
