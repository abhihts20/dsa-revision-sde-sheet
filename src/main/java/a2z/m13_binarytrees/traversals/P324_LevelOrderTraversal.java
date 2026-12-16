package a2z.m13_binarytrees.traversals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #324 Level Order Traversal
 * https://takeuforward.org/practice/dsa/level-order-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Return node values level by level, left to right.
 *     root = [1, 2, 3, 4, 5]  ->  [[1], [2, 3], [4, 5]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. BFS with a QUEUE: FIFO means nodes come out in the order they were discovered,
 *    which is level by level.
 * 2. Grouping trick: "At the start of each level, queue.size() is exactly the number of
 *    nodes on that level. Process that many, enqueueing their children for the next level."
 * 3. Alternative: DFS passing the depth, appending to res.get(depth).
 * Approaches: BFS O(n) time / O(w) space (w = max width); DFS with depth O(n) / O(h).
 * =====================================================================================
 */
public class P324_LevelOrderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BFS with a queue, one level at a time
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put the root in a queue. While the queue isn't empty, I read its size; that's
    // ?    how many nodes are on the current level. I poll exactly that many, add their values
    // ?    to a level list, and enqueue their non-null children. Then I append the level
    // ?    list to the result. Every node enters and leaves the queue once: O(n) time, and
    // ?    the queue holds at most one level, O(width)."
    //
    // * DRY RUN
    //   queue [1]      size 1 -> level [1]      enqueue 2, 3
    //   queue [2, 3]   size 2 -> level [2, 3]   enqueue 4, 5
    //   queue [4, 5]   size 2 -> level [4, 5]
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();                     // nodes on this level
            List<Integer> level = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                TreeNode cur = q.poll();
                level.add(cur.val);
                if (cur.left != null) q.add(cur.left);
                if (cur.right != null) q.add(cur.right);
            }
            res.add(level);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — DFS carrying the depth
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With DFS, I pass the depth. When I reach a depth for the first time, I create a new
    // ?    list for it. Visiting left before right keeps each level ordered left to right.
    // ?    O(n) time and O(h) recursion space."
    //
    // * DRY RUN (tree [1, 2, 3, 4, 5], so 1 with children 2 and 3, and 2 with 4 and 5)
    //   Depth is carried down as a parameter, and res.get(depth) is the bucket for that
    //   level. A new bucket is appended the first time a depth is reached.
    //    call        | res.size() == depth ? | res after
    //    dfs(1, 0)   | 0 == 0 -> new bucket  | [[1]]
    //    dfs(2, 1)   | 1 == 1 -> new bucket  | [[1], [2]]
    //    dfs(4, 2)   | 2 == 2 -> new bucket  | [[1], [2], [4]]
    //    dfs(5, 2)   | 3 != 2 -> reuse       | [[1], [2], [4, 5]]
    //    dfs(3, 1)   | 3 != 1 -> reuse       | [[1], [2, 3], [4, 5]]
    //   -> [[1], [2, 3], [4, 5]], the same as BFS gives.
    //   Note the ORDER of arrival differs from BFS: node 4 lands in level 2 before node
    //   3 lands in level 1. The result is still correct because each node appends to its
    //   own depth's list, and within a level the left subtree is always visited first.
    //   Space is O(h) for the recursion rather than O(w) for a queue, which is the real
    //   trade — better on wide trees, worse on degenerate ones.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<List<Integer>> levelOrderDfs(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(root, 0, res);
        return res;
    }

    private static void dfs(TreeNode node, int depth, List<List<Integer>> res) {
        if (node == null) return;
        if (res.size() == depth) res.add(new ArrayList<>());   // first node seen at this depth
        res.get(depth).add(node.val);
        dfs(node.left, depth + 1, res);
        dfs(node.right, depth + 1, res);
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
        System.out.println(levelOrder(root) + " " + levelOrderDfs(root));   // [[1],[2,3],[4,5]] x2
    }
}
