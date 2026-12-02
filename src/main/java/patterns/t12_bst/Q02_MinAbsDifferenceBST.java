package patterns.t12_bst;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q02 Minimum Absolute Difference in BST    PATTERN: inorder traversal with a 'prev' value
 * (LeetCode 530 / 783)
 * =====================================================================================
 *
 * PROBLEM
 *   Minimum difference between values of any two nodes.
 *     BST [4,2,6,1,3]  ->  1
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The minimum difference in a sorted list is always between ADJACENT elements, and the
 * inorder of a BST is sorted. So compare each node with the previous inorder node; no
 * list is needed.
 *
 * | Approach                                   | Time       | Space |
 * |--------------------------------------------|------------|-------|
 * | Brute: all pairs of values                 | O(n^2)     | O(n)  |
 * | Better: inorder into a list, scan adjacent | O(n)       | O(n)  |
 * | Optimal: inorder with prev (iterative)     | O(n)       | O(h)  |
 * =====================================================================================
 */
public class Q02_MinAbsDifferenceBST {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(PatternGuide.Node root) {
        List<Integer> v = PatternGuide.inorder(root);
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < v.size(); i++)
            for (int j = i + 1; j < v.size(); j++) best = Math.min(best, Math.abs(v.get(i) - v.get(j)));
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sorted list, adjacent pairs
    // =================================================================================
    static int better(PatternGuide.Node root) {
        List<Integer> v = PatternGuide.inorder(root);
        int best = Integer.MAX_VALUE;
        for (int i = 1; i < v.size(); i++) best = Math.min(best, v.get(i) - v.get(i - 1));
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: iterative inorder with prev
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I do an iterative inorder (push lefts, pop, visit, go right). Each visited value
    // ?    is compared with the previous visited value: in sorted order, the min gap is
    // ?    between neighbours. O(n) time, O(h) stack."
    // * DRY RUN: inorder 1,2,3,4,6 -> gaps 1,1,1,2 -> 1
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int optimal(PatternGuide.Node root) {
        Deque<PatternGuide.Node> st = new ArrayDeque<>();
        PatternGuide.Node cur = root;
        Integer prev = null;
        int best = Integer.MAX_VALUE;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            if (prev != null) best = Math.min(best, cur.val - prev);   // adjacent in sorted order
            prev = cur.val;
            cur = cur.right;
        }
        return best;
    }

    public static void main(String[] args) {
        PatternGuide.Node r = PatternGuide.build(4, 2, 6, 1, 3);
        PatternGuide.Node s = PatternGuide.build(1, 0, 48, 12, 49);
        System.out.println(brute(r) + " " + better(r) + " " + optimal(r));   // 1 1 1
        System.out.println(brute(s) + " " + better(s) + " " + optimal(s));   // 1 1 1
    }
}
