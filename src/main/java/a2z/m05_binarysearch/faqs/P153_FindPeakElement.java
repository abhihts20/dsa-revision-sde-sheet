package a2z.m05_binarysearch.faqs;

/**
 * =====================================================================================
 * #153 Find peak element
 * https://takeuforward.org/practice/dsa/find-peak-element
 * =====================================================================================
 *
 * PROBLEM
 *   Return the index of ANY element strictly greater than its neighbours (out-of-bounds
 *   neighbours count as -infinity). Adjacent elements are distinct.
 *     Input : [1, 3, 20, 4, 1, 0]  ->  Output: 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why binary search works on an UNSORTED array (the key point):
 *    "If nums[mid] < nums[mid+1], I'm on an ascending slope. Going right, either the
 *     values keep rising until the last element, which is then a peak because its
 *     right neighbour is -inf, or they fall at some point, and that turning point is
 *     a peak. So a peak is guaranteed on the right. Symmetric for a descending slope.
 *     I only need ONE peak, so discarding half is safe."
 * 2. Approaches at a glance:
 *    | Approach            | Time     | Space |
 *    |---------------------|----------|-------|
 *    | Linear scan         | O(n)     | O(1)  |
 *    | Binary search slope | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P153_FindPeakElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every element against its neighbours
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Scan each index and return the first one greater than both neighbours, treating
    // ?    out-of-range neighbours as minus infinity. O(n)."
    //
    // * DRY RUN (arr = [1, 3, 20, 4, 1, 0])
    //    i | arr[i] | bigger than left ?  | bigger than right ? | verdict
    //    0 |    1   | i == 0 -> yes       | 1 > 3  -> no        | not a peak
    //    1 |    3   | 3 > 1  -> yes       | 3 > 20 -> no        | not a peak
    //    2 |   20   | 20 > 3 -> yes       | 20 > 4 -> yes       | PEAK -> return 2
    //   Both ends count as satisfied automatically (index 0 has no left neighbour,
    //   index n-1 no right), which is why an array sorted downward peaks at index 0.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int peakLinear(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n; i++) {
            boolean leftOk = i == 0 || arr[i] > arr[i - 1];
            boolean rightOk = i == n - 1 || arr[i] > arr[i + 1];
            if (leftOk && rightOk) return i;
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the slope
    // =================================================================================
    // ? INTUITION
    // ?   Compare arr[mid] with arr[mid+1]:
    // ?     arr[mid] < arr[mid+1] -> rising: a peak exists in (mid, high] -> low = mid + 1
    // ?     arr[mid] > arr[mid+1] -> falling: a peak exists in [low, mid]  -> high = mid
    // ?   When low == high, that index is a peak.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Even though the array isn't sorted, I can binary search on the slope. At mid I
    // ?    compare with mid+1. If the next element is bigger, I'm going uphill, and a peak
    // ?    must exist to the right, since the boundary beyond the array is minus infinity,
    // ?    so the climb has to end somewhere. So low = mid + 1. Otherwise I'm going
    // ?    downhill or I'm at a peak, so the peak is at mid or to its left: high = mid. When
    // ?    the range shrinks to one index, it's a peak. O(log n)."
    //
    // * DRY RUN (arr = [1, 3, 20, 4, 1, 0])
    //   low high mid | arr[mid] vs arr[mid+1] | action
    //    0    5   2  |  20 > 4  (falling)     | high = 2
    //    0    2   1  |  3 < 20  (rising)      | low = 2
    //   low == high == 2 -> peak at index 2
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int peak(int[] arr) {
        int low = 0, high = arr.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < arr[mid + 1]) low = mid + 1;   // uphill -> peak on the right
            else high = mid;                               // downhill/peak -> keep mid
        }
        return low;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 20, 4, 1, 0};
        System.out.println("Linear: " + peakLinear(a));                                  // 2
        System.out.println("Binary: " + peak(a) + " " + peak(new int[]{1, 2, 3, 4, 5})); // 2 4
    }
}
