package a2z.m13_binarytrees.traversals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #321 Inorder Traversal
 * https://takeuforward.org/practice/dsa/inorder-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Return the inorder traversal (LEFT, ROOT, RIGHT).
 *     root = [1, 2, 3, 4, 5]          1
 *                                    / \
 *                                   2   3        ->  [4, 2, 5, 1, 3]
 *                                  / \
 *                                 4   5
 *
 * -------------------------------------------------------------------------------------
 * TREE TRAVERSAL BASICS TO SAY IN AN INTERVIEW (applies to #321-#325)
 * -------------------------------------------------------------------------------------
 *   - DFS orders differ only in WHEN the root is visited: pre (before children), in
 *     (between), post (after).
 *   - Inorder of a BST gives values in SORTED order (used heavily in the BST module).
 *   - Recursive: O(n) time, O(h) stack (h = height; O(n) worst for a skewed tree).
 *   - Iterative: simulate the call stack explicitly. Morris traversal (#350) gives O(1)
 *     space.
 *
 * Approaches at a glance:
 *    | Approach              | Time | Space |
 *    |-----------------------|------|-------|
 *    | Recursive             | O(n) | O(h)  |
 *    | Iterative with stack  | O(n) | O(h)  |
 *    | Morris (see #350)     | O(n) | O(1)  |
 * =====================================================================================
 */
public class P321_InorderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Inorder means: traverse the left subtree, visit the node, traverse the right
    // ?    subtree. The base case is a null node. Each node is visited once: O(n) time, and
    // ?    the recursion depth is the tree height h."
    //
    // * DRY RUN (tree above)
    //   in(1) -> in(2) -> in(4): left null, visit 4, right null
    //                     visit 2
    //                     in(5): visit 5
    //            visit 1
    //            in(3): visit 3                    -> [4, 2, 5, 1, 3]
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> inorderRecursive(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, res);
        return res;
    }

    private static void dfs(TreeNode node, List<Integer> res) {
        if (node == null) return;
        dfs(node.left, res);                         // LEFT
        res.add(node.val);                           // ROOT
        dfs(node.right, res);                        // RIGHT
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with an explicit stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, I keep going left and push every node on the way, since those nodes
    // ?    must wait until their left subtree is done. When I can't go left any more, I pop a
    // ?    node, visit it, and move to its right child, then repeat the 'go left' step from
    // ?    there. I stop when the current pointer is null and the stack is empty. O(n) time,
    // ?    O(h) space."
    //
    // * DRY RUN
    //   push 1, 2, 4 -> pop 4 (visit), right null
    //   pop 2 (visit) -> go to 5: push 5 -> pop 5 (visit)
    //   pop 1 (visit) -> go to 3: push 3 -> pop 3 (visit)      -> [4, 2, 5, 1, 3]
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> inorderIterative(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) {                    // go as far left as possible
                st.push(cur);
                cur = cur.left;
            }
            cur = st.pop();                          // leftmost unvisited node
            res.add(cur.val);
            cur = cur.right;                         // then its right subtree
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
        System.out.println(inorderRecursive(root) + " " + inorderIterative(root));   // [4, 2, 5, 1, 3] x2
    }
}
