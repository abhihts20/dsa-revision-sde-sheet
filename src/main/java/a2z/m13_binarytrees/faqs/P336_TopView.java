package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * #336 Top View of BT
 * https://takeuforward.org/practice/dsa/top-view-of-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Nodes visible from above, ordered by column left to right.
 *     [1, 2, 3, null, 4, null, 5]  ->  [2, 1, 3, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Top view = for each vertical column, the FIRST node met by a BFS (smallest
 * depth). BFS naturally visits shallower nodes first, so record a column only if it's
 * not yet in the map."
 * Pitfall to mention: plain DFS can visit a deeper node first; with DFS you must also store
 * the depth and keep the shallowest.
 * Approaches: BFS + TreeMap O(n log n) (O(n) with min/max column tracking + array);
 *             DFS with (depth) comparison O(n log n).
 * =====================================================================================
 */
public class P336_TopView {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — DFS storing (depth, value) per column, keep the shallowest
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With DFS, for each column I keep the node with the smallest depth seen so far. A
    // ?    node replaces the stored one only if it's strictly shallower. After the traversal,
    // ?    reading the TreeMap in column order gives the top view."
    //
    // * DRY RUN (tree [1, 2, 3, null, 4, null, 5]: 1 with children 2 and 3; 2 has only
    //            a right child 4; 3 has only a right child 5)
    //   One entry per column, keeping whichever node is SHALLOWEST — that is the one
    //   visible from above.
    //    node | depth | col | map before      | action
    //     1   |   0   |  0  | {}              | new column -> {0: (0,1)}
    //     2   |   1   | -1  | {0}             | new column -> {-1: (1,2)}
    //     4   |   2   |  0  | {-1, 0}         | 2 < 0 ? no -> KEEP node 1
    //     3   |   1   |  1  | {-1, 0}         | new column -> {1: (1,3)}
    //     5   |   2   |  2  | {-1, 0, 1}      | new column -> {2: (2,5)}
    //   TreeMap orders the columns -1, 0, 1, 2 -> [2, 1, 3, 5].
    //   Node 4 is the interesting one: it shares column 0 with the root but sits two
    //   levels down, so it is hidden. The strict `depth < cur[0]` is what enforces that.
    //   A TreeMap is used rather than a HashMap so the columns come out sorted without
    //   a separate pass, which matters because DFS visits columns out of order.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static List<Integer> topViewDfs(TreeNode root) {
        TreeMap<Integer, int[]> map = new TreeMap<>();   // col -> {depth, val}
        dfs(root, 0, 0, map);
        List<Integer> res = new ArrayList<>();
        for (int[] v : map.values()) res.add(v[1]);
        return res;
    }

    private static void dfs(TreeNode n, int depth, int col, TreeMap<Integer, int[]> map) {
        if (n == null) return;
        int[] cur = map.get(col);
        if (cur == null || depth < cur[0]) map.put(col, new int[]{depth, n.val});   // shallower wins
        dfs(n.left, depth + 1, col - 1, map);
        dfs(n.right, depth + 1, col + 1, map);
    }

    // =================================================================================
    // * APPROACH 2 — BFS: first node seen in each column
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I do a level-order traversal carrying each node's column. The first time a column
    // ?    appears, that node is the topmost in that column, so I store it and never
    // ?    overwrite it. At the end I output columns from left to right."
    //
    // * DRY RUN ([1, 2, 3, null, 4, null, 5])
    //   1 col 0 -> store ; 2 col -1 -> store ; 3 col 1 -> store
    //   4 col 0 -> already has 1 -> skip ; 5 col 2 -> store
    //   columns -1, 0, 1, 2 -> [2, 1, 3, 5]
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static List<Integer> topView(TreeNode root) {
        Map<Integer, Integer> map = new TreeMap<>();
        Queue<Object[]> q = new ArrayDeque<>();
        if (root != null) q.add(new Object[]{root, 0});
        while (!q.isEmpty()) {
            Object[] cur = q.poll();
            TreeNode n = (TreeNode) cur[0];
            int col = (int) cur[1];
            map.putIfAbsent(col, n.val);             // first (topmost) node in this column
            if (n.left != null) q.add(new Object[]{n.left, col - 1});
            if (n.right != null) q.add(new Object[]{n.right, col + 1});
        }
        return new ArrayList<>(map.values());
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
        TreeNode root = build(1, 2, 3, null, 4, null, 5);
        System.out.println(topViewDfs(root) + " " + topView(root));   // [2, 1, 3, 5] x2
    }
}
