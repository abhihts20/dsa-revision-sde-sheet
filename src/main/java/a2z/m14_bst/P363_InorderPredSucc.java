package a2z.m14_bst;

import java.util.Arrays;

/**
 * =====================================================================================
 * #363 Inorder successor and predecessor in BST
 * https://takeuforward.org/practice/dsa/inorder-successor-and-predecessor-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Return [predecessor, successor] of key in inorder (-1 if missing).
 *     root = [6, 3, 9, 1, 4, 7, 10], key = 6  ->  [4, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: inorder list, find key, neighbours: O(n).
 * 2. Optimal: predecessor = largest value < key; successor = smallest value > key.
 *    Same as floor/ceil but STRICT. One root-to-leaf walk each: O(h).
 *      successor : node.val > key -> candidate, go left ; else go right.
 *      predecessor: node.val < key -> candidate, go right; else go left.
 * Approaches: inorder list O(n)/O(n); two BST walks O(h)/O(1).
 * =====================================================================================
 */
public class P363_InorderPredSucc {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: inorder list, look at the neighbours
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The inorder list is sorted. The predecessor is the last value smaller than the
    // ?    key, and the successor the first value larger. O(n)."
    //
    // * DRY RUN (BST [6, 3, 9, 1, 4, 7, 10], key = 6)
    //   Inorder gives [1, 3, 4, 6, 7, 9, 10]; one scan keeps the last value strictly
    //   BELOW the key and the first strictly above it.
    //    v  | v < 6 -> pred | v > 6 && succ unset -> succ | pred, succ
    //    1  | yes -> 1      | —                           | 1, -1
    //    3  | yes -> 3      | —                           | 3, -1
    //    4  | yes -> 4      | —                           | 4, -1
    //    6  | no (equal)    | no (equal)                  | 4, -1
    //    7  | no            | yes -> 7                    | 4, 7
    //    9  | no            | already set                 | 4, 7
    //   10  | no            | already set                 | 4, 7
    //   -> [4, 7].
    //   The comparisons are strict on BOTH sides, and the `else if` means the key itself
    //   falls through untouched — predecessor and successor exclude the key even when it
    //   is present in the tree, which is what distinguishes this from floor and ceil.
    //   ([..] with key 10 gives [9, -1] and key 1 gives [-1, 3]: the extremes have no
    //   neighbour on one side.)
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] predSuccInorder(TreeNode root, int key) {
        java.util.List<Integer> vals = new java.util.ArrayList<>();
        inorder(root, vals);
        int pred = -1, succ = -1;
        for (int v : vals) {
            if (v < key) pred = v;
            else if (v > key && succ == -1) succ = v;
        }
        return new int[]{pred, succ};
    }

    private static void inorder(TreeNode n, java.util.List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.val);
        inorder(n.right, out);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two O(h) walks
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For the successor, I start at the root: if the node is greater than the key, it's
    // ?    a candidate, so I record it and go left to find a smaller one that's still greater.
    // ?    Otherwise I go right. The predecessor is the mirror image. Each walk is one
    // ?    root-to-leaf path: O(h), O(1) space. This works even if the key isn't in the tree."
    //
    // * DRY RUN ([6, 3, 9, 1, 4, 7, 10], key 6)
    //   succ: 6 <= 6 right -> 9 > 6 succ=9, left -> 7 > 6 succ=7, left -> null => 7
    //   pred: 6 >= 6 left  -> 3 < 6 pred=3, right -> 4 < 6 pred=4, right -> null => 4
    //
    // * COMPLEXITY: Time O(h), Space O(1).
    // =================================================================================
    static int[] predSucc(TreeNode root, int key) {
        int succ = -1, pred = -1;
        for (TreeNode t = root; t != null; ) {
            if (t.val > key) { succ = t.val; t = t.left; }   // candidate; try smaller
            else t = t.right;
        }
        for (TreeNode t = root; t != null; ) {
            if (t.val < key) { pred = t.val; t = t.right; }  // candidate; try larger
            else t = t.left;
        }
        return new int[]{pred, succ};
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
        TreeNode root = build(6, 3, 9, 1, 4, 7, 10);
        System.out.println(Arrays.toString(predSuccInorder(root, 6)) + " " + Arrays.toString(predSucc(root, 6)));   // [4, 7] x2
        System.out.println(Arrays.toString(predSucc(root, 10)) + " " + Arrays.toString(predSucc(root, 1)));          // [9, -1] [-1, 3]
    }
}
