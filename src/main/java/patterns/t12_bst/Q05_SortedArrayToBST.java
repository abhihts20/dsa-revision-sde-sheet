package patterns.t12_bst;

import java.util.List;

/**
 * =====================================================================================
 * Q05 Convert Sorted Array to Height-Balanced BST   PATTERN: divide at the middle
 * (LeetCode 108)
 * =====================================================================================
 *
 * PROBLEM
 *     [-10,-3,0,5,9]  ->  a height-balanced BST (e.g. root 0)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Sorted input + "balanced" means the root is the MIDDLE element (equal-sized halves), and
 * recursing on each half builds balanced subtrees. Divide and conquer: O(n).
 *
 * | Approach                                     | Time        | Space | Balanced? |
 * |----------------------------------------------|-------------|-------|-----------|
 * | Brute: insert one by one                     | O(n^2)      | O(n)  | NO (chain)|
 * | Optimal: middle as root, recurse on halves   | O(n)        | O(log n) | yes    |
 * =====================================================================================
 */
public class Q05_SortedArrayToBST {

    static int height(PatternGuide.Node n) {
        return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: sequential inserts (demonstrates why it fails)
    // =================================================================================
    static PatternGuide.Node brute(int[] a) {
        return PatternGuide.build(a);                  // sorted input -> a right-leaning chain
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "build(lo, hi): if lo > hi return null ; mid = (lo + hi) / 2 ; the root is a[mid],
    // ?    left = build(lo, mid-1), right = build(mid+1, hi). The halves differ in size by at
    // ?    most 1, so the heights differ by at most 1, which is balanced. Inorder stays sorted
    // ?    because all left values < a[mid] < all right values. O(n) time, O(log n) recursion."
    // * DRY RUN: mid 0 -> left [-10,-3] (root -10, right -3) ; right [5,9] (root 5, right 9)
    // * COMPLEXITY: Time O(n), Space O(log n).
    // =================================================================================
    static PatternGuide.Node optimal(int[] a) {
        return build(a, 0, a.length - 1);
    }

    private static PatternGuide.Node build(int[] a, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) >>> 1;
        PatternGuide.Node root = new PatternGuide.Node(a[mid]);
        root.left = build(a, lo, mid - 1);
        root.right = build(a, mid + 1, hi);
        return root;
    }

    public static void main(String[] args) {
        int[] a = {-10, -3, 0, 5, 9, 12, 20};
        PatternGuide.Node b = brute(a), o = optimal(a);
        List<Integer> in = PatternGuide.inorder(o);
        System.out.println("brute height " + height(b) + ", optimal height " + height(o) + ", inorder " + in);   // 7 vs 3
    }
}
