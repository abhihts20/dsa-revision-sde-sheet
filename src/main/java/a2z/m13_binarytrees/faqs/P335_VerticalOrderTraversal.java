package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * #335 Vertical Order Traversal
 * https://takeuforward.org/practice/dsa/vertical-order-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Root at (row 0, col 0); left child (row+1, col-1); right child (row+1, col+1). Return
 *   values column by column (left to right), top to bottom, SORTING values that share the
 *   same (row, col).
 *     [1, 2, 3, 4, 5, 6, 7]  ->  [[4], [2], [1, 5, 6], [3], [7]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Data structure choice: TreeMap<col, TreeMap<row, PriorityQueue<val>>>.
 *    - outer TreeMap: columns sorted left to right
 *    - inner TreeMap: rows sorted top to bottom
 *    - PriorityQueue: ties at the same (row, col) sorted by value
 * 2. Fill with ANY traversal (BFS shown) carrying (node, row, col).
 * 3. Alternative: collect triples (col, row, val), sort once, then group by column.
 * Complexity: O(n log n) time, O(n) space for both approaches.
 * =====================================================================================
 */
public class P335_VerticalOrderTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Collect (col, row, val) triples, sort, group
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I traverse the tree recording (column, row, value) for every node. Sorting those
    // ?    triples by column, then row, then value gives exactly the required order; I then
    // ?    group consecutive entries with the same column. O(n log n)."
    //
    // * DRY RUN (tree [1, 2, 3, 4, 5, 6, 7] — a perfect tree of 7 nodes)
    //   Every node is recorded as (column, row, value), with column decreasing left and
    //   increasing right. Sorted by column, then row, then value:
    //    (col, row, val)
    //    (-2, 2, 4)
    //    (-1, 1, 2)
    //    ( 0, 0, 1)
    //    ( 0, 2, 5)
    //    ( 0, 2, 6)
    //    ( 1, 1, 3)
    //    ( 2, 2, 7)
    //   Grouping consecutive equal columns -> [[4], [2], [1, 5, 6], [3], [7]].
    //   Column 0 is the case that makes this problem awkward: node 1 sits there at row 0,
    //   and BOTH 5 (right child of 2) and 6 (left child of 3) land there at row 2. The
    //   three-key sort is what orders them — same column, same row, so the VALUE breaks
    //   the tie and 5 precedes 6.
    //   Without that third key the output would depend on traversal order, which is why
    //   the problem statement specifies it explicitly.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static List<List<Integer>> verticalSort(TreeNode root) {
        List<int[]> triples = new ArrayList<>();
        collect(root, 0, 0, triples);
        triples.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] != b[1] ? a[1] - b[1] : a[2] - b[2]);
        List<List<Integer>> res = new ArrayList<>();
        Integer prevCol = null;
        for (int[] t : triples) {
            if (prevCol == null || t[0] != prevCol) {
                res.add(new ArrayList<>());          // new column
                prevCol = t[0];
            }
            res.get(res.size() - 1).add(t[2]);
        }
        return res;
    }

    private static void collect(TreeNode n, int row, int col, List<int[]> out) {
        if (n == null) return;
        out.add(new int[]{col, row, n.val});
        collect(n.left, row + 1, col - 1, out);
        collect(n.right, row + 1, col + 1, out);
    }

    // =================================================================================
    // * APPROACH 2 — BFS into TreeMap<col, TreeMap<row, PriorityQueue>>
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I do a BFS where each queue entry carries the node, its row and its column. I
    // ?    insert the value into a nested map keyed by column, then row, with a min-heap for
    // ?    values that land on the same row and column. Because TreeMaps keep keys sorted,
    // ?    reading columns left to right, rows top to bottom, and polling each heap gives
    // ?    the answer directly. O(n log n)."
    //
    // * DRY RUN ([1, 2, 3, 4, 5, 6, 7])
    //   1 (0,0) ; 2 (1,-1) ; 3 (1,1) ; 4 (2,-2) ; 5 (2,0) ; 6 (2,0) ; 7 (2,2)
    //   col -2: [4] ; col -1: [2] ; col 0: row0 [1], row2 [5,6] -> [1,5,6] ; col 1: [3] ; col 2: [7]
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static List<List<Integer>> verticalTraversal(TreeNode root) {
        TreeMap<Integer, TreeMap<Integer, PriorityQueue<Integer>>> map = new TreeMap<>();
        Queue<Object[]> q = new ArrayDeque<>();      // {node, row, col}
        if (root != null) q.add(new Object[]{root, 0, 0});
        while (!q.isEmpty()) {
            Object[] cur = q.poll();
            TreeNode n = (TreeNode) cur[0];
            int row = (int) cur[1], col = (int) cur[2];
            map.computeIfAbsent(col, c -> new TreeMap<>())
               .computeIfAbsent(row, r -> new PriorityQueue<>())
               .add(n.val);
            if (n.left != null) q.add(new Object[]{n.left, row + 1, col - 1});
            if (n.right != null) q.add(new Object[]{n.right, row + 1, col + 1});
        }
        List<List<Integer>> res = new ArrayList<>();
        for (TreeMap<Integer, PriorityQueue<Integer>> rows : map.values()) {
            List<Integer> column = new ArrayList<>();
            for (PriorityQueue<Integer> pq : rows.values()) {
                while (!pq.isEmpty()) column.add(pq.poll());   // sorted within (row, col)
            }
            res.add(column);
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
        TreeNode root = build(1, 2, 3, 4, 5, 6, 7);
        System.out.println(verticalSort(root) + " " + verticalTraversal(root));   // [[4],[2],[1,5,6],[3],[7]] x2
    }
}
