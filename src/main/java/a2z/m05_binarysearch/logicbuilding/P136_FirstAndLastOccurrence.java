package a2z.m05_binarysearch.logicbuilding;

import java.util.Arrays;

/**
 * =====================================================================================
 * #136 First and last occurrence
 * https://takeuforward.org/practice/dsa/first-and-last-occurrence
 * =====================================================================================
 *
 * PROBLEM
 *   In a sorted array return [firstIndex, lastIndex] of target, or [-1, -1].
 *     Input : nums = [1, 2, 2, 2, 3], target = 2  ->  Output: [1, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Linear scan O(n). Lower bound + upper bound: first = lowerBound,
 *    last = upperBound - 1, after checking target exists. Or two direct binary searches
 *    that, on finding target, keep searching left (first) or right (last)."
 * 2. KEY INSIGHT: "Finding the target isn't enough; on a hit, record it and keep going
 *    in the direction of the extreme you want."
 * 3. Approaches at a glance:
 *    | Approach                        | Time     | Space |
 *    |---------------------------------|----------|-------|
 *    | Linear scan                     | O(n)     | O(1)  |
 *    | lowerBound / upperBound         | O(log n) | O(1)  |
 *    | Two biased binary searches      | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P136_FirstAndLastOccurrence {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Scan once: the first time I see target I record first, and every time I see it I
    // ?    update last. O(n), which degrades badly when the target repeats a lot."
    //
    // * DRY RUN (nums = [1, 2, 2, 2, 3], target = 2)
    //    i | nums[i] | match ? | first | last
    //    0 |    1    | no      |  -1   |  -1
    //    1 |    2    | YES     |   1   |   1   <- first is set once and never again
    //    2 |    2    | YES     |   1   |   2
    //    3 |    2    | YES     |   1   |   3
    //    4 |    3    | no      |   1   |   3
    //   -> [1, 3]. The scan cannot stop early at either end: it must see the whole run
    //   of 2s to know where it ends, which is exactly what two binary searches fix.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int[] firstLastLinear(int[] nums, int target) {
        int first = -1, last = -1;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) {
                if (first == -1) first = i;
                last = i;
            }
        }
        return new int[]{first, last};
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: lower bound and upper bound
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The first occurrence is the lower bound of target, provided the element there is
    // ?    actually the target. The last occurrence is upper bound minus one. Two binary
    // ?    searches, O(log n)."
    //
    // * DRY RUN ([1,2,2,2,3], 2): lowerBound = 1 (value 2 ✓), upperBound = 4 -> [1, 3]
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int[] firstLastBounds(int[] nums, int target) {
        int lb = bound(nums, target, false);         // first >= target
        if (lb == nums.length || nums[lb] != target) return new int[]{-1, -1};
        int ub = bound(nums, target, true);          // first > target
        return new int[]{lb, ub - 1};
    }

    // strict = false -> lower bound (>=), strict = true -> upper bound (>)
    private static int bound(int[] nums, int x, boolean strict) {
        int low = 0, high = nums.length - 1, ans = nums.length;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            boolean ok = strict ? nums[mid] > x : nums[mid] >= x;
            if (ok) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (Striver): two biased binary searches
    // =================================================================================
    // ? INTUITION
    // ?   Plain binary search, but on finding target:
    // ?     - for FIRST: record mid, then search LEFT (high = mid - 1);
    // ?     - for LAST : record mid, then search RIGHT (low = mid + 1).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I write binary search twice. In the 'first' version, when nums[mid] equals the
    // ?    target I save mid and keep searching the left half, since an earlier occurrence
    // ?    could exist. In the 'last' version I save mid and keep searching the right half.
    // ?    If the first search returns -1, the target is absent and I skip the second.
    // ?    O(log n) time, O(1) space."
    //
    // * DRY RUN (nums = [1, 2, 2, 2, 3], target = 2)
    //   FIRST: (0,4,2) ==2 first=2 high=1 ; (0,1,0) 1<2 low=1 ; (1,1,1) ==2 first=1 high=0 -> 1
    //   LAST : (0,4,2) ==2 last=2 low=3  ; (3,4,3) ==2 last=3 low=4 ; (4,4,4) 3>2 high=3 -> 3
    //   -> [1, 3]
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int[] firstLast(int[] nums, int target) {
        int first = firstOcc(nums, target);
        if (first == -1) return new int[]{-1, -1};   // absent -> no need for the second search
        return new int[]{first, lastOcc(nums, target)};
    }

    static int firstOcc(int[] nums, int target) {
        int low = 0, high = nums.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                ans = mid;
                high = mid - 1;                      // keep looking left
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    static int lastOcc(int[] nums, int target) {
        int low = 0, high = nums.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                ans = mid;
                low = mid + 1;                       // keep looking right
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 2, 2, 3};
        System.out.println("Linear : " + Arrays.toString(firstLastLinear(a, 2))); // [1, 3]
        System.out.println("Bounds : " + Arrays.toString(firstLastBounds(a, 2))); // [1, 3]
        System.out.println("Biased : " + Arrays.toString(firstLast(a, 2)) + " " + Arrays.toString(firstLast(a, 5))); // [1, 3] [-1, -1]
    }
}
