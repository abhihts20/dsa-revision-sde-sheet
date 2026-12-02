package a2z.m13_binarytrees.medium;

/**
 * =====================================================================================
 * #332 Children Sum Property in Binary Tree
 * https://takeuforward.org/practice/dsa/children-sum-property-in-binary-tree
 * =====================================================================================
 *
 * PROBLEM
 *   True if every non-leaf node's value equals the sum of its children's values (missing
 *   child = 0; leaves always pass).
 *     [10, 4, 6, 1, 3, 2, 4]  ->  true    (10 = 4 + 6, 4 = 1 + 3, 6 = 2 + 4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Check version (this problem): one traversal verifying the property at each node.
 * 2. Famous follow-up (Striver's video): "CONVERT any tree to satisfy the property by
 *    only INCREASING values." Top-down, if children sum < node, push the node's value
 *    down to the children; bottom-up, set node = sum of children. O(n). Included below.
 * Complexity: O(n) time, O(h) space.
 * =====================================================================================
 */
public class P332_ChildrenSumProperty {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Verify recursively
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A null node or a leaf satisfies the property. For any other node, I compute the sum
    // ?    of its children, treating a missing child as 0, and compare it with its value; then
    // ?    both subtrees must satisfy the property too. O(n) time, O(h) space."
    //
    // * DRY RUN ([10, 4, 6, 1, 3, 2, 4])
    //   10 vs 4+6 = 10 ✓ ; 4 vs 1+3 ✓ ; 6 vs 2+4 ✓ ; leaves ✓ -> true
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static boolean isSumProperty(TreeNode root) {
        if (root == null || (root.left == null && root.right == null)) return true;
        int sum = (root.left == null ? 0 : root.left.val) + (root.right == null ? 0 : root.right.val);
        return root.val == sum && isSumProperty(root.left) && isSumProperty(root.right);
    }

    // =================================================================================
    // FOLLOW-UP — Make the tree satisfy the property by only increasing values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Going down, if the children's sum is smaller than the node, I raise both children
    // ?    to the node's value, which guarantees the subtree can absorb it. Then I recurse.
    // ?    Coming back up, I set the node's value to the sum of its children, which is now at
    // ?    least the original value, so values only increase. One traversal: O(n)."
    //
    // * DRY RUN ([2, 35, 10, 2, 3, 5, 2])
    //   down: 2 < 35 + 10 -> keep children ; 35 > 2 + 3 -> set children 35, 35 ;
    //         10 > 5 + 2 -> set children 10, 10
    //   up  : 35 = 35 + 35 = 70 ; 10 = 10 + 10 = 20 ; root = 70 + 20 = 90
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static void makeChildrenSum(TreeNode root) {
        if (root == null) return;
        int child = (root.left == null ? 0 : root.left.val) + (root.right == null ? 0 : root.right.val);
        if (child < root.val) {                      // push the deficit down
            if (root.left != null) root.left.val = root.val;
            if (root.right != null) root.right.val = root.val;
        }
        makeChildrenSum(root.left);
        makeChildrenSum(root.right);
        int total = (root.left == null ? 0 : root.left.val) + (root.right == null ? 0 : root.right.val);
        if (root.left != null || root.right != null) root.val = total;   // fix up from children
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
        System.out.println(isSumProperty(build(10, 4, 6, 1, 3, 2, 4)) + " " + isSumProperty(build(10, 4, 5)));   // true false
        TreeNode t = build(2, 35, 10, 2, 3, 5, 2);
        makeChildrenSum(t);
        System.out.println(levelString(t) + " valid=" + isSumProperty(t));
    }
}
