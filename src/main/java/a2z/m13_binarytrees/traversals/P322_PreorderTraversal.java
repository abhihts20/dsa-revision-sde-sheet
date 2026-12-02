package a2z.m13_binarytrees.traversals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #322 Preorder Traversal
 * https://takeuforward.org/practice/dsa/preorder-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Return the preorder traversal (ROOT, LEFT, RIGHT).
 *     root = [1, 2, 3, 4, 5]  ->  [1, 2, 4, 5, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Recursive: visit, then left, then right. Iterative: a stack. Pop a node, visit it, and
 *  push RIGHT first, then LEFT, so the left child is popped next (LIFO)."
 * Uses: copying/serialising a tree (root first), prefix expressions.
 * Approaches: recursive O(n)/O(h); iterative stack O(n)/O(h); Morris O(n)/O(1) (#351).
 * =====================================================================================
 */
public class P322_PreorderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Visit the node first, then recurse on the left subtree, then the right. O(n) time,
    // ?    O(h) recursion space."
    // * DRY RUN: visit 1 -> visit 2 -> visit 4 -> visit 5 -> visit 3   -> [1, 2, 4, 5, 3]
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> preorderRecursive(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, res);
        return res;
    }

    private static void dfs(TreeNode node, List<Integer> res) {
        if (node == null) return;
        res.add(node.val);                           // ROOT
        dfs(node.left, res);                         // LEFT
        dfs(node.right, res);                        // RIGHT
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with a stack (push right before left)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push the root. While the stack isn't empty, I pop a node and visit it, then push
    // ?    its right child and then its left child. Because the stack is last-in first-out,
    // ?    the left child is processed before the right one, matching root-left-right. O(n)
    // ?    time, O(h) space."
    //
    // * DRY RUN
    //   stack [1] -> pop 1 visit, push 3, 2 -> [3, 2]
    //   pop 2 visit, push 5, 4 -> [3, 5, 4]
    //   pop 4, pop 5, pop 3                    -> [1, 2, 4, 5, 3]
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> preorderIterative(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root);
        while (!st.isEmpty()) {
            TreeNode cur = st.pop();
            res.add(cur.val);
            if (cur.right != null) st.push(cur.right);   // pushed first, processed later
            if (cur.left != null) st.push(cur.left);     // processed next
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
        TreeNode root = build(1, 2, 3, 4, 5);
        System.out.println(preorderRecursive(root) + " " + preorderIterative(root));   // [1, 2, 4, 5, 3] x2
    }
}
