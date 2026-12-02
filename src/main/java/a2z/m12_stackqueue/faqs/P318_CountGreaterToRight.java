package a2z.m12_stackqueue.faqs;

import java.util.Arrays;

/**
 * =====================================================================================
 * #318 Number of Greater Elements to the Right
 * https://takeuforward.org/practice/dsa/number-of-greater-elements-to-the-right
 * =====================================================================================
 *
 * PROBLEM
 *   For each query index, count elements to its right that are STRICTLY greater.
 *     arr = [5, 2, 10, 4], indices = [0, 1]  ->  [1, 2]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Brute: for each query scan to the right: O(q * n). Fine for few queries.
 *    - Optimal for many queries: precompute the answer for EVERY index with a Fenwick Tree
 *      (BIT) over coordinate-compressed values, scanning right to left: O(n log n) +
 *      O(1) per query.
 * 2. KEY INSIGHT (BIT): "Scanning from the right, the BIT stores counts of values already
 *    seen (those to the right). For arr[i], 'count greater' = total seen - count(<= arr[i]),
 *    a prefix query on the rank of arr[i]."
 *    (Merge sort counting, like Count Inversions, is another O(n log n) option.)
 * 3. Approaches at a glance:
 *    | Approach                    | Precompute   | Per query |
 *    |-----------------------------|--------------|-----------|
 *    | Scan right per query        | -            | O(n)      |
 *    | Fenwick tree (all indices)  | O(n log n)   | O(1)      |
 * =====================================================================================
 */
public class P318_CountGreaterToRight {

    // =================================================================================
    // * APPROACH 1 — BRUTE: scan to the right for each query
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each query index i, I scan j from i + 1 to the end and count values greater
    // ?    than arr[i]. O(n) per query, so O(q * n) overall."
    // * DRY RUN: index 0 (5): [2,10,4] -> 10 -> 1 ; index 1 (2): [10,4] -> 2
    // * COMPLEXITY: Time O(q * n), Space O(1).
    // =================================================================================
    static int[] countBrute(int[] arr, int[] indices) {
        int[] res = new int[indices.length];
        for (int q = 0; q < indices.length; q++) {
            int i = indices[q], cnt = 0;
            for (int j = i + 1; j < arr.length; j++) if (arr[j] > arr[i]) cnt++;
            res[q] = cnt;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL for many queries: Fenwick tree over compressed values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compress the values to ranks 1..m so a Fenwick tree can index them. Scanning
    // ?    from the right, before inserting arr[i], the tree contains exactly the elements to
    // ?    its right. The count greater than arr[i] is the number inserted so far minus the
    // ?    prefix count up to arr[i]'s rank. I store that for every index, then answer each
    // ?    query in O(1). Precomputation is O(n log n)."
    //
    // * DRY RUN (arr = [5, 2, 10, 4]) ranks: 2->1, 4->2, 5->3, 10->4
    //   i=3 (4) : seen 0 -> greater 0 ; insert rank 2
    //   i=2 (10): seen 1, <=10 is 1 -> 0 ; insert rank 4
    //   i=1 (2) : seen 2, <=2 is 0  -> 2 ; insert rank 1
    //   i=0 (5) : seen 3, <=5 is 2 (ranks 1,2) -> 1
    //   answers for indices [0, 1] -> [1, 2]
    //
    // * COMPLEXITY: Time O(n log n + q), Space O(n).
    // =================================================================================
    static int[] countFenwick(int[] arr, int[] indices) {
        int n = arr.length;
        int[] sorted = arr.clone();
        Arrays.sort(sorted);
        int[] bit = new int[n + 1];
        int[] greater = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            int rank = Arrays.binarySearch(sorted, arr[i]);
            while (rank + 1 < n && sorted[rank + 1] == arr[i]) rank++;   // last position of the value
            rank++;                                  // 1-based rank of "<= arr[i]"
            int seen = n - 1 - i;                    // elements already inserted (to the right)
            greater[i] = seen - query(bit, rank);    // seen minus those <= arr[i]
            int firstRank = Arrays.binarySearch(sorted, arr[i]);
            while (firstRank > 0 && sorted[firstRank - 1] == arr[i]) firstRank--;
            update(bit, firstRank + 1);              // insert arr[i]
        }
        int[] res = new int[indices.length];
        for (int q = 0; q < indices.length; q++) res[q] = greater[indices[q]];
        return res;
    }

    private static void update(int[] bit, int i) {
        for (; i < bit.length; i += i & -i) bit[i]++;
    }

    private static int query(int[] bit, int i) {
        int s = 0;
        for (; i > 0; i -= i & -i) s += bit[i];
        return s;
    }

    public static void main(String[] args) {
        int[] arr = {5, 2, 10, 4}, idx = {0, 1};
        System.out.println(Arrays.toString(countBrute(arr, idx)) + " " + Arrays.toString(countFenwick(arr, idx)));   // [1, 2] x2
        int[] arr2 = {3, 3, 1, 5, 3}, idx2 = {0, 1, 2, 3, 4};
        System.out.println(Arrays.toString(countBrute(arr2, idx2)) + " " + Arrays.toString(countFenwick(arr2, idx2))); // [1,1,2,0,0] x2
    }
}
