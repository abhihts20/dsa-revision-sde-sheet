package a2z.m13_binarytrees.medium;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #326 Maximum Depth in BT
 * https://takeuforward.org/practice/dsa/maximum-depth-in-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Number of nodes on the longest root-to-leaf path.
 *     [3, 9, 20, null, null, 15, 7]  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT (the template for most tree problems): "Ask the children for their answer,
 * combine at the parent. depth(node) = 1 + max(depth(left), depth(right)); depth(null) = 0."
 * Approaches: recursive DFS O(n)/O(h); BFS counting levels O(n)/O(w).
 * =====================================================================================
 */
public class P326_MaxDepth {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive DFS (postorder: children first)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The depth of an empty tree is 0. Otherwise it's 1 for the current node plus the
    // ?    larger of the left and right subtree depths. Each node is visited once: O(n) time,
    // ?    O(h) recursion stack."
    //
    // * DRY RUN ([3, 9, 20, null, null, 15, 7])
    //   depth(9) = 1 ; depth(15) = depth(7) = 1 ; depth(20) = 1 + 1 = 2
    //   depth(3) = 1 + max(1, 2) = 3
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int maxDepth(TreeNode root) {
        if (root == null) return 0;
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }

    // =================================================================================
    // * APPROACH 2 — BFS: count the levels
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The depth equals the number of levels, so I run a level-order traversal and count
    // ?    how many levels I process. O(n) time, O(width) space, and no recursion, which
    // ?    avoids stack overflow on very deep trees."
    //
    // * DRY RUN (tree [3, 9, 20, null, null, 15, 7]: 3 with children 9 and 20, and 20
    //            with children 15 and 7)
    //   The `for (int i = q.size(); ...)` line freezes the level's width before the loop
    //   starts, so children enqueued during the level are not drained as part of it.
    //    levels | queue at the top | drains   | enqueues
    //      1    | [3]              | 3        | 9, 20
    //      2    | [9, 20]          | 9, 20    | 15, 7   (9 is a leaf)
    //      3    | [15, 7]          | 15, 7    | nothing
    //   queue is empty -> return levels = 3.
    //   Capturing q.size() first is the whole correctness argument. Reading q.size()
    //   inside the loop condition would see the queue growing as children are added and
    //   the "level" would never end — all three levels would collapse into one iteration
    //   and the count would come out as 1.
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static int maxDepthBfs(TreeNode root) {
        if (root == null) return 0;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int levels = 0;
        while (!q.isEmpty()) {
            levels++;
            for (int i = q.size(); i > 0; i--) {
                TreeNode cur = q.poll();
                if (cur.left != null) q.add(cur.left);
                if (cur.right != null) q.add(cur.right);
            }
        }
        return levels;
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
        TreeNode root = build(3, 9, 20, null, null, 15, 7);
        System.out.println(maxDepth(root) + " " + maxDepthBfs(root));   // 3 3
    }
}
