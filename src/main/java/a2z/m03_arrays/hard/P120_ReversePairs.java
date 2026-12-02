package a2z.m03_arrays.hard;

/**
 * =====================================================================================
 * #120 Reverse Pairs
 * https://takeuforward.org/practice/dsa/reverse-pairs
 * =====================================================================================
 *
 * PROBLEM
 *   Return the number of pairs (i, j) with i < j and nums[i] > 2 * nums[j].
 *     Input : [1, 3, 2, 3, 1]
 *     Output: 2   -> (3,1) at indices (1,4) and (3,4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Values up to 2^31 - 1?" (Then 2 * nums[j] overflows int, so use long.)
 *
 * 2. Progression:
 *    "Brute: all pairs, O(n^2). Optimal: same idea as Count Inversions using merge sort,
 *     BUT the counting condition (a > 2b) differs from the merging condition (a > b),
 *     so I count in a SEPARATE pass before merging, using two pointers over the two
 *     sorted halves. Still O(n log n)."
 *
 * 3. KEY INSIGHT:
 *    "For sorted halves, as i moves right in the left half, the pointer j into the right
 *     half (first index where left[i] <= 2*right[j]) only ever moves right. So the
 *     counting pass over both halves is linear."
 *
 * 4. Why not count during the merge like inversions? (common follow-up)
 *    "The merge advances pointers based on a > b, but we need a > 2b. Those two
 *     conditions disagree (e.g. 3 vs 2: 3 > 2 but 3 < 4), so a single pass can't serve
 *     both. Counting first and then merging keeps each step simple and still linear."
 *
 * 5. Approaches at a glance:
 *    | Approach                        | Time       | Space |
 *    |---------------------------------|------------|-------|
 *    | All pairs                       | O(n^2)     | O(1)  |
 *    | Merge sort + separate count pass| O(n log n) | O(n)  |
 * =====================================================================================
 */
public class P120_ReversePairs {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: check every pair
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I check every pair i < j and count those with nums[i] > 2 * nums[j], doing the
    // ?    multiplication in long to avoid overflow. O(n^2) time, O(1) space."
    //
    // * DRY RUN ([1, 3, 2, 3, 1])
    //   i=1 (3): vs 2 (4) no, vs 3 (6) no, vs 1 (2) yes -> 1
    //   i=3 (3): vs 1 (2) yes                          -> 1
    //   total 2
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int reversePairsBrute(int[] nums) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if ((long) nums[i] > 2L * nums[j]) cnt++;   // long: 2*nums[j] may overflow int
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: merge sort with a separate counting pass
    // =================================================================================
    // ? INTUITION
    // ?   As in Count Inversions: total = left-half pairs + right-half pairs + cross pairs.
    // ?   For cross pairs, both halves [low..mid] and [mid+1..high] are sorted. For each i
    // ?   in the left half, move a pointer `right` forward while a[i] > 2 * a[right]. Then
    // ?   (right - (mid + 1)) right-half elements pair with a[i].
    // ?   Because the left half is sorted ascending, the next i is at least as large, so
    // ?   every right element that worked for a[i] also works for a[i+1]. The pointer
    // ?   never needs to move back, so the pass is linear.
    // ?   After counting, do a normal merge so parents receive sorted halves.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I reuse the merge sort framework from Count Inversions. After recursively
    // ?    sorting both halves, and before merging, I count the cross pairs. I keep a
    // ?    pointer into the right half. For each element in the left half, I advance that
    // ?    pointer while the left element is more than twice the right element. Everything
    // ?    before the pointer forms a valid pair, so I add right minus (mid + 1). Since the
    // ?    left half is sorted, the pointer only moves forward, which makes the count step
    // ?    O(n). Then I merge normally. The total is O(n log n) time with O(n) extra space."
    //
    // * DRY RUN ([1, 3, 2, 3, 1])
    //   split [1,3,2] | [3,1]
    //     [1,3,2] -> [1] | [3,2]
    //        count [3] vs [2]: 3 > 4? no -> 0 ; merge -> [2,3]
    //        count [1] vs [2,3]: 1 > 4? no -> 0 ; merge -> [1,2,3]
    //     [3,1]: count [3] vs [1]: 3 > 2 yes -> right moves 1 step -> +1 ; merge -> [1,3]
    //   count [1,2,3] vs [1,3]:
    //     i=1: 1 > 2? no               -> +0
    //     i=2: 2 > 2? no               -> +0
    //     i=3: 3 > 2 yes (right -> 1), 3 > 6? no -> +1
    //   total = 0 + 0 + 1 + 1 = 2 ✓
    //
    // * COMPLEXITY
    //   Time : O(n log n) — each level does O(n) counting + O(n) merging.
    //   Space: O(n) temp arrays + O(log n) recursion.
    // =================================================================================
    static int reversePairs(int[] nums) {
        int[] a = nums.clone();
        return mergeSortCount(a, 0, a.length - 1);
    }

    private static int mergeSortCount(int[] a, int low, int high) {
        if (low >= high) return 0;
        int mid = (low + high) >>> 1;
        int cnt = mergeSortCount(a, low, mid);       // pairs inside the left half
        cnt += mergeSortCount(a, mid + 1, high);     // pairs inside the right half
        cnt += countCrossPairs(a, low, mid, high);   // pairs across halves (halves are sorted)
        merge(a, low, mid, high);                    // keep the sorted invariant for parents
        return cnt;
    }

    private static int countCrossPairs(int[] a, int low, int mid, int high) {
        int cnt = 0;
        int right = mid + 1;                         // first right index NOT satisfying a[i] > 2*a[right]
        for (int i = low; i <= mid; i++) {
            while (right <= high && (long) a[i] > 2L * a[right]) {
                right++;                             // a[right] pairs with a[i] (and with later i's)
            }
            cnt += right - (mid + 1);                // all right elements before 'right' pair with a[i]
        }
        return cnt;
    }

    private static void merge(int[] a, int low, int mid, int high) {
        int[] temp = new int[high - low + 1];
        int l = low, r = mid + 1, k = 0;
        while (l <= mid && r <= high) temp[k++] = a[l] <= a[r] ? a[l++] : a[r++];
        while (l <= mid) temp[k++] = a[l++];
        while (r <= high) temp[k++] = a[r++];
        System.arraycopy(temp, 0, a, low, temp.length);
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 2, 3, 1};
        int[] big = {2147483647, 2147483647, 2147483647, 2147483647, 2147483647, 2147483647};
        System.out.println("Brute  : " + reversePairsBrute(a));   // 2
        System.out.println("Optimal: " + reversePairs(a));        // 2
        System.out.println("Overflow-safe: " + reversePairs(big)); // 0
    }
}
