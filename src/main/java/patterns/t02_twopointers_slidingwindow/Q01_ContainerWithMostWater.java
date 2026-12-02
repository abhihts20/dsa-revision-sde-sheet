package patterns.t02_twopointers_slidingwindow;

/**
 * =====================================================================================
 * Q01 Container With Most Water             PATTERN: opposite-ends two pointers
 * (LeetCode 11)
 * =====================================================================================
 *
 * PROBLEM
 *   Vertical lines of height h[i] at x = i. Pick two lines forming a container with the
 *   x-axis; maximise the water = min(h[i], h[j]) * (j - i).
 *     [1,8,6,2,5,4,8,3,7]  ->  49   (lines at 1 and 8: min(8,7) * 7)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Best PAIR (i, j)" with a score depending on both ends and the distance. Start with
 * the widest pair and argue which end can be discarded, which is opposite-ends.
 * (Don't confuse with Trapping Rain Water #311, which sums water over ALL bars.)
 *
 * | Approach              | Time   | Space |
 * |-----------------------|--------|-------|
 * | Brute: all pairs      | O(n^2) | O(1)  |
 * | Optimal: two pointers | O(n)   | O(1)  |
 * =====================================================================================
 */
public class Q01_ContainerWithMostWater {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Try every pair; area = min height * width. O(n^2)."
    // =================================================================================
    static int brute(int[] h) {
        int best = 0;
        for (int i = 0; i < h.length; i++)
            for (int j = i + 1; j < h.length; j++) best = Math.max(best, Math.min(h[i], h[j]) * (j - i));
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: move the shorter wall inward
    // =================================================================================
    // ? INTUITION
    // ?   Start with the widest container (l = 0, r = n-1). The area is limited by the
    // ?   SHORTER wall. If I move the taller wall inward, the width shrinks and the height is
    // ?   still capped by the same short wall, so it can never improve. So the shorter wall
    // ?   is useless with every other partner, and I discard it.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Two pointers at both ends. Compute the area, then move the pointer at the shorter
    // ?    line, because pairing that short line with anything narrower can only be worse.
    // ?    Each step discards one line forever, so O(n), O(1)."
    //
    // * DRY RUN [1,8,6,2,5,4,8,3,7]
    //   l0(1) r8(7): 1*8 = 8   -> move l
    //   l1(8) r8(7): 7*7 = 49  -> move r
    //   l1(8) r7(3): 3*6 = 18  -> move r ... no later pair beats 49 -> 49
    //
    // WHY IT WORKS: an exchange argument; the discarded line's best possible container
    //   was just evaluated (with the farthest partner).
    // ! EDGE CASES: equal heights, move either ; n = 2 -> the single pair.
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] h) {
        int l = 0, r = h.length - 1, best = 0;
        while (l < r) {
            best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
            if (h[l] < h[r]) l++;                     // the shorter wall can't do better
            else r--;
        }
        return best;
    }

    public static void main(String[] args) {
        int[] h = {1, 8, 6, 2, 5, 4, 8, 3, 7};
        System.out.println(brute(h) + " " + optimal(h));   // 49 49
    }
}
