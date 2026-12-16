package a2z.m13_binarytrees.morris;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #350 Morris Inorder Traversal
 * https://takeuforward.org/practice/dsa/morris-inorder-traversal-
 * =====================================================================================
 *
 * PROBLEM
 *   Inorder traversal with O(1) extra space (no recursion, no stack).
 *     [4, 2, 6, 1, 3]  ->  [1, 2, 3, 4, 6]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why it's needed: recursion/stack use O(h) space; Morris uses the tree's own NULL
 *    right pointers as temporary "threads" back to ancestors.
 * 2. Algorithm (say it step by step):
 *    cur = root; while cur != null:
 *      - no left child: visit cur, go right.
 *      - else find pred = rightmost node in cur's left subtree (stop if pred.right == cur):
 *          pred.right == null -> create thread pred.right = cur; go left.
 *          pred.right == cur  -> left subtree done: remove thread, VISIT cur, go right.
 * 3. Each edge is traversed at most ~3 times -> O(n) time, O(1) space, and the tree is
 *    restored at the end.
 * Approaches: stack O(n)/O(h) vs Morris O(n)/O(1).
 * =====================================================================================
 */
public class P350_MorrisInorder {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative stack (baseline, O(h) space)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "The standard iterative inorder: go left pushing nodes, pop, visit, go right. O(h) space."
    //
    // * DRY RUN (tree [4, 2, 6, 1, 3], entered with cur = root)
    //   The inner while drives all the way down the left spine, pushing as it goes; then
    //   a pop emits a value and the walk moves to that node's right subtree.
    //    action        | stack      | output
    //    push 4, 2, 1  | [4, 2, 1]  | []
    //    pop 1, emit   | [4, 2]     | [1]
    //    pop 2, emit   | [4]        | [1, 2]
    //    push 3        | [4, 3]     | [1, 2]
    //    pop 3, emit   | [4]        | [1, 2, 3]
    //    pop 4, emit   | []         | [1, 2, 3, 4]
    //    push 6        | [6]        | [1, 2, 3, 4]
    //    pop 6, emit   | []         | [1, 2, 3, 4, 6]
    //   -> [1, 2, 3, 4, 6], and the tree is untouched.
    //   This is the baseline Morris is measured against: both are O(n) time, but this
    //   holds O(h) stack while Morris uses O(1) by temporarily rewiring threads. The
    //   tree-intact property is free here and is the thing Morris has to work to restore.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> inorderStack(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            res.add(cur.val);
            cur = cur.right;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Morris inorder (threaded binary tree)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid the stack, I need a way to come back up to a node after finishing its left
    // ?    subtree. The node visited just before cur in inorder is the rightmost node of cur's
    // ?    left subtree, its predecessor, and its right pointer is null. So I temporarily point
    // ?    it back to cur, a thread. If cur has no left child, I visit it and move right. If it
    // ?    does, I find the predecessor: if its right is null, I create the thread and go left;
    // ?    if it already points to cur, I've come back through the thread, so the left subtree
    // ?    is done. I remove the thread, visit cur, and go right. O(n) time, O(1) extra space,
    // ?    and the tree is restored."
    //
    // * DRY RUN ([4, 2, 6, 1, 3])      4
    //                               / \
    //                              2   6
    //                             / \
    //                            1   3
    //   cur=4: pred = 3 (rightmost of left) -> thread 3.right=4 ; cur=2
    //   cur=2: pred = 1 -> thread 1.right=2 ; cur=1
    //   cur=1: no left -> visit 1 ; cur = 1.right = 2 (thread)
    //   cur=2: pred = 1, 1.right == 2 -> remove thread, visit 2 ; cur = 3
    //   cur=3: no left -> visit 3 ; cur = 3.right = 4 (thread)
    //   cur=4: pred = 3, 3.right == 4 -> remove, visit 4 ; cur = 6
    //   cur=6: visit 6 ; cur = null          -> [1, 2, 3, 4, 6]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static List<Integer> morrisInorder(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) {
                res.add(cur.val);                    // nothing on the left: visit now
                cur = cur.right;
            } else {
                TreeNode pred = cur.left;
                while (pred.right != null && pred.right != cur) pred = pred.right;
                if (pred.right == null) {
                    pred.right = cur;                // create the thread back to cur
                    cur = cur.left;
                } else {
                    pred.right = null;               // left subtree finished: remove thread
                    res.add(cur.val);
                    cur = cur.right;
                }
            }
        }
        return res;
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
        TreeNode root = build(4, 2, 6, 1, 3);
        System.out.println(inorderStack(root) + " " + morrisInorder(root) + " tree intact: " + levelString(root));
    }
}
