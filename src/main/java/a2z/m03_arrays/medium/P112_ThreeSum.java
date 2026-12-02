package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #112 3 Sum
 * https://takeuforward.org/practice/dsa/3-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Return all UNIQUE triplets [a, b, c] (taken from distinct indices) with a+b+c = 0.
 *     Input : [-1, 0, 1, 2, -1, -4]
 *     Output: [[-1, -1, 2], [-1, 0, 1]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Unique by VALUES, not indices?" (Yes. [-1,0,1] using either -1 counts once.)
 *    - "Any output order?" (Yes.)
 *    - "Can I sort / modify the input?"
 *
 * 2. Progression:
 *    "Brute: three loops plus a set of sorted triplets to remove duplicates, O(n^3).
 *     Better: fix two elements and look up the third in a hash set, O(n^2) but with
 *     extra space and still a set for dedup. Optimal: sort, fix the first element, and
 *     run the two-pointer Two Sum on the rest. Sorting also lets me skip duplicates
 *     directly, so no set is needed: O(n^2) time, O(1) extra space."
 *
 * 3. KEY INSIGHT:
 *    "3-Sum = fix one element + 2-Sum on the remainder. Sorting makes 2-Sum a
 *     two-pointer scan AND puts equal values next to each other, so duplicates can be
 *     skipped with simple 'same as previous?' checks."
 *
 * 4. Pattern recognition: k-Sum = sort + (k-2) nested loops + two pointers.
 *    4-Sum (#113) is the next step.
 *
 * 5. Approaches at a glance:
 *    | Approach                         | Time       | Space         |
 *    |----------------------------------|------------|---------------|
 *    | 3 loops + set                    | O(n^3)     | O(#triplets)  |
 *    | 2 loops + hash lookup + set      | O(n^2)     | O(n)+O(#trip) |
 *    | Sort + two pointers + skip dupes | O(n^2)     | O(1) extra    |
 * =====================================================================================
 */
public class P112_ThreeSum {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: all triples, dedupe with a Set of sorted triplets
    // =================================================================================
    // ? INTUITION
    // ?   Try every (i, j, k) with i < j < k. If the sum is 0, sort the three values so
    // ?   that [-1, 0, 1] and [0, -1, 1] look identical, then add them to a Set.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Brute force: three nested loops over i < j < k. Whenever the three values sum
    // ?    to zero, I sort the triplet into a canonical order and insert it into a
    // ?    HashSet so duplicates collapse. That's O(n^3) time. The innermost loop is just
    // ?    searching for one specific value, -(nums[i] + nums[j]), so hashing can remove it."
    //
    // * DRY RUN  ([-1, 0, 1, 2, -1, -4]) — triples that sum to 0:
    //   (0,1,2) -> -1,0,1   -> sorted [-1,0,1]
    //   (0,3,4) -> -1,2,-1  -> sorted [-1,-1,2]
    //   (1,2,4) -> 0,1,-1   -> sorted [-1,0,1]  (duplicate, set ignores)
    //   -> {[-1,0,1], [-1,-1,2]}
    //
    // * COMPLEXITY: Time O(n^3) (plus a log for set ops), Space O(#unique triplets).
    // =================================================================================
    static List<List<Integer>> threeSumBrute(int[] nums) {
        Set<List<Integer>> set = new HashSet<>();
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                for (int k = j + 1; k < n; k++) {
                    if (nums[i] + nums[j] + nums[k] == 0) {
                        List<Integer> t = Arrays.asList(nums[i], nums[j], nums[k]);
                        t.sort(null);               // canonical order so the set can dedupe
                        set.add(t);
                    }
                }
            }
        }
        return new ArrayList<>(set);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: fix i and j, find the third value with a HashSet
    // =================================================================================
    // ? INTUITION
    // ?   For fixed i and j the third value must be third = -(nums[i] + nums[j]).
    // ?   Keep a HashSet of the elements strictly between i and j. Then "is there a valid
    // ?   k?" becomes an O(1) lookup, and k is guaranteed to be a different index.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll fix i, then move j forward. For each j the needed third value is
    // ?    -(nums[i] + nums[j]). I keep a hash set of the numbers between i and j, so
    // ?    checking whether that third value exists is O(1), and it's at a different
    // ?    index. After checking, I add nums[j] to the set. That's O(n^2) time, but it
    // ?    still needs a set of sorted triplets for uniqueness and O(n) extra space. To
    // ?    get rid of both, I'll sort."
    //
    // * DRY RUN  (i=0, nums[i]=-1)
    //   j=1 (0):  third=1  set{}         no  -> set{0}
    //   j=2 (1):  third=0  set{0}        YES -> [-1,0,1]  -> set{0,1}
    //   j=3 (2):  third=-1 set{0,1}      no  -> set{0,1,2}
    //   j=4 (-1): third=2  set{0,1,2}    YES -> [-1,-1,2] -> set{0,1,2,-1}
    //   ...
    //
    // * COMPLEXITY: Time O(n^2) (times a log factor for the set), Space O(n) + O(#triplets).
    // =================================================================================
    static List<List<Integer>> threeSumHash(int[] nums) {
        Set<List<Integer>> set = new HashSet<>();
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            Set<Integer> between = new HashSet<>();       // values at indices strictly between i and j
            for (int j = i + 1; j < n; j++) {
                int third = -(nums[i] + nums[j]);         // what the third element must be
                if (between.contains(third)) {
                    List<Integer> t = Arrays.asList(nums[i], nums[j], third);
                    t.sort(null);
                    set.add(t);
                }
                between.add(nums[j]);                     // nums[j] becomes a candidate "k" for later j's
            }
        }
        return new ArrayList<>(set);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sort + fix i + two pointers, skipping duplicates
    // =================================================================================
    // ? INTUITION
    // ?   After sorting, fix a[i] as the smallest element of the triplet. Now find pairs
    // ?   (j, k) in the range (i, n-1] with a[j] + a[k] = -a[i]. That's sorted Two Sum:
    // ?   j starts at i+1, k at n-1, and the sum tells which pointer to move.
    // ?   Duplicate handling, which makes the Set unnecessary:
    // ?     - if a[i] == a[i-1], skip i. Same first value -> exactly the same triplets.
    // ?     - after recording a triplet, move j past equal values and k past equal
    // ?       values, so the same (a[j], a[k]) pair isn't reported again.
    // ?   Early exit: once a[i] > 0, all three are positive, so the sum can't be 0.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll sort the array first. Then for each index i, I treat a[i] as the first
    // ?    element and look for two elements to its right summing to -a[i], using two
    // ?    pointers j = i+1 and k = n-1. If the total is below zero I move j right; above
    // ?    zero I move k left; equal means I record the triplet and move both pointers.
    // ?    For uniqueness: I skip an i whose value equals the previous i, and after a hit
    // ?    I advance j and k past duplicates. That way every unique triplet is produced
    // ?    exactly once without a set. Sorting is O(n log n) and the two-pointer scans are
    // ?    O(n) for each i, so O(n^2) total with O(1) extra space."
    //
    // * DRY RUN  sorted a = [-4, -1, -1, 0, 1, 2]
    //   i=0 (-4): j=1,k=5: -4-1+2=-3 <0 j++ ; j=2: -3 j++ ; j=3: -2 j++ ; j=4: -1 j++ ; j==k stop
    //   i=1 (-1): j=2,k=5: -1-1+2=0  -> [-1,-1,2]; j=3,k=4
    //             j=3,k=4: -1+0+1=0  -> [-1,0,1];  j=4,k=3 stop
    //   i=2 (-1): same as a[1] -> SKIP (would produce the same triplets)
    //   i=3 (0) : j=4,k=5: 0+1+2=3 >0 k-- ; j==k stop
    //   i=4 (1) : a[i] > 0 -> break
    //   Result: [[-1,-1,2], [-1,0,1]]
    //
    // * COMPLEXITY
    //   Time : O(n log n) sort + O(n^2) for the scans = O(n^2).
    //   Space: O(1) extra (ignoring output and the sort's internal stack; the input is
    //          cloned here only to avoid mutating the caller's array).
    //
    // ! EDGE CASES
    // !   - All zeros [0,0,0,0] -> [[0,0,0]] once (dupe skipping).
    // !   - Fewer than 3 elements -> [].
    // =================================================================================
    static List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        int[] a = nums.clone();
        Arrays.sort(a);
        int n = a.length;
        for (int i = 0; i < n; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;      // same first value -> same triplets
            if (a[i] > 0) break;                          // smallest is positive -> no zero sum possible
            int j = i + 1, k = n - 1;
            while (j < k) {
                int sum = a[i] + a[j] + a[k];
                if (sum < 0) {
                    j++;                                  // need a larger sum
                } else if (sum > 0) {
                    k--;                                  // need a smaller sum
                } else {
                    res.add(Arrays.asList(a[i], a[j], a[k]));
                    j++;
                    k--;
                    while (j < k && a[j] == a[j - 1]) j++;   // skip duplicate second values
                    while (j < k && a[k] == a[k + 1]) k--;   // skip duplicate third values
                }
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {-1, 0, 1, 2, -1, -4};
        System.out.println("Brute  : " + threeSumBrute(a));
        System.out.println("Hash   : " + threeSumHash(a));
        System.out.println("Optimal: " + threeSum(a));                     // [[-1,-1,2],[-1,0,1]]
        System.out.println("Zeros  : " + threeSum(new int[]{0, 0, 0, 0})); // [[0,0,0]]
    }
}
