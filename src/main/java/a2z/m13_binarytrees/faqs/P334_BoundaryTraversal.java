package a2z.m13_binarytrees.faqs;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #334 Boundary Traversal
 * https://takeuforward.org/practice/dsa/boundary-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Anticlockwise boundary from the root: root, LEFT boundary (no leaves), ALL LEAVES
 *   left to right, then RIGHT boundary bottom-up (no leaves).
 *     [1, 2, 3, 4, 5, 6, 7]  ->  [1, 2, 4, 5, 6, 7, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Split into 3 independent parts (say them):
 *    a) Left boundary: from root.left, keep going left (or right if there is no left),
 *       adding non-leaf nodes.
 *    b) Leaves: any traversal (inorder/preorder) that collects leaves left to right.
 *    c) Right boundary: from root.right, keep going right (or left if none), collect
 *       non-leaves, then REVERSE (bottom-up).
 * 2. Edge cases: the root itself is added once (unless it's a leaf; then it's just [root]);
 *    excluding leaves from the boundaries prevents duplicates.
 * Complexity: O(n) time (leaf collection dominates), O(h) space.
 * =====================================================================================
 */
public class P334_BoundaryTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — three passes: left boundary, leaves, reversed right boundary
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I add the root if it's not a leaf. Then I walk the left boundary starting from the
    // ?    root's left child, preferring left children and falling back to right ones, and
    // ?    add each node that isn't a leaf. Then I add all leaves left to right with a DFS.
    // ?    Finally I walk the right boundary from the root's right child, preferring right
    // ?    children, collect non-leaves, and add them in reverse to go bottom-up. O(n) time."
    //
    // * DRY RUN ([1, 2, 3, 4, 5, 6, 7])
    //   root: [1]
    //   left boundary: 2 (non-leaf), 4 is a leaf -> stop     -> [1, 2]
    //   leaves: 4, 5, 6, 7                                   -> [1, 2, 4, 5, 6, 7]
    //   right boundary: 3 (non-leaf), 7 leaf -> [3] reversed -> [1, 2, 4, 5, 6, 7, 3]
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> boundary(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        if (!isLeaf(root)) res.add(root.val);

        for (TreeNode cur = root.left; cur != null; cur = (cur.left != null ? cur.left : cur.right)) {
            if (!isLeaf(cur)) res.add(cur.val);      // left boundary, top-down
        }

        addLeaves(root, res);                        // all leaves, left to right

        List<Integer> right = new ArrayList<>();
        for (TreeNode cur = root.right; cur != null; cur = (cur.right != null ? cur.right : cur.left)) {
            if (!isLeaf(cur)) right.add(cur.val);
        }
        for (int i = right.size() - 1; i >= 0; i--) res.add(right.get(i));   // bottom-up
        return res;
    }

    private static boolean isLeaf(TreeNode n) {
        return n.left == null && n.right == null;
    }

    private static void addLeaves(TreeNode n, List<Integer> res) {
        if (n == null) return;
        if (isLeaf(n)) {
            res.add(n.val);
            return;
        }
        addLeaves(n.left, res);
        addLeaves(n.right, res);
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
        System.out.println(boundary(build(1, 2, 3, 4, 5, 6, 7)));                                         // [1, 2, 4, 5, 6, 7, 3]
        System.out.println(boundary(build(1, 2, 7, 3, null, null, 8, null, 4, 9, null, 5, 6, 10, 11)));  // [1, 2, 3, 4, 5, 6, 10, 11, 9, 8, 7]
    }
}
