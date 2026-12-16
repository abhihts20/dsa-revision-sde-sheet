package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * =====================================================================================
 * #342 Print all nodes at a distance of K in BT
 * https://takeuforward.org/practice/dsa/print-all-nodes-at-a-distance-of-k-in-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Values of all nodes exactly k edges from the target (any order).
 *     [1, 2, 3, 4, 5], target = 2, k = 2  ->  [3]     (2 -> 1 -> 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The difficulty: distance can go UPWARD through the parent, but nodes only point down.
 * 2. Optimal: "Turn the tree into an undirected graph by recording each node's PARENT
 *    (one BFS/DFS). Then BFS from the target, moving to left, right and parent, with a
 *    visited set, for exactly k levels."
 * 3. Alternative (no parent map): DFS returning the distance to the target, and from each
 *    ancestor collect nodes at depth k - dist on the OTHER side. O(n) but trickier.
 * Complexity: O(n) time, O(n) space.
 * =====================================================================================
 */
public class P342_NodesAtDistanceK {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Parent map + BFS from the target (Striver)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I traverse the tree once and store each node's parent in a HashMap. Now each
    // ?    node has up to three neighbours: left, right and parent. I run a BFS from the
    // ?    target, level by level, marking visited nodes so I don't go back. After k levels,
    // ?    the nodes in the queue are exactly the ones at distance k. O(n) time and space."
    //
    // * DRY RUN ([1, 2, 3, 4, 5], target 2, k 2)
    //   parents: 2->1, 3->1, 4->2, 5->2
    //   level 0: [2]
    //   level 1: neighbours of 2: 4, 5, parent 1   -> [4, 5, 1]
    //   level 2: 4, 5 have no new neighbours ; 1 -> 3 (2 visited) -> [3]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static List<Integer> distanceK(TreeNode root, TreeNode target, int k) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {                       // record parents
            TreeNode cur = q.poll();
            if (cur.left != null) { parent.put(cur.left, cur); q.add(cur.left); }
            if (cur.right != null) { parent.put(cur.right, cur); q.add(cur.right); }
        }
        Set<TreeNode> visited = new HashSet<>();
        q.add(target);
        visited.add(target);
        for (int dist = 0; dist < k && !q.isEmpty(); dist++) {   // expand k levels
            for (int i = q.size(); i > 0; i--) {
                TreeNode cur = q.poll();
                for (TreeNode nb : new TreeNode[]{cur.left, cur.right, parent.get(cur)}) {
                    if (nb != null && visited.add(nb)) q.add(nb);
                }
            }
        }
        List<Integer> res = new ArrayList<>();
        for (TreeNode n : q) res.add(n.val);
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — DFS without a parent map
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without extra maps: a DFS returns the distance from the current node down to the
    // ?    target, or -1 if the target isn't below it. At the target I collect the nodes
    // ?    exactly k below it. At an ancestor that is d edges above the target, the ancestor
    // ?    itself counts if d == k; otherwise I collect nodes at depth k - d - 1 in its OTHER
    // ?    subtree. O(n) time, O(h) space."
    //
    // * DRY RUN (tree [1, 2, 3, 4, 5], target = node 2, k = 2)
    //   find() returns the distance from the current node DOWN to the target, or -1 if
    //   the target is not in this subtree. On the way back up, each ancestor uses that
    //   distance to reach into its other subtree.
    //    node | situation
    //     2   | IS the target -> collectDown(2, k = 2) finds nothing (subtree only
    //         |   reaches depth 1), returns 0
    //     1   | target was in the left at distance l = 0, so node 1 is l + 1 = 1 edge
    //         |   from the target. 1 != k, so look k - l - 2 = 0 levels into the RIGHT
    //         |   subtree -> collectDown(3, 0) adds 3
    //   -> [3]. Node 3 is two edges from node 2, via the root.
    //   The arithmetic k - l - 2 is the part to explain: getting from the target to
    //   node n costs l + 1 edges, then stepping into the other child costs 1 more, so
    //   k - (l + 1) - 1 levels remain to descend.
    //   This avoids building a parent map, at the cost of being much harder to reason
    //   about — the BFS-with-parents version is the one to write under time pressure.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<Integer> distanceKDfs(TreeNode root, TreeNode target, int k) {
        List<Integer> res = new ArrayList<>();
        find(root, target, k, res);
        return res;
    }

    private static int find(TreeNode n, TreeNode target, int k, List<Integer> res) {
        if (n == null) return -1;
        if (n == target) {
            collectDown(n, k, res);
            return 0;
        }
        int l = find(n.left, target, k, res);
        if (l != -1) {                               // target in the left subtree, l+1 edges below n
            if (l + 1 == k) res.add(n.val);
            else collectDown(n.right, k - l - 2, res);
            return l + 1;
        }
        int r = find(n.right, target, k, res);
        if (r != -1) {
            if (r + 1 == k) res.add(n.val);
            else collectDown(n.left, k - r - 2, res);
            return r + 1;
        }
        return -1;
    }

    private static void collectDown(TreeNode n, int depth, List<Integer> res) {
        if (n == null || depth < 0) return;
        if (depth == 0) { res.add(n.val); return; }
        collectDown(n.left, depth - 1, res);
        collectDown(n.right, depth - 1, res);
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
        System.out.println(distanceK(root, find(root, 2), 2) + " " + distanceKDfs(root, find(root, 2), 2));   // [3] [3]
        TreeNode r2 = build(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        System.out.println(distanceK(r2, find(r2, 5), 2) + " " + distanceKDfs(r2, find(r2, 5), 2));           // [7,4,1] in some order
    }
}
