package patterns.t04_binarysearch;

import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q05 Kth Smallest Element in a Sorted Matrix   PATTERN: binary search on the VALUE range
 * (LeetCode 378)
 * =====================================================================================
 *
 * PROBLEM
 *   n x n matrix, every row and column sorted ascending. Find the k-th smallest element.
 *     [[1,5,9],[10,11,13],[12,13,15]], k = 8  ->  13
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "k-th smallest" in a structure where COUNTING elements <= v is cheap. count(v) is
 * monotonic in v, so the answer is the smallest v with count(v) >= k, and v is always an
 * actual matrix element (the smallest such v must be present). Counting is an O(n)
 * staircase walk from the bottom-left corner.
 * (The same pattern solves: k-th smallest in a multiplication table, k-th smallest pair
 * distance.)
 *
 * | Approach                          | Time                  | Space |
 * |-----------------------------------|-----------------------|-------|
 * | Brute: flatten + sort             | O(n^2 log n)          | O(n^2)|
 * | Better: min-heap k-way merge      | O(k log n)            | O(n)  |
 * | Optimal: BS on value + staircase  | O(n log(max-min))     | O(1)  |
 * =====================================================================================
 */
public class Q05_KthSmallestInSortedMatrix {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[][] m, int k) {
        int n = m.length;
        int[] all = new int[n * n];
        int i = 0;
        for (int[] row : m) for (int v : row) all[i++] = v;
        java.util.Arrays.sort(all);
        return all[k - 1];
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: k-way merge of the rows with a min-heap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Push the first element of each row; pop k times, pushing
    // ?   the next element in the popped row. The k-th pop is the answer. O(k log n)."
    // =================================================================================
    static int better(int[][] m, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // (value, row, col)
        for (int r = 0; r < m.length; r++) pq.add(new int[]{m[r][0], r, 0});
        int[] cur = null;
        for (int i = 0; i < k; i++) {
            cur = pq.poll();
            if (cur[2] + 1 < m.length) pq.add(new int[]{m[cur[1]][cur[2] + 1], cur[1], cur[2] + 1});
        }
        return cur[0];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search on value, count with a staircase walk
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The answer lies in [m[0][0], m[n-1][n-1]]. For a candidate v, count the elements
    // ?    <= v: start at the bottom-left; if m[r][c] <= v, the whole column up to r counts
    // ?    (r+1 elements), so move right; else move up. That's O(n). Find the smallest v with
    // ?    count >= k. It's guaranteed to be in the matrix, because if it weren't, v-1 would
    // ?    have the same count. O(n log(range))."
    //
    // * DRY RUN (k = 8): range [1, 15]
    //   mid 8 -> count 2 (1,5) < 8 -> lo 9 ; mid 12 -> count 6 -> lo 13 ;
    //   mid 14 -> count 8 -> hi 14 ; mid 13 -> count 8 -> hi 13 -> 13
    // * COMPLEXITY: Time O(n log(max - min)), Space O(1).
    // =================================================================================
    static int optimal(int[][] m, int k) {
        int n = m.length;
        int lo = m[0][0], hi = m[n - 1][n - 1];
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (countLE(m, mid) >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    private static int countLE(int[][] m, int v) {
        int n = m.length, r = n - 1, c = 0, count = 0;
        while (r >= 0 && c < n) {
            if (m[r][c] <= v) { count += r + 1; c++; }   // whole column prefix counts
            else r--;
        }
        return count;
    }

    public static void main(String[] args) {
        int[][] m = {{1, 5, 9}, {10, 11, 13}, {12, 13, 15}};
        System.out.println(brute(m, 8) + " " + better(m, 8) + " " + optimal(m, 8));   // 13 13 13
        System.out.println(brute(m, 1) + " " + better(m, 1) + " " + optimal(m, 1));   // 1 1 1
    }
}
