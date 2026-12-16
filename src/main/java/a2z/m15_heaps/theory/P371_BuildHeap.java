package a2z.m15_heaps.theory;

import java.util.Arrays;

/**
 * =====================================================================================
 * #371 Build heap from a given Array
 * https://takeuforward.org/practice/dsa/build-heap-from-a-given-array
 * =====================================================================================
 *
 * PROBLEM
 *   Rearrange the array in place into a valid min-heap.
 *     [9, 4, 7, 1]  ->  [1, 4, 7, 9]  (one valid heap)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Insert elements one by one (sift up each): O(n log n).
 *    - Bottom-up heapify (Floyd): sift DOWN every internal node from the last one
 *      (n/2 - 1) to the root: O(n).
 * 2. Why bottom-up is O(n) (classic follow-up): "Half the nodes are leaves (0 work), a
 *    quarter sift at most 1 level, an eighth at most 2... Sum of n/2^(h+1) * h is O(n)."
 * 3. Why start at n/2 - 1: nodes after it are leaves and already valid heaps.
 * =====================================================================================
 */
public class P371_BuildHeap {

    // =================================================================================
    // * APPROACH 1 — Insert one by one with sift up
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I treat the first i elements as a heap and 'insert' element i by sifting it up.
    // ?    Each insertion is O(log n): O(n log n) total."
    //
    // * DRY RUN (a = [9, 4, 7, 1])
    //   Each element in turn is treated as newly inserted at its index and sifted UP
    //   past any larger parent.
    //    insert index | swaps (child -> parent) | array after
    //         1       | 1 -> 0                  | [4, 9, 7, 1]
    //         2       | none (7 > parent 4)     | [4, 9, 7, 1]
    //         3       | 3 -> 1, then 1 -> 0     | [1, 4, 7, 9]
    //   -> [1, 4, 7, 9], a valid min-heap.
    //   Index 3 is the expensive case: the value 1 climbs the full height of the tree.
    //   That is why this is O(n log n) — each of n insertions can travel O(log n) levels.
    //   Building from the bottom with siftDown instead is O(n), because the many nodes
    //   near the leaves have almost no distance to fall. Stating that bound, and why it
    //   is not O(n log n), is usually the point of the question.
    //
    // * COMPLEXITY: Time O(n log n), Space O(1).
    // =================================================================================
    static void buildByInsert(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int c = i;
            while (c > 0 && a[(c - 1) / 2] > a[c]) {   // sift up
                int p = (c - 1) / 2;
                int t = a[p]; a[p] = a[c]; a[c] = t;
                c = p;
            }
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: bottom-up heapify (Floyd's algorithm)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Leaves are already one-element heaps. So I start from the last internal node,
    // ?    index n/2 - 1, and go backward to the root, sifting each node down. When I process
    // ?    a node, both its subtrees are already heaps, so one sift-down fixes it. Most nodes
    // ?    are near the bottom and sift only a little, so the total is O(n), not O(n log n)."
    //
    // * DRY RUN ([9, 4, 7, 1])   n = 4, start at index 1
    //   i=1 (4): child 1 at index 3 is smaller -> swap -> [9, 1, 7, 4]
    //   i=0 (9): children 1, 7 -> swap with 1 -> [1, 9, 7, 4] ; index 1: child 4 < 9 -> [1, 4, 7, 9]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void buildHeap(int[] a) {
        for (int i = a.length / 2 - 1; i >= 0; i--) P370_HeapifyAlgorithm.siftDown(a, i, a.length);
    }

    static boolean isMinHeap(int[] a) {
        for (int i = 0; 2 * i + 1 < a.length; i++) {
            if (a[i] > a[2 * i + 1] || (2 * i + 2 < a.length && a[i] > a[2 * i + 2])) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        int[] a = {9, 4, 7, 1}, b = {9, 4, 7, 1};
        buildByInsert(a);
        buildHeap(b);
        System.out.println(Arrays.toString(a) + " " + isMinHeap(a) + " | " + Arrays.toString(b) + " " + isMinHeap(b));
    }
}
