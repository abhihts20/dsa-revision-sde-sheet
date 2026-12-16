package a2z.m13_binarytrees.morris;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #351 Morris Preorder Traversal
 * https://takeuforward.org/practice/dsa/morris-preorder-traversal-
 * =====================================================================================
 *
 * PROBLEM
 *   Preorder traversal with O(1) extra space.
 *     [4, 2, 6, 1, 3]  ->  [4, 2, 1, 3, 6]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Identical to Morris inorder (#350) except WHEN the node is visited: in preorder we
 *  visit cur at the moment we CREATE the thread (first arrival), not when we remove it.
 *  Nodes without a left child are visited immediately in both versions."
 * Approaches: stack O(n)/O(h) vs Morris O(n)/O(1).
 * =====================================================================================
 */
public class P351_MorrisPreorder {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative stack (baseline)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Pop, visit, push right then left. O(h) space."
    //
    // * DRY RUN (tree [4, 2, 6, 1, 3])
    //   Simpler than inorder: pop, emit immediately, then push right and left so that
    //   left is processed next.
    //    pop | emit | pushes | stack after
    //     4  |  4   | 6, 2   | [2, 6]
    //     2  |  2   | 3, 1   | [1, 3, 6]
    //     1  |  1   | —      | [3, 6]
    //     3  |  3   | —      | [6]
    //     6  |  6   | —      | []
    //   -> [4, 2, 1, 3, 6], and the tree is untouched.
    //   Preorder is the easy one to do iteratively precisely because a node is emitted
    //   on FIRST sight — there is nothing to remember about returning to it, so no inner
    //   descent loop is needed. Inorder and postorder both have to come back to a node
    //   after its left subtree, which is what makes them fiddlier.
    //   O(h) stack, against Morris preorder's O(1).
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> preorderStack(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root);
        while (!st.isEmpty()) {
            TreeNode cur = st.pop();
            res.add(cur.val);
            if (cur.right != null) st.push(cur.right);
            if (cur.left != null) st.push(cur.left);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Morris preorder
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same threading as Morris inorder. The only change is the visit point: when cur has
    // ?    a left child and its predecessor's right is null, I visit cur right then, because
    // ?    in preorder the root comes before its left subtree, and then create the thread and
    // ?    go left. When I return via the thread, I just remove it and go right, without
    // ?    visiting again. O(n) time, O(1) space."
    //
    // * DRY RUN ([4, 2, 6, 1, 3])
    //   cur=4: pred 3 free -> visit 4, thread, go 2
    //   cur=2: pred 1 free -> visit 2, thread, go 1
    //   cur=1: no left -> visit 1, go (thread) 2
    //   cur=2: pred 1 threaded -> remove, go 3
    //   cur=3: no left -> visit 3, go (thread) 4
    //   cur=4: pred 3 threaded -> remove, go 6
    //   cur=6: visit 6                        -> [4, 2, 1, 3, 6]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static List<Integer> morrisPreorder(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) {
                res.add(cur.val);
                cur = cur.right;
            } else {
                TreeNode pred = cur.left;
                while (pred.right != null && pred.right != cur) pred = pred.right;
                if (pred.right == null) {
                    res.add(cur.val);                // preorder: visit on first arrival
                    pred.right = cur;
                    cur = cur.left;
                } else {
                    pred.right = null;               // returning: just remove the thread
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
        System.out.println(preorderStack(root) + " " + morrisPreorder(root) + " tree intact: " + levelString(root));
    }
}
