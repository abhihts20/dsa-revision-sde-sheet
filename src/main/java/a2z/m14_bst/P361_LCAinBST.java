package a2z.m14_bst;

/**
 * =====================================================================================
 * #361 LCA in BST
 * https://takeuforward.org/practice/dsa/lca-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Lowest common ancestor of values p and q in a BST.
 *     [6, 2, 8, 0, 4, 7, 9], p = 2, q = 8  ->  6
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Generic binary-tree LCA (#340) works in O(n), but a BST allows O(h).
 * 2. KEY INSIGHT: "If both p and q are smaller than the node, the LCA is in the left
 *    subtree; if both are larger, it's in the right; otherwise they SPLIT here (or one
 *    equals the node), so this node is the LCA."
 * Approaches: generic O(n); BST walk O(h) time, O(1) space.
 * =====================================================================================
 */
public class P361_LCAinBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Generic binary-tree LCA (ignores ordering)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "The general recursive LCA works on any binary tree in O(n)."
    //
    // * DRY RUN (BST [6, 2, 8, 0, 4, 7, 9], finding the LCA of 2 and 8)
    //   The generic algorithm: return a node if it IS one of the targets, otherwise ask
    //   both subtrees and return this node when both answer non-null.
    //     lca(6): 6 is neither target -> ask both subtrees
    //      |- lca(2): 2 == p -> return node 2
    //      +- lca(8): 8 == q -> return node 8
    //      both non-null -> return node 6
    //   -> 6.
    //   Correct, and it visits every node on the way: the recursion cannot stop early
    //   because it has no way to know a target is absent from a subtree.
    //   A BST makes that unnecessary. Compare the targets with the current value: if
    //   both are smaller go left, if both larger go right, otherwise this node is the
    //   split point and therefore the LCA. That is O(h) with no recursion into subtrees
    //   that cannot contain a target — here it would answer at the root immediately,
    //   since 2 < 6 < 8.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static TreeNode lcaGeneric(TreeNode root, int p, int q) {
        if (root == null || root.val == p || root.val == q) return root;
        TreeNode l = lcaGeneric(root.left, p, q), r = lcaGeneric(root.right, p, q);
        if (l != null && r != null) return root;
        return l != null ? l : r;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: walk down using the BST order
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Starting at the root: if both values are smaller than the current node, both nodes
    // ?    are in the left subtree, so I go left. If both are larger, I go right. Otherwise the
    // ?    current node separates them, or is one of them, so it's the lowest node that has
    // ?    both below it: the LCA. One path: O(h) time, O(1) space."
    //
    // * DRY RUN ([6, 2, 8, 0, 4, 7, 9])
    //   p=2, q=8 at 6: 2 < 6 < 8 -> split -> 6
    //   p=2, q=4 at 6: both smaller -> go to 2 ; at 2: p == 2 -> 2
    //
    // * COMPLEXITY: Time O(h), Space O(1).
    // =================================================================================
    static TreeNode lca(TreeNode root, int p, int q) {
        TreeNode cur = root;
        while (cur != null) {
            if (p < cur.val && q < cur.val) cur = cur.left;        // both on the left
            else if (p > cur.val && q > cur.val) cur = cur.right;  // both on the right
            else return cur;                                       // split point
        }
        return null;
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
        TreeNode root = build(6, 2, 8, 0, 4, 7, 9);
        System.out.println(lcaGeneric(root, 2, 8).val + " " + lca(root, 2, 8).val + " " + lca(root, 2, 4).val);   // 6 6 2
    }
}
