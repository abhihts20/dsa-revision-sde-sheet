package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #275 Maximum Points You Can Obtain from Cards
 * https://takeuforward.org/practice/dsa/maximum-points-you-can-obtain-from-cards-
 * =====================================================================================
 *
 * PROBLEM
 *   Pick exactly k cards, each from the LEFT end or the RIGHT end. Maximise the score.
 *     cardScore = [9, 7, 7, 9, 7, 7, 9], k = 7  ->  55   (take everything)
 *     cardScore = [1, 2, 3, 4, 5, 6, 1], k = 3  ->  12   (1 + 6 + 5)
 *
 * -------------------------------------------------------------------------------------
 * SLIDING WINDOW TEMPLATE TO SAY IN AN INTERVIEW (applies to this whole module)
 * -------------------------------------------------------------------------------------
 *   - Constant window: slide a window of fixed size, add the entering element, remove the
 *     leaving element: O(n) instead of O(n*k).
 *   - Longest valid window: expand r; while the window is invalid, shrink l; record
 *     r - l + 1.
 *   - Count subarrays with EXACTLY k: count(atMost(k)) - count(atMost(k-1)).
 *
 * KEY INSIGHT FOR THIS PROBLEM
 *   "Any valid pick is: i cards from the left + (k - i) cards from the right, for
 *    i = 0..k. Start with all k from the left, then trade one left card for one right
 *    card at a time, updating the sum in O(1)."
 *   (Equivalent: the cards NOT taken form a contiguous window of size n - k; minimise its
 *    sum.)
 *
 * Approaches at a glance:
 *    | Approach                          | Time   | Space |
 *    |-----------------------------------|--------|-------|
 *    | Recompute every split i           | O(k^2) | O(1)  |
 *    | Sliding left/right split          | O(k)   | O(1)  |
 *    | Min-sum middle window of n-k      | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P275_MaxPointsFromCards {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every split, sum from scratch
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each i from 0 to k, I take the first i cards and the last k - i cards and sum
    // ?    them directly. There are k + 1 splits, each costing O(k): O(k^2)."
    // * COMPLEXITY: Time O(k^2), Space O(1).
    // =================================================================================
    static int maxScoreBrute(int[] cards, int k) {
        int n = cards.length, best = 0;
        for (int i = 0; i <= k; i++) {               // i from the left, k - i from the right
            int sum = 0;
            for (int a = 0; a < i; a++) sum += cards[a];
            for (int b = 0; b < k - i; b++) sum += cards[n - 1 - b];
            best = Math.max(best, sum);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: slide from "all left" to "all right"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start by taking the first k cards and record that sum. Then, k times, I give
    // ?    back the innermost left card and take the next card from the right end instead.
    // ?    Each trade updates the sum in O(1): subtract cards[i], add cards[r]. I track the
    // ?    best sum. O(k) time, O(1) space."
    //
    // * DRY RUN ([1, 2, 3, 4, 5, 6, 1], k = 3)
    //   all left: 1+2+3 = 6
    //   drop 3, add 1 (last)   -> 4
    //   drop 2, add 6          -> 8
    //   drop 1, add 5          -> 12  <- best
    //
    // * COMPLEXITY: Time O(k), Space O(1).
    // =================================================================================
    static int maxScore(int[] cards, int k) {
        int n = cards.length, lsum = 0;
        for (int i = 0; i < k; i++) lsum += cards[i];    // take all k from the left
        int best = lsum, rsum = 0, r = n - 1;
        for (int i = k - 1; i >= 0; i--) {
            lsum -= cards[i];                        // give back one left card
            rsum += cards[r--];                      // take one more from the right
            best = Math.max(best, lsum + rsum);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — Equivalent view: minimise the untouched middle window of size n - k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The cards I DON'T take always form one contiguous block of length n - k. So the
    // ?    answer is total sum minus the minimum-sum window of size n - k, found with a fixed
    // ?    sliding window in O(n)."
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int maxScoreMiddle(int[] cards, int k) {
        int n = cards.length, w = n - k, total = 0;
        for (int c : cards) total += c;
        if (w == 0) return total;
        int win = 0;
        for (int i = 0; i < w; i++) win += cards[i];
        int minWin = win;
        for (int i = w; i < n; i++) {
            win += cards[i] - cards[i - w];          // slide the fixed window
            minWin = Math.min(minWin, win);
        }
        return total - minWin;
    }

    public static void main(String[] args) {
        int[] a = {9, 7, 7, 9, 7, 7, 9}, b = {1, 2, 3, 4, 5, 6, 1};
        System.out.println(maxScoreBrute(a, 7) + " " + maxScore(a, 7) + " " + maxScoreMiddle(a, 7));   // 55 x3
        System.out.println(maxScoreBrute(b, 3) + " " + maxScore(b, 3) + " " + maxScoreMiddle(b, 3));   // 12 x3
    }
}
