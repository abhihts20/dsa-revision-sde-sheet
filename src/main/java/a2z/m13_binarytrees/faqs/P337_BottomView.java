package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * #337 Bottom view of BT
 * https://takeuforward.org/practice/dsa/bottom-view-of-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Nodes visible from below, leftmost column first (ties at the same column and level:
 *   take the LATER one in level order).
 *     [1, 2, 3, 4, 5, 6, 7]  ->  [4, 2, 6, 3, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Mirror of Top View: BFS but OVERWRITE the column every time, so the last (deepest,
 *  and on ties the rightmost in level order) node wins."
 * Approaches: BFS overwrite O(n log n); DFS keeping the deepest (>= depth) per column.
 * =====================================================================================
 */
public class P337_BottomView {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — DFS keeping the deepest node per column
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each column I keep the node with the greatest depth. With DFS, the tie-break
    // ?    for equal depth must match level order, where the later node is the right one;
    // ?    visiting left before right and replacing on depth >= gives that."
    //
    // * DRY RUN (tree [1, 2, 3, 4, 5, 6, 7] — a perfect tree of 7 nodes)
    //   Same structure as Top View with the comparison flipped: the DEEPEST node in each
    //   column wins, so the view is from below.
    //    node | depth | col | action
    //     1   |   0   |  0  | new column -> {0: (0,1)}
    //     2   |   1   | -1  | new column -> {-1: (1,2)}
    //     4   |   2   | -2  | new column -> {-2: (2,4)}
    //     5   |   2   |  0  | 2 >= 0 -> REPLACE node 1 with 5
    //     3   |   1   |  1  | new column -> {1: (1,3)}
    //     6   |   2   |  0  | 2 >= 2 -> REPLACE node 5 with 6
    //     7   |   2   |  2  | new column -> {2: (2,7)}
    //   -> [4, 2, 6, 3, 7].
    //   The comparison is `>=`, not `>`, and that is deliberate: 5 and 6 are both at
    //   depth 2 in column 0, and the later one in traversal order must win. With a
    //   strict `>` the answer would be 5, which is wrong — the bottom view takes the
    //   rightmost of the deepest, and DFS reaches 6 after 5.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static List<Integer> bottomViewDfs(TreeNode root) {
        TreeMap<Integer, int[]> map = new TreeMap<>();   // col -> {depth, val}
        dfs(root, 0, 0, map);
        List<Integer> res = new ArrayList<>();
        for (int[] v : map.values()) res.add(v[1]);
        return res;
    }

    private static void dfs(TreeNode n, int depth, int col, TreeMap<Integer, int[]> map) {
        if (n == null) return;
        int[] cur = map.get(col);
        if (cur == null || depth >= cur[0]) map.put(col, new int[]{depth, n.val});   // deeper (or later) wins
        dfs(n.left, depth + 1, col - 1, map);
        dfs(n.right, depth + 1, col + 1, map);
    }

    // =================================================================================
    // * APPROACH 2 — BFS, overwrite each column
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In a level-order traversal with columns, I simply overwrite map[col] for every
    // ?    node. Level order visits deeper nodes later, so the final value in each column is
    // ?    the bottom-most, and among nodes on the same level the later one, as required."
    //
    // * DRY RUN ([1, 2, 3, 4, 5, 6, 7])
    //   col 0: 1 -> overwritten by 5 -> overwritten by 6
    //   col -2: 4 ; col -1: 2 ; col 1: 3 ; col 2: 7
    //   -> [4, 2, 6, 3, 7]
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static List<Integer> bottomView(TreeNode root) {
        Map<Integer, Integer> map = new TreeMap<>();
        Queue<Object[]> q = new ArrayDeque<>();
        if (root != null) q.add(new Object[]{root, 0});
        while (!q.isEmpty()) {
            Object[] cur = q.poll();
            TreeNode n = (TreeNode) cur[0];
            int col = (int) cur[1];
            map.put(col, n.val);                     // later nodes overwrite earlier ones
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
        TreeNode root = build(1, 2, 3, 4, 5, 6, 7);
        System.out.println(bottomViewDfs(root) + " " + bottomView(root));   // [4, 2, 6, 3, 7] x2
    }
}
