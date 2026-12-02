package patterns.t12_bst;

import java.util.List;

/**
 * =====================================================================================
 * Q03 Convert BST to Greater Tree           PATTERN: reverse inorder with a running sum
 * (LeetCode 538 / 1038)
 * =====================================================================================
 *
 * PROBLEM
 *   Replace every value with (itself + the sum of all greater values).
 *     BST values {0..8} -> each node v becomes v + (v+1) + ... + 8
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Sum of all GREATER values" = a suffix sum in sorted order. Reverse inorder (right,
 * node, left) visits values in DECREASING order, so a running sum gives exactly that.
 *
 * | Approach                                           | Time   | Space |
 * |----------------------------------------------------|--------|-------|
 * | Brute: for each node, sum all greater nodes        | O(n^2) | O(h)  |
 * | Better: inorder list + suffix sums, write back     | O(n)   | O(n)  |
 * | Optimal: reverse inorder with a running sum        | O(n)   | O(h)  |
 * =====================================================================================
 */
public class Q03_BSTToGreaterTree {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static void brute(PatternGuide.Node root) {
        List<Integer> vals = PatternGuide.inorder(root);   // the original values
        apply(root, vals);
    }

    private static void apply(PatternGuide.Node n, List<Integer> vals) {
        if (n == null) return;
        int add = 0;
        for (int v : vals) if (v > n.val) add += v;   // O(n) per node
        apply(n.left, vals);
        apply(n.right, vals);
        n.val += add;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: right -> node -> left with a running total
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Reverse inorder visits nodes from largest to smallest. Keep 'running' = the sum of
    // ?    everything visited so far (all greater values). At each node: running += val ;
    // ?    val = running. O(n) time, O(h) stack."
    //
    // * DRY RUN (values 1,2,3): visit 3 -> running 3 (3) ; 2 -> 5 (2 becomes 5) ; 1 -> 6
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    private static int running;

    static void optimal(PatternGuide.Node root) {
        running = 0;
        rev(root);
    }

    private static void rev(PatternGuide.Node n) {
        if (n == null) return;
        rev(n.right);                                 // greater values first
        running += n.val;
        n.val = running;
        rev(n.left);
    }

    public static void main(String[] args) {
        PatternGuide.Node a = PatternGuide.build(4, 1, 6, 0, 2, 5, 7, 3, 8), b = PatternGuide.build(4, 1, 6, 0, 2, 5, 7, 3, 8);
        brute(a);
        optimal(b);
        System.out.println(PatternGuide.inorder(a) + "\n" + PatternGuide.inorder(b));   // [36,36,35,33,30,26,21,15,8] x2
    }
}
