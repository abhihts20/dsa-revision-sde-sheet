package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #149 Kth Missing Positive Number
 * https://takeuforward.org/practice/dsa/kth-missing-positive-number
 * =====================================================================================
 *
 * PROBLEM
 *   Given a strictly increasing array of positive integers, return the k-th positive
 *   integer missing from it.
 *     Input : arr = [2, 3, 4, 7, 11], k = 5  ->  Output: 9
 *       missing: 1, 5, 6, 8, 9, 10, ...
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "If nothing were missing, arr[i] would equal i + 1. So the number of
 *    missing positives BEFORE arr[i] is missing(i) = arr[i] - (i + 1). It's
 *    non-decreasing, so I can binary search for where it crosses k."
 * 2. After the search, high is the last index with missing(high) < k. The answer is
 *    arr[high] + (k - missing(high)), which simplifies to high + 1 + k = low + k.
 * 3. Approaches at a glance:
 *    | Approach                         | Time     | Space |
 *    |----------------------------------|----------|-------|
 *    | Walk & shift k                   | O(n)     | O(1)  |
 *    | Binary search on missing count   | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P149_KthMissingPositive {

    // =================================================================================
    // * APPROACH 1 — BRUTE: shift k past every array element <= k
    // =================================================================================
    // ? INTUITION
    // ?   Start by assuming the answer is k. Walk the sorted array: every element <= the
    // ?   current answer occupies a slot, which pushes the answer one further (k++).
    // ?   Once an element exceeds k, nothing after it can affect the answer.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If no numbers were present, the k-th missing would be k. Each array element that
    // ?    is <= k takes up one of those first positions, so the answer shifts right by one.
    // ?    I walk the array, incrementing k for every element <= k, and stop at the first
    // ?    element > k. O(n)."
    //
    // * DRY RUN (arr = [2, 3, 4, 7, 11], k = 5)
    //   2 <= 5 -> k=6 ; 3 <= 6 -> k=7 ; 4 <= 7 -> k=8 ; 7 <= 8 -> k=9 ; 11 > 9 stop -> 9
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int kthMissingLinear(int[] arr, int k) {
        for (int x : arr) {
            if (x <= k) k++;                         // x occupies a slot before the answer
            else break;
        }
        return k;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the missing count
    // =================================================================================
    // ? INTUITION
    // ?   missing(i) = arr[i] - (i + 1) counts missing positives before arr[i].
    // ?   Find the largest index `high` with missing(high) < k. The k-th missing number lies
    // ?   after arr[high] by (k - missing(high)):
    // ?     ans = arr[high] + k - (arr[high] - (high + 1)) = high + 1 + k.
    // ?   After the standard loop, low = high + 1, so ans = low + k. This also works when
    // ?   high = -1 (answer = k: all missing before arr[0]).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For index i, the count of missing numbers before arr[i] is arr[i] - (i + 1),
    // ?    since without gaps arr[i] would equal i + 1. This count only grows, so I binary
    // ?    search for the last index where it's still less than k. Call that index high. The
    // ?    answer is arr[high] plus however many more missing numbers I need, which
    // ?    simplifies algebraically to high + 1 + k, and at the end of the loop that's
    // ?    low + k. O(log n) time."
    //
    // * DRY RUN (arr = [2, 3, 4, 7, 11], k = 5)
    //   missing per index: [1, 1, 1, 3, 6]
    //   low high mid | missing(mid) | < 5? | action
    //    0    4   2  |      1       | yes  | low = 3
    //    3    4   3  |      3       | yes  | low = 4
    //    4    4   4  |      6       | no   | high = 3
    //   low = 4 -> answer = low + k = 9
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int kthMissing(int[] arr, int k) {
        int low = 0, high = arr.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int missing = arr[mid] - (mid + 1);      // missing positives before arr[mid]
            if (missing < k) low = mid + 1;          // the k-th missing is further right
            else high = mid - 1;
        }
        return low + k;                              // = high + 1 + k
    }

    public static void main(String[] args) {
        int[] a = {2, 3, 4, 7, 11};
        System.out.println("Linear: " + kthMissingLinear(a, 5));                         // 9
        System.out.println("Binary: " + kthMissing(a, 5) + " " + kthMissing(new int[]{1, 2, 3, 4}, 2)); // 9 6
    }
}
