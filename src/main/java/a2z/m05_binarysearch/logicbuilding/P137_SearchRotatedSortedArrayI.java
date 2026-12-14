package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #137 Search in rotated sorted array-I
 * https://takeuforward.org/practice/dsa/search-in-rotated-sorted-array-i
 * =====================================================================================
 *
 * PROBLEM
 *   A sorted array of DISTINCT values was rotated at an unknown pivot. Return the index
 *   of k, or -1.
 *     Input : nums = [6, 7, 1, 2, 3, 4], k = 3  ->  Output: 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Distinct values?" (Yes. Duplicates are #138.)
 *
 * 2. KEY INSIGHT (the whole problem):
 *    "When I split a rotated sorted array at mid, AT LEAST ONE HALF IS SORTED. I can
 *     tell which one by comparing nums[low] with nums[mid]. In the sorted half I can
 *     check with a simple range test whether k lies there; if yes go there, if not go to
 *     the other half."
 *
 * 3. Why one half is always sorted: the rotation point (the drop) is in only one place,
 *    so it can lie in at most one of the two halves.
 *
 * 4. Approaches at a glance:
 *    | Approach                        | Time     | Space |
 *    |---------------------------------|----------|-------|
 *    | Linear search                   | O(n)     | O(1)  |
 *    | Find pivot + 2 binary searches  | O(log n) | O(1)  |
 *    | Single pass "sorted half" BS    | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P137_SearchRotatedSortedArrayI {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "A plain scan works in O(n) but ignores the structure."
    //
    // * DRY RUN (nums = [6, 7, 1, 2, 3, 4], k = 3)
    //    i | nums[i] | action
    //    0 |    6    | != 3 -> keep scanning
    //    1 |    7    | != 3 -> keep scanning
    //    2 |    1    | != 3 -> keep scanning
    //    3 |    2    | != 3 -> keep scanning
    //    4 |    3    | match -> return 4
    //   Note this never once used the fact that the array is two sorted runs; that is
    //   the whole information the O(log n) version exploits.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int searchLinear(int[] nums, int k) {
        for (int i = 0; i < nums.length; i++) if (nums[i] == k) return i;
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: find the rotation point, then search the correct part
    // =================================================================================
    // ? INTUITION
    // ?   The array = two sorted runs [pivot..n-1] and [0..pivot-1], where pivot is the
    // ?   index of the minimum. Find pivot with binary search (see #139), then binary
    // ?   search in whichever run can contain k.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A rotated array is two sorted pieces. I first find the index of the minimum by
    // ?    binary search: if nums[mid] > nums[high], the minimum is to the right, else it's
    // ?    at mid or to the left. Then k is in the right piece if it's between nums[pivot]
    // ?    and nums[n-1], otherwise in the left piece, and I do a normal binary search
    // ?    there. O(log n), but two passes."
    //
    // * DRY RUN ([6,7,1,2,3,4], k=3): pivot = 2 ; 1 <= 3 <= 4 -> search [2..5] -> index 4
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int searchViaPivot(int[] nums, int k) {
        int n = nums.length;
        int low = 0, high = n - 1;
        while (low < high) {                         // find index of the minimum
            int mid = low + (high - low) / 2;
            if (nums[mid] > nums[high]) low = mid + 1;   // min is right of mid
            else high = mid;                              // min is mid or left of it
        }
        int pivot = low;
        if (k >= nums[pivot] && k <= nums[n - 1]) return bs(nums, pivot, n - 1, k);
        return bs(nums, 0, pivot - 1, k);
    }

    private static int bs(int[] a, int low, int high, int k) {
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (a[mid] == k) return mid;
            if (a[mid] < k) low = mid + 1; else high = mid - 1;
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: one binary search using the "sorted half" rule
    // =================================================================================
    // ? INTUITION
    // ?   At each step:
    // ?     if nums[mid] == k -> done.
    // ?     if nums[low] <= nums[mid] -> LEFT half [low..mid] is sorted.
    // ?          k in [nums[low], nums[mid]) ? go left : go right.
    // ?     else -> RIGHT half [mid..high] is sorted.
    // ?          k in (nums[mid], nums[high]] ? go right : go left.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In one binary search: at each mid, one of the two halves must be sorted. If
    // ?    nums[low] <= nums[mid], the left half is sorted, so I check whether k lies
    // ?    between nums[low] and nums[mid]. If it does I search left, otherwise right. If
    // ?    the left half isn't sorted, the right half is, and I check whether k lies between
    // ?    nums[mid] and nums[high]. I always discard half, so it's O(log n) time and O(1)
    // ?    space."
    //
    // * DRY RUN (nums = [6, 7, 1, 2, 3, 4], k = 3)
    //   low high mid | nums[low],nums[mid],nums[high] | sorted half | k in it? | move
    //    0    5   2  |  6, 1, 4                       | right (1..4)| yes      | low = 3
    //    3    5   4  |  2, 3, 4                       | nums[mid]==3 -> return 4
    //
    // * DRY RUN (k = 7): (0,5,2) right sorted [1..4], 7 not in -> high = 1 ;
    //   (0,1,0) nums[0]=6 != 7, left sorted [6..6]? 6<=7<6 no -> low=1 ; (1,1,1) found 1
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int search(int[] nums, int k) {
        int low = 0, high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == k) return mid;
            if (nums[low] <= nums[mid]) {                    // left half is sorted
                if (nums[low] <= k && k < nums[mid]) high = mid - 1;  // k inside left half
                else low = mid + 1;
            } else {                                         // right half is sorted
                if (nums[mid] < k && k <= nums[high]) low = mid + 1;  // k inside right half
                else high = mid - 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {6, 7, 1, 2, 3, 4};
        System.out.println("Linear: " + searchLinear(a, 3));                           // 4
        System.out.println("Pivot : " + searchViaPivot(a, 3) + " " + searchViaPivot(a, 7)); // 4 1
        System.out.println("Single: " + search(a, 3) + " " + search(a, 7) + " " + search(a, 5)); // 4 1 -1
    }
}
