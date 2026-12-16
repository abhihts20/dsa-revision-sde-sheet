package a2z.m13_binarytrees.construction;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #347 Construct a BT from Preorder and Inorder
 * https://takeuforward.org/practice/dsa/construct-a-bt-from-preorder-and-inorder
 * =====================================================================================
 *
 * PROBLEM
 *   Build the tree from preorder and inorder (unique values).
 *     preorder = [3, 9, 20, 15, 7], inorder = [9, 3, 15, 20, 7]  ->  [3, 9, 20, null, null, 15, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "preorder[0] is the root. Find it in inorder at index k: everything
 *    left of k is the left subtree (size k - inStart), everything right is the right
 *    subtree. In preorder, the left subtree occupies the next (k - inStart) elements, and
 *    the right subtree comes after. Recurse on both ranges."
 * 2. Progression: "Linear search for the root in inorder each time: O(n^2) worst case.
 *    A HashMap value -> inorder index makes each lookup O(1): O(n)."
 * 3. Approaches at a glance:
 *    | Approach                  | Time   | Space |
 *    |---------------------------|--------|-------|
 *    | Linear search for root    | O(n^2) | O(h)  |
 *    | HashMap of inorder index  | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P347_BuildFromPreIn {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursion with a linear search for the root in inorder
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The first preorder element of a range is that subtree's root. I scan the inorder
    // ?    range for it, which splits inorder into left and right parts, and their sizes tell
    // ?    me how to split the preorder range. Scanning makes it O(n^2) on skewed trees."
    //
    // * DRY RUN (preorder [3, 9, 20, 15, 7], inorder [9, 3, 15, 20, 7])
    //   The first element of the preorder range is the subtree's root; finding it in the
    //   inorder range splits that range into the left and right subtrees, and the left
    //   size tells you how much of the preorder range belongs to the left.
    //    preorder range | root | found at inorder index | left size | recurses into
    //    [3, 9, 20, 15, 7] |  3 |          1             |     1     | left [9], right [20,15,7]
    //      [9]             |  9 |          0             |     0     | leaf
    //      [20, 15, 7]     | 20 |          3             |     1     | left [15], right [7]
    //        [15]          | 15 |          2             |     0     | leaf
    //        [7]           |  7 |          4             |     0     | leaf
    //   -> level order [3, 9, 20, 15, 7], i.e. 3 with children 9 and 20, and 20 with
    //   children 15 and 7.
    //   The linear search is the cost: indexOf scans the inorder range at every node, so
    //   a skewed tree degrades to O(n^2). Pre-hashing value -> inorder index makes each
    //   lookup O(1) and the whole build O(n), which is the only change the optimal
    //   version makes.
    //   This relies on values being DISTINCT — with duplicates the search could land on
    //   the wrong occurrence and split the ranges incorrectly.
    //
    // * COMPLEXITY: Time O(n^2), Space O(h).
    // =================================================================================
    static TreeNode buildLinear(int[] pre, int[] in) {
        return linear(pre, 0, pre.length - 1, in, 0, in.length - 1);
    }

    private static TreeNode linear(int[] pre, int ps, int pe, int[] in, int is, int ie) {
        if (ps > pe) return null;
        TreeNode root = new TreeNode(pre[ps]);
        int k = is;
        while (in[k] != pre[ps]) k++;                // root position in inorder
        int leftSize = k - is;
        root.left = linear(pre, ps + 1, ps + leftSize, in, is, k - 1);
        root.right = linear(pre, ps + leftSize + 1, pe, in, k + 1, ie);
        return root;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: HashMap for O(1) root lookup
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I precompute a map from value to its index in inorder. Then build(preStart, preEnd,
    // ?    inStart, inEnd) creates the root from pre[preStart], looks up its inorder index k
    // ?    in O(1), and computes leftSize = k - inStart. The left subtree uses preorder
    // ?    [preStart+1, preStart+leftSize] with inorder [inStart, k-1]; the right uses
    // ?    preorder [preStart+leftSize+1, preEnd] with inorder [k+1, inEnd]. Each node is
    // ?    created once: O(n) time, O(n) for the map."
    //
    // * DRY RUN (pre [3,9,20,15,7], in [9,3,15,20,7])
    //   root 3, k=1, leftSize 1 -> left: pre[1..1]=[9], in[0..0] ; right: pre[2..4], in[2..4]
    //   right subtree root 20, k=3, leftSize 1 -> left 15, right 7
    //   -> [3, 9, 20, null, null, 15, 7]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static TreeNode buildTree(int[] pre, int[] in) {
        Map<Integer, Integer> idx = new HashMap<>();
        for (int i = 0; i < in.length; i++) idx.put(in[i], i);
        return build(pre, 0, pre.length - 1, 0, idx);
    }

    private static TreeNode build(int[] pre, int ps, int pe, int is, Map<Integer, Integer> idx) {
        if (ps > pe) return null;
        TreeNode root = new TreeNode(pre[ps]);
        int k = idx.get(pre[ps]);                    // O(1) root position in inorder
        int leftSize = k - is;
        root.left = build(pre, ps + 1, ps + leftSize, is, idx);
        root.right = build(pre, ps + leftSize + 1, pe, k + 1, idx);
        return root;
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
        int[] pre = {3, 9, 20, 15, 7}, in = {9, 3, 15, 20, 7};
        System.out.println(levelString(buildLinear(pre, in)) + " " + levelString(buildTree(pre, in)));
        System.out.println(levelString(buildTree(new int[]{1, 2, 3}, new int[]{2, 1, 3})));   // [1, 2, 3]
    }
}
