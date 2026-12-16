package a2z.m14_bst;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #364 BST iterator
 * https://takeuforward.org/practice/dsa/bst-iterator
 * =====================================================================================
 *
 * PROBLEM
 *   Iterator over the BST's inorder sequence with next() and hasNext(), using O(h) memory.
 *     root = [7, 3, 15, null, null, 9, 20]; next, next, hasNext, next  ->  [3, 7, true, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: precompute the whole inorder list in the constructor: O(n) memory, which
 *    violates the O(h) requirement.
 * 2. Optimal: a "paused" iterative inorder. Keep a stack containing the left spine;
 *    next() pops the top (the smallest remaining), then pushes the left spine of its
 *    right child.
 *    - Memory: O(h) (one root-to-leaf path at a time).
 *    - Time: each node pushed and popped once, so next() is AMORTISED O(1).
 * =====================================================================================
 */
public class P364_BSTIterator {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: flatten everything up front
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can store the full inorder traversal in a list and keep an index. next and
    // ?    hasNext are O(1), but the memory is O(n) instead of the required O(h)."
    //
    // * DRY RUN (BST [7, 3, 15, null, null, 9, 20])
    //   The constructor walks the whole tree and stores the sorted values up front:
    //     vals = [3, 7, 9, 15, 20], i = 0
    //   Then each call is a plain array read:
    //    call      | returns | i after
    //    next()    |    3    |   1
    //    next()    |    7    |   2
    //    hasNext() |  true   |   2   (i < 5)
    //    next()    |    9    |   3
    //   -> 3, 7, true, 9.
    //   Correct, and O(1) per call — but it pays O(n) time and O(n) SPACE at construction,
    //   before next() is ever called. An iterator is usually wanted precisely because the
    //   caller may stop early, or because the tree is too large to flatten.
    //   The controlled-recursion version pushes only the left spine, O(h) space, and
    //   advances one node at a time — amortised O(1) per call with no up-front cost. That
    //   is the answer the question is really after.
    //
    // =================================================================================
    static class ListIterator {
        private final List<Integer> vals = new ArrayList<>();
        private int i = 0;

        ListIterator(TreeNode root) { inorder(root); }

        private void inorder(TreeNode n) {
            if (n == null) return;
            inorder(n.left);
            vals.add(n.val);
            inorder(n.right);
        }

        int next() { return vals.get(i++); }
        boolean hasNext() { return i < vals.size(); }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: stack holding the left spine (controlled inorder)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a stack and initially push the root and all its left descendants. The top
    // ?    is always the next smallest value. In next(), I pop it, and if it has a right child,
    // ?    I push that child and all its left descendants, because the next values come from
    // ?    that right subtree. hasNext() is just 'stack not empty'. The stack never holds more
    // ?    than one path: O(h) memory. Every node is pushed and popped once, so next() is
    // ?    amortised O(1)."
    //
    // * DRY RUN ([7, 3, 15, null, null, 9, 20])
    //   init: push 7, 3           stack [7, 3]
    //   next: pop 3 (no right)    -> 3   stack [7]
    //   next: pop 7, push 15, 9   -> 7   stack [15, 9]
    //   hasNext: true
    //   next: pop 9               -> 9   stack [15]
    // =================================================================================
    static class BSTIterator {
        private final Deque<TreeNode> st = new ArrayDeque<>();

        BSTIterator(TreeNode root) { pushLeft(root); }

        int next() {
            TreeNode n = st.pop();                   // smallest remaining
            pushLeft(n.right);                       // its successors come from the right subtree
            return n.val;
        }

        boolean hasNext() { return !st.isEmpty(); }

        private void pushLeft(TreeNode n) {
            for (; n != null; n = n.left) st.push(n);
        }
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
        TreeNode root = build(7, 3, 15, null, null, 9, 20);
        ListIterator a = new ListIterator(root);
        BSTIterator b = new BSTIterator(root);
        System.out.println(a.next() + " " + a.next() + " " + a.hasNext() + " " + a.next());   // 3 7 true 9
        System.out.println(b.next() + " " + b.next() + " " + b.hasNext() + " " + b.next());   // 3 7 true 9
    }
}
