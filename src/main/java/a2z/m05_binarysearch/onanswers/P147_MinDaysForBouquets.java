package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #147 Minimum days to make M bouquets
 * https://takeuforward.org/practice/dsa/minimum-days-to-make-m-bouquets
 * =====================================================================================
 *
 * PROBLEM
 *   nums[i] = bloom day of rose i. A bouquet needs k ADJACENT bloomed roses. Return the
 *   minimum day on which m bouquets can be made, or -1 if impossible.
 *     Input : nums = [1, 10, 3, 10, 2], m = 3, k = 1  ->  Output: 3
 *       day 3: bloomed = [x, _, x, _, x] -> 3 single-rose bouquets ✓
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Impossible check first: "If m * k > n there aren't enough roses: return -1."
 *    (Use long: m * k can overflow.)
 * 2. Answer range: day in [min(nums), max(nums)]. By max day, everything has bloomed.
 * 3. Monotonic: "If it's possible on day D, it's possible on any later day (roses never
 *    un-bloom). So find the FIRST feasible day."
 * 4. Feasibility check(day): scan left to right counting consecutive bloomed roses;
 *    every time the run reaches k, form a bouquet and reset the run. A non-bloomed
 *    rose also resets it.
 * 5. Approaches at a glance:
 *    | Approach                    | Time                      | Space |
 *    |-----------------------------|---------------------------|-------|
 *    | Try every day min..max      | O((max - min + 1) * n)    | O(1)  |
 *    | Binary search on the day    | O(n * log(max - min + 1)) | O(1)  |
 * =====================================================================================
 */
public class P147_MinDaysForBouquets {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every day from min to max
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I check each day from the earliest bloom to the latest bloom with the
    // ?    feasibility function, and return the first day that works. If m*k > n, it's
    // ?    impossible. O((max - min) * n)."
    //
    // * DRY RUN (nums = [1, 10, 3, 10, 2], m = 3, k = 1)
    //   m*k = 3 flowers needed, 5 available -> feasible, so the scan runs from
    //   lo = min = 1 to hi = max = 10.
    //    day | bloomed (nums[i] <= day) | bouquets of 1 adjacent | enough (>= 3) ?
    //     1  |     [1, 0, 0, 0, 0]      |           1            | no
    //     2  |     [1, 0, 0, 0, 1]      |           2            | no
    //     3  |     [1, 0, 1, 0, 1]      |           3            | YES -> return 3
    //   Once a flower blooms it stays bloomed, so the bouquet count never falls as
    //   the day grows: the same monotonicity binary search exploits.
    //
    // * COMPLEXITY: Time O((max-min+1) * n), Space O(1).
    // =================================================================================
    static int minDaysLinear(int[] nums, int m, int k) {
        if ((long) m * k > nums.length) return -1;
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int x : nums) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
        for (int day = lo; day <= hi; day++) {
            if (possible(nums, day, m, k)) return day;
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the day
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First, if m times k exceeds the number of roses, it's impossible. Otherwise the
    // ?    answer is between the earliest and latest bloom days, and feasibility is
    // ?    monotonic in the day. I binary search: for mid, I count bouquets by scanning and
    // ?    counting consecutive bloomed roses; each time the count reaches k, that's a
    // ?    bouquet and I reset. If I get at least m bouquets, mid works, so I record it and
    // ?    search earlier; otherwise later. O(n log(max - min))."
    //
    // * DRY RUN (nums = [1, 10, 3, 10, 2], m = 3, k = 1)   range [1, 10], ans = -1
    //   low high mid | bloomed by mid      | bouquets | >= 3? | action
    //    1   10   5  | 1,_,3,_,2 -> 3      |    3     | yes   | ans=5, high=4
    //    1    4   2  | 1,_,_,_,2 -> 2      |    2     | no    | low=3
    //    3    4   3  | 1,_,3,_,2 -> 3      |    3     | yes   | ans=3, high=2
    //   return 3
    //
    // * COMPLEXITY: Time O(n log(max - min)), Space O(1).
    // =================================================================================
    static int minDays(int[] nums, int m, int k) {
        if ((long) m * k > nums.length) return -1;   // not enough roses at all
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int x : nums) { low = Math.min(low, x); high = Math.max(high, x); }
        int ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (possible(nums, mid, m, k)) {
                ans = mid;                           // feasible; try an earlier day
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    // Can we make at least m bouquets of k adjacent roses using roses bloomed by 'day'?
    private static boolean possible(int[] nums, int day, int m, int k) {
        int run = 0, bouquets = 0;
        for (int bloom : nums) {
            if (bloom <= day) {
                run++;                               // extend the current adjacent run
                if (run == k) {                      // enough adjacent roses for one bouquet
                    bouquets++;
                    run = 0;
                }
            } else {
                run = 0;                             // a non-bloomed rose breaks adjacency
            }
        }
        return bouquets >= m;
    }

    public static void main(String[] args) {
        int[] a = {1, 10, 3, 10, 2};
        System.out.println("Linear: " + minDaysLinear(a, 3, 1));                        // 3
        System.out.println("Binary: " + minDays(a, 3, 1) + " " + minDays(a, 3, 2));     // 3 -1
        System.out.println("Binary: " + minDays(new int[]{7, 7, 7, 7, 13, 11, 12, 7}, 2, 3)); // 12
    }
}
