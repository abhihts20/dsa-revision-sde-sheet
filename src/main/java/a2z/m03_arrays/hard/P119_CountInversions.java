package a2z.m03_arrays.hard;

/**
 * =====================================================================================
 * #119 Count Inversions
 * https://takeuforward.org/practice/dsa/count-inversions
 * =====================================================================================
 *
 * PROBLEM
 *   Return the number of pairs (i, j) with i < j and nums[i] > nums[j].
 *     Input : [5, 3, 2, 4, 1]
 *     Output: 8   -> (5,3) (5,2) (5,4) (5,1) (3,2) (3,1) (2,1) (4,1)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "n up to 1e5?" Then the count can reach ~5e9, so return a long.
 *    "May I modify the array?" (Merge sort sorts it; clone if not allowed.)
 *
 * 2. Progression:
 *    "Brute: check all pairs, O(n^2). Optimal: piggy-back on merge sort. During the
 *     merge of two SORTED halves, when a right element is smaller than a left element,
 *     it's smaller than every remaining left element too, so I can count a whole block
 *     of inversions in O(1). That gives O(n log n)."
 *
 * 3. KEY INSIGHT:
 *    "Inversions = (within left half) + (within right half) + (cross pairs). Recursion
 *     counts the first two. While merging sorted halves, if left[i] > right[j], then
 *     left[i..mid] are ALL > right[j], which adds (mid - i + 1) cross inversions at once."
 *
 * 4. Pattern recognition: the same "count during merge" trick solves Reverse Pairs
 *    (#120), Count of Smaller Numbers After Self, and Global vs Local Inversions.
 *    (A Fenwick tree / BIT is another O(n log n) solution worth mentioning.)
 *
 * 5. Approaches at a glance:
 *    | Approach               | Time       | Space |
 *    |------------------------|------------|-------|
 *    | All pairs              | O(n^2)     | O(1)  |
 *    | Merge sort counting    | O(n log n) | O(n)  |
 * =====================================================================================
 */
public class P119_CountInversions {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: check every pair
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "By definition, I check every pair i < j and count those where nums[i] >
    // ?    nums[j]. That's O(n^2) time and O(1) space, too slow for n = 1e5. To speed it up
    // ?    I need to count many pairs at once, which sorted order allows."
    //
    // * DRY RUN ([5, 3, 2, 4, 1])
    //   i=0 (5): 3,2,4,1 all smaller -> 4
    //   i=1 (3): 2,1                 -> 2
    //   i=2 (2): 1                   -> 1
    //   i=3 (4): 1                   -> 1
    //   total 8
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static long countBrute(int[] nums) {
        long cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if (nums[i] > nums[j]) cnt++;        // an inverted pair
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: merge sort with counting
    // =================================================================================
    // ? INTUITION
    // ?   Merge sort splits [low..high] into [low..mid] and [mid+1..high], sorts each, then
    // ?   merges. Every inversion is either inside the left half, inside the right half
    // ?   (both counted by recursion), or a CROSS pair (one element in each half). Cross
    // ?   pairs are counted during merge:
    // ?     - left[i] <= right[j]: left[i] is not greater than right[j] (nor any later
    // ?       right element), so move left[i] to the output, no inversions.
    // ?     - left[i] >  right[j]: since the left half is sorted, left[i], left[i+1], ...,
    // ?       left[mid] are ALL > right[j]. That's (mid - i + 1) inversions involving
    // ?       right[j]. Count them and move right[j] to the output.
    // ?   Sorting doesn't destroy the count: cross pairs keep their "left index < right
    // ?   index" relationship regardless of the order within each half.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll modify merge sort. The answer is inversions inside the left half, plus
    // ?    inside the right half, plus pairs with one element on each side. The first two
    // ?    come from recursion. For the cross pairs, during the merge, both halves are
    // ?    sorted. When I'm about to take the right element because it's smaller than the
    // ?    current left element, it's also smaller than every element remaining in the
    // ?    left half, since those are even bigger. So I add mid - left + 1 to the count in
    // ?    one step. Merge sort is O(n log n), and the counting adds O(1) per step, so the
    // ?    total is O(n log n) time with O(n) extra space."
    //
    // * DRY RUN ([5, 3, 2, 4, 1])
    //   split [5,3,2] | [4,1]
    //     [5,3,2] -> [5] | [3,2]
    //        [3,2]: merge [3],[2]: 3 > 2 -> +1 (mid-i+1 = 1)       -> [2,3]   count=1
    //        merge [5],[2,3]: 5 > 2 -> +1 ; 5 > 3 -> +1             -> [2,3,5] count=3
    //     [4,1]: merge [4],[1]: 4 > 1 -> +1                         -> [1,4]   count=4
    //   merge [2,3,5] with [1,4]:
    //     2 > 1 -> +3 (2,3,5 all > 1)   count=7  -> out [1]
    //     2 <= 4 -> out [1,2] ; 3 <= 4 -> out [1,2,3]
    //     5 > 4 -> +1                   count=8  -> out [1,2,3,4] ; then 5
    //   Answer 8 ✓
    //
    // * COMPLEXITY
    //   Time : O(n log n).
    //   Space: O(n) temp arrays + O(log n) recursion.
    //
    // ! EDGE CASES: sorted array -> 0; reverse-sorted -> n(n-1)/2; duplicates are NOT
    // !   inversions (we use <= to take from the left on ties).
    // =================================================================================
    static long countInversions(int[] nums) {
        int[] a = nums.clone();                      // don't disturb the caller's array
        return mergeSortCount(a, 0, a.length - 1);
    }

    private static long mergeSortCount(int[] a, int low, int high) {
        if (low >= high) return 0;                   // 0 or 1 element: no inversions
        int mid = (low + high) >>> 1;
        long cnt = 0;
        cnt += mergeSortCount(a, low, mid);          // inversions inside left half
        cnt += mergeSortCount(a, mid + 1, high);     // inversions inside right half
        cnt += mergeAndCount(a, low, mid, high);     // cross inversions
        return cnt;
    }

    private static long mergeAndCount(int[] a, int low, int mid, int high) {
        int[] temp = new int[high - low + 1];
        int left = low, right = mid + 1, k = 0;
        long cnt = 0;
        while (left <= mid && right <= high) {
            if (a[left] <= a[right]) {
                temp[k++] = a[left++];               // no inversion with a[right]
            } else {
                cnt += (mid - left + 1);             // a[left..mid] are all > a[right]
                temp[k++] = a[right++];
            }
        }
        while (left <= mid) temp[k++] = a[left++];
        while (right <= high) temp[k++] = a[right++];
        System.arraycopy(temp, 0, a, low, temp.length);
        return cnt;
    }

    public static void main(String[] args) {
        int[] a = {5, 3, 2, 4, 1};
        System.out.println("Brute     : " + countBrute(a));                         // 8
        System.out.println("Merge sort: " + countInversions(a));                    // 8
        System.out.println("Sorted    : " + countInversions(new int[]{1, 2, 3}));   // 0
        System.out.println("Dupes     : " + countInversions(new int[]{2, 2, 1}));   // 2
    }
}
