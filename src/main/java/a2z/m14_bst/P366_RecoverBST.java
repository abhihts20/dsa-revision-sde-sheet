package a2z.m14_bst;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #366 Correct BST with two nodes swapped
 * https://takeuforward.org/practice/dsa/correct-bst-with-two-nodes-swapped
 * =====================================================================================
 *
 * PROBLEM
 *   Exactly two node values were swapped. Fix the BST without changing its structure.
 *     [3, 1, 4, null, null, 2]  ->  [2, 1, 4, null, null, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: collect inorder values, sort them, write them back in inorder: O(n log n),
 *    O(n) space.
 * 2. Optimal: in the inorder sequence, a swap creates "violations" where prev > cur:
 *      - swapped nodes NOT adjacent in inorder: two violations -> swap the first
 *        violation's prev ('first') with the second violation's cur ('last').
 *      - swapped nodes ADJACENT: one violation -> swap its prev and cur.
 *    Track first, middle (cur of the first violation) and last in one inorder pass:
 *    O(n) time, O(h) space (O(1) with Morris).
 * =====================================================================================
 */
public class P366_RecoverBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort the inorder values and rewrite
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I collect values in inorder, sort them, and walk inorder again assigning the sorted
    // ?    values back. Structure stays the same and values become correct. O(n log n) time,
    // ?    O(n) space."
    //
    // * DRY RUN (tree [3, 1, 4, null, null, 2] — a BST with two nodes swapped)
    //   Collect the inorder values, sort them, then write them back in inorder:
    //     inorder  = [1, 3, 2, 4]
    //     sorted   = [1, 2, 3, 4]
    //     written back in inorder order, so the node holding 3 takes 2 and the node
    //     holding 2 takes 3
    //   -> [2, 1, 4, null, null, 3].
    //   Correct, but it rewrites every node's value rather than the two that are wrong,
    //   and it needs O(n) space plus an O(n log n) sort.
    //   The intended solution scans the inorder sequence for the DESCENTS: a valid BST
    //   inorder is strictly increasing, so two swapped nodes produce at most two places
    //   where a value drops. Swapping just those two values fixes the tree in one O(n)
    //   pass with O(1) extra space (Morris) and touches only the two broken nodes.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static void recoverBrute(TreeNode root) {
        List<Integer> vals = new ArrayList<>();
        collect(root, vals);
        Collections.sort(vals);
        int[] i = {0};
        assign(root, vals, i);
    }

    private static void collect(TreeNode n, List<Integer> out) {
        if (n == null) return;
        collect(n.left, out);
        out.add(n.val);
        collect(n.right, out);
    }

    private static void assign(TreeNode n, List<Integer> vals, int[] i) {
        if (n == null) return;
        assign(n.left, vals, i);
        n.val = vals.get(i[0]++);
        assign(n.right, vals, i);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: find the violations during one inorder pass
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In a correct BST, inorder is increasing. When two values are swapped, I see places
    // ?    where the previous value is bigger than the current one. On the first violation I
    // ?    record first = prev and middle = cur. If there's a second violation, I record
    // ?    last = cur. After the traversal, if last exists I swap first and last (nodes that
    // ?    weren't adjacent); otherwise I swap first and middle (adjacent nodes). One inorder
    // ?    traversal: O(n) time, O(h) space."
    //
    // * DRY RUN ([3, 1, 4, null, null, 2])  inorder: 1, 3, 2, 4
    //   prev 1, cur 3 ok ; prev 3, cur 2 -> violation 1: first = 3, middle = 2
    //   prev 2, cur 4 ok ; no second violation -> swap first(3) & middle(2)
    //   inorder becomes 1, 2, 3, 4 -> tree [2, 1, 4, null, null, 3]
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    private static TreeNode first, middle, last, prev;

    static void recoverTree(TreeNode root) {
        first = middle = last = prev = null;
        inorder(root);
        if (last != null) swap(first, last);         // non-adjacent swap
        else swap(first, middle);                    // adjacent swap
    }

    private static void inorder(TreeNode n) {
        if (n == null) return;
        inorder(n.left);
        if (prev != null && prev.val > n.val) {      // inorder order broken
            if (first == null) {
                first = prev;
                middle = n;
            } else {
                last = n;
            }
        }
        prev = n;
        inorder(n.right);
    }

    private static void swap(TreeNode a, TreeNode b) {
        int t = a.val;
        a.val = b.val;
        b.val = t;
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
        TreeNode a = build(3, 1, 4, null, null, 2), b = build(3, 1, 4, null, null, 2), c = build(1, 3, null, null, 2);
        recoverBrute(a);
        recoverTree(b);
        recoverTree(c);
        System.out.println(levelString(a) + " " + levelString(b) + " " + levelString(c));   // [2,1,4,null,null,3] x2 , [3,1,null,null,2]
    }
}
