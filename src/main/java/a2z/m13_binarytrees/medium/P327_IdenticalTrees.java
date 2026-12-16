package a2z.m13_binarytrees.medium;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #327 Check if two trees are identical or not
 * https://takeuforward.org/practice/dsa/check-if-two-trees-are-identical-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   True if both trees have the same structure and values.
 *     p = [1, 2, 1], q = [1, 1, 2]  ->  false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Recursively: both null -> true; exactly one null or values differ -> false; else both
 *  subtree pairs must be identical. Iteratively: BFS over node PAIRS."
 * (Comparing traversal strings works only if nulls are encoded; it's more error-prone.)
 * Approaches: recursive O(n)/O(h); BFS of pairs O(n)/O(w).
 * =====================================================================================
 */
public class P327_IdenticalTrees {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive simultaneous traversal
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk both trees together. If both nodes are null, this part matches. If only one
    // ?    is null, or the values differ, they're not identical. Otherwise both the left
    // ?    subtrees and the right subtrees must be identical. O(n) time, O(h) space, stopping
    // ?    early on the first mismatch."
    //
    // * DRY RUN (p = [1,2,1], q = [1,1,2]): roots 1 == 1 ; left children 2 vs 1 -> false
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static boolean isSame(TreeNode p, TreeNode q) {
        if (p == null && q == null) return true;
        if (p == null || q == null || p.val != q.val) return false;
        return isSame(p.left, q.left) && isSame(p.right, q.right);
    }

    // =================================================================================
    // * APPROACH 2 — Iterative BFS over pairs
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without recursion, I enqueue the pair (p, q). For each dequeued pair I apply the
    // ?    same three checks and enqueue (p.left, q.left) and (p.right, q.right)."
    //
    // * DRY RUN (p = [1, 2, 1], q = [1, 1, 2] — same multiset of values, mirrored)
    //   Pairs of nodes are queued together, so the two trees are walked in lockstep.
    //    poll pair | verdict
    //    (1, 1)    | equal -> enqueue (p.left, q.left) and (p.right, q.right)
    //    (2, 1)    | 2 != 1 -> return false
    //   -> false, correctly: identical means same SHAPE and same values in the same
    //   positions, not the same values somewhere.
    //   The null handling is in a deliberate order: both null is a match and continues,
    //   then exactly one null is a shape mismatch. Reversing those two lines would
    //   dereference a null when comparing values.
    //   Pairing in one queue, rather than walking each tree separately and comparing the
    //   outputs, is what lets it exit early — here after two comparisons instead of
    //   traversing both trees in full. (Two [1,2,3] trees exhaust the queue and
    //   return true.)
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static boolean isSameBfs(TreeNode p, TreeNode q) {
        Queue<TreeNode[]> queue = new ArrayDeque<>();
        queue.add(new TreeNode[]{p, q});
        while (!queue.isEmpty()) {
            TreeNode[] pair = queue.poll();
            TreeNode a = pair[0], b = pair[1];
            if (a == null && b == null) continue;
            if (a == null || b == null || a.val != b.val) return false;
            queue.add(new TreeNode[]{a.left, b.left});
            queue.add(new TreeNode[]{a.right, b.right});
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
        TreeNode p = build(1, 2, 1), q = build(1, 1, 2);
        System.out.println(isSame(p, q) + " " + isSameBfs(p, q));                              // false false
        System.out.println(isSame(build(1, 2, 3), build(1, 2, 3)) + " " + isSameBfs(build(1, 2, 3), build(1, 2, 3))); // true true
    }
}
