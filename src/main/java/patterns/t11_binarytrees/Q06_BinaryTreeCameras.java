package patterns.t11_binarytrees;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q06 Binary Tree Cameras                   PATTERN: tree DP with states / greedy post-order
 * (LeetCode 968)
 * =====================================================================================
 *
 * PROBLEM
 *   A camera at a node monitors its parent, itself and its children. Minimum cameras to
 *   monitor every node.
 *     [0,0,null,0,0]  ->  1        [0,0,null,0,null,0,null,null,0] -> 2
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Covering a tree with "neighbourhood" constraints means tree DP over node STATES:
 *   0 = NOT covered (needs the parent to have a camera)
 *   1 = HAS a camera
 *   2 = covered, without a camera
 * GREEDY INSIGHT: never put a camera on a LEAF; putting it on the leaf's parent covers at
 * least as much. So process bottom-up and place a camera only when a child is uncovered.
 *
 * | Approach                                         | Time | Space |
 * |--------------------------------------------------|------|-------|
 * | DP with 3 explicit cost states per node          | O(n) | O(h)  |
 * | Optimal: greedy post-order with status codes     | O(n) | O(h)  |
 * =====================================================================================
 */
public class Q06_BinaryTreeCameras {

    static final int INF = 1_000_000;

    // =================================================================================
    // * APPROACH 1 — Exact DP: three costs per node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each node return:
    // ?     a = min cameras if this node HAS a camera (children: any state, they're covered)
    // ?     b = min if the node has no camera but is covered by at least one child camera
    // ?     c = min if the node is NOT covered yet (but its subtree is), so the parent must
    // ?         cover it
    // ?    a = 1 + sum over children of min(a, b, c) ; b = min over 'at least one child has a
    // ?    camera' ; c = sum of the children's b. The answer is min(a, b) at the root."
    // =================================================================================
    static int dp(TreeNode root) {
        int[] r = dpSolve(root);
        return Math.min(r[0], r[1]);
    }

    private static int[] dpSolve(TreeNode n) {        // {camera, coveredNoCam, notCovered}
        if (n == null) return new int[]{INF, 0, 0};    // null: "covered", can't host a camera
        int[] L = dpSolve(n.left), R = dpSolve(n.right);
        int cam = 1 + min3(L) + min3(R);
        int covered = Math.min(L[0] + Math.min(R[0], R[1]), R[0] + Math.min(L[0], L[1]));
        int notCovered = L[1] + R[1];
        return new int[]{cam, Math.min(covered, INF), notCovered};
    }

    private static int min3(int[] x) { return Math.min(x[0], Math.min(x[1], x[2])); }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: greedy post-order
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Post-order returns a status: 0 = needs cover, 1 = has camera, 2 = covered.
    // ?    null returns 2 (covered, so leaves don't force a camera). At a node: if any child
    // ?    is 0, I MUST place a camera here (count++, return 1). Else if any child has a
    // ?    camera, I'm covered (return 2). Else return 0, leaving it to my parent. Finally, if
    // ?    the root returns 0, add one camera at the root. O(n)."
    //
    // * DRY RUN ([0,0,null,0,0]): the leaves return 0 -> their parent places a camera (1) ->
    //   the root sees a camera child -> 2 -> total 1
    // WHY GREEDY IS OPTIMAL: delaying a camera as high as possible covers the most nodes.
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    private static int cameras;

    static int optimal(TreeNode root) {
        cameras = 0;
        if (status(root) == 0) cameras++;            // the root is still uncovered
        return cameras;
    }

    private static int status(TreeNode n) {
        if (n == null) return 2;
        int l = status(n.left), r = status(n.right);
        if (l == 0 || r == 0) { cameras++; return 1; }   // a child needs us
        if (l == 1 || r == 1) return 2;              // covered by a child's camera
        return 0;                                    // ask the parent
    }

    public static void main(String[] args) {
        TreeNode a = TreeNode.of(0, 0, null, 0, 0);
        TreeNode b = TreeNode.of(0, 0, null, 0, null, 0, null, null, 0);
        TreeNode c = TreeNode.of(0);
        System.out.println(dp(a) + " " + optimal(a));   // 1 1
        System.out.println(dp(b) + " " + optimal(b));   // 2 2
        System.out.println(dp(c) + " " + optimal(c));   // 1 1
    }
}
