package a2z.m05_binarysearch.faqs;

import java.util.Arrays;

/**
 * =====================================================================================
 * #151 Aggressive Cows
 * https://takeuforward.org/practice/dsa/aggressive-cows
 * =====================================================================================
 *
 * PROBLEM
 *   Place k cows in stalls at the given positions so that the MINIMUM distance between
 *   any two cows is as LARGE as possible. Return that distance.
 *     Input : stalls = [1, 2, 4, 8, 9], k = 3  ->  Output: 3   (cows at 1, 4, 8)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recognise "MAXIMISE the MINIMUM" -> binary search on the answer.
 *    (Its mirror "minimise the maximum" -> Book Allocation, Painter's, Ship Packages.)
 *
 * 2. Steps to say:
 *    - Sort the stalls (positions may be unsorted).
 *    - Answer range: distance in [1, max - min].
 *    - check(d): "Can I place k cows with every adjacent pair at least d apart?"
 *      Greedy: put the first cow in the first stall; put each next cow in the first
 *      stall that is >= d from the last placed cow.
 *    - Monotonic: if distance d is achievable, any smaller distance is too.
 *      Pattern: T T T ... T F F F. Want the LAST true.
 *
 * 3. Why greedy is optimal for check(d): "Placing each cow as early as possible leaves
 *    the most room for the remaining cows; any valid placement can be shifted left to
 *    the greedy one without breaking the distance constraint."
 *
 * 4. Approaches at a glance:
 *    | Approach                      | Time                         | Space |
 *    |-------------------------------|------------------------------|-------|
 *    | Try d = 1..(max-min)          | O(n log n + (max-min) * n)   | O(1)  |
 *    | Binary search on d            | O(n log n + n log(max-min))  | O(1)  |
 * =====================================================================================
 */
public class P151_AggressiveCows {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every distance upward until it stops being feasible
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After sorting, I try d = 1, 2, 3, ... and use the greedy check. The first d
    // ?    that fails means d - 1 was the answer. That's O((max - min) * n)."
    //
    // * DRY RUN (sorted [1,2,4,8,9], k=3): d=1 ✓, d=2 ✓ (1,4,8), d=3 ✓ (1,4,8), d=4 ✗ -> 3
    // * COMPLEXITY: Time O(n log n + (max-min) * n), Space O(1).
    // =================================================================================
    static int aggressiveCowsLinear(int[] stalls, int k) {
        int[] s = stalls.clone();
        Arrays.sort(s);
        int limit = s[s.length - 1] - s[0];
        for (int d = 1; d <= limit; d++) {
            if (!canPlace(s, d, k)) return d - 1;    // first failure -> previous d is max
        }
        return limit;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the minimum distance
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the stalls. The answer lies between 1 and max minus min. For a candidate
    // ?    distance mid, I check greedily: place a cow in the first stall, then walk the
    // ?    stalls and place the next cow whenever the gap from the last cow is at least
    // ?    mid. If I manage k cows, mid is achievable, so I record it and try a bigger
    // ?    distance; otherwise I try smaller. Sorting is O(n log n) and the search is
    // ?    O(n log(max - min))."
    //
    // * DRY RUN (stalls sorted [1, 2, 4, 8, 9], k = 3)   range [1, 8], ans = 0
    //   low high mid | greedy placement            | cows | >=3? | action
    //    1    8   4  | 1, 8 (4? 3<4 no; 8 ✓; 9? no) |  2   | no   | high=3
    //    1    3   2  | 1, 4, 8                     |  3   | yes  | ans=2, low=3
    //    3    3   3  | 1, 4, 8                     |  3   | yes  | ans=3, low=4
    //   return 3
    //
    // * COMPLEXITY: Time O(n log n + n log(max - min)), Space O(1) (sorting a copy here).
    // =================================================================================
    static int aggressiveCows(int[] stalls, int k) {
        int[] s = stalls.clone();
        Arrays.sort(s);
        int low = 1, high = s[s.length - 1] - s[0], ans = 0;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (canPlace(s, mid, k)) {
                ans = mid;                           // achievable; try a bigger gap
                low = mid + 1;
            } else {
                high = mid - 1;                      // too ambitious; shrink the gap
            }
        }
        return ans;
    }

    // Greedy: can k cows be placed with every adjacent pair at least 'dist' apart?
    private static boolean canPlace(int[] s, int dist, int k) {
        int cows = 1, last = s[0];                   // first cow in the first stall
        for (int i = 1; i < s.length; i++) {
            if (s[i] - last >= dist) {               // far enough from the previous cow
                cows++;
                last = s[i];
                if (cows >= k) return true;
            }
        }
        return cows >= k;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 4, 8, 9};
        System.out.println("Linear: " + aggressiveCowsLinear(a, 3));                         // 3
        System.out.println("Binary: " + aggressiveCows(a, 3) + " " + aggressiveCows(new int[]{0, 3, 4, 7, 10, 9}, 4)); // 3 3
    }
}
