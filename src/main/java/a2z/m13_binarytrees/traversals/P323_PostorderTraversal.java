package a2z.m13_binarytrees.traversals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #323 Postorder Traversal
 * https://takeuforward.org/practice/dsa/postorder-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Return the postorder traversal (LEFT, RIGHT, ROOT).
 *     root = [1, 2, 3, 4, 5]  ->  [4, 5, 2, 3, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursive is trivial. The iterative versions are the interview focus:
 *    - Two stacks: produce ROOT, RIGHT, LEFT (a mirrored preorder) and reverse it to get
 *      LEFT, RIGHT, ROOT.
 *    - One stack: go left; at a node whose right child is unvisited, go right; otherwise
 *      visit it. Track the last visited node to know whether the right side is done.
 * 2. Uses: deleting/freeing a tree, computing heights/sizes (children before parent).
 * Approaches: all O(n) time; recursive/one-stack O(h) space; two-stack O(n) space.
 * =====================================================================================
 */
public class P323_PostorderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Recurse left, recurse right, then visit. O(n) time, O(h) space."
    // * DRY RUN: 4, 5, 2, 3, 1
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> postorderRecursive(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, res);
        return res;
    }

    private static void dfs(TreeNode node, List<Integer> res) {
        if (node == null) return;
        dfs(node.left, res);
        dfs(node.right, res);
        res.add(node.val);                           // ROOT last
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with two stacks (reverse of root-right-left)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Postorder is left-right-root. Its reverse is root-right-left, which is just
    // ?    preorder with left and right swapped, easy to do with a stack. I generate that
    // ?    order, pushing left before right so right is popped first, collect it on a second
    // ?    stack or list, and reverse it at the end. O(n) time, O(n) space."
    //
    // * DRY RUN: root-right-left = [1, 3, 2, 5, 4] -> reversed -> [4, 5, 2, 3, 1]
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static List<Integer> postorderTwoStacks(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root);
        while (!st.isEmpty()) {
            TreeNode cur = st.pop();
            res.add(cur.val);                        // root, right, left order
            if (cur.left != null) st.push(cur.left);
            if (cur.right != null) st.push(cur.right);
        }
        Collections.reverse(res);                    // -> left, right, root
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — Iterative with one stack + "last visited" pointer
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With one stack: I go left as far as possible, pushing nodes. Then I peek at the
    // ?    top. If it has a right child that I haven't just visited, I move to that right
    // ?    child and repeat. Otherwise both subtrees are done, so I pop and visit it and
    // ?    remember it as lastVisited. The lastVisited check is what tells me I'm returning
    // ?    from the right subtree. O(n) time, O(h) space."
    //
    // * DRY RUN
    //   push 1, 2, 4 ; top 4: no right -> visit 4 (last=4)
    //   top 2: right 5 != last -> go 5: push 5 ; top 5: visit 5 (last=5)
    //   top 2: right 5 == last -> visit 2 (last=2)
    //   top 1: right 3 -> push 3 ; visit 3 ; top 1: right == last -> visit 1
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> postorderOneStack(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root, last = null;
        while (cur != null || !st.isEmpty()) {
            if (cur != null) {
                st.push(cur);
                cur = cur.left;                      // go left first
            } else {
                TreeNode top = st.peek();
                if (top.right != null && top.right != last) {
                    cur = top.right;                 // right subtree not done yet
                } else {
                    res.add(top.val);                // both subtrees done -> visit
                    last = st.pop();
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
        TreeNode root = build(1, 2, 3, 4, 5);
        System.out.println(postorderRecursive(root) + " " + postorderTwoStacks(root) + " " + postorderOneStack(root)); // [4,5,2,3,1] x3
    }
}
