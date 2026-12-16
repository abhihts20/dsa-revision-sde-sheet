package a2z.m14_bst;

/**
 * =====================================================================================
 * #354 Search in BST
 * https://takeuforward.org/practice/dsa/search-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Return the subtree rooted at the node whose value equals val, or null.
 *     root = [8, 3, 10, 1, 6], val = 3  ->  [3, 1, 6]
 *
 * -------------------------------------------------------------------------------------
 * BST BASICS TO SAY IN AN INTERVIEW (applies to the whole module)
 * -------------------------------------------------------------------------------------
 *   - BST property: every value in the LEFT subtree < node < every value in the RIGHT
 *     subtree (for every node, not just children).
 *   - Consequences: inorder traversal is SORTED; search/insert/delete follow ONE path, so
 *     they cost O(h): O(log n) when balanced, O(n) when skewed.
 *
 * KEY INSIGHT: "At each node compare with val and discard a whole subtree, like binary
 * search on a sorted array."
 * Approaches: plain tree search (ignores order) O(n); BST recursive O(h)/O(h);
 * BST iterative O(h)/O(1).
 * =====================================================================================
 */
public class P354_SearchInBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: search every node (ignores the BST property)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "A generic tree search checks every node: O(n). It works but wastes the ordering."
    //
    // * DRY RUN (BST [8, 3, 10, 1, 6], searching for 3)
    //   This searches like an ordinary binary tree: check the node, then try BOTH
    //   subtrees, taking whichever returns non-null.
    //     searchAll(8): 8 != 3 -> recurse left and, if needed, right
    //      |- searchAll(3): 3 == 3 -> return node 3
    //      -> left returned non-null, so the right subtree (10) is never visited
    //   -> the subtree rooted at 3, i.e. [3, 1, 6].
    //   It happens to short-circuit here because the target sits in the left subtree,
    //   but searching for 5 (absent) visits all five nodes before returning null.
    //   The whole point is what it throws away: in a BST, 3 < 8 proves the target cannot
    //   be to the right, so the right subtree never needs looking at. Using the ordering
    //   turns O(n) into O(h) — O(log n) on a balanced tree. An interviewer asking to
    //   search a BST is checking exactly that you do not write this.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static TreeNode searchAll(TreeNode root, int val) {
        if (root == null || root.val == val) return root;
        TreeNode l = searchAll(root.left, val);
        return l != null ? l : searchAll(root.right, val);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative BST walk
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Starting at the root: if val equals the node, return it; if val is smaller, it can
    // ?    only be in the left subtree, so go left; otherwise go right. One root-to-leaf path
    // ?    at most: O(h) time, O(1) space iteratively."
    //
    // * DRY RUN ([8, 3, 10, 1, 6], val 3): 8 -> 3 < 8 go left -> 3 found -> return [3, 1, 6]
    // * COMPLEXITY: Time O(h), Space O(1).
    // =================================================================================
    static TreeNode searchBST(TreeNode root, int val) {
        while (root != null && root.val != val) {
            root = val < root.val ? root.left : root.right;   // discard one subtree
        }
        return root;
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
        TreeNode root = build(8, 3, 10, 1, 6);
        System.out.println(levelString(searchAll(root, 3)) + " " + levelString(searchBST(root, 3)) + " " + searchBST(root, 5));   // [3,1,6] x2 null
    }
}
