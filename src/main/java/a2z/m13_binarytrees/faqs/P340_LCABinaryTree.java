package a2z.m13_binarytrees.faqs;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #340 LCA in BT
 * https://takeuforward.org/practice/dsa/lca-in-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Lowest common ancestor of p and q (a node can be its own ancestor).
 *     [3, 5, 1, 6, 2, 0, 8], p = 6, q = 2  ->  5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: find the root-to-p and root-to-q paths, then the last common
 *    node of the two paths: O(n) time, O(n) space, 2-3 passes. Optimal: one recursive pass
 *    that returns p, q, or the LCA upward: O(n) time, O(h) space."
 * 2. KEY INSIGHT (optimal): "f(node) returns: node if node is p or q; otherwise whatever
 *    its subtrees found. If BOTH sides return non-null, p and q are in different subtrees,
 *    so this node is the LCA. If only one side is non-null, pass it up."
 * 3. Approaches at a glance:
 *    | Approach               | Time | Space |
 *    |------------------------|------|-------|
 *    | Two root paths         | O(n) | O(n)  |
 *    | Single recursive pass  | O(n) | O(h)  |
 * =====================================================================================
 */
public class P340_LCABinaryTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Root-to-node paths, last common node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I find the path from the root to p and from the root to q using backtracking DFS.
    // ?    Both paths start at the root; I walk them together and the last position where
    // ?    they agree is the LCA. O(n) time, O(n) space for the paths."
    //
    // * DRY RUN: path(6) = [3, 5, 6], path(2) = [3, 5, 2] -> common prefix [3, 5] -> 5
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static TreeNode lcaPaths(TreeNode root, int p, int q) {
        List<TreeNode> a = new ArrayList<>(), b = new ArrayList<>();
        if (!path(root, p, a) || !path(root, q, b)) return null;
        TreeNode lca = null;
        for (int i = 0; i < Math.min(a.size(), b.size()) && a.get(i) == b.get(i); i++) lca = a.get(i);
        return lca;
    }

    private static boolean path(TreeNode n, int target, List<TreeNode> out) {
        if (n == null) return false;
        out.add(n);
        if (n.val == target || path(n.left, target, out) || path(n.right, target, out)) return true;
        out.remove(out.size() - 1);                  // not on this branch -> backtrack
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: single recursive pass
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "My function returns what it found in a subtree. If the node is null or is p or q, I
    // ?    return the node itself. Otherwise I recurse left and right. If both sides return
    // ?    something, p is on one side and q on the other, so this node is their lowest
    // ?    common ancestor. If only one side found something, I pass that up; it's either one
    // ?    of the nodes or an LCA found deeper. One pass: O(n) time, O(h) space. It also
    // ?    handles p being an ancestor of q, because I return p as soon as I see it."
    //
    // * DRY RUN ([3, 5, 1, 6, 2, 0, 8], p = 6, q = 2)
    //   f(6) = 6, f(2) = 2  -> f(5): both non-null -> returns 5
    //   f(1): 0 and 8 return null -> null
    //   f(3): left = 5, right = null -> returns 5
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static TreeNode lca(TreeNode root, int p, int q) {
        if (root == null || root.val == p || root.val == q) return root;
        TreeNode left = lca(root.left, p, q);
        TreeNode right = lca(root.right, p, q);
        if (left != null && right != null) return root;   // p and q split here
        return left != null ? left : right;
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
        TreeNode root = build(3, 5, 1, 6, 2, 0, 8);
        System.out.println(lcaPaths(root, 6, 2).val + " " + lca(root, 6, 2).val);   // 5 5
        System.out.println(lcaPaths(root, 6, 8).val + " " + lca(root, 5, 2).val);   // 3 5
    }
}
