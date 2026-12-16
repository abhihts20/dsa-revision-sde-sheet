package a2z.m13_binarytrees.medium;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #331 Check for symmetrical BTs
 * https://takeuforward.org/practice/dsa/check-for-symmetrical-bts
 * =====================================================================================
 *
 * PROBLEM
 *   True if the tree is a mirror image of itself.
 *     [1, 2, 2, null, 3, null, 3]  ->  false
 *     [1, 2, 2, 3, 4, 4, 3]        ->  true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "The tree is symmetric iff the left subtree is a MIRROR of the right
 * subtree. Two trees a, b are mirrors iff a.val == b.val, a.left mirrors b.right, and
 * a.right mirrors b.left." Like 'identical trees' (#327) with crossed children.
 * Approaches: recursive O(n)/O(h); BFS over mirrored pairs O(n)/O(w).
 * =====================================================================================
 */
public class P331_SymmetricTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive mirror check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compare the left and right subtrees as mirrors: both null is fine; one null or
    // ?    different values fails; otherwise the outer pair (left.left with right.right) and
    // ?    the inner pair (left.right with right.left) must both be mirrors. O(n) time,
    // ?    O(h) space."
    //
    // * DRY RUN ([1, 2, 2, null, 3, null, 3])
    //   mirror(2, 2): values equal ; outer: left.left = null vs right.right = 3 -> false
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static boolean isSymmetric(TreeNode root) {
        return root == null || mirror(root.left, root.right);
    }

    private static boolean mirror(TreeNode a, TreeNode b) {
        if (a == null && b == null) return true;
        if (a == null || b == null || a.val != b.val) return false;
        return mirror(a.left, b.right) && mirror(a.right, b.left);   // crossed comparison
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with a queue of mirrored pairs
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, I enqueue (left, right). For each pair I apply the same checks and
    // ?    enqueue (a.left, b.right) and (a.right, b.left)."
    //
    // * DRY RUN (tree [1, 2, 2, null, 3, null, 3]: root 1, both children 2, and each of
    //            those has only a RIGHT child 3)
    //   The queue starts with the root's two children as a pair, and each step enqueues
    //   the MIRRORED pairings — (a.left, b.right) and (a.right, b.left) — which is the
    //   only difference from the identical-trees version.
    //    poll pair    | verdict
    //    (2, 2)       | equal -> enqueue (a.left, b.right) = (null, 3)
    //                 |          and    (a.right, b.left) = (3, null)
    //    (null, 3)    | one side null -> return false
    //   -> false. The tree looks symmetric by value at every level ([1], [2,2], [3,3])
    //   but is not: both 3s hang to the RIGHT, so the left subtree's missing left child
    //   faces the right subtree's present right child.
    //   That is why a level-by-level value comparison is not enough and the pairing must
    //   be structural. ([1,2,2,3,4,4,3] does mirror properly and returns true.)
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static boolean isSymmetricBfs(TreeNode root) {
        if (root == null) return true;
        Queue<TreeNode[]> q = new ArrayDeque<>();
        q.add(new TreeNode[]{root.left, root.right});
        while (!q.isEmpty()) {
            TreeNode[] p = q.poll();
            TreeNode a = p[0], b = p[1];
            if (a == null && b == null) continue;
            if (a == null || b == null || a.val != b.val) return false;
            q.add(new TreeNode[]{a.left, b.right});
            q.add(new TreeNode[]{a.right, b.left});
        }
        return true;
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
        TreeNode a = build(1, 2, 2, null, 3, null, 3), b = build(1, 2, 2, 3, 4, 4, 3);
        System.out.println(isSymmetric(a) + " " + isSymmetricBfs(a));   // false false
        System.out.println(isSymmetric(b) + " " + isSymmetricBfs(b));   // true true
    }
}
