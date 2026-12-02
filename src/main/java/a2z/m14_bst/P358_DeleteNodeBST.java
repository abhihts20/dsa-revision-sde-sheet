package a2z.m14_bst;

/**
 * =====================================================================================
 * #358 Delete a node in BST
 * https://takeuforward.org/practice/dsa/delete-a-node-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Delete the node with value key (if present), keeping a valid BST.
 *     root = [8, 3, 10, 1, 6], key = 3  ->  [8, 6, 10, 1]   (one valid answer)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Find the node (O(h)), then handle three cases:
 *    - leaf: just remove it.
 *    - one child: replace the node with that child.
 *    - two children: two standard strategies:
 *      (a) Replace its VALUE with the inorder SUCCESSOR (min of the right subtree), then
 *          delete that successor from the right subtree.
 *      (b) Striver's relinking: attach the node's RIGHT subtree as the right child of the
 *          RIGHTMOST node of its LEFT subtree, and return the left subtree in its place.
 *          Simple, but it can increase the height.
 * Complexity: O(h) time for both.
 * =====================================================================================
 */
public class P358_DeleteNodeBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive, two-children case via inorder successor
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I recurse to find the key. Once found: with no left child I return the right child;
    // ?    with no right child I return the left child, which covers leaves and single-child
    // ?    nodes. With two children, I copy the smallest value of the right subtree, its
    // ?    inorder successor, into this node and recursively delete that value from the right
    // ?    subtree. The successor has no left child, so that second delete is easy. O(h)."
    //
    // * DRY RUN ([8, 3, 10, 1, 6], key 3)
    //   3 has two children -> successor = min(right subtree [6]) = 6 -> node becomes 6,
    //   delete 6 from its right subtree -> [8, 6, 10, 1]
    //
    // * COMPLEXITY: Time O(h), Space O(h).
    // =================================================================================
    static TreeNode deleteSuccessor(TreeNode root, int key) {
        if (root == null) return null;
        if (key < root.val) root.left = deleteSuccessor(root.left, key);
        else if (key > root.val) root.right = deleteSuccessor(root.right, key);
        else {
            if (root.left == null) return root.right;    // 0 or 1 child
            if (root.right == null) return root.left;
            TreeNode succ = root.right;
            while (succ.left != null) succ = succ.left;  // min of right subtree
            root.val = succ.val;
            root.right = deleteSuccessor(root.right, succ.val);
        }
        return root;
    }

    // =================================================================================
    // * APPROACH 2 — Iterative with Striver's relinking helper
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, I walk down keeping track of the parent until the target is a child
    // ?    of the current node, then replace that child with helper(child). The helper: if one
    // ?    side is missing, return the other. If both exist, find the rightmost node of the
    // ?    left subtree, which holds the largest value smaller than everything on the right,
    // ?    hang the right subtree off it, and return the left subtree. If the root itself is
    // ?    the key, I return helper(root). O(h) time, O(1) extra space."
    //
    // * DRY RUN ([8, 3, 10, 1, 6], key 3)
    //   8.left is 3 -> helper(3): both children ; rightmost of left subtree [1] is 1 ;
    //   1.right = [6] ; return [1, null, 6] -> 8.left = 1
    //   -> [8, 1, 10, null, 6]   (also valid)
    //
    // * COMPLEXITY: Time O(h), Space O(1).
    // =================================================================================
    static TreeNode deleteNode(TreeNode root, int key) {
        if (root == null) return null;
        if (root.val == key) return helper(root);
        TreeNode cur = root;
        while (cur != null) {
            if (key < cur.val) {
                if (cur.left != null && cur.left.val == key) { cur.left = helper(cur.left); break; }
                cur = cur.left;
            } else {
                if (cur.right != null && cur.right.val == key) { cur.right = helper(cur.right); break; }
                cur = cur.right;
            }
        }
        return root;
    }

    private static TreeNode helper(TreeNode n) {
        if (n.left == null) return n.right;
        if (n.right == null) return n.left;
        TreeNode rightmost = n.left;
        while (rightmost.right != null) rightmost = rightmost.right;
        rightmost.right = n.right;                   // right subtree goes after the left's max
        return n.left;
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
        System.out.println(levelString(deleteSuccessor(build(8, 3, 10, 1, 6), 3)));   // [8, 6, 10, 1]
        System.out.println(levelString(deleteNode(build(8, 3, 10, 1, 6), 3)));        // [8, 1, 10, null, 6]
        System.out.println(levelString(deleteNode(build(8, 3, 10, 1, 6), 8)));        // root deleted
    }
}
