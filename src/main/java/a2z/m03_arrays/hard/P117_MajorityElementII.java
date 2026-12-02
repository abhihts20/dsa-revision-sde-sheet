package a2z.m03_arrays.hard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * #117 Majority Element-II
 * https://takeuforward.org/practice/dsa/majority-element-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Return all elements that appear MORE THAN n/3 times (any order).
 *     Input : [2, 2, 1, 3, 1, 1, 2]   (n = 7, n/3 = 2)
 *     Output: [1, 2]                  (1 and 2 both appear 3 times)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Strictly more than floor(n/3)?" (Yes.)
 *    - "Is any such element guaranteed?" (No, so the answer can be empty. That means
 *      Moore's candidates MUST be verified.)
 *
 * 2. The fact to state upfront (it drives the optimal solution):
 *    "At most TWO elements can appear more than n/3 times. Three such elements would
 *     need more than n elements in total."
 *
 * 3. Progression:
 *    "Brute: count each element, O(n^2). Better: HashMap counts, O(n) time and O(n)
 *     space. Optimal: extended Moore's Voting with two candidates and two counters,
 *     O(n) time and O(1) space, plus a verification pass."
 *
 * 4. KEY INSIGHT:
 *    "Cancel out TRIPLES of distinct elements. Each cancellation removes 3 elements,
 *     at most one of them from any true majority-by-n/3 element, so such an element
 *     always survives as one of the two candidates."
 *
 * 5. Approaches at a glance:
 *    | Approach                    | Time   | Space |
 *    |-----------------------------|--------|-------|
 *    | Brute (count each)          | O(n^2) | O(1)  |
 *    | HashMap counts              | O(n)   | O(n)  |
 *    | Extended Moore's voting     | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P117_MajorityElementII {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: count every element
    // =================================================================================
    // ? INTUITION
    // ?   For each element not yet in the answer, count its occurrences. If the count is
    // ?   above n/3, add it. Stop early once two answers are found, since there can't be
    // ?   a third.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every element I count how many times it appears with a second loop. If it's
    // ?    more than n/3 and I haven't added it already, I add it to the result. Since at
    // ?    most two elements can qualify, I break once I have two. Still O(n^2) time, O(1)
    // ?    extra space."
    //
    // * DRY RUN ([2,2,1,3,1,1,2], n/3 = 2)
    //   x=2 -> count 3 > 2 -> add [2]
    //   x=2 -> already added
    //   x=1 -> count 3 > 2 -> add [2,1] -> size 2 -> break
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static List<Integer> majorityBrute(int[] nums) {
        List<Integer> res = new ArrayList<>();
        int n = nums.length;
        for (int x : nums) {
            if (res.contains(x)) continue;          // already counted this value
            int cnt = 0;
            for (int y : nums) if (y == x) cnt++;
            if (cnt > n / 3) res.add(x);
            if (res.size() == 2) break;             // at most two answers exist
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: HashMap frequency count
    // =================================================================================
    // ? INTUITION
    // ?   Count in one pass. Add an element to the answer the moment its count becomes
    // ?   exactly floor(n/3) + 1, so it's added once and never twice.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a HashMap of counts. While scanning, when an element's count hits exactly
    // ?    n/3 + 1, it has just crossed the threshold, so I add it. Using 'exactly equal'
    // ?    means I add each answer once without needing a set. O(n) time but O(n) space."
    //
    // * DRY RUN ([2,2,1,3,1,1,2], threshold = 3)
    //   2:1, 2:2, 1:1, 3:1, 1:2, 1:3 -> add 1, 2:3 -> add 2   => [1, 2]
    //
    // * COMPLEXITY: Time O(n) average, Space O(n).
    // =================================================================================
    static List<Integer> majorityHash(int[] nums) {
        List<Integer> res = new ArrayList<>();
        Map<Integer, Integer> cnt = new HashMap<>();
        int need = nums.length / 3 + 1;              // smallest count that qualifies
        for (int x : nums) {
            int c = cnt.merge(x, 1, Integer::sum);
            if (c == need) res.add(x);               // just crossed the threshold
            if (res.size() == 2) break;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: extended Moore's Voting (two candidates)
    // =================================================================================
    // ? INTUITION
    // ?   Keep up to two candidates (el1, el2) with counters (c1, c2). For each x:
    // ?     1. c1 == 0 and x != el2  -> x becomes candidate 1
    // ?     2. c2 == 0 and x != el1  -> x becomes candidate 2
    // ?     3. x == el1              -> c1++
    // ?     4. x == el2              -> c2++
    // ?     5. otherwise             -> c1--, c2--   (x cancels one vote of EACH candidate:
    // ?                                              three distinct values removed together)
    // ?   The "x != el2" / "x != el1" checks in 1 and 2 stop the SAME value from
    // ?   occupying both candidate slots.
    // ?   A true answer (> n/3 occurrences) can't be eliminated by triple cancellations,
    // ?   but the survivors may be false positives, so verify with a second pass.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "At most two elements can appear more than n/3 times, so I extend Moore's voting
    // ?    to two candidates. When a counter is zero and the current element isn't the
    // ?    other candidate, I adopt it. If it matches a candidate, I increment that
    // ?    counter. If it matches neither, I decrement both. That's like discarding three
    // ?    distinct elements at once, and an element with more than n/3 occurrences can't
    // ?    be fully discarded that way. The candidates aren't guaranteed to be valid, so
    // ?    in a second pass I count them and keep those above n/3. O(n) time, O(1) space."
    //
    // * DRY RUN ([2, 2, 1, 3, 1, 1, 2])
    //   x | rule                 | el1 c1 | el2 c2
    //   2 | c1==0 -> take        |  2  1  |  -  0
    //   2 | ==el1                |  2  2  |  -  0
    //   1 | c2==0, !=el1 -> take |  2  2  |  1  1
    //   3 | neither -> both --   |  2  1  |  1  0
    //   1 | c2==0, !=el1 -> take |  2  1  |  1  1
    //   1 | ==el2                |  2  1  |  1  2
    //   2 | ==el1                |  2  2  |  1  2
    //   Verify: count(2) = 3 > 2 ✓, count(1) = 3 > 2 ✓  -> [2, 1]
    //
    // * COMPLEXITY
    //   Time : O(n) for the voting pass + O(n) for verification = O(n).
    //   Space: O(1).
    //
    // ! EDGE CASES
    // !   - No element qualifies ([1,2,3]) -> verification empties the answer.
    // !   - All elements equal -> one candidate; el2 stays unused (count check prevents
    // !     adding a bogus el2).
    // =================================================================================
    static List<Integer> majorityMoore(int[] nums) {
        int el1 = Integer.MIN_VALUE, el2 = Integer.MIN_VALUE;
        int c1 = 0, c2 = 0;
        for (int x : nums) {
            if (c1 == 0 && x != el2) {               // free slot 1 (and x isn't already candidate 2)
                el1 = x;
                c1 = 1;
            } else if (c2 == 0 && x != el1) {        // free slot 2 (and x isn't already candidate 1)
                el2 = x;
                c2 = 1;
            } else if (x == el1) {
                c1++;                                // vote for candidate 1
            } else if (x == el2) {
                c2++;                                // vote for candidate 2
            } else {
                c1--;                                // x cancels one vote from each:
                c2--;                                // three distinct values discarded
            }
        }
        // Verification pass: candidates are only "possible" answers.
        int cnt1 = 0, cnt2 = 0;
        for (int x : nums) {
            if (x == el1) cnt1++;
            else if (x == el2) cnt2++;
        }
        List<Integer> res = new ArrayList<>();
        int threshold = nums.length / 3;
        if (cnt1 > threshold) res.add(el1);
        if (cnt2 > threshold) res.add(el2);
        return res;
    }

    public static void main(String[] args) {
        int[] a = {2, 2, 1, 3, 1, 1, 2};
        System.out.println("Brute : " + majorityBrute(a));                       // [2, 1]
        System.out.println("Hash  : " + majorityHash(a));                        // [1, 2]
        System.out.println("Moore : " + majorityMoore(a));                       // [2, 1]
        System.out.println("None  : " + majorityMoore(new int[]{1, 2, 3}));      // []
        System.out.println("Single: " + majorityMoore(new int[]{4, 4, 4}));      // [4]
    }
}
