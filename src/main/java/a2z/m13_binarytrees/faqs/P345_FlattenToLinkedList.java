package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #345 Flatten Binary Tree to Linked List
 * https://takeuforward.org/practice/dsa/flatten-binary-tree-to-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   Flatten in place into a preorder "linked list": right pointer = next preorder node,
 *   all left pointers null.
 *     [1, 2, 5, 3, 4, null, 6]  ->  1 -> 2 -> 3 -> 4 -> 5 -> 6
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Reverse-preorder recursion (right, left, root) with a 'prev' pointer: each node
 *      points right to the previously processed node. O(n) time, O(h) stack.
 *    - Iterative stack: pop a node, push right then left, link node.right = stack.peek().
 *      O(n) time, O(h) space.
 *    - Optimal (Morris-like): for each node with a left child, find the rightmost node of
 *      the left subtree, attach the node's right subtree there, move left to right.
 *      O(n) time, O(1) space.
 * Approaches at a glance:
 *    | Approach                 | Time | Space |
 *    |--------------------------|------|-------|
 *    | Reverse preorder + prev  | O(n) | O(h)  |
 *    | Stack                    | O(n) | O(h)  |
 *    | Morris-style rewiring    | O(n) | O(1)  |
 * =====================================================================================
 */
public class P345_FlattenToLinkedList {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursion in (right, left, root) order with a prev pointer
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I process nodes in the exact reverse of preorder, which is right subtree, then
    // ?    left subtree, then the node, then when I handle a node, 'prev' is the node that
    // ?    should come right after it in the flattened list. So I set node.right = prev,
    // ?    node.left = null, and prev = node. O(n) time, O(h) recursion."
    //
    // * DRY RUN ([1, 2, 5, 3, 4, null, 6]) reverse preorder: 6, 5, 4, 3, 2, 1
    //   6: right=null ; 5: right=6 ; 4: right=5 ; 3: right=4 ; 2: right=3, left=null ;
    //   1: right=2, left=null   -> 1-2-3-4-5-6
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    private static TreeNode prev;

    static void flattenRecursive(TreeNode root) {
        prev = null;
        rec(root);
    }

    private static void rec(TreeNode n) {
        if (n == null) return;
        rec(n.right);
        rec(n.left);
        n.right = prev;                              // next node in preorder
        n.left = null;
        prev = n;
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with a stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I simulate preorder with a stack: pop a node, push its right child then its left
    // ?    child. The node's next in preorder is whatever is now on top of the stack, so I set
    // ?    node.right = stack.peek() and node.left = null."
    //
    // * DRY RUN (tree [1, 2, 5, 3, 4, null, 6])
    //   A preorder walk with an explicit stack, rewiring each node's right pointer to
    //   whatever is next in preorder — which is exactly the stack's top after its own
    //   children have been pushed.
    //    pop | pushes (right first) | right := | stack after
    //     1  | 5, 2                 |    2     | [2, 5]
    //     2  | 4, 3                 |    3     | [3, 4, 5]
    //     3  | —                    |    4     | [4, 5]
    //     4  | —                    |    5     | [5]
    //     5  | 6                    |    6     | [6]
    //     6  | —                    |   null   | []
    //   -> the chain 1 -> 2 -> 3 -> 4 -> 5 -> 6, all through right pointers.
    //   Right is pushed before left so left is popped first, giving preorder. Reading
    //   st.peek() AFTER both pushes is what makes the rewiring correct: the top is then
    //   the node preorder visits next, whether that is this node's own left child or an
    //   ancestor's right subtree (as at node 4, whose successor 5 came from the root).
    //   cur.left = null must come after the children are pushed, or the left subtree
    //   would be lost.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static void flattenStack(TreeNode root) {
        if (root == null) return;
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root);
        while (!st.isEmpty()) {
            TreeNode cur = st.pop();
            if (cur.right != null) st.push(cur.right);
            if (cur.left != null) st.push(cur.left);
            cur.right = st.isEmpty() ? null : st.peek();   // next preorder node
            cur.left = null;
        }
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: Morris-style rewiring, O(1) space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For O(1) space: at each node with a left child, the left subtree must come before
    // ?    the right subtree in the flattened order. The rightmost node of the left subtree is
    // ?    the last one visited in it, so I attach the current right subtree to that
    // ?    rightmost node's right, move the left subtree into the right pointer, and clear
    // ?    left. Then I move to the right child and repeat. Each edge is walked a bounded
    // ?    number of times: O(n) time, O(1) space."
    //
    // * DRY RUN ([1, 2, 5, 3, 4, null, 6])
    //   at 1: rightmost of left (2-3-4) is 4 ; 4.right = 5 ; 1.right = 2 ; 1.left = null
    //   at 2: rightmost of left (3) is 3 ; 3.right = 4 ; 2.right = 3 ; 2.left = null
    //   at 3, 4, 5: no left children ; 5.right = 6 already
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void flatten(TreeNode root) {
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left != null) {
                TreeNode pre = cur.left;
                while (pre.right != null) pre = pre.right;   // rightmost of the left subtree
                pre.right = cur.right;                       // right subtree goes after it
                cur.right = cur.left;
                cur.left = null;
            }
            cur = cur.right;
        }
    }

    static String chain(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        for (TreeNode t = root; t != null; t = t.right) {
            sb.append(t.val).append(t.left != null ? "(left!)" : "").append(t.right != null ? " -> " : "");
        }
        return sb.toString();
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
        TreeNode a = build(1, 2, 5, 3, 4, null, 6), b = build(1, 2, 5, 3, 4, null, 6), c = build(1, 2, 5, 3, 4, null, 6);
        flattenRecursive(a);
        flattenStack(b);
        flatten(c);
        System.out.println(chain(a));
        System.out.println(chain(b));
        System.out.println(chain(c));   // 1 -> 2 -> 3 -> 4 -> 5 -> 6
    }
}
