package a2z.m13_binarytrees.faqs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #341 Maximum Width of BT
 * https://takeuforward.org/practice/dsa/maximum-width-of-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Max over levels of (rightmost index - leftmost index + 1), counting null gaps as a
 *   complete tree would have them.
 *     [1, 2, 3, 4, null, null, 5]  ->  4   (level 2: 4 _ _ 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Give nodes HEAP indices: root i, left 2i+1, right 2i+2. A level's width
 *    is lastIndex - firstIndex + 1."
 * 2. OVERFLOW trap: indices double every level and overflow after ~31 levels. Fix:
 *    re-base each level by subtracting the level's first index before computing children.
 * Approaches: BFS with normalised indices O(n)/O(w); DFS storing the first index per depth
 * O(n)/O(h).
 * =====================================================================================
 */
public class P341_MaxWidthOfBT {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — DFS: remember the leftmost index at each depth
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With DFS visiting left first, the first node I meet at each depth is the leftmost,
    // ?    so I store its index. For every node, width = index - leftmost[depth] + 1, and I
    // ?    track the maximum. I use long indices to delay overflow. O(n)."
    //
    // * DRY RUN (tree [1, 2, 3, 4, null, null, 5])
    //   Each node gets a heap-style index: left is 2i + 1, right is 2i + 2. The width of
    //   a level is (rightmost index - leftmost index + 1), counting the gaps where
    //   missing nodes would sit.
    //    node | depth | idx | leftmost[depth] | width here | best
    //     1   |   0   |  0  |        0        |     1      |  1
    //     2   |   1   |  1  |        1        |     1      |  1
    //     4   |   2   |  1  |        1        |     1      |  1
    //     3   |   1   |  2  |        1        |     2      |  2
    //     5   |   2   |  4  |        1        |     4      |  4
    //   -> 4: at depth 2, node 4 sits at index 1 and node 5 at index 4, so the level
    //   spans four positions even though only two are occupied.
    //   `base = idx - leftmost[depth]` is the normalisation that keeps this safe: without
    //   it the indices double every level and overflow a long at around depth 63. By
    //   re-basing each level's leftmost node to 0, the indices stay proportional to the
    //   actual width rather than to 2^depth.
    //   leftmost[] is appended to only when a depth is first reached, which works because
    //   DFS goes left-first, so the first node seen at a depth IS its leftmost.
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static int widthDfs(TreeNode root) {
        List<Long> leftmost = new ArrayList<>();
        long[] best = {0};
        dfs(root, 0, 0, leftmost, best);
        return (int) best[0];
    }

    private static void dfs(TreeNode n, int depth, long idx, List<Long> leftmost, long[] best) {
        if (n == null) return;
        if (leftmost.size() == depth) leftmost.add(idx);       // first (leftmost) at this depth
        best[0] = Math.max(best[0], idx - leftmost.get(depth) + 1);
        long base = idx - leftmost.get(depth);                 // normalise to avoid overflow
        dfs(n.left, depth + 1, 2 * base + 1, leftmost, best);
        dfs(n.right, depth + 1, 2 * base + 2, leftmost, best);
    }

    // =================================================================================
    // * APPROACH 2 — BFS with per-level normalised indices
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I do level-order traversal storing (node, index). For each level I take the first
    // ?    node's index as min. Each node's index is shifted by min before computing its
    // ?    children's indices 2i+1 and 2i+2, which keeps numbers small. The level width is
    // ?    last - first + 1, and the answer is the max over levels. O(n) time."
    //
    // * DRY RUN ([1, 2, 3, 4, null, null, 5])
    //   level 0: (1,0)              width 1
    //   level 1: (2,1) (3,2)        width 2 ; normalised by 1 -> 0, 1
    //   level 2: (4, 2*0+1=1) (5, 2*1+2=4) width 4 - 1 + 1 = 4
    //
    // * COMPLEXITY: Time O(n), Space O(w).
    // =================================================================================
    static int widthOfBinaryTree(TreeNode root) {
        if (root == null) return 0;
        Queue<Object[]> q = new ArrayDeque<>();
        q.add(new Object[]{root, 0L});
        long best = 0;
        while (!q.isEmpty()) {
            int size = q.size();
            long min = (long) q.peek()[1];           // first index on this level
            long first = 0, last = 0;
            for (int i = 0; i < size; i++) {
                Object[] cur = q.poll();
                TreeNode n = (TreeNode) cur[0];
                long id = (long) cur[1] - min;       // normalise
                if (i == 0) first = id;
                if (i == size - 1) last = id;
                if (n.left != null) q.add(new Object[]{n.left, 2 * id + 1});
                if (n.right != null) q.add(new Object[]{n.right, 2 * id + 2});
            }
            best = Math.max(best, last - first + 1);
        }
        return (int) best;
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
        TreeNode root = build(1, 2, 3, 4, null, null, 5);
        System.out.println(widthDfs(root) + " " + widthOfBinaryTree(root));   // 4 4
        TreeNode r2 = build(1, 3, 2, 5, 3, null, 9);
        System.out.println(widthDfs(r2) + " " + widthOfBinaryTree(r2));       // 4 4
    }
}
