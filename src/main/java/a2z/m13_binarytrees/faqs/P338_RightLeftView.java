package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #338 Right/Left View of BT
 * https://takeuforward.org/practice/dsa/right-left-view-of-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Values seen standing on the RIGHT side, top to bottom (left view = mirror).
 *     [1, 2, 3, 4]  ->  right view [1, 3, 4] ; left view [1, 2, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. BFS: the LAST node of each level is the right view (the first is the left view).
 * 2. DFS (elegant): visit RIGHT child first, carrying the depth; the first node reached at
 *    each new depth (res.size() == depth) is visible from the right. Left view: visit left
 *    first.
 * Approaches: BFS O(n)/O(w); reverse-preorder DFS O(n)/O(h).
 * =====================================================================================
 */
public class P338_RightLeftView {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BFS: last node of each level
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In a level-order traversal, the rightmost node of each level is the last one I
    // ?    poll for that level, so I record it. O(n) time, O(width) space."
    // * DRY RUN ([1,2,3,4]): levels [1], [2,3], [4] -> last of each: 1, 3, 4
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static List<Integer> rightViewBfs(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                TreeNode cur = q.poll();
                if (i == size - 1) res.add(cur.val); // last node of this level
                if (cur.left != null) q.add(cur.left);
                if (cur.right != null) q.add(cur.right);
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — DFS, right child first, first node per depth
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With DFS, I visit the right subtree before the left and pass the depth. The first
    // ?    time I reach a depth I haven't recorded yet, when the result size equals the
    // ?    depth, that node is the rightmost at that depth, so I add it. For the left view I
    // ?    just visit the left child first. O(n) time, O(h) space."
    //
    // * DRY RUN ([1, 2, 3, 4]) right-first
    //   1 depth 0 -> add 1 ; 3 depth 1 -> add 3 ; 2 depth 1 -> skip ; 4 depth 2 -> add 4
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> rightView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, 0, res, true);
        return res;
    }

    static List<Integer> leftView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        dfs(root, 0, res, false);
        return res;
    }

    private static void dfs(TreeNode n, int depth, List<Integer> res, boolean rightFirst) {
        if (n == null) return;
        if (res.size() == depth) res.add(n.val);     // first node seen at this depth
        if (rightFirst) {
            dfs(n.right, depth + 1, res, true);
            dfs(n.left, depth + 1, res, true);
        } else {
            dfs(n.left, depth + 1, res, false);
            dfs(n.right, depth + 1, res, false);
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
        TreeNode root = build(1, 2, 3, 4);
        System.out.println(rightViewBfs(root) + " " + rightView(root) + " left=" + leftView(root));   // [1,3,4] [1,3,4] left=[1,2,4]
    }
}
