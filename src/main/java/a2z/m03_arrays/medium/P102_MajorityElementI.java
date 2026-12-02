package a2z.m03_arrays.medium;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #102 Majority Element-I
 * https://takeuforward.org/practice/dsa/majority-element-i
 * =====================================================================================
 *
 * PROBLEM
 *   Return the element that appears MORE THAN n/2 times. It is guaranteed to exist.
 *     Input : [3, 1, 3, 3, 2]   (n = 5, n/2 = 2)
 *     Output: 3                 (appears 3 times > 2)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Is a majority element guaranteed to exist?" If not, a verification pass is
 *      needed for Moore's algorithm. Mention this even if the answer is "yes".
 *    - "Strictly more than n/2?" (Yes. Exactly n/2 is not a majority.)
 *    - "Can I modify the array?" (A sort-based solution would mutate it.)
 *
 * 2. Progression to say out loud:
 *    "Brute force: count every element with a nested loop, O(n^2). Better: one pass
 *     with a HashMap of counts, O(n) time but O(n) space. Optimal: Moore's Voting
 *     Algorithm, which needs O(n) time and O(1) space because a majority can't be
 *     cancelled out by all the other elements combined."
 *
 * 3. KEY INSIGHT:
 *    "If I pair each occurrence of the majority element with a different element and
 *     cancel both, the majority element still has occurrences left over, because it
 *     makes up more than half of the array."
 *
 * 4. Pattern recognition:
 *    Moore's voting generalises to "elements appearing more than n/k times": keep k-1
 *    candidates. Majority Element II (#117) is the k = 3 case.
 *
 * 5. Approaches at a glance:
 *    | Approach          | Time       | Space |
 *    |-------------------|------------|-------|
 *    | Brute (count all) | O(n^2)     | O(1)  |
 *    | Sort, take middle | O(n log n) | O(1)* |
 *    | HashMap counts    | O(n)       | O(n)  |
 *    | Moore's voting    | O(n)       | O(1)  |
 * =====================================================================================
 */
public class P102_MajorityElementI {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: count every element
    // =================================================================================
    // ? INTUITION
    // ?   Take each element in turn and count how many times it appears by scanning the
    // ?   whole array. The first one whose count exceeds n/2 is the answer.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The simplest approach is: for every element, scan the array again and count
    // ?    its occurrences. As soon as I find one with count greater than n/2, I return
    // ?    it. This is O(n^2) time and O(1) space. The repeated counting is the waste, so
    // ?    the next step is to count everything in a single pass."
    //
    // * ALGORITHM
    //   1. For each x in nums:
    //        a. cnt = number of y in nums with y == x.
    //        b. If cnt > n/2 return x.
    //   2. Return -1 (only reachable if no majority exists).
    //
    // * DRY RUN  (nums = [3, 1, 3, 3, 2], n/2 = 2)
    //   x=3 -> scan: 3,1,3,3,2 -> cnt = 3 > 2 -> return 3
    //
    // * COMPLEXITY
    //   Time : O(n^2) — for each of n elements, a full O(n) scan.
    //   Space: O(1).
    //
    // ! BOTTLENECK -> NEXT STEP
    // !   The same value is counted again and again. Counting all values once with a
    // !   hash map removes the inner loop.
    // =================================================================================
    static int majorityBrute(int[] nums) {
        int n = nums.length;
        for (int x : nums) {                        // candidate element
            int cnt = 0;
            for (int y : nums) {                    // count candidate's occurrences
                if (y == x) cnt++;
            }
            if (cnt > n / 2) return x;              // strictly more than half -> majority
        }
        return -1;                                  // no majority (not possible per problem)
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: HashMap frequency count
    // =================================================================================
    // ? INTUITION
    // ?   A hash map lets me store "value -> how many times I've seen it" and update it in
    // ?   O(1). As soon as any count crosses n/2 I can return immediately.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll use a HashMap from value to count. In one pass I increment the count of
    // ?    each element, and the moment a count goes above n/2 I return that element.
    // ?    That's O(n) time on average, but it uses O(n) extra space in the worst case
    // ?    when most values are distinct. The interviewer will usually ask for O(1) space
    // ?    next, which leads to Moore's voting."
    //
    // * ALGORITHM
    //   1. map = {}.
    //   2. For each x: map[x]++; if map[x] > n/2 return x.
    //
    // * DRY RUN  (nums = [3, 1, 3, 3, 2])
    //   x | map after          | > 2 ?
    //   3 | {3:1}              | no
    //   1 | {3:1, 1:1}         | no
    //   3 | {3:2, 1:1}         | no
    //   3 | {3:3, 1:1}         | YES -> return 3
    //
    // * COMPLEXITY
    //   Time : O(n) average (HashMap ops are O(1) average; O(n log n) with TreeMap).
    //   Space: O(n) — up to n distinct keys.
    //
    // ! BOTTLENECK -> NEXT STEP
    // !   The extra memory. Can we find the majority without remembering every value?
    // !   Yes, using the cancellation idea.
    // =================================================================================
    static int majorityHash(int[] nums) {
        Map<Integer, Integer> cnt = new HashMap<>();   // value -> frequency so far
        for (int x : nums) {
            int c = cnt.merge(x, 1, Integer::sum);     // increment and get the new count
            if (c > nums.length / 2) return x;         // crossed the majority threshold
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: Moore's Voting Algorithm
    // =================================================================================
    // ? INTUITION
    // ?   Treat it like an election. Keep one "candidate" and a "vote count".
    // ?     - Same value as the candidate        -> vote +1.
    // ?     - Different value                    -> vote -1. One candidate vote cancels
    // ?                                             one "other" vote.
    // ?     - Votes reach 0                      -> no current leader. The next element
    // ?                                             becomes the new candidate.
    // ?   Each cancellation removes one majority vote AND one non-majority vote at most.
    // ?   The majority has more than n/2 votes, more than all others combined, so it can
    // ?   never be fully cancelled. It is the candidate left standing at the end.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll keep a candidate and a count. Walking the array: if count is zero, I make
    // ?    the current element the candidate with count 1. Otherwise if the element equals
    // ?    the candidate I increment, else I decrement. The reasoning is that every
    // ?    decrement pairs one candidate occurrence with one different element and
    // ?    discards both. Since the majority element is more than half of the array, it
    // ?    can't be wiped out by pairing, so it ends as the candidate. If a majority isn't
    // ?    guaranteed, I do a second pass to verify the candidate's count is above n/2.
    // ?    It's O(n) time and O(1) space."
    //
    // * ALGORITHM
    //   1. cnt = 0, el = undefined.
    //   2. For each x:
    //        if cnt == 0  -> el = x, cnt = 1
    //        elif x == el -> cnt++
    //        else         -> cnt--
    //   3. (Verification) count occurrences of el; return el if > n/2.
    //
    // * DRY RUN  (nums = [7, 7, 5, 7, 5, 1, 5, 7, 5, 5, 7, 7, 5, 5, 5, 5])  majority = 5
    //   i : x | before cnt | action               | el | cnt
    //   0 : 7 |     0      | new candidate        | 7  | 1
    //   1 : 7 |     1      | same -> +1           | 7  | 2
    //   2 : 5 |     2      | diff -> -1           | 7  | 1
    //   3 : 7 |     1      | same -> +1           | 7  | 2
    //   4 : 5 |     2      | diff -> -1           | 7  | 1
    //   5 : 1 |     1      | diff -> -1           | 7  | 0   <- segment [0..5] cancelled
    //   6 : 5 |     0      | new candidate        | 5  | 1
    //   7 : 7 |     1      | diff -> -1           | 5  | 0
    //   8 : 5 |     0      | new candidate        | 5  | 1
    //   9 : 5 |     1      | +1                   | 5  | 2
    //  10 : 7 |     2      | -1                   | 5  | 1
    //  11 : 7 |     1      | -1                   | 5  | 0
    //  12 : 5 |     0      | new candidate        | 5  | 1
    //  13..15 : 5,5,5      | +1 each              | 5  | 4
    //   Candidate = 5; verify: 5 appears 9 times > 16/2 = 8 -> answer 5.
    //
    // WHY IT WORKS
    //   Whenever cnt returns to 0, the processed prefix splits into pairs of different
    //   values, so no value is a majority of that prefix. The majority of the whole
    //   array must therefore be a majority of the remaining suffix. The algorithm then
    //   solves the same problem on that suffix, so the final candidate is the majority.
    //
    // * COMPLEXITY
    //   Time : O(n) — one pass (two with verification -> still O(n)).
    //   Space: O(1) — just el and cnt.
    //
    // ! EDGE CASES
    // !   - n = 1 -> that element.
    // !   - No majority (if not guaranteed): the candidate is arbitrary, so the
    // !     verification pass is mandatory.
    // =================================================================================
    static int majorityMoore(int[] nums) {
        int cnt = 0;                                // current candidate's net votes
        int el = 0;                                 // current candidate
        for (int x : nums) {
            if (cnt == 0) {                         // no leader -> x takes over
                el = x;
                cnt = 1;
            } else if (x == el) {
                cnt++;                              // a vote for the candidate
            } else {
                cnt--;                              // cancels one candidate vote
            }
        }
        int verify = 0;                             // verification pass (safe-guard)
        for (int x : nums) if (x == el) verify++;
        return verify > nums.length / 2 ? el : -1;
    }

    public static void main(String[] args) {
        int[] a = {3, 1, 3, 3, 2};
        int[] b = {7, 7, 5, 7, 5, 1, 5, 7, 5, 5, 7, 7, 5, 5, 5, 5};
        System.out.println("Brute : " + majorityBrute(a) + " " + majorityBrute(b)); // 3 5
        System.out.println("Hash  : " + majorityHash(a) + " " + majorityHash(b));   // 3 5
        System.out.println("Moore : " + majorityMoore(a) + " " + majorityMoore(b)); // 3 5
    }
}
