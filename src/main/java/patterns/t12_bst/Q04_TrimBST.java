package patterns.t12_bst;

/**
 * =====================================================================================
 * Q04 Trim a Binary Search Tree             PATTERN: bounds + recursive restructuring
 * (LeetCode 669)
 * =====================================================================================
 *
 * PROBLEM
 *   Remove every node outside [low, high]; keep the relative structure of the rest.
 *     BST [3,0,4,null,2,null,null,1], low 1, high 3  ->  [3,2,null,1]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * If node < low, the node AND its left subtree are gone, but its right subtree may still
 * contain valid nodes, so the answer is trim(right). Symmetric for > high. Otherwise keep
 * the node and trim both children. The recursion returns the new subtree root.
 *
 * | Approach                                           | Time   | Space |
 * |----------------------------------------------------|--------|-------|
 * | Brute: collect valid values, rebuild a BST         | O(n log n)/O(n^2) | O(n) |
 * |   (changes the structure, so it's not accepted)    |        |       |
 * | Optimal: recursive trim returning the new root     | O(n)   | O(h)  |
 * =====================================================================================
 */
public class Q04_TrimBST {

    // =================================================================================
    // * APPROACH 1 — BRUTE (structure NOT preserved; shown for contrast)
    // =================================================================================
    static PatternGuide.Node rebuild(PatternGuide.Node root, int lo, int hi) {
        PatternGuide.Node out = null;
        for (int v : preorder(root)) if (v >= lo && v <= hi) out = PatternGuide.insert(out, v);   // preorder keeps the relative shape here
        return out;
    }

    private static java.util.List<Integer> preorder(PatternGuide.Node n) {
        java.util.List<Integer> l = new java.util.ArrayList<>();
        java.util.Deque<PatternGuide.Node> st = new java.util.ArrayDeque<>();
        if (n != null) st.push(n);
        while (!st.isEmpty()) {
            PatternGuide.Node c = st.pop();
            l.add(c.val);
            if (c.right != null) st.push(c.right);
            if (c.left != null) st.push(c.left);
        }
        return l;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "trim(node): null -> null. If node.val < low, discard node and its left subtree and
    // ?    return trim(node.right). If node.val > high, return trim(node.left). Otherwise
    // ?    node.left = trim(left), node.right = trim(right), return node. Each node is
    // ?    visited once: O(n)."
    //
    // * DRY RUN: 3 in range ; left 0 < 1 -> trim(2) -> 2 in range, its left 1 is kept -> 3.left = 2 ;
    //   right 4 > 3 -> trim(null) -> 3.right = null => [3,2,null,1]
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static PatternGuide.Node optimal(PatternGuide.Node n, int lo, int hi) {
        if (n == null) return null;
        if (n.val < lo) return optimal(n.right, lo, hi);   // the node and its left are too small
        if (n.val > hi) return optimal(n.left, lo, hi);    // the node and its right are too big
        n.left = optimal(n.left, lo, hi);
        n.right = optimal(n.right, lo, hi);
        return n;
    }

    public static void main(String[] args) {
        PatternGuide.Node r = PatternGuide.build(3, 0, 4, 2, 1);
        System.out.println(preorder(rebuild(r, 1, 3)) + " " + preorder(optimal(r, 1, 3)));   // [3, 2, 1] x2 (preorder)
    }
}
