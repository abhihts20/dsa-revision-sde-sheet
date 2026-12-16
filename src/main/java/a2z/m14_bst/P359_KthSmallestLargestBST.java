package a2z.m14_bst;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #359 Kth Smallest and Largest element in BST
 * https://takeuforward.org/practice/dsa/kth-smallest-and-largest-element-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   Return [kth smallest, kth largest] (1-based).
 *     root = [5, 3, 7, 2, 4, 6, 8], k = 2  ->  [3, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: inorder into a list (sorted), answer = list[k-1] and list[n-k]: O(n) time and
 *    space.
 * 2. Better: inorder with a counter that STOPS at the k-th node (no list): O(h + k) time.
 *    Reverse inorder (right, root, left) gives the k-th largest the same way.
 * 3. Optimal space: Morris inorder with a counter, O(1) extra space.
 * Approaches at a glance:
 *    | Approach                    | Time     | Space |
 *    |-----------------------------|----------|-------|
 *    | Inorder list                | O(n)     | O(n)  |
 *    | Counted (reverse) inorder   | O(h + k) | O(h)  |
 *    | Morris with counter         | O(n)     | O(1)  |
 * =====================================================================================
 */
public class P359_KthSmallestLargestBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: sorted inorder list
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Inorder of a BST is sorted, so I collect it into a list. The k-th smallest is at
    // ?    index k-1 and the k-th largest at index n-k. O(n) time and space."
    //
    // * DRY RUN (BST [5, 3, 7, 2, 4, 6, 8], k = 2)
    //   Inorder gives the sorted list [2, 3, 4, 5, 6, 7, 8], after which both answers are
    //   direct indexes:
    //     kth smallest = vals.get(k - 1)        = vals.get(1) = 3
    //     kth largest  = vals.get(size - k)     = vals.get(5) = 7
    //   -> [3, 7].
    //   The symmetry is the appeal: the kth largest is the (n + 1 - k)th smallest, so one
    //   traversal answers both with no second pass.
    //   The cost is O(n) time and O(n) space even when k is 1 — the whole tree is walked
    //   and materialised regardless. Counting nodes during the traversal and stopping at
    //   k visits the first k nodes only, and Morris does it in O(1) space.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] kthList(TreeNode root, int k) {
        List<Integer> vals = new ArrayList<>();
        inorder(root, vals);
        return new int[]{vals.get(k - 1), vals.get(vals.size() - k)};
    }

    private static void inorder(TreeNode n, List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.val);
        inorder(n.right, out);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: counted inorder / reverse inorder with early stop
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I don't need the whole list. During inorder I count visited nodes and stop when
    // ?    the count reaches k; that node is the k-th smallest. For the k-th largest, I do the
    // ?    same with reverse inorder: right, node, left. The time is O(h + k), since I reach the
    // ?    smallest element in O(h) and then visit k nodes."
    //
    // * DRY RUN ([5, 3, 7, 2, 4, 6, 8], k = 2)
    //   inorder: 2 (count 1), 3 (count 2) -> 3
    //   reverse: 8 (1), 7 (2)             -> 7
    //
    // * COMPLEXITY: Time O(h + k), Space O(h).
    // =================================================================================
    static int[] kth(TreeNode root, int k) {
        int[] state = {0, -1};                       // {count, answer}
        smallest(root, k, state);
        int small = state[1];
        state[0] = 0;
        state[1] = -1;
        largest(root, k, state);
        return new int[]{small, state[1]};
    }

    private static void smallest(TreeNode n, int k, int[] s) {
        if (n == null || s[0] >= k) return;          // stop once found
        smallest(n.left, k, s);
        if (++s[0] == k) { s[1] = n.val; return; }
        smallest(n.right, k, s);
    }

    private static void largest(TreeNode n, int k, int[] s) {
        if (n == null || s[0] >= k) return;
        largest(n.right, k, s);                      // reverse inorder: right first
        if (++s[0] == k) { s[1] = n.val; return; }
        largest(n.left, k, s);
    }

    // =================================================================================
    // * APPROACH 3 — Morris inorder with a counter (O(1) space, k-th smallest)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For constant space, I use Morris inorder threading and count each visit. The k-th
    // ?    visited value is the answer. I keep running to the end so all threads are removed
    // ?    and the tree is restored. O(n) time, O(1) space. The k-th largest equals the
    // ?    (n - k + 1)-th smallest."
    //
    // * DRY RUN (BST [5, 3, 7, 2, 4, 6, 8], k = 2)
    //   Morris threading: before descending left, the inorder PREDECESSOR (rightmost node
    //   of the left subtree) has its right pointer temporarily aimed at the current node,
    //   so the walk can climb back without a stack. On the second visit the thread is
    //   found already set, which is the signal to remove it and emit the node.
    //    at | action                              | then
    //     5 | thread 4.right -> 5                 | go left
    //     3 | thread 2.right -> 3                 | go left
    //     2 | no left child -> visit, count = 1   | follow right (the thread) to 3
    //     3 | thread found -> unthread 2, visit,  |
    //       |   count = 2 -> ANSWER 3             | move right
    //     4 | no left child -> visit, count = 3   | follow thread to 5
    //     5 | thread found -> unthread 4, visit,  |
    //       |   count = 4                         | move right
    //   ... continues through 6, 7, 8 for counts 5, 6, 7
    //   -> 3.
    //   Note it does not stop at k: the loop runs to the end of the tree, recording the
    //   answer when the count matches. That keeps every thread it created properly
    //   removed — breaking out early would leave the tree corrupted, with a right pointer
    //   still aimed at an ancestor. That restoration duty is the price of O(1) space.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int kthSmallestMorris(TreeNode root, int k) {
        int count = 0, ans = -1;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) {
                if (++count == k) ans = cur.val;
                cur = cur.right;
            } else {
                TreeNode pred = cur.left;
                while (pred.right != null && pred.right != cur) pred = pred.right;
                if (pred.right == null) {
                    pred.right = cur;
                    cur = cur.left;
                } else {
                    pred.right = null;
                    if (++count == k) ans = cur.val;
                    cur = cur.right;
                }
            }
        }
        return ans;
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
        TreeNode root = build(5, 3, 7, 2, 4, 6, 8);
        System.out.println(Arrays.toString(kthList(root, 2)) + " " + Arrays.toString(kth(root, 2)) + " " + kthSmallestMorris(root, 2)); // [3,7] [3,7] 3
    }
}
