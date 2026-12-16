package a2z.m14_bst;

import java.util.Arrays;

/**
 * =====================================================================================
 * #355 Floor and Ceil in a BST
 * https://takeuforward.org/practice/dsa/floor-and-ceil-in-a-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Return [floor, ceil] of key: floor = largest value <= key, ceil = smallest value >= key
 *   (-1 if missing).
 *     root = [8, 3, 10, 1, 6, null, 14], key = 7  ->  [6, 8]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: inorder into a sorted list, then scan / binary search: O(n).
 * 2. Optimal: walk down ONE path, like binary search with an answer variable:
 *    floor: node.val <= key -> candidate, go RIGHT for a bigger one; else go LEFT.
 *    ceil : node.val >= key -> candidate, go LEFT for a smaller one; else go RIGHT.
 * Complexity: O(h) time, O(1) space.
 * =====================================================================================
 */
public class P355_FloorCeilBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: inorder list, then scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Inorder gives sorted values. The floor is the last value <= key and the ceil the
    // ?    first value >= key. O(n) time and space."
    //
    // * DRY RUN (BST [8, 3, 10, 1, 6, null, 14], key = 7)
    //   The inorder traversal of a BST is sorted, so the list comes out
    //   [1, 3, 6, 8, 10, 14]; then one scan keeps the last value <= key and the first
    //   value >= key.
    //    v  | v <= 7 -> floor | v >= 7 && ceil unset -> ceil | floor, ceil
    //    1  | yes -> 1        | no                           | 1, -1
    //    3  | yes -> 3        | no                           | 3, -1
    //    6  | yes -> 6        | no                           | 6, -1
    //    8  | no              | yes -> 8                     | 6, 8
    //   10  | no              | already set                  | 6, 8
    //   14  | no              | already set                  | 6, 8
    //   -> [6, 8].
    //   floor keeps overwriting because the list is ascending, so the last value that
    //   passes is the largest; ceil locks on its first hit.
    //   The cost is O(n) time and O(n) space to materialise a list whose order the tree
    //   already encodes. Walking down from the root — go right when the node is <= key
    //   (recording it as a floor candidate), left otherwise — gets both in O(h) with no
    //   list at all.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] floorCeilInorder(TreeNode root, int key) {
        java.util.List<Integer> vals = new java.util.ArrayList<>();
        inorder(root, vals);
        int floor = -1, ceil = -1;
        for (int v : vals) {
            if (v <= key) floor = v;
            if (v >= key && ceil == -1) ceil = v;
        }
        return new int[]{floor, ceil};
    }

    private static void inorder(TreeNode n, java.util.List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.val);
        inorder(n.right, out);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one root-to-leaf walk per answer
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For the floor, I walk from the root: if the node equals the key, that's the floor.
    // ?    If it's smaller than the key, it's a valid floor candidate, so I record it and go
    // ?    right looking for a bigger one that's still <= key. If it's larger, I go left. The
    // ?    ceil is the mirror image. Each walk follows one path: O(h)."
    //
    // * DRY RUN ([8, 3, 10, 1, 6, null, 14], key 7)
    //   floor: 8 > 7 left -> 3 <= 7 floor=3, right -> 6 <= 7 floor=6, right -> null => 6
    //   ceil : 8 >= 7 ceil=8, left -> 3 < 7 right -> 6 < 7 right -> null => 8
    //
    // * COMPLEXITY: Time O(h), Space O(1).
    // =================================================================================
    static int[] floorCeil(TreeNode root, int key) {
        int floor = -1, ceil = -1;
        for (TreeNode t = root; t != null; ) {
            if (t.val == key) { floor = key; break; }
            if (t.val < key) { floor = t.val; t = t.right; }   // candidate, look for bigger
            else t = t.left;
        }
        for (TreeNode t = root; t != null; ) {
            if (t.val == key) { ceil = key; break; }
            if (t.val > key) { ceil = t.val; t = t.left; }     // candidate, look for smaller
            else t = t.right;
        }
        return new int[]{floor, ceil};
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
        TreeNode root = build(8, 3, 10, 1, 6, null, 14);
        System.out.println(Arrays.toString(floorCeilInorder(root, 7)) + " " + Arrays.toString(floorCeil(root, 7)));   // [6, 8] x2
        System.out.println(Arrays.toString(floorCeil(root, 15)) + " " + Arrays.toString(floorCeil(root, 0)));          // [14, -1] [-1, 1]
    }
}
