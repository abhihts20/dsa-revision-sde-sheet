package patterns.t11_binarytrees;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q04 Path Sum III                          PATTERN: prefix sums on root-to-node paths
 * (LeetCode 437)
 * =====================================================================================
 *
 * PROBLEM
 *   Count DOWNWARD paths (any start, any end below it) whose values sum to target.
 *     [10,5,-3,3,2,null,11,3,-2,null,1], target 8  ->  3
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A downward path is a contiguous SEGMENT of a root-to-node path, so it's "count subarrays
 * with sum K" (t03 prefix-map pattern) applied to the current root path. Keep a map of
 * prefix-sum frequencies for the path from the root; ADD when going down, REMOVE when
 * backtracking (so sibling subtrees don't see each other's prefixes).
 *
 * | Approach                                         | Time               | Space |
 * |--------------------------------------------------|--------------------|-------|
 * | Brute: from every node, DFS down counting sums   | O(n^2) skewed, O(n log n) balanced | O(h) |
 * | Optimal: prefix-sum map with backtracking        | O(n)               | O(h)  |
 * =====================================================================================
 */
public class Q04_PathSumIII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: start a downward DFS from every node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "count(root) = pathsStartingAt(root) + count(left) +
    // ?   count(right). pathsStartingAt walks down with a running sum. O(n * h)."
    // =================================================================================
    static int brute(TreeNode root, int target) {
        if (root == null) return 0;
        return from(root, target, 0) + brute(root.left, target) + brute(root.right, target);
    }

    private static int from(TreeNode n, int target, long sum) {
        if (n == null) return 0;
        sum += n.val;
        return (sum == target ? 1 : 0) + from(n.left, target, sum) + from(n.right, target, sum);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: prefix-sum map on the current path
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "cur = the sum from the root to this node. A downward path ending here with sum
    // ?    target exists for every ancestor prefix equal to cur - target, so add
    // ?    freq[cur - target]. Then add cur to the map, recurse into both children, and
    // ?    REMOVE cur on the way back up. The map always reflects exactly the current
    // ?    root-to-node path. Seed freq[0] = 1 for paths starting at the root. O(n)."
    //
    // * DRY RUN (target 8): path 10 -> 5 -> 3: prefixes 0,10,15,18 ; at 18 look for 10 -> found
    //   (5 + 3) ; path 10 -> 5 -> 2 -> 1: prefix 18, look for 10 -> (5 + 2 + 1) ;
    //   path 10 -> -3 -> 11: prefix 18 -> (-3 + 11) ; total 3
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int optimal(TreeNode root, int target) {
        Map<Long, Integer> freq = new HashMap<>();
        freq.put(0L, 1);
        return dfs(root, 0L, target, freq);
    }

    private static int dfs(TreeNode n, long cur, int target, Map<Long, Integer> freq) {
        if (n == null) return 0;
        cur += n.val;
        int count = freq.getOrDefault(cur - target, 0);   // paths ending at n
        freq.merge(cur, 1, Integer::sum);
        count += dfs(n.left, cur, target, freq) + dfs(n.right, cur, target, freq);
        freq.merge(cur, -1, Integer::sum);           // backtrack: leave this path
        return count;
    }

    public static void main(String[] args) {
        TreeNode t = TreeNode.of(10, 5, -3, 3, 2, null, 11, 3, -2, null, 1);
        System.out.println(brute(t, 8) + " " + optimal(t, 8));   // 3 3
        TreeNode u = TreeNode.of(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1);
        System.out.println(brute(u, 22) + " " + optimal(u, 22));   // 3 3
    }
}
