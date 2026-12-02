package patterns.t12_bst;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q01 Range Sum of BST                      PATTERN: bounds pruning
 * (LeetCode 938)
 * =====================================================================================
 *
 * PROBLEM
 *   Sum of all node values in [low, high].
 *     BST from [10,5,15,3,7,18], low 7, high 15  ->  32   (7 + 10 + 15)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Any tree traversal works in O(n), but the BST lets us SKIP subtrees: if node < low, its
 * whole left subtree is < low too, so only go right. Symmetric for > high. The cost becomes
 * O(h + number of nodes in range).
 *
 * | Approach                          | Time               | Space |
 * |-----------------------------------|--------------------|-------|
 * | Brute: visit every node           | O(n)               | O(h)  |
 * | Optimal: pruned DFS               | O(h + k)           | O(h)  |
 * | Optimal (iterative)               | O(h + k)           | O(h)  |
 * =====================================================================================
 */
public class Q01_RangeSumBST {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(PatternGuide.Node n, int lo, int hi) {
        if (n == null) return 0;
        return (n.val >= lo && n.val <= hi ? n.val : 0) + brute(n.left, lo, hi) + brute(n.right, lo, hi);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: prune by the BST property
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If node < low, the node and its left subtree are out of range: recurse right only.
    // ?    If node > high: recurse left only. Otherwise count it and recurse both ways. Only
    // ?    nodes in range plus one boundary path per side are visited."
    // * DRY RUN: 10 in range (+10) ; 5 < 7 -> only its right child 7 (+7) ; 15 in range (+15),
    //   18 > 15 skipped, 3 skipped -> 32
    // * COMPLEXITY: Time O(h + k), Space O(h).
    // =================================================================================
    static int optimal(PatternGuide.Node n, int lo, int hi) {
        if (n == null) return 0;
        if (n.val < lo) return optimal(n.right, lo, hi);   // the left side is too small
        if (n.val > hi) return optimal(n.left, lo, hi);    // the right side is too big
        return n.val + optimal(n.left, lo, hi) + optimal(n.right, lo, hi);
    }

    static int iterative(PatternGuide.Node root, int lo, int hi) {
        int sum = 0;
        Deque<PatternGuide.Node> st = new ArrayDeque<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) {
            PatternGuide.Node n = st.pop();
            if (n.val >= lo && n.val <= hi) sum += n.val;
            if (n.left != null && n.val > lo) st.push(n.left);
            if (n.right != null && n.val < hi) st.push(n.right);
        }
        return sum;
    }

    public static void main(String[] args) {
        PatternGuide.Node r = PatternGuide.build(10, 5, 15, 3, 7, 18);
        System.out.println(brute(r, 7, 15) + " " + optimal(r, 7, 15) + " " + iterative(r, 7, 15));   // 32 x3
    }
}
