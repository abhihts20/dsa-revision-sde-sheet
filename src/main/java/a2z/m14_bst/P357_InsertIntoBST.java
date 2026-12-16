package a2z.m14_bst;

/**
 * =====================================================================================
 * #357 Insert a given node in BST
 * https://takeuforward.org/practice/dsa/insert-a-given-node-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Insert val (not present) and return the root.
 *     root = [8, 3, 10], val = 9  ->  [8, 3, 10, null, null, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Search for val as if it existed; the null spot where the search ends is exactly where
 *  it belongs. Attach a new leaf there. No restructuring is needed (that's AVL/Red-Black
 *  territory)."
 * Approaches: recursive O(h)/O(h); iterative O(h)/O(1).
 * =====================================================================================
 */
public class P357_InsertIntoBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the current subtree is empty, the new node becomes this subtree. Otherwise I
    // ?    insert into the left subtree if val is smaller, else the right, and reassign the
    // ?    child pointer with the result. O(h) time and stack."
    //
    // * DRY RUN (BST [8, 3, 10], inserting 9)
    //   Descend as if searching; the null spot where the search fails is where the new
    //   node belongs. Each frame reattaches whatever its callee returns.
    //    call            | comparison      | goes
    //    insert(8, 9)    | 9 < 8 ? no      | right
    //    insert(10, 9)   | 9 < 10 ? yes    | left
    //    insert(null, 9) | base case       | returns a new node 9
    //   unwinding: 10.left = node 9, then 8.right = node 10 (unchanged)
    //   -> [8, 3, 10, null, null, 9], i.e. 9 hangs as the left child of 10.
    //   A new leaf is always where an insert lands — no existing node ever moves, which
    //   is why insertion cannot rebalance and a sorted input degenerates the tree into a
    //   list.
    //   The `else` branch sends equal values right. That is a convention, not a rule:
    //   the problem guarantees distinct values, so it never fires here, but it is worth
    //   stating which side duplicates would take if asked.
    //
    // * COMPLEXITY: Time O(h), Space O(h).
    // =================================================================================
    static TreeNode insertRecursive(TreeNode root, int val) {
        if (root == null) return new TreeNode(val);
        if (val < root.val) root.left = insertRecursive(root.left, val);
        else root.right = insertRecursive(root.right, val);
        return root;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative walk, attach at the empty slot
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk down from the root choosing left or right by comparing with val. When the
    // ?    chosen child is null, I attach the new node there and stop. O(h) time, O(1) space."
    //
    // * DRY RUN ([8, 3, 10], val 9): 9 > 8 -> go right to 10 ; 9 < 10 and 10.left is null -> attach
    // * COMPLEXITY: Time O(h), Space O(1).
    // =================================================================================
    static TreeNode insertIntoBST(TreeNode root, int val) {
        TreeNode node = new TreeNode(val);
        if (root == null) return node;
        TreeNode cur = root;
        while (true) {
            if (val < cur.val) {
                if (cur.left == null) { cur.left = node; break; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = node; break; }
                cur = cur.right;
            }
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
        System.out.println(levelString(insertRecursive(build(8, 3, 10), 9)) + " " + levelString(insertIntoBST(build(8, 3, 10), 9)));
    }
}
