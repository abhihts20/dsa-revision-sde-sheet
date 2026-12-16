package a2z.m13_binarytrees.faqs;

/**
 * =====================================================================================
 * #344 Count total nodes in a complete BT
 * https://takeuforward.org/practice/dsa/count-total-nodes-in-a-complete-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Number of nodes in a COMPLETE binary tree (all levels full except possibly the last,
 *   which is filled from the left). Aim for better than O(n).
 *     [1, 2, 3, 4]  ->  4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: any traversal, O(n).
 * 2. KEY INSIGHT: "Measure the leftmost height lh and rightmost height rh of a subtree.
 *    If lh == rh, the subtree is PERFECT and has 2^h - 1 nodes, with no traversal needed.
 *    Otherwise count = 1 + count(left) + count(right). In a complete tree, at each level
 *    at least one of the two recursive calls hits a perfect subtree, so only O(log n)
 *    calls recurse further, each costing O(log n) to measure heights -> O(log^2 n)."
 * 3. Approaches at a glance:
 *    | Approach                      | Time        | Space    |
 *    |-------------------------------|-------------|----------|
 *    | Plain traversal               | O(n)        | O(log n) |
 *    | Perfect-subtree shortcut      | O(log^2 n)  | O(log n) |
 * =====================================================================================
 */
public class P344_CountNodesCompleteBT {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: count every node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "count(node) = 1 + count(left) + count(right). O(n); it ignores completeness."
    //
    // * DRY RUN (tree [1, 2, 3, 4], a complete tree with 4 nodes)
    //   Every node is visited and counted: 1 + left + right.
    //     count(1) = 1 + count(2) + count(3)
    //      |- count(2) = 1 + count(4) + 0 = 2
    //      |   +- count(4) = 1 + 0 + 0 = 1
    //      +- count(3) = 1
    //     -> 1 + 2 + 1 = 4
    //   -> 4.
    //   Correct for ANY binary tree, which is exactly why it ignores the one fact the
    //   problem hands you: in a COMPLETE tree, if the leftmost and rightmost spines have
    //   the same depth d, the subtree is perfect and holds 2^d - 1 nodes with no
    //   traversal at all. Exploiting that gives O(log^2 n) against this O(n), and it is
    //   the whole point of the question — an interviewer asking "count the nodes" of a
    //   complete tree is testing whether you notice.
    //
    // * COMPLEXITY: Time O(n), Space O(h) = O(log n).
    // =================================================================================
    static int countBrute(TreeNode root) {
        return root == null ? 0 : 1 + countBrute(root.left) + countBrute(root.right);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: skip perfect subtrees with 2^h - 1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compute the height going only left and the height going only right. If they're
    // ?    equal, the subtree is perfect and has 2^h - 1 nodes, so I return that without
    // ?    visiting it. If not, I return 1 plus the counts of the two subtrees. Because the
    // ?    tree is complete, one of the two children is always perfect, so only one branch
    // ?    recurses at each level: log n levels times O(log n) height work = O(log^2 n)."
    //
    // * DRY RUN ([1, 2, 3, 4])
    //   root: left height (1,2,4) = 3, right height (1,3) = 2 -> not perfect
    //     left (2): lh (2,4) = 2, rh (2) = 1 -> recurse: 4 -> perfect 1 ; null 0 -> 1+1+0 = 2
    //     right (3): lh = rh = 1 -> perfect -> 1
    //   total = 1 + 2 + 1 = 4
    //
    // * COMPLEXITY: Time O(log^2 n), Space O(log n).
    // =================================================================================
    static int countNodes(TreeNode root) {
        if (root == null) return 0;
        int lh = 0, rh = 0;
        for (TreeNode t = root; t != null; t = t.left) lh++;
        for (TreeNode t = root; t != null; t = t.right) rh++;
        if (lh == rh) return (1 << lh) - 1;          // perfect subtree
        return 1 + countNodes(root.left) + countNodes(root.right);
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
        TreeNode a = build(1, 2, 3, 4), b = build(1, 2, 3, 4, 5, 6);
        System.out.println(countBrute(a) + " " + countNodes(a));   // 4 4
        System.out.println(countBrute(b) + " " + countNodes(b));   // 6 6
    }
}
