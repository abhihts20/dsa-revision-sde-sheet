package a2z.m14_bst;

/**
 * =====================================================================================
 * #367 Largest BST in Binary Tree
 * https://takeuforward.org/practice/dsa/largest-bst-in-binary-tree
 * =====================================================================================
 *
 * PROBLEM
 *   Number of nodes in the largest subtree that is a valid BST.
 *     [10, 5, 15, 1, 8, null, 7]  ->  3   (subtree [5, 1, 8])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: for every node, validate its subtree as a BST (O(n)) and count it:
 *    O(n^2).
 * 2. Optimal: one POSTORDER pass where each subtree reports (min, max, size):
 *      the subtree at node is a BST iff left.max < node.val < right.min,
 *      then min = min(left.min, node.val), max = max(right.max, node.val),
 *      size = left.size + right.size + 1.
 *    If not a BST, return (min = -inf, max = +inf) so no ancestor can be a BST, and size =
 *    max(left.size, right.size) to carry the best answer up.
 *    Empty subtree: (min = +inf, max = -inf, size 0) satisfies any comparison.
 * Approaches: O(n^2) vs O(n).
 * =====================================================================================
 */
public class P367_LargestBSTSubtree {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: validate every subtree
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "At each node, I check whether its subtree is a valid BST using the range method;
    // ?    if it is, its size is a candidate. Otherwise I try its children. Validation is O(n)
    // ?    per node: O(n^2)."
    //
    // * DRY RUN (tree [10, 5, 15, 1, 8, null, 7]: root 10, children 5 and 15; 5 has
    //            children 1 and 8; 15 has no left child and a RIGHT child 7)
    //   Each node is tested for being a whole BST; if it is, its size is the answer
    //   for that subtree, otherwise both children are tried.
    //    node      | is a BST ?                                      | result
    //    root (10) | no — 7 lies in the right subtree but is < 10    | recurse
    //    5         | yes: 1 < 5 < 8                                  | size 3
    //    15        | no — its right child 7 is < 15                  | recurse
    //    7         | yes, a single node                              | size 1
    //   -> max(3, 1) = 3, the subtree rooted at 5.
    //   Both violations come from the same misplaced 7: it breaks 15 directly (a right
    //   child must be larger) and breaks the root through it.
    //   The waste is that isBst() walks an entire subtree and is then called again on
    //   each child, so a node at depth d is validated d + 1 times — O(n^2) on a skewed
    //   tree.
    //   The single-pass version returns (min, max, size) from each subtree and decides
    //   validity in O(1) at the parent, giving O(n) overall.
    //
    // =================================================================================
    static int largestBrute(TreeNode root) {
        if (root == null) return 0;
        if (isBst(root, Long.MIN_VALUE, Long.MAX_VALUE)) return size(root);
        return Math.max(largestBrute(root.left), largestBrute(root.right));
    }

    private static boolean isBst(TreeNode n, long lo, long hi) {
        if (n == null) return true;
        if (n.val <= lo || n.val >= hi) return false;
        return isBst(n.left, lo, n.val) && isBst(n.right, n.val, hi);
    }

    private static int size(TreeNode n) {
        return n == null ? 0 : 1 + size(n.left) + size(n.right);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: postorder returning (min, max, size)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of revalidating, each subtree reports three things to its parent: its
    // ?    minimum value, its maximum value and the size of the largest BST inside it. A node
    // ?    forms a BST with its children if the left subtree's max is less than the node and
    // ?    the right subtree's min is greater. Then its size is left + right + 1, and its
    // ?    range extends to include the node. If it isn't a BST, I return an impossible range
    // ?    (-inf, +inf) so no ancestor can be a BST, along with the best size found below.
    // ?    An empty subtree returns min = +inf, max = -inf, size 0, which never blocks. One
    // ?    pass: O(n)."
    //
    // * DRY RUN ([10, 5, 15, 1, 8, null, 7])
    //   leaf 1: (1,1,1) ; leaf 8: (8,8,1) ; node 5: 1 < 5 < 8 -> (1,8,3)
    //   leaf 7: (7,7,1) ; node 15: left empty, right min 7 > 15? no -> not BST -> (-inf,+inf, 1)
    //   node 10: right range is invalid -> not BST -> size max(3, 1) = 3
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int largestBST(TreeNode root) {
        return (int) post(root)[2];
    }

    // returns {min, max, size}
    private static long[] post(TreeNode n) {
        if (n == null) return new long[]{Long.MAX_VALUE, Long.MIN_VALUE, 0};
        long[] l = post(n.left), r = post(n.right);
        if (l[1] < n.val && n.val < r[0]) {          // valid BST rooted at n
            return new long[]{Math.min(l[0], n.val), Math.max(r[1], n.val), l[2] + r[2] + 1};
        }
        return new long[]{Long.MIN_VALUE, Long.MAX_VALUE, Math.max(l[2], r[2])};   // poison range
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
        TreeNode root = build(10, 5, 15, 1, 8, null, 7);
        System.out.println(largestBrute(root) + " " + largestBST(root));   // 3 3
        TreeNode r2 = build(5, 2, 4, 1, 3);
        System.out.println(largestBrute(r2) + " " + largestBST(r2));       // 3 3
    }
}
