package a2z.m15_heaps.theory;

/**
 * =====================================================================================
 * #374 Check if an array represents a min heap
 * https://takeuforward.org/practice/dsa/check-if-an-array-represents-a-min-heap-
 * =====================================================================================
 *
 * PROBLEM
 *   True if nums[i] <= nums[2i+1] and nums[i] <= nums[2i+2] for every valid i.
 *     [1, 3, 2, 0]  ->  false   (3 > 0, its child at index 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Only internal nodes (indices 0 .. n/2 - 1) have children; check each against its
 *  children. Equivalent child-to-parent check: nums[(i-1)/2] <= nums[i] for i >= 1."
 * Complexity: O(n) time, O(1) space. Recursive version: O(n) time, O(log n) stack.
 * =====================================================================================
 */
public class P374_CheckMinHeap {

    // =================================================================================
    // * APPROACH 1 — Recursive from the root
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "isHeap(i) is true if i has no children, or it's <= each existing child and both
    // ?    child subtrees are heaps. O(n) time, O(log n) recursion depth since the tree is
    // ?    complete."
    // * COMPLEXITY: Time O(n), Space O(log n).
    // =================================================================================
    static boolean isMinHeapRecursive(int[] a, int i) {
        int l = 2 * i + 1, r = 2 * i + 2;
        if (l >= a.length) return true;              // leaf
        if (a[i] > a[l]) return false;
        if (r < a.length && a[i] > a[r]) return false;
        return isMinHeapRecursive(a, l) && isMinHeapRecursive(a, r);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterate every child, compare with its parent
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every non-root index i has its parent at (i-1)/2. The array is a min-heap iff each
    // ?    parent is <= child, so I loop i from 1 and return false on any violation. O(n)
    // ?    time, O(1) space."
    //
    // * DRY RUN ([1, 3, 2, 0])
    //   i=1: parent 1 <= 3 ✓ ; i=2: 1 <= 2 ✓ ; i=3: parent index 1 (3) > 0 ✗ -> false
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean isMinHeap(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[(i - 1) / 2] > a[i]) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 2, 0}, b = {1, 2, 3, 4, 5};
        System.out.println(isMinHeapRecursive(a, 0) + " " + isMinHeap(a));   // false false
        System.out.println(isMinHeapRecursive(b, 0) + " " + isMinHeap(b));   // true true
    }
}
