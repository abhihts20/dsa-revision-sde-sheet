package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * =====================================================================================
 * #343 Minimum time taken to burn the BT from a given Node
 * https://takeuforward.org/practice/dsa/minimum-time-taken-to-burn-the-bt-from-a-given-node
 * =====================================================================================
 *
 * PROBLEM
 *   Fire starts at target; each second it spreads to every burning node's parent and
 *   children. Return the time to burn the whole tree.
 *     [1, 2, 3, 4, 5], target = 4  ->  3     (4 -> 2 -> {1,5} -> 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Reframe: "Answer = the distance from target to the FARTHEST node, treating the tree
 *    as an undirected graph." Same machinery as #342.
 * 2. Approach 1: parent map + multi-direction BFS from the target, counting levels.
 * 3. Approach 2: one DFS. At each ancestor that is d edges above the target, the
 *    farthest node through it is d + height(the OTHER subtree). Also consider the depth
 *    below the target. O(n), no extra map.
 * Complexity: O(n) time; BFS O(n) space, DFS O(h) space.
 * =====================================================================================
 */
public class P343_MinTimeToBurnTree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Parent map + BFS (level count)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I record each node's parent so fire can spread upward too. Then I BFS from the
    // ?    target over left, right and parent edges with a visited set. Each BFS level is one
    // ?    second; I count the levels during which the fire reached at least one new node.
    // ?    That's the burn time. O(n) time and space."
    //
    // * DRY RUN ([1, 2, 3, 4, 5], target 4)
    //   t=0: {4}
    //   t=1: {2}          (parent of 4)
    //   t=2: {5, 1}       (children/parent of 2)
    //   t=3: {3}          (child of 1)  -> nothing new afterwards -> 3 seconds
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int burnTimeBfs(TreeNode root, TreeNode target) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode cur = q.poll();
            if (cur.left != null) { parent.put(cur.left, cur); q.add(cur.left); }
            if (cur.right != null) { parent.put(cur.right, cur); q.add(cur.right); }
        }
        Set<TreeNode> burnt = new HashSet<>();
        q.add(target);
        burnt.add(target);
        int time = 0;
        while (!q.isEmpty()) {
            boolean spread = false;
            for (int i = q.size(); i > 0; i--) {
                TreeNode cur = q.poll();
                for (TreeNode nb : new TreeNode[]{cur.left, cur.right, parent.get(cur)}) {
                    if (nb != null && burnt.add(nb)) {
                        q.add(nb);
                        spread = true;
                    }
                }
            }
            if (spread) time++;                      // a new second only if the fire grew
        }
        return time;
    }

    // =================================================================================
    // * APPROACH 2 — Single DFS (distance to target + heights)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In one DFS, each call returns the height of its subtree, and also tells whether
    // ?    the target is below it and at what distance (I encode that as a negative value).
    // ?    At the target, the answer is at least its own subtree height. At an ancestor that
    // ?    is d edges above the target, the fire reaches the far side of that ancestor in d
    // ?    plus the height of the other subtree, so I update the answer with that. O(n) time,
    // ?    O(h) space, no maps."
    //
    // * DRY RUN (tree [1, 2, 3, 4, 5], fire starts at node 4)
    //   One DFS returns either a plain height (non-negative) or a NEGATIVE encoding of
    //   "the target is this far below me": -1 means distance 0, -2 means distance 1, and
    //   so on. That lets a single return value carry both facts.
    //    node | returns | reasoning
    //     4   |   -1    | IS the target; burns down 0 levels, best = 0
    //     5   |    1    | ordinary height, no target below
    //     2   |   -2    | target is 1 edge below (d = 1); across node 2 into the right
    //         |         |   subtree is d + height(right) = 1 + 1 = 2 -> best = 2
    //     3   |    1    | ordinary height
    //     1   |   -3    | target is 2 edges below (d = 2); across the root into the
    //         |         |   right subtree is 2 + 1 = 3 -> best = 3
    //   -> 3 minutes.
    //   The encoding is what makes one pass enough: without it you need a parent map and
    //   a separate BFS from the target. The cost is readability — `return l - 1` looks
    //   arbitrary until you see that it means "one edge further from the target than my
    //   child was".
    //   Every candidate answer is "distance from target up to some node, plus the height
    //   of that node's OTHER subtree", which is why best is updated at each ancestor.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int burnTimeDfs(TreeNode root, TreeNode target) {
        int[] best = {0};
        dfs(root, target, best);
        return best[0];
    }

    // Returns: height (>= 0) if target not in subtree; -(dist+1) if target is dist edges below.
    private static int dfs(TreeNode n, TreeNode target, int[] best) {
        if (n == null) return 0;
        int l = dfs(n.left, target, best);
        int r = dfs(n.right, target, best);
        if (n == target) {
            best[0] = Math.max(best[0], Math.max(l, r));   // burn downward from the target
            return -1;                                     // distance 0, encoded
        }
        if (l < 0) {                                       // target on the left
            int d = -l;                                    // edges from target to n
            best[0] = Math.max(best[0], d + r);            // across n into the right subtree
            return l - 1;
        }
        if (r < 0) {
            int d = -r;
            best[0] = Math.max(best[0], d + l);
            return r - 1;
        }
        return 1 + Math.max(l, r);                         // plain height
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
        System.out.println(burnTimeBfs(root, find(root, 4)) + " " + burnTimeDfs(root, find(root, 4)));   // 3 3
        TreeNode r2 = build(1, 2, 3, 4, null, 5, 6, null, 7);
        System.out.println(burnTimeBfs(r2, find(r2, 1)) + " " + burnTimeDfs(r2, find(r2, 1)));             // 3 3
    }
}
