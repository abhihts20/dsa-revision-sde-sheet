package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #339 Print root to leaf path in BT
 * https://takeuforward.org/practice/dsa/print-root-to-leaf-path-in-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Return every root-to-leaf path.
 *     [5, 3, 8, null, 4]  ->  [[5, 3, 4], [5, 8]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Backtracking DFS: append the node, if it's a leaf record a COPY of the path, recurse
 *  into the children, then remove the node (backtrack). Iterative alternative: a stack of
 *  (node, path-so-far)."
 * Complexity: O(n * h) time (copying paths at leaves), O(h) recursion.
 * =====================================================================================
 */
public class P339_RootToLeafPaths {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Backtracking DFS with one shared path list
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep one list for the current path. Entering a node, I append it. If it's a
    // ?    leaf, I save a copy of the path. Otherwise I recurse left and right. When
    // ?    returning, I remove the node so the list reflects the parent's path again. Every
    // ?    node is visited once; copying at leaves costs up to h each: O(n * h)."
    //
    // * DRY RUN ([5, 3, 8, null, 4])
    //   [5] -> [5,3] -> 3.left null ; [5,3,4] leaf -> record ; backtrack -> [5,3] -> [5]
    //   [5,8] leaf -> record
    //
    // * COMPLEXITY: Time O(n * h), Space O(h).
    // =================================================================================
    static List<List<Integer>> paths(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(root, new ArrayList<>(), res);
        return res;
    }

    private static void dfs(TreeNode n, List<Integer> path, List<List<Integer>> res) {
        if (n == null) return;
        path.add(n.val);
        if (n.left == null && n.right == null) {
            res.add(new ArrayList<>(path));          // leaf: snapshot the path
        } else {
            dfs(n.left, path, res);
            dfs(n.right, path, res);
        }
        path.remove(path.size() - 1);                // backtrack
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with a stack of (node, path)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, each stack entry holds a node and a copy of the path to it. Popping a
    // ?    leaf records its path; otherwise I push the children with extended copies, right
    // ?    first so the left paths come out first."
    //
    // * DRY RUN (tree [5, 3, 8, null, 4]: 5 with children 3 and 8, and 3 with only a
    //            right child 4)
    //   Each stack entry carries the node AND the path taken to reach it, so no
    //   backtracking is needed — the path is copied on every push.
    //    pop | path so far | action
    //     5  | [5]         | not a leaf -> push (8, [5,8]) then (3, [5,3])
    //     3  | [5, 3]      | not a leaf -> push (4, [5,3,4])
    //     4  | [5, 3, 4]   | LEAF -> record
    //     8  | [5, 8]      | LEAF -> record
    //   -> [[5,3,4], [5,8]].
    //   Right is pushed BEFORE left so that left comes off the stack first, matching the
    //   recursive version's left-to-right output order.
    //   The cost of avoiding backtracking is copying: each push duplicates the whole
    //   path, so this is O(n * h) in time and space where the recursive version is O(h)
    //   extra — it adds to the path, recurses, then removes. Worth stating as the
    //   trade rather than presenting this as strictly better.
    //
    // * COMPLEXITY: Time O(n * h), Space O(n * h) for stored paths.
    // =================================================================================
    static List<List<Integer>> pathsIterative(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, new ArrayList<>(List.of(root.val))});
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0];
            @SuppressWarnings("unchecked") List<Integer> p = (List<Integer>) top[1];
            if (n.left == null && n.right == null) { res.add(p); continue; }
            if (n.right != null) { List<Integer> r = new ArrayList<>(p); r.add(n.right.val); st.push(new Object[]{n.right, r}); }
            if (n.left != null) { List<Integer> l = new ArrayList<>(p); l.add(n.left.val); st.push(new Object[]{n.left, l}); }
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
        TreeNode root = build(5, 3, 8, null, 4);
        System.out.println(paths(root) + " " + pathsIterative(root));   // [[5,3,4],[5,8]] x2
    }
}
