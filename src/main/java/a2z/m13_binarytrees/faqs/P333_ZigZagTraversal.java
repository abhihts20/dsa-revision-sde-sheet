package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #333 Zig Zag or Spiral Traversal
 * https://takeuforward.org/practice/dsa/zig-zag-or-spiral-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Level order with alternating direction (L->R, R->L, ...).
 *     [3, 9, 20, null, null, 15, 7]  ->  [[3], [20, 9], [15, 7]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Standard BFS level order plus a direction flag. Approach 1: collect each level, then
 *  reverse every other level. Approach 2: avoid the reverse by writing values into the
 *  level from the front or the back (a deque / index placement)."
 * Both O(n) time, O(w) space; the second skips the reversal work.
 * =====================================================================================
 */
public class P333_ZigZagTraversal {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BFS, reverse alternate levels
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I do a normal level-order traversal. I keep a flag that flips after every level;
    // ?    when it says right-to-left, I reverse that level's list before adding it. O(n)
    // ?    time, since each level is reversed once."
    //
    // * DRY RUN (tree [3, 9, 20, null, null, 15, 7])
    //   A plain level-order BFS, with every second level reversed after it is collected.
    //    level | collected left-to-right | leftToRight | emitted
    //      0   | [3]                     | true        | [3]
    //      1   | [9, 20]                 | false       | [20, 9]   (reversed)
    //      2   | [15, 7]                 | true        | [15, 7]
    //   -> [[3], [20, 9], [15, 7]].
    //   Level 2 holds 15 and 7, the children of 20 — node 9 is a leaf, so the third
    //   level is narrower than the second.
    //   Collecting then reversing costs an extra O(w) per level. The alternative uses a
    //   deque and inserts at the front on odd levels, avoiding the second pass; both are
    //   O(n) overall, so this version is the one to write unless asked to avoid the
    //   reverse.
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static List<List<Integer>> zigzagReverse(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        boolean leftToRight = true;
        while (!q.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            for (int i = q.size(); i > 0; i--) {
                TreeNode cur = q.poll();
                level.add(cur.val);
                if (cur.left != null) q.add(cur.left);
                if (cur.right != null) q.add(cur.right);
            }
            if (!leftToRight) Collections.reverse(level);
            res.add(level);
            leftToRight = !leftToRight;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BFS, place each value at the correct end (no reverse)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of reversing, I add each polled value at the end of the level list when
    // ?    going left-to-right, and at the front when going right-to-left, using a
    // ?    LinkedList so both are O(1). The queue order stays the same; only placement
    // ?    changes."
    //
    // * DRY RUN ([3, 9, 20, null, null, 15, 7])
    //   level 0 L->R: [3]
    //   level 1 R->L: poll 9 -> addFirst [9] ; poll 20 -> addFirst [20, 9]
    //   level 2 L->R: [15, 7]
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static List<List<Integer>> zigzag(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        boolean leftToRight = true;
        while (!q.isEmpty()) {
            LinkedList<Integer> level = new LinkedList<>();
            for (int i = q.size(); i > 0; i--) {
                TreeNode cur = q.poll();
                if (leftToRight) level.addLast(cur.val);
                else level.addFirst(cur.val);        // build this level backwards
                if (cur.left != null) q.add(cur.left);
                if (cur.right != null) q.add(cur.right);
            }
            res.add(level);
            leftToRight = !leftToRight;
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
        TreeNode root = build(3, 9, 20, null, null, 15, 7);
        System.out.println(zigzagReverse(root) + " " + zigzag(root));   // [[3],[20,9],[15,7]] x2
    }
}
