package patterns.t11_binarytrees;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q05 House Robber III                      PATTERN: tree DP returning a (rob, skip) pair
 * (LeetCode 337)
 * =====================================================================================
 *
 * PROBLEM
 *   Houses form a binary tree; you can't rob two DIRECTLY linked houses. Max money.
 *     [3,2,3,null,3,null,1]  ->  7   (3 + 3 + 1)
 *     [3,4,5,1,3,null,1]     ->  9   (4 + 5)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The "pick / not pick" DP (house robber) on a TREE. A node's best depends on its
 * children's best, so bottom-up. Returning BOTH states from each child removes all
 * recomputation:
 *   rob(n)  = n.val + skip(left) + skip(right)
 *   skip(n) = max(rob(left), skip(left)) + max(rob(right), skip(right))
 *
 * | Approach                                       | Time       | Space |
 * |------------------------------------------------|------------|-------|
 * | Brute: recursion trying rob/skip, grandchildren| exponential| O(h)  |
 * | Better: same recursion + HashMap memo          | O(n)       | O(n)  |
 * | Optimal: return the pair (rob, skip)           | O(n)       | O(h)  |
 * =====================================================================================
 */
public class Q05_HouseRobberIII {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "best(n) = max(n.val + best of the 4 grandchildren,
    // ?   best(left) + best(right)). Grandchildren are recomputed many times: exponential."
    // =================================================================================
    static int brute(TreeNode n) {
        if (n == null) return 0;
        int take = n.val;
        if (n.left != null) take += brute(n.left.left) + brute(n.left.right);
        if (n.right != null) take += brute(n.right.left) + brute(n.right.right);
        return Math.max(take, brute(n.left) + brute(n.right));
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: memoise best(n) by node
    // =================================================================================
    static int memo(TreeNode n, Map<TreeNode, Integer> dp) {
        if (n == null) return 0;
        Integer c = dp.get(n);
        if (c != null) return c;
        int take = n.val;
        if (n.left != null) take += memo(n.left.left, dp) + memo(n.left.right, dp);
        if (n.right != null) take += memo(n.right.left, dp) + memo(n.right.right, dp);
        int res = Math.max(take, memo(n.left, dp) + memo(n.right, dp));
        dp.put(n, res);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: post-order returning {rob, skip}
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each call returns two numbers: the best for this subtree if I rob this node, and
    // ?    if I don't. Robbing forces both children to be skipped; skipping lets each child
    // ?    choose its own best. The answer is max of the root's pair. One post-order pass:
    // ?    O(n), no map."
    //
    // * DRY RUN ([3,2,3,null,3,null,1]): leaves 3 -> (3,0), 1 -> (1,0)
    //   node 2: rob 2+0 = 2, skip 3 -> (2,3) ; node 3: rob 3+0 = 3, skip 1 -> (3,1)
    //   root 3: rob 3 + 3 + 1 = 7, skip max(2,3) + max(3,1) = 6 -> 7
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int optimal(TreeNode root) {
        int[] r = solve(root);
        return Math.max(r[0], r[1]);
    }

    private static int[] solve(TreeNode n) {          // {rob, skip}
        if (n == null) return new int[]{0, 0};
        int[] l = solve(n.left), r = solve(n.right);
        int rob = n.val + l[1] + r[1];
        int skip = Math.max(l[0], l[1]) + Math.max(r[0], r[1]);
        return new int[]{rob, skip};
    }

    public static void main(String[] args) {
        TreeNode a = TreeNode.of(3, 2, 3, null, 3, null, 1), b = TreeNode.of(3, 4, 5, 1, 3, null, 1);
        System.out.println(brute(a) + " " + memo(a, new HashMap<>()) + " " + optimal(a));   // 7 7 7
        System.out.println(brute(b) + " " + memo(b, new HashMap<>()) + " " + optimal(b));   // 9 9 9
    }
}
