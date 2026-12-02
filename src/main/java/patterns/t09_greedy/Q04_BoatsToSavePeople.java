package patterns.t09_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q04 Boats to Save People                  PATTERN: sort + two-pointer pairing
 * (LeetCode 881)
 * =====================================================================================
 *
 * PROBLEM
 *   Each boat carries at most 2 people with total weight <= limit. Minimum boats.
 *     people = [3,2,2,1], limit = 3  ->  3   ((1,2),(2),(3))
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Pair items under a capacity, max 2 per bin" means: sort, then pair the HEAVIEST with the
 * LIGHTEST. The heaviest person must go in some boat; the best partner is the lightest
 * (if even the lightest doesn't fit, nobody does). Exchange argument.
 *
 * | Approach                                         | Time       | Space |
 * |--------------------------------------------------|------------|-------|
 * | Brute: for each heaviest, search the best partner | O(n^2)    | O(n)  |
 * | Optimal: sort + two pointers                      | O(n log n)| O(1)  |
 * | Counting sort variant (weights <= limit)          | O(n + limit) | O(limit) |
 * =====================================================================================
 */
public class Q04_BoatsToSavePeople {

    // =================================================================================
    // * APPROACH 1 — BRUTE: heaviest first, find the heaviest partner that fits
    // =================================================================================
    static int brute(int[] people, int limit) {
        int[] p = people.clone();
        Arrays.sort(p);
        boolean[] used = new boolean[p.length];
        int boats = 0;
        for (int i = p.length - 1; i >= 0; i--) {
            if (used[i]) continue;
            used[i] = true;
            for (int j = i - 1; j >= 0; j--)
                if (!used[j] && p[i] + p[j] <= limit) { used[j] = true; break; }
            boats++;
        }
        return boats;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two pointers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort. r = heaviest, l = lightest. Every iteration uses one boat for r; if p[l] +
    // ?    p[r] <= limit, l rides along (l++). Then r--. Pairing the heaviest with the
    // ?    lightest is safe: if anyone fits with the heaviest, the lightest does, and using
    // ?    the lightest keeps heavier people for... nothing better, since only 2 fit per boat.
    // ?    O(n log n)."
    //
    // * DRY RUN (sorted [1,2,2,3], limit 3): r=3: 1+3 > 3 -> alone (1) ; r=2: 1+2 <= 3 -> pair (2) ;
    //   r=2 (idx1) alone (3) -> 3
    // * COMPLEXITY: Time O(n log n), Space O(1).
    // =================================================================================
    static int optimal(int[] people, int limit) {
        int[] p = people.clone();
        Arrays.sort(p);
        int l = 0, r = p.length - 1, boats = 0;
        while (l <= r) {
            if (p[l] + p[r] <= limit) l++;            // the lightest shares the boat
            r--;                                      // the heaviest always leaves
            boats++;
        }
        return boats;
    }

    // =================================================================================
    // * APPROACH 3 — Counting sort (weights bounded by limit)
    // =================================================================================
    static int counting(int[] people, int limit) {
        int[] cnt = new int[limit + 1];
        for (int w : people) cnt[w]++;
        int[] p = new int[people.length];
        int k = 0;
        for (int w = 0; w <= limit; w++) while (cnt[w]-- > 0) p[k++] = w;
        int l = 0, r = p.length - 1, boats = 0;
        while (l <= r) { if (p[l] + p[r] <= limit) l++; r--; boats++; }
        return boats;
    }

    public static void main(String[] args) {
        int[] a = {3, 2, 2, 1}, b = {3, 5, 3, 4};
        System.out.println(brute(a, 3) + " " + optimal(a, 3) + " " + counting(a, 3));   // 3 3 3
        System.out.println(brute(b, 5) + " " + optimal(b, 5) + " " + counting(b, 5));   // 4 4 4
    }
}
