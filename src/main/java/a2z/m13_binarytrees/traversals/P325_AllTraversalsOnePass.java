package a2z.m13_binarytrees.traversals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #325 Pre, Post, Inorder in one traversal
 * https://takeuforward.org/practice/dsa/pre%2C-post%2C-inorder-in-one-traversal
 * =====================================================================================
 *
 * PROBLEM
 *   Return [inorder, preorder, postorder] using ONE traversal.
 *     root = [1, 2, 3]  ->  [[2, 1, 3], [1, 2, 3], [2, 3, 1]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Baseline: three separate traversals, 3 * O(n).
 * 2. One pass: "During recursion, every node is 'seen' three times: on the way down
 *    (pre), after returning from the left child (in), and after returning from the right
 *    child (post). Simulate that with a stack of (node, visitCount):
 *       count 1 -> add to PRE,  count -> 2, push left child
 *       count 2 -> add to IN,   count -> 3, push right child
 *       count 3 -> add to POST, pop"
 * Complexity: one pass, O(3n) stack operations = O(n) time, O(h) stack + output.
 * =====================================================================================
 */
public class P325_AllTraversalsOnePass {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Three separate recursive traversals
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "The simple way is three recursive traversals, each O(n)."
    //
    // * DRY RUN (tree [1, 2, 3])
    //   One recursive walk, with an append at each of the three natural visit points:
    //   before descending left (preorder), between the two descents (inorder), and after
    //   returning from right (postorder).
    //    event                  | pre     | in      | post
    //    enter 1                | [1]     | []      | []
    //    enter 2                | [1,2]   | []      | []
    //    back from 2's left     | [1,2]   | [2]     | []
    //    leave 2                | [1,2]   | [2]     | [2]
    //    back from 1's left     | [1,2]   | [2,1]   | [2]
    //    enter 3                | [1,2,3] | [2,1]   | [2]
    //    back from 3's left     | [1,2,3] | [2,1,3] | [2]
    //    leave 3                | [1,2,3] | [2,1,3] | [2,3]
    //    leave 1                | [1,2,3] | [2,1,3] | [2,3,1]
    //   -> [[2,1,3], [1,2,3], [2,3,1]] as inorder, preorder, postorder.
    //   The approach is named for the three ORDERS it produces, not three passes: a
    //   single walk already visits every node three times (down, between, up), which is
    //   exactly what the iterative counter version makes explicit with its 1/2/3 states.
    //
    // * COMPLEXITY: Time O(3n), Space O(h).
    // =================================================================================
    static List<List<Integer>> threeSeparate(TreeNode root) {
        List<Integer> in = new ArrayList<>(), pre = new ArrayList<>(), post = new ArrayList<>();
        walk(root, in, pre, post);
        return List.of(in, pre, post);
    }

    private static void walk(TreeNode n, List<Integer> in, List<Integer> pre, List<Integer> post) {
        if (n == null) return;
        pre.add(n.val);                              // first visit
        walk(n.left, in, pre, post);
        in.add(n.val);                               // back from left
        walk(n.right, in, pre, post);
        post.add(n.val);                             // back from right
    }

    // =================================================================================
    // * APPROACH 2 — One iterative pass with visit counters
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push the root with count 1. I look at the top of the stack. With count 1, it's
    // ?    the first visit, so it goes into preorder, I bump the count to 2 and push its left
    // ?    child with count 1. With count 2, the left subtree is done, so it goes into
    // ?    inorder, I bump to 3 and push the right child. With count 3, both subtrees are
    // ?    done, so it goes into postorder and I pop it. Each node is handled three times:
    // ?    O(n) time, O(h) stack."
    //
    // * DRY RUN (root [1, 2, 3])
    //   (1,1): pre [1] -> (1,2), push (2,1)
    //   (2,1): pre [1,2] -> (2,2) ; (2,2): in [2] -> (2,3) ; (2,3): post [2], pop
    //   (1,2): in [2,1] -> (1,3), push (3,1)
    //   (3,1): pre [1,2,3] ; (3,2): in [2,1,3] ; (3,3): post [2,3], pop
    //   (1,3): post [2,3,1], pop
    //
    // * COMPLEXITY: Time O(n), Space O(h).
    // =================================================================================
    static List<List<Integer>> onePass(TreeNode root) {
        List<Integer> in = new ArrayList<>(), pre = new ArrayList<>(), post = new ArrayList<>();
        if (root == null) return List.of(in, pre, post);
        Deque<Object[]> st = new ArrayDeque<>();     // {node, count}
        st.push(new Object[]{root, 1});
        while (!st.isEmpty()) {
            Object[] top = st.peek();
            TreeNode node = (TreeNode) top[0];
            int cnt = (int) top[1];
            if (cnt == 1) {
                pre.add(node.val);
                top[1] = 2;
                if (node.left != null) st.push(new Object[]{node.left, 1});
            } else if (cnt == 2) {
                in.add(node.val);
                top[1] = 3;
                if (node.right != null) st.push(new Object[]{node.right, 1});
            } else {
                post.add(node.val);
                st.pop();
            }
        }
        return List.of(in, pre, post);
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
        TreeNode root = build(1, 2, 3);
        System.out.println(threeSeparate(root) + " " + onePass(root));   // [[2,1,3],[1,2,3],[2,3,1]] x2
        System.out.println(onePass(build(1, 2, 3, 4, 5, 6, 7)));
    }
}
