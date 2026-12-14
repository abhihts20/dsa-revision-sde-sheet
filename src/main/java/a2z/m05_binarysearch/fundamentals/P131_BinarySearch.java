package a2z.m05_binarysearch.fundamentals;

/**
 * =====================================================================================
 * #131 Search X in sorted array (Binary Search)
 * https://takeuforward.org/practice/dsa/search-x-in-sorted-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return the index of target in a SORTED array, or -1 if absent.
 *     Input : nums = [2, 5, 8, 12, 16], target = 12
 *     Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW (binary search fundamentals)
 * -------------------------------------------------------------------------------------
 * 1. When does binary search apply? "Whenever I can look at the middle and discard HALF
 *    of the search space for sure. Here that's guaranteed by sortedness."
 *
 * 2. Template details interviewers check:
 *    - mid = low + (high - low) / 2   (avoids int overflow of low + high)
 *    - loop while low <= high         (inclusive range [low, high])
 *    - move to mid + 1 / mid - 1      (mid is already checked; otherwise infinite loop)
 *
 * 3. Why O(log n): "Each step halves the range: n -> n/2 -> n/4 ... -> 1, which takes
 *    log2(n) steps. For n = 10^9 that's only about 30 comparisons."
 *
 * 4. Approaches at a glance:
 *    | Approach                    | Time     | Space      |
 *    |-----------------------------|----------|------------|
 *    | Linear search               | O(n)     | O(1)       |
 *    | Binary search (iterative)   | O(log n) | O(1)       |
 *    | Binary search (recursive)   | O(log n) | O(log n)   |
 * =====================================================================================
 */
public class P131_BinarySearch {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Ignoring sortedness, I can scan left to right: O(n). The sorted order lets me do
    // ?    much better."
    //
    // * DRY RUN (nums = [2, 5, 8, 12, 16], target = 12)
    //    i | nums[i] | action
    //    0 |    2    | 2 != 12  -> keep scanning
    //    1 |    5    | 5 != 12  -> keep scanning
    //    2 |    8    | 8 != 12  -> keep scanning
    //    3 |   12    | match    -> return 3
    //   (target = 6 would scan all 5 cells and return -1)
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int linearSearch(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) return i;
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative binary search
    // =================================================================================
    // ? INTUITION
    // ?   Compare target with the middle element:
    // ?     equal   -> found
    // ?     target > nums[mid] -> everything at or left of mid is too small -> low = mid + 1
    // ?     target < nums[mid] -> everything at or right of mid is too big   -> high = mid - 1
    // ?   When low > high, the range is empty: not present.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the array is sorted, I keep a search range [low, high]. I look at the middle
    // ?    element. If it equals the target, I return mid. If the target is bigger, the
    // ?    answer can only be to the right, so low = mid + 1. If it's smaller, high = mid -
    // ?    1. I compute mid as low + (high - low) / 2 to avoid overflow. When low passes
    // ?    high, the target isn't there. Each step halves the range, so it's O(log n) time
    // ?    and O(1) space."
    //
    // * DRY RUN (nums = [2, 5, 8, 12, 16], target = 12)
    //   low high mid | nums[mid] | action
    //    0    4   2  |    8      | 12 > 8  -> low = 3
    //    3    4   3  |   12      | found -> return 3
    //
    // * DRY RUN (target = 6): (0,4,2) 8 > 6 -> high=1 ; (0,1,0) 2 < 6 -> low=1 ;
    //   (1,1,1) 5 < 6 -> low=2 ; low > high -> -1
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int binarySearch(int[] nums, int target) {
        int low = 0, high = nums.length - 1;
        while (low <= high) {                        // range [low, high] is non-empty
            int mid = low + (high - low) / 2;        // overflow-safe midpoint
            if (nums[mid] == target) return mid;
            if (target > nums[mid]) low = mid + 1;   // discard left half (incl. mid)
            else high = mid - 1;                     // discard right half (incl. mid)
        }
        return -1;                                   // range became empty
    }

    // =================================================================================
    // * APPROACH 3 — Recursive binary search (same logic, O(log n) stack)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The recursive version takes the range as parameters. The base case is an empty
    // ?    range. Otherwise it compares with mid and recurses into one half. Same O(log n)
    // ?    time, but O(log n) stack space, so the iterative one is preferred."
    // * DRY RUN (nums = [2, 5, 8, 12, 16], target = 12)
    //   call (low, high) | mid | nums[mid] | action
    //        (0, 4)      |  2  |     8     | 12 > 8 -> recurse (3, 4)
    //        (3, 4)      |  3  |    12     | match  -> return 3
    //   The two frames above are the whole stack; the iterative version does the same
    //   work with no frames at all, which is the only difference between them.
    //
    // * COMPLEXITY: Time O(log n), Space O(log n).
    // =================================================================================
    static int binarySearchRecursive(int[] nums, int low, int high, int target) {
        if (low > high) return -1;                   // empty range
        int mid = low + (high - low) / 2;
        if (nums[mid] == target) return mid;
        if (target > nums[mid]) return binarySearchRecursive(nums, mid + 1, high, target);
        return binarySearchRecursive(nums, low, mid - 1, target);
    }

    public static void main(String[] args) {
        int[] a = {2, 5, 8, 12, 16};
        System.out.println("Linear   : " + linearSearch(a, 12));                          // 3
        System.out.println("Iterative: " + binarySearch(a, 12) + " / " + binarySearch(a, 6)); // 3 / -1
        System.out.println("Recursive: " + binarySearchRecursive(a, 0, a.length - 1, 12));   // 3
    }
}
