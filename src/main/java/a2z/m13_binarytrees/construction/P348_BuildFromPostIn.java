package a2z.m13_binarytrees.construction;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #348 Construct a BT from Postorder and Inorder
 * https://takeuforward.org/practice/dsa/construct-a-bt-from-postorder-and-inorder
 * =====================================================================================
 *
 * PROBLEM
 *   Build the tree from postorder and inorder.
 *     postorder = [4, 2, 3, 1], inorder = [4, 2, 1, 3]  ->  [1, 2, 3, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Same idea as #347, but the root is the LAST element of the postorder range. The left
 *  subtree takes the first leftSize postorder elements; the right subtree takes the rest
 *  except the last."
 * Approaches: linear root search O(n^2); HashMap O(n).
 * =====================================================================================
 */
public class P348_BuildFromPostIn {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Linear search for the root in inorder
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The root is post[postEnd]. I scan inorder for it to split the left and right
    // ?    subtrees, and recurse with the matching postorder ranges. O(n^2) worst case."
    //
    // * DRY RUN (postorder [4, 2, 3, 1], inorder [4, 2, 1, 3])
    //   The LAST element of the postorder range is the subtree's root — the mirror of
    //   the preorder version, which takes the first.
    //    postorder range | root (post[pe]) | at inorder index | left size | splits into
    //    [4, 2, 3, 1]    |        1        |        2         |     2     | left [4,2], right [3]
    //      [4, 2]        |        2        |        1         |     1     | left [4], right []
    //        [4]         |        4        |        0         |     0     | leaf
    //      [3]           |        3        |        3         |     0     | leaf
    //   -> level order [1, 2, 3, 4]: root 1 with children 2 and 3, and 2 with a left
    //   child 4.
    //   The right-subtree range is post[ps + leftSize .. pe - 1] — note the pe - 1, which
    //   excludes the root itself. Forgetting that off-by-one is the usual bug here, and
    //   it shows up as the root being duplicated into its own right subtree.
    //   Same O(n^2) linear search as P347, fixed the same way with a position map.
    //
    // * COMPLEXITY: Time O(n^2), Space O(h).
    // =================================================================================
    static TreeNode buildLinear(int[] post, int[] in) {
        return linear(post, 0, post.length - 1, in, 0, in.length - 1);
    }

    private static TreeNode linear(int[] post, int ps, int pe, int[] in, int is, int ie) {
        if (ps > pe) return null;
        TreeNode root = new TreeNode(post[pe]);
        int k = is;
        while (in[k] != post[pe]) k++;
        int leftSize = k - is;
        root.left = linear(post, ps, ps + leftSize - 1, in, is, k - 1);
        root.right = linear(post, ps + leftSize, pe - 1, in, k + 1, ie);
        return root;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: HashMap of inorder positions
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With a map from value to inorder index: the root is the last element of the
    // ?    postorder range; its inorder index k gives leftSize = k - inStart. Left subtree:
    // ?    postorder [postStart, postStart + leftSize - 1] with inorder [inStart, k-1]. Right
    // ?    subtree: postorder [postStart + leftSize, postEnd - 1] with inorder [k+1, inEnd].
    // ?    O(n) time."
    //
    // * DRY RUN (post [4,2,3,1], in [4,2,1,3])
    //   root 1, k=2, leftSize 2 -> left: post[0..1]=[4,2], in[0..1]=[4,2] ; right: post[2..2]=[3]
    //   left root 2, k=1, leftSize 1 -> left 4, right none
    //   -> 1 (left 2 (left 4), right 3) = [1, 2, 3, 4]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static TreeNode buildTree(int[] post, int[] in) {
        Map<Integer, Integer> idx = new HashMap<>();
        for (int i = 0; i < in.length; i++) idx.put(in[i], i);
        return build(post, 0, post.length - 1, 0, idx);
    }

    private static TreeNode build(int[] post, int ps, int pe, int is, Map<Integer, Integer> idx) {
        if (ps > pe) return null;
        TreeNode root = new TreeNode(post[pe]);      // last element = root
        int k = idx.get(post[pe]);
        int leftSize = k - is;
        root.left = build(post, ps, ps + leftSize - 1, is, idx);
        root.right = build(post, ps + leftSize, pe - 1, k + 1, idx);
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
        int[] post = {4, 2, 3, 1}, in = {4, 2, 1, 3};
        System.out.println(levelString(buildLinear(post, in)) + " " + levelString(buildTree(post, in)));   // [1, 2, 3, 4] x2
    }
}
