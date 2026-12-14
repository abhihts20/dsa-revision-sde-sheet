package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #141 Single element in sorted array
 * https://takeuforward.org/practice/dsa/single-element-in-sorted-array
 * =====================================================================================
 *
 * PROBLEM
 *   In a sorted array every value appears exactly twice except one. Return the single
 *   value (aim for O(log n)).
 *     Input : [1, 1, 3, 3, 4, 8, 8]  ->  Output: 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Linear neighbour check O(n); XOR of all elements O(n) (pairs cancel);
 *    binary search on the PAIR PATTERN, O(log n)."
 *
 * 2. KEY INSIGHT (index parity):
 *    "Before the single element, every pair starts at an EVEN index: (even, odd).
 *     After the single element, pairs are shifted: (odd, even).
 *     So at mid I can tell which side of the single element I'm on just by checking
 *     whether mid is paired with the correct neighbour for its parity."
 *       index : 0 1 2 3 4 5 6
 *       value : 1 1 3 3 4 8 8
 *       pairs : (0,1) (2,3) | 4 | (5,6)  <- after the single, pairs start at odd index
 *
 * 3. Approaches at a glance:
 *    | Approach              | Time     | Space |
 *    |-----------------------|----------|-------|
 *    | Neighbour check       | O(n)     | O(1)  |
 *    | XOR all               | O(n)     | O(1)  |
 *    | Binary search parity  | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P141_SingleElementInSortedArray {

    // =================================================================================
    // * APPROACH 1 — BRUTE: compare each element with its neighbours
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "An element is the single one if it differs from both neighbours (treating out of
    // ?    bounds as different). One linear pass, O(n)."
    //
    // * DRY RUN (nums = [1, 1, 3, 3, 4, 8, 8])
    //    i | nums[i] | left differs ? | right differs ? | verdict
    //    0 |    1    | i == 0 -> yes  | 1 == 1 -> no    | has a partner on the right
    //    1 |    1    | 1 == 1 -> no   | 3 != 1 -> yes   | partner on the left
    //    2 |    3    | 1 != 3 -> yes  | 3 == 3 -> no    | partner on the right
    //    3 |    3    | 3 == 3 -> no   | 4 != 3 -> yes   | partner on the left
    //    4 |    4    | 3 != 4 -> yes  | 8 != 4 -> yes   | ALONE -> return 4
    //   Both neighbours differ only for the unpaired element, so this is correct but
    //   needs up to n checks; the index-parity trick gets there in O(log n).
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int singleLinear(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            boolean leftDiff = i == 0 || nums[i - 1] != nums[i];
            boolean rightDiff = i == n - 1 || nums[i + 1] != nums[i];
            if (leftDiff && rightDiff) return nums[i];
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — XOR of everything
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "XOR cancels equal pairs, so XOR-ing all elements leaves the single one. O(n) and
    // ?    O(1). Neat, but it doesn't use the sorted property, and we can do O(log n)."
    // * DRY RUN: 1^1^3^3^4^8^8 = 4
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int singleXor(int[] nums) {
        int x = 0;
        for (int v : nums) x ^= v;
        return x;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search on pair parity
    // =================================================================================
    // ? INTUITION
    // ?   Handle the edges first (single at index 0 or n-1), then search in [1, n-2] so
    // ?   mid-1 and mid+1 always exist.
    // ?     - If nums[mid] differs from both neighbours -> it's the answer.
    // ?     - If (mid is even and nums[mid] == nums[mid+1]) or
    // ?          (mid is odd  and nums[mid] == nums[mid-1])
    // ?       -> pairs are still "normal" here -> we're LEFT of the single -> low = mid + 1.
    // ?     - Otherwise we're RIGHT of the single -> high = mid - 1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In the part before the single element, each pair occupies (even, odd) indices.
    // ?    After it, pairs are (odd, even). At mid, I check if nums[mid] is unequal to both
    // ?    neighbours; if so, it's the answer. If mid is even and equals its right
    // ?    neighbour, or mid is odd and equals its left neighbour, the pattern is still
    // ?    normal, so the single element is to the right. Otherwise it's to the left. I
    // ?    handle index 0 and n-1 separately so neighbours always exist. O(log n) time,
    // ?    O(1) space."
    //
    // * DRY RUN (nums = [1, 1, 3, 3, 4, 8, 8], n = 7)
    //   edges: nums[0]==nums[1], nums[6]==nums[5] -> not at edges; search [1, 5]
    //   low high mid | neighbours          | pattern          | move
    //    1    5   3  | 3 == nums[2]=3      | odd & == left -> normal | low = 4
    //    4    5   4  | 4 != 3 and 4 != 8   | single found -> return 4
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int single(int[] nums) {
        int n = nums.length;
        if (n == 1) return nums[0];
        if (nums[0] != nums[1]) return nums[0];              // single at the start
        if (nums[n - 1] != nums[n - 2]) return nums[n - 1];  // single at the end
        int low = 1, high = n - 2;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] != nums[mid - 1] && nums[mid] != nums[mid + 1]) return nums[mid];
            boolean leftHalfNormal = (mid % 2 == 0 && nums[mid] == nums[mid + 1])
                    || (mid % 2 == 1 && nums[mid] == nums[mid - 1]);
            if (leftHalfNormal) low = mid + 1;               // single is to the right
            else high = mid - 1;                             // single is to the left
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 3, 3, 4, 8, 8};
        System.out.println("Linear: " + singleLinear(a));   // 4
        System.out.println("XOR   : " + singleXor(a));      // 4
        System.out.println("Binary: " + single(a) + " " + single(new int[]{1, 2, 2}) + " " + single(new int[]{1, 1, 2})); // 4 1 2
    }
}
