package a2z.m14_bst;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #365 Two sum in BST
 * https://takeuforward.org/practice/dsa/two-sum-in-bst
 * =====================================================================================
 *
 * PROBLEM
 *   True if two DIFFERENT nodes sum to k.
 *     root = [5, 3, 6, 2, 4, null, 7], k = 28 -> false ; k = 9 -> true (2+7, 3+6, 4+5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Inorder into a sorted list, then two pointers: O(n) time, O(n) space.
 *    - HashSet during any traversal: O(n) time, O(n) space.
 *    - Optimal space: TWO BST iterators, one forward (next smallest) and one backward
 *      (next largest), used like two pointers on the sorted sequence: O(n) time, O(h) space.
 * 2. Approaches at a glance:
 *    | Approach                      | Time | Space |
 *    |-------------------------------|------|-------|
 *    | Inorder list + two pointers   | O(n) | O(n)  |
 *    | HashSet of complements        | O(n) | O(n)  |
 *    | Forward & backward iterators  | O(n) | O(h)  |
 * =====================================================================================
 */
public class P365_TwoSumBST {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Sorted inorder list + two pointers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Inorder gives a sorted list. Then it's Two Sum on a sorted array: left and right
    // ?    pointers, move left if the sum is too small, right if it's too big. O(n) time and
    // ?    O(n) space for the list."
    //
    // * DRY RUN (BST [5, 3, 6, 2, 4, null, 7], k = 9)
    //   Inorder gives the sorted list [2, 3, 4, 5, 6, 7], then classic two pointers from
    //   both ends.
    //    l -> v[l] | r -> v[r] | sum | action
    //      2       |     7     |  9  | equals k -> return true
    //   -> true, immediately.
    //   For k = 28 the pointers walk the whole way without a hit:
    //    2+7 = 9, 3+7 = 10, 4+7 = 11, 5+7 = 12, 6+7 = 13, then l meets r -> false.
    //   Note which pointer moves: a sum below the target can only grow by raising the
    //   left value, and a sum above it can only shrink by lowering the right — that is
    //   what makes one pass sufficient on sorted data.
    //   The cost is the O(n) list; a BSTIterator running forwards and a reverse one
    //   running backwards gives the same two-pointer sweep in O(h) space.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean findTargetList(TreeNode root, int k) {
        List<Integer> v = new ArrayList<>();
        inorder(root, v);
        int l = 0, r = v.size() - 1;
        while (l < r) {
            int s = v.get(l) + v.get(r);
            if (s == k) return true;
            if (s < k) l++; else r--;
        }
        return false;
    }

    private static void inorder(TreeNode n, List<Integer> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.val);
        inorder(n.right, out);
    }

    // =================================================================================
    // * APPROACH 2 — HashSet of seen values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "During any traversal, for each value x I check whether k - x is already in a
    // ?    HashSet; if so, return true; otherwise add x. Works for any tree: O(n) time and
    // ?    space."
    //
    // * DRY RUN (BST [5, 3, 6, 2, 4, null, 7], k = 9)
    //   Any traversal order works here, because the test is "have I already seen
    //   k - value?" rather than anything about ordering. Walking inorder:
    //    node | needs k - v | seen so far      | hit ?
    //      2  |     7       | {}               | no -> add 2
    //      3  |     6       | {2}              | no -> add 3
    //      4  |     5       | {2,3}            | no -> add 4
    //      5  |     4       | {2,3,4}          | YES -> return true
    //   -> true, on the pair (4, 5).
    //   This is the one approach that does NOT use the BST property at all — it is the
    //   two-sum hash solution applied to a tree, and it would work identically on an
    //   unsorted binary tree. Worth saying out loud: it is the right answer if the
    //   interviewer removes the BST guarantee, and the wrong one if they are testing
    //   whether you can exploit it, since it costs O(n) extra space where the
    //   two-iterator version needs only O(h).
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean findTargetHash(TreeNode root, int k) {
        return dfs(root, k, new HashSet<>());
    }

    private static boolean dfs(TreeNode n, int k, Set<Integer> seen) {
        if (n == null) return false;
        if (seen.contains(k - n.val)) return true;
        seen.add(n.val);
        return dfs(n.left, k, seen) || dfs(n.right, k, seen);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL space: two iterators (next smallest & next largest)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To get two pointers without storing the inorder list, I use two BST iterators.
    // ?    The forward one yields values in increasing order using the left-spine stack. The
    // ?    backward one yields values in decreasing order using a right-spine stack. I start
    // ?    with i = the smallest and j = the largest. While i < j: if the sum equals k,
    // ?    return true; if it's smaller, advance the forward iterator; else advance the
    // ?    backward one. Each iterator uses O(h) memory, and the total time is O(n)."
    //
    // * DRY RUN ([5, 3, 6, 2, 4, null, 7], k = 9)
    //   i=2, j=7 -> 9 ✓ true
    // * DRY RUN (k = 28): i=2,j=7 (9<28) -> i=3 (10) -> 4 (11) -> 5 (12) -> 6 (13) -> 7 = j -> stop -> false
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static boolean findTarget(TreeNode root, int k) {
        Deque<TreeNode> fwd = new ArrayDeque<>(), bwd = new ArrayDeque<>();
        for (TreeNode t = root; t != null; t = t.left) fwd.push(t);    // left spine
        for (TreeNode t = root; t != null; t = t.right) bwd.push(t);   // right spine
        int i = nextAsc(fwd), j = nextDesc(bwd);
        while (i < j) {
            int s = i + j;
            if (s == k) return true;
            if (s < k) i = nextAsc(fwd);             // need bigger: next smallest
            else j = nextDesc(bwd);                  // need smaller: next largest
        }
        return false;
    }

    private static int nextAsc(Deque<TreeNode> st) {
        TreeNode n = st.pop();
        for (TreeNode t = n.right; t != null; t = t.left) st.push(t);
        return n.val;
    }

    private static int nextDesc(Deque<TreeNode> st) {
        TreeNode n = st.pop();
        for (TreeNode t = n.left; t != null; t = t.right) st.push(t);
        return n.val;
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
        TreeNode root = build(5, 3, 6, 2, 4, null, 7);
        System.out.println(findTargetList(root, 28) + " " + findTargetHash(root, 28) + " " + findTarget(root, 28));   // false x3
        System.out.println(findTargetList(root, 9) + " " + findTargetHash(root, 9) + " " + findTarget(root, 9));      // true x3
    }
}
