package a2z.m13_binarytrees.construction;

/**
 * =====================================================================================
 * #346 Requirements needed to construct a unique BT
 * https://takeuforward.org/practice/dsa/requirements-needed-to-construct-a-unique-bt
 * =====================================================================================
 *
 * PROBLEM
 *   Codes: 1 = preorder, 2 = inorder, 3 = postorder. Given two codes, return true if those
 *   traversals ALWAYS determine a unique binary tree.
 *     a = 1, b = 3  ->  false     (preorder + postorder isn't enough)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Rule: "A unique tree needs INORDER plus one of preorder/postorder."
 * 2. Why: preorder/postorder tell WHICH node is the root; inorder tells which nodes are in
 *    its LEFT vs RIGHT subtree (everything before/after the root). Without inorder,
 *    left/right is ambiguous:
 *       tree A: 1 with left child 2   -> pre [1,2], post [2,1]
 *       tree B: 1 with right child 2  -> pre [1,2], post [2,1]   (same traversals!)
 *    Two copies of the same traversal (e.g. inorder + inorder) also add no information.
 * Complexity: O(1).
 * =====================================================================================
 */
public class P346_UniqueBTRequirements {

    // =================================================================================
    // * APPROACH — one of them must be inorder, and they must differ
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Pre or postorder gives the root, and inorder separates left from right. So the
    // ?    pair works exactly when one traversal is inorder (code 2) and the other is a
    // ?    different traversal. Preorder with postorder fails, because a node with a single
    // ?    child produces the same traversals whether that child is on the left or right."
    //
    // * DRY RUN: (1,3) -> no inorder -> false ; (1,2) -> true ; (2,2) -> same type -> false
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static boolean isUnique(int a, int b) {
        return a != b && (a == 2 || b == 2);
    }

    public static void main(String[] args) {
        System.out.println(isUnique(1, 3) + " " + isUnique(1, 2) + " " + isUnique(2, 3) + " " + isUnique(2, 2)); // false true true false
    }
}
