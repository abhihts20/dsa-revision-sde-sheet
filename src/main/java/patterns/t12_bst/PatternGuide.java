package patterns.t12_bst;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * PATTERN GUIDE — BINARY SEARCH TREES
 * =====================================================================================
 *
 * BST property: left subtree < node < right subtree (for EVERY node, not just children).
 *
 * | # | Pattern                         | Signal                                                 |
 * |---|---------------------------------|--------------------------------------------------------|
 * | 1 | Inorder = sorted order          | k-th smallest, min difference, validate, recover swap, |
 * |   | (iterate with a 'prev' pointer) | two-sum in BST, iterator                               |
 * | 2 | Reverse inorder                 | "greater sum tree", k-th largest                       |
 * | 3 | Directed walk (go one side)     | search, insert, floor/ceil, LCA, closest value:        |
 * |   |                                 | O(h), not O(n)                                         |
 * | 4 | Bounds propagation (lo, hi)     | validate BST, trim, build from preorder,               |
 * |   |                                 | range sum (prune the subtrees outside [lo, hi])        |
 * | 5 | Divide at the middle            | sorted array/list -> height-balanced BST               |
 *
 * WHERE THESE APPEAR IN THE SHEET: #354-#367 (search, floor/ceil, insert/delete, k-th,
 *   validate, LCA, from preorder, successor, iterator, two-sum, recover, largest BST).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Range Sum of BST                     -> bounds pruning
 *   Q02 Minimum Absolute Difference in BST   -> inorder with prev
 *   Q03 Convert BST to Greater Tree          -> reverse inorder
 *   Q04 Trim a BST                           -> bounds + recursive restructuring
 *   Q05 Convert Sorted Array to BST          -> divide at the middle
 * =====================================================================================
 */
public class PatternGuide {

    static class Node {
        int val;
        Node left, right;
        Node(int v) { val = v; }
    }

    static Node insert(Node root, int v) {            // PATTERN 3: directed walk
        if (root == null) return new Node(v);
        if (v < root.val) root.left = insert(root.left, v);
        else root.right = insert(root.right, v);
        return root;
    }

    static Node build(int... vals) {
        Node root = null;
        for (int v : vals) root = insert(root, v);
        return root;
    }

    static void inorder(Node n, List<Integer> out) {   // PATTERN 1: sorted order
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.val);
        inorder(n.right, out);
    }

    static List<Integer> inorder(Node n) {
        List<Integer> out = new ArrayList<>();
        inorder(n, out);
        return out;
    }

    // * PATTERN 4: validate with bounds (long to allow Integer.MIN/MAX values)
    static boolean isValid(Node n, long lo, long hi) {
        if (n == null) return true;
        if (n.val <= lo || n.val >= hi) return false;
        return isValid(n.left, lo, n.val) && isValid(n.right, n.val, hi);
    }

    // * PATTERN 3: floor = the largest value <= x, walking down in O(h)
    static int floor(Node n, int x) {
        int ans = -1;
        while (n != null) {
            if (n.val == x) return x;
            if (n.val < x) { ans = n.val; n = n.right; }   // candidate; try larger
            else n = n.left;
        }
        return ans;
    }

    public static void main(String[] args) {
        Node r = build(8, 3, 10, 1, 6, 14, 4, 7);
        System.out.println(inorder(r));                                     // [1, 3, 4, 6, 7, 8, 10, 14]
        System.out.println(isValid(r, Long.MIN_VALUE, Long.MAX_VALUE));     // true
        System.out.println(floor(r, 5) + " " + floor(r, 13));              // 4 10
    }
}
