package a2z.m14_bst;

import java.util.Arrays;

/**
 * =====================================================================================
 * #362 Construct a BST from a preorder traversal
 * https://takeuforward.org/practice/dsa/construct-a-bst-from-a-preorder-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Build the BST whose preorder is the given array.
 *     [5, 3, 1, 4, 7]  ->  [5, 3, 7, 1, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Insert each value one by one into an empty BST: O(n^2) worst (skewed), O(n log n)
 *      average.
 *    - Sort to get inorder, then use the 'preorder + inorder' construction (#347):
 *      O(n log n).
 *    - Optimal: one pass with an UPPER BOUND. Consume preorder in order; a value belongs
 *      to the current subtree only if it's < bound. O(n).
 * 2. KEY INSIGHT (optimal): "For the left child of x, values must be < x; for the right
 *    child, values must be < the bound x inherited. A global index walks preorder once."
 * Approaches at a glance:
 *    | Approach               | Time        | Space |
 *    |------------------------|-------------|-------|
 *    | Repeated insert        | O(n^2) worst| O(h)  |
 *    | Sort + pre/in build    | O(n log n)  | O(n)  |
 *    | Upper-bound recursion  | O(n)        | O(h)  |
 * =====================================================================================
 */
public class P362_BSTFromPreorder {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: insert values one by one
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Inserting the preorder values into an empty BST, in order, reproduces the tree,
    // ?    because each value lands where it was originally. Each insert is O(h): O(n^2) for a
    // ?    skewed tree."
    //
    // * DRY RUN (preorder [5, 3, 1, 4, 7])
    //   Each value is inserted into a growing BST, each insert descending from the root.
    //    insert | tree (level order)
    //      5    | [5]
    //      3    | [5, 3]
    //      1    | [5, 3, null, 1]
    //      4    | [5, 3, null, 1, 4]
    //      7    | [5, 3, 7, 1, 4]
    //   -> the correct tree, with 5 at the root, 3 and 7 as its children, and 1 and 4
    //   under 3.
    //   It works because a preorder sequence always presents a node before any of its
    //   descendants, so each value's insertion path is already clear when it arrives.
    //   The cost is O(n * h): every insert re-walks from the root, so a sorted preorder
    //   (a right spine) degrades to O(n^2). Both better approaches exploit the fact that
    //   the preorder already tells you the structure — no searching required.
    //
    // * COMPLEXITY: Time O(n * h), Space O(h).
    // =================================================================================
    static TreeNode buildByInsert(int[] pre) {
        TreeNode root = null;
        for (int v : pre) root = insert(root, v);
        return root;
    }

    private static TreeNode insert(TreeNode n, int v) {
        if (n == null) return new TreeNode(v);
        if (v < n.val) n.left = insert(n.left, v);
        else n.right = insert(n.right, v);
        return n;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: inorder = sorted preorder, then pre + in construction
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The inorder of a BST is just the sorted values, so I sort the preorder to get the
    // ?    inorder and apply the standard 'build from preorder and inorder' algorithm. Since
    // ?    the inorder is sorted, I can find the root's position by binary search. O(n log n)."
    //
    // * DRY RUN (preorder [5, 3, 1, 4, 7])
    //   A BST's inorder traversal is its values in sorted order, so sorting the preorder
    //   gives the inorder for free:
    //     preorder = [5, 3, 1, 4, 7]
    //     inorder  = [1, 3, 4, 5, 7]   (just the sorted copy)
    //   and the problem reduces to the standard build-from-preorder-and-inorder:
    //     root 5 is at inorder index 3, so the left subtree holds 3 values and the right
    //     holds 1 -> left from preorder [3, 1, 4], right from preorder [7]
    //   -> [5, 3, 7, 1, 4].
    //   Neat, and a genuinely useful reduction to state in an interview. But it costs
    //   O(n log n) for the sort plus O(n) for the build, where the bounds method does it
    //   in a single O(n) pass: walk the preorder once, giving each recursive call an
    //   upper bound, and stop when the next value exceeds it.
    //   It also relies on all values being DISTINCT — with duplicates the sorted copy no
    //   longer identifies the split point unambiguously.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static TreeNode buildBySorting(int[] pre) {
        int[] in = pre.clone();
        Arrays.sort(in);
        return prein(pre, 0, pre.length - 1, in, 0, in.length - 1);
    }

    private static TreeNode prein(int[] pre, int ps, int pe, int[] in, int is, int ie) {
        if (ps > pe) return null;
        TreeNode root = new TreeNode(pre[ps]);
        int k = Arrays.binarySearch(in, is, ie + 1, pre[ps]);   // sorted inorder -> binary search
        int leftSize = k - is;
        root.left = prein(pre, ps + 1, ps + leftSize, in, is, k - 1);
        root.right = prein(pre, ps + leftSize + 1, pe, in, k + 1, ie);
        return root;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: single pass with an upper bound
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I read the preorder with a global index. build(bound) creates a subtree using only
    // ?    values smaller than bound. If the next value is >= bound, or none remain, this
    // ?    subtree is empty. Otherwise the next value is the subtree's root; its left subtree
    // ?    is build(root.val), since it must be smaller than the root, and its right subtree is
    // ?    build(bound), larger than the root but still under the inherited bound. Each value
    // ?    is consumed exactly once: O(n)."
    //
    // * DRY RUN ([5, 3, 1, 4, 7])
    //   build(inf)  : take 5
    //     5.left  = build(5) : take 3
    //       3.left  = build(3) : take 1
    //         1.left  = build(1) : next 4 > 1 -> null
    //         1.right = build(3) : next 4 > 3 -> null
    //       3.right = build(5) : take 4 ; its children: next 7 > 4 and 7 > 5 -> null, null
    //     5.right = build(inf): take 7 ; input exhausted -> no children
    //   -> [5, 3, 7, 1, 4]
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    private static int idx;

    static TreeNode bstFromPreorder(int[] pre) {
        idx = 0;
        return build(pre, Integer.MAX_VALUE);
    }

    private static TreeNode build(int[] pre, int bound) {
        if (idx == pre.length || pre[idx] > bound) return null;   // doesn't belong here
        TreeNode root = new TreeNode(pre[idx++]);
        root.left = build(pre, root.val);            // values smaller than root
        root.right = build(pre, bound);              // values between root and bound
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
        int[] pre = {5, 3, 1, 4, 7};
        System.out.println(levelString(buildByInsert(pre)) + " " + levelString(buildBySorting(pre)) + " " + levelString(bstFromPreorder(pre)));
    }
}
