package a2z.m04_hashing;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #125 Longest Consecutive Sequence in an Array
 * https://takeuforward.org/practice/dsa/longest-consecutive-sequence-in-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return the length of the longest run of consecutive integer VALUES present in the
 *   array (their positions don't matter).
 *     Input : [9, 1, 4, 7, 3, 2, 8]
 *     Output: 4   (1, 2, 3, 4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Duplicates?" (They don't extend a run: [1,2,2,3] -> 3.) "Empty -> 0?"
 *
 * 2. Progression:
 *    "Brute: for each x, keep searching for x+1, x+2, ... with linear search, O(n^2) or
 *     worse. Better: sort, then count runs while skipping duplicates, O(n log n).
 *     Optimal: put everything in a HashSet and only start counting from numbers that
 *     BEGIN a sequence (x-1 not in the set). That's O(n)."
 *
 * 3. KEY INSIGHT:
 *    "Only start counting at the smallest element of a run. If x-1 exists, x is in the
 *     middle of someone else's run, so skip it. That way each element is walked over at
 *     most once overall."
 *
 * 4. Approaches at a glance:
 *    | Approach                          | Time       | Space |
 *    |-----------------------------------|------------|-------|
 *    | Linear search for x+1, x+2, ...   | O(n^2)     | O(1)  |
 *    | Sort + scan                       | O(n log n) | O(1)* |
 *    | HashSet + start-of-run check      | O(n)       | O(n)  |
 * =====================================================================================
 */
public class P125_LongestConsecutiveSequence {

    // =================================================================================
    // * APPROACH 1 — BRUTE: from each x, linear-search for x+1, x+2, ...
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each element x, I check whether x+1 exists by scanning the array, then x+2,
    // ?    and so on, counting how far the run goes. I keep the longest. Each existence
    // ?    check is O(n) and a run can be long, so it's O(n^2) or worse. The bottleneck is
    // ?    the existence check, which a sorted array or a hash set can speed up."
    //
    // * DRY RUN ([9,1,4,7,3,2,8]): x=1 -> 2? yes 3? yes 4? yes 5? no -> 4 ; x=7 -> 8, 9 -> 3
    // * COMPLEXITY: Time O(n^2) (or O(n^3) in the worst case), Space O(1).
    // =================================================================================
    static int longestBrute(int[] nums) {
        int best = 0;
        for (int x : nums) {
            int cur = x, len = 1;
            while (contains(nums, cur + 1)) {        // extend while next value exists
                cur++;
                len++;
            }
            best = Math.max(best, len);
        }
        return best;
    }

    private static boolean contains(int[] nums, int target) {
        for (int y : nums) if (y == target) return true;
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sort, then scan runs
    // =================================================================================
    // ? INTUITION
    // ?   After sorting, consecutive values are adjacent. Walk the array tracking
    // ?   lastSmaller (the last value counted in the current run):
    // ?     x == lastSmaller + 1 -> run continues (cnt++)
    // ?     x == lastSmaller     -> duplicate, ignore
    // ?     otherwise            -> new run starts (cnt = 1)
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I sort, consecutive values sit next to each other. I walk the sorted array
    // ?    with a counter for the current run. If the current value is exactly one more
    // ?    than the previous distinct value, the run grows; if it's equal, it's a
    // ?    duplicate and I skip it; otherwise a new run starts at 1. O(n log n) for sorting.
    // ?    It also modifies the array, or I sort a copy."
    //
    // * DRY RUN (sorted [1,2,3,4,7,8,9])
    //   x | lastSmaller | cnt | best
    //   1 | -inf -> 1   |  1  |  1
    //   2 | 1 -> 2      |  2  |  2
    //   3 |             |  3  |  3
    //   4 |             |  4  |  4
    //   7 | gap         |  1  |  4
    //   8 |             |  2  |  4
    //   9 |             |  3  |  4    -> 4
    //
    // * COMPLEXITY: Time O(n log n), Space O(1) extra if sorting in place (O(n) for the copy).
    // =================================================================================
    static int longestSort(int[] nums) {
        if (nums.length == 0) return 0;
        int[] a = nums.clone();
        Arrays.sort(a);
        long lastSmaller = Long.MIN_VALUE;           // last value included in the current run
        int cnt = 0, best = 0;
        for (int x : a) {
            if (x - 1 == lastSmaller) {              // continues the run
                cnt++;
                lastSmaller = x;
            } else if (x != lastSmaller) {           // gap -> start a new run
                cnt = 1;
                lastSmaller = x;
            }                                        // x == lastSmaller -> duplicate, skip
            best = Math.max(best, cnt);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: HashSet + start-of-sequence check
    // =================================================================================
    // ? INTUITION
    // ?   Put all values in a HashSet for O(1) lookups. For each value x in the set:
    // ?     - if x - 1 is in the set, x is NOT the start of its run -> skip it;
    // ?     - otherwise x starts a run: count x, x+1, x+2, ... while they're in the set.
    // ?   Each run is walked exactly once (from its start), so the total walking across
    // ?   all runs is O(n).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To get linear time I put every number into a HashSet. Then I iterate over the
    // ?    set, and for each number I first check whether number - 1 exists. If it does,
    // ?    this number is in the middle of a sequence, so I skip it. If it doesn't, it's
    // ?    the start of a sequence, and I count upward x+1, x+2, ... while they exist in the
    // ?    set. Because I only walk from sequence starts, every number is visited at most
    // ?    twice: once in the outer loop and once inside a walk. So it's O(n) time and O(n)
    // ?    space. I iterate over the set rather than the array so duplicates don't trigger
    // ?    repeated walks."
    //
    // * DRY RUN (set = {9, 1, 4, 7, 3, 2, 8})
    //   x | x-1 in set? | action
    //   9 | 8 yes       | skip
    //   1 | 0 no        | walk 1,2,3,4 -> len 4   best=4
    //   4 | 3 yes       | skip
    //   7 | 6 no        | walk 7,8,9   -> len 3   best=4
    //   3 | 2 yes       | skip
    //   2 | 1 yes       | skip
    //   8 | 7 yes       | skip
    //   Answer 4
    //
    // * COMPLEXITY
    //   Time : O(n) average — O(n) to build the set; each element is visited once by the
    //          outer loop and at most once more inside a walk.
    //   Space: O(n) — the set.
    // =================================================================================
    static int longestHash(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int x : nums) set.add(x);
        int best = 0;
        for (int x : set) {                          // iterate the set: no duplicate walks
            if (set.contains(x - 1)) continue;       // not the start of a run
            int cur = x, len = 1;
            while (set.contains(cur + 1)) {          // walk the run upward
                cur++;
                len++;
            }
            best = Math.max(best, len);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {9, 1, 4, 7, 3, 2, 8};
        System.out.println("Brute: " + longestBrute(a));                       // 4
        System.out.println("Sort : " + longestSort(a));                        // 4
        System.out.println("Hash : " + longestHash(a));                        // 4
        System.out.println("Dupes: " + longestHash(new int[]{1, 2, 2, 3}));    // 3
    }
}
