'use strict';
/**
 * Binary-tree helpers (the Java files declare these per file).
 *   TreeNode                - { val, left, right }
 *   build(...vals)          - from LeetCode-style level order; null = missing child
 *   levelString(root)       - level order back to "[1, 2, 3, null, 4]" (trailing nulls trimmed)
 *   find(root, v)           - first node with value v (pre-order), or null
 */
class TreeNode {
    constructor(val, left = null, right = null) {
        this.val = val;
        this.left = left;
        this.right = right;
    }
}

function build(...vals) {
    if (vals.length === 0 || vals[0] === null) return null;
    const root = new TreeNode(vals[0]);
    const q = [root];
    let head = 0, i = 1;
    while (head < q.length && i < vals.length) {
        const cur = q[head++];
        if (i < vals.length && vals[i] !== null) q.push(cur.left = new TreeNode(vals[i]));
        i++;
        if (i < vals.length && vals[i] !== null) q.push(cur.right = new TreeNode(vals[i]));
        i++;
    }
    return root;
}

function levelString(root) {
    const out = [];
    const q = [root];
    for (let h = 0; h < q.length; h++) {
        const t = q[h];
        if (t === null) { out.push('null'); continue; }
        out.push(String(t.val));
        q.push(t.left, t.right);
    }
    while (out.length && out[out.length - 1] === 'null') out.pop();
    return '[' + out.join(', ') + ']';
}

function find(root, v) {
    if (root === null || root.val === v) return root;
    return find(root.left, v) || find(root.right, v);
}

module.exports = { TreeNode, build, levelString, find };
