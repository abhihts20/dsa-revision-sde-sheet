package a2z.m05_binarysearch.twod;

import java.util.Arrays;

/**
 * =====================================================================================
 * #162 Matrix Median
 * https://takeuforward.org/practice/dsa/matrix-median
 * =====================================================================================
 *
 * PROBLEM
 *   Given a ROW-WISE sorted n x m matrix with an odd number of elements, return the
 *   median of all elements.
 *     Input : [[1, 3, 5], [2, 6, 9], [3, 6, 9]]  ->  Output: 5
 *       sorted: 1 2 3 3 5 6 6 9 9 -> middle (5th of 9) = 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: copy all n*m values, sort, take the middle: O(nm log nm).
 *    Optimal: binary search on the VALUE of the median: O(n log m log(range))."
 * 2. KEY INSIGHT:
 *    "The median is the smallest value x such that more than half the elements are
 *     <= x, i.e. count(<= x) > (n*m)/2. count(<= x) is monotonic in x, and each row is
 *     sorted, so count(<= x) = sum over rows of upperBound(row, x)."
 * 3. Range: [min of first column, max of last column].
 * 4. Approaches at a glance:
 *    | Approach                        | Time                       | Space  |
 *    |---------------------------------|----------------------------|--------|
 *    | Flatten + sort                  | O(nm log(nm))              | O(nm)  |
 *    | Binary search on value          | O(n log m * log(range))    | O(1)   |
 * =====================================================================================
 */
public class P162_MatrixMedian {

    // =================================================================================
    // * APPROACH 1 — BRUTE: flatten, sort, take the middle
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Put all elements in one array, sort it, and return the element at index
    // ?    (n*m) / 2. O(nm log nm) time and O(nm) space."
    // * DRY RUN: [1,2,3,3,5,6,6,9,9] -> index 4 -> 5
    // * COMPLEXITY: Time O(nm log nm), Space O(nm).
    // =================================================================================
    static int medianBrute(int[][] mat) {
        int n = mat.length, m = mat[0].length, k = 0;
        int[] all = new int[n * m];
        for (int[] row : mat) for (int v : row) all[k++] = v;
        Arrays.sort(all);
        return all[(n * m) / 2];
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the answer value
    // =================================================================================
    // ? INTUITION
    // ?   need = (n*m)/2 = number of elements strictly before the median in sorted order.
    // ?   For candidate x, cnt(x) = #elements <= x (sum of upper bounds per row).
    // ?     cnt(x) <= need -> x is too small (median is bigger) -> low = mid + 1
    // ?     cnt(x) >  need -> x might be the median or larger   -> high = mid - 1
    // ?   The loop ends with low = smallest x having cnt(x) > need = the median, and it's
    // ?   always an actual matrix value (cnt only increases at matrix values).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In sorted order, the median has exactly (n*m)/2 elements before it. So the median
    // ?    is the smallest value x for which more than (n*m)/2 elements are <= x. I binary
    // ?    search x between the smallest and largest elements. For each x, I count the
    // ?    elements <= x by doing an upper-bound binary search in every row, since rows are
    // ?    sorted: O(n log m). If the count is at most half, the median is larger; otherwise
    // ?    x could be the median and I search smaller. The final low is the median. Total
    // ?    O(n log m log(range)), with O(1) extra space."
    //
    // * DRY RUN (mat = [[1,3,5],[2,6,9],[3,6,9]]) need = 4, range [1, 9]
    //   low high mid | count(<= mid)       | > 4? | action
    //    1    9   5  | 3 + 1 + 1 = 5       | yes  | high = 4
    //    1    4   2  | 1 + 1 + 0 = 2       | no   | low = 3
    //    3    4   3  | 2 + 1 + 1 = 4       | no   | low = 4
    //    4    4   4  | 2 + 1 + 1 = 4       | no   | low = 5
    //   low = 5 -> median 5
    //
    // * COMPLEXITY: Time O(n log m log(max - min)), Space O(1).
    // =================================================================================
    static int median(int[][] mat) {
        int n = mat.length, m = mat[0].length;
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int[] row : mat) {
            low = Math.min(low, row[0]);              // smallest is in the first column
            high = Math.max(high, row[m - 1]);        // largest is in the last column
        }
        int need = (n * m) / 2;                       // elements strictly before the median
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cnt = countLessEqual(mat, mid);
            if (cnt <= need) low = mid + 1;           // too few elements <= mid -> median bigger
            else high = mid - 1;                      // enough elements -> median <= mid
        }
        return low;
    }

    private static int countLessEqual(int[][] mat, int x) {
        int cnt = 0;
        for (int[] row : mat) cnt += upperBound(row, x);   // #elements <= x in this row
        return cnt;
    }

    private static int upperBound(int[] row, int x) {
        int low = 0, high = row.length - 1, ans = row.length;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (row[mid] > x) { ans = mid; high = mid - 1; }
            else low = mid + 1;
        }
        return ans;
    }

    public static void main(String[] args) {
        int[][] mat = {{1, 3, 5}, {2, 6, 9}, {3, 6, 9}};
        System.out.println("Sort  : " + medianBrute(mat));   // 5
        System.out.println("Binary: " + median(mat));        // 5
    }
}
