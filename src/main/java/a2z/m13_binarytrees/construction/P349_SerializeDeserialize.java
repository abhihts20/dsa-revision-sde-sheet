package a2z.m13_binarytrees.construction;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Queue;

/**
 * =====================================================================================
 * #349 Serialize and De-serialize BT
 * https://takeuforward.org/practice/dsa/serialize-and-de-serialize-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Design serialize (tree -> string) and deserialize (string -> tree) such that
 *   deserialize(serialize(root)) rebuilds the same tree.
 *     [1, 2, 3, null, null, 4, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Key point: "A single traversal is enough IF null children are encoded (e.g. '#').
 *    Nulls carry the structure that otherwise needs two traversals (#346)."
 * 2. Two standard formats:
 *    - Level order (BFS) with '#' for nulls: deserialize with a queue of parents.
 *    - Preorder (DFS) with '#' for nulls: deserialize recursively from an iterator.
 * Both O(n) time and space.
 * =====================================================================================
 */
public class P349_SerializeDeserialize {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Level order (BFS) with '#' markers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To serialize, I do a BFS and write each node's value, or '#' for null, separated by
    // ?    commas, and I enqueue children of non-null nodes only. To deserialize, I split the
    // ?    string; the first token is the root. I keep a queue of nodes waiting for children,
    // ?    and for each polled node I read two tokens for its left and right child, creating
    // ?    nodes for non-'#' tokens and enqueuing them. O(n) time and space."
    //
    // * DRY RUN ([1, 2, 3, null, null, 4, 5])
    //   serialize: "1,2,3,#,#,4,5,#,#,#,#"
    //   deserialize: root 1 ; poll 1 -> children 2, 3 ; poll 2 -> #, # ; poll 3 -> 4, 5 ;
    //                poll 4 -> #, # ; poll 5 -> #, #
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static String serializeBfs(TreeNode root) {
        if (root == null) return "";
        StringBuilder sb = new StringBuilder();
        Queue<TreeNode> q = new java.util.LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode cur = q.poll();
            if (cur == null) { sb.append("#,"); continue; }
            sb.append(cur.val).append(',');
            q.add(cur.left);                         // nulls are enqueued to emit '#'
            q.add(cur.right);
        }
        return sb.toString();
    }

    static TreeNode deserializeBfs(String data) {
        if (data.isEmpty()) return null;
        String[] t = data.split(",");
        TreeNode root = new TreeNode(Integer.parseInt(t[0]));
        Queue<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        int i = 1;
        while (!q.isEmpty()) {
            TreeNode cur = q.poll();
            if (!t[i].equals("#")) { cur.left = new TreeNode(Integer.parseInt(t[i])); q.add(cur.left); }
            i++;
            if (!t[i].equals("#")) { cur.right = new TreeNode(Integer.parseInt(t[i])); q.add(cur.right); }
            i++;
        }
        return root;
    }

    // =================================================================================
    // * APPROACH 2 — Preorder (DFS) with '#' markers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively I serialize in preorder, writing '#' for nulls. To deserialize, I read
    // ?    tokens in order: a '#' means null; otherwise I create the node, then recursively
    // ?    build its left subtree, then its right subtree, which consume exactly their own
    // ?    tokens. O(n)."
    //
    // * DRY RUN: "1,2,#,#,3,4,#,#,5,#,#"
    //   1 -> left: 2 -> left #, right # ; right: 3 -> left 4 (#,#), right 5 (#,#)
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static String serializeDfs(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        pre(root, sb);
        return sb.toString();
    }

    private static void pre(TreeNode n, StringBuilder sb) {
        if (n == null) { sb.append("#,"); return; }
        sb.append(n.val).append(',');
        pre(n.left, sb);
        pre(n.right, sb);
    }

    static TreeNode deserializeDfs(String data) {
        Iterator<String> it = Arrays.asList(data.split(",")).iterator();
        return read(it);
    }

    private static TreeNode read(Iterator<String> it) {
        String tok = it.next();
        if (tok.equals("#")) return null;
        TreeNode n = new TreeNode(Integer.parseInt(tok));
        n.left = read(it);                           // consumes the left subtree's tokens
        n.right = read(it);
        return n;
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
        TreeNode root = build(1, 2, 3, null, null, 4, 5);
        String s1 = serializeBfs(root), s2 = serializeDfs(root);
        System.out.println(s1 + "  ->  " + levelString(deserializeBfs(s1)));
        System.out.println(s2 + "  ->  " + levelString(deserializeDfs(s2)));
    }
}
