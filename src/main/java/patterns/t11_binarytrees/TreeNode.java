package patterns.t11_binarytrees;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Shared binary-tree node + level-order builder/printer for the tree pattern questions. */
public class TreeNode {
    int val;
    TreeNode left, right;

    TreeNode(int val) { this.val = val; }

    /** Builds from LeetCode-style level order, null = missing child. */
    static TreeNode of(Integer... vals) {
        if (vals.length == 0 || vals[0] == null) return null;
        TreeNode root = new TreeNode(vals[0]);
        Queue<TreeNode> q = new ArrayDeque<>();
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

    /** Level-order string with trailing nulls trimmed, e.g. [3, 9, 20, null, null, 15, 7]. */
    static String str(TreeNode root) {
        List<String> out = new ArrayList<>();
        List<TreeNode> order = new ArrayList<>();     // a list (not ArrayDeque) because it must hold nulls
        order.add(root);
        for (int i = 0; i < order.size(); i++) {
            TreeNode n = order.get(i);
            out.add(n == null ? "null" : String.valueOf(n.val));
            if (n != null) { order.add(n.left); order.add(n.right); }
        }
        while (!out.isEmpty() && out.get(out.size() - 1).equals("null")) out.remove(out.size() - 1);
        return out.toString();
    }
}
