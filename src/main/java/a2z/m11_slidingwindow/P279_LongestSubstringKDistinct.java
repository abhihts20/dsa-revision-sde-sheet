package a2z.m11_slidingwindow;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #279 Longest Substring With At Most K Distinct Characters
 * https://takeuforward.org/practice/dsa/longest-substring-with-at-most-k-distinct-characters
 * =====================================================================================
 *
 * PROBLEM
 *   Length of the longest substring with at most k distinct characters.
 *     s = "eceba", k = 2  ->  3   ("ece")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Generalisation of Fruit Into Baskets (k = 2). Valid window = map size <= k. Same three
 *  approaches: brute O(n^2), window + while-shrink O(2n), window + if-shrink O(n)."
 * =====================================================================================
 */
public class P279_LongestSubstringKDistinct {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, track distinct count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start, extend right with a 26/256-size frequency array and a distinct
    // ?    counter; stop when distinct exceeds k. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(256).
    // =================================================================================
    static int longestBrute(String s, int k) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] f = new int[256];
            int distinct = 0;
            for (int j = i; j < s.length(); j++) {
                if (f[s.charAt(j)]++ == 0) distinct++;
                if (distinct > k) break;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sliding window with a while-shrink
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I grow the window to the right, counting characters in a map. Whenever the map has
    // ?    more than k keys, I shrink from the left until it has k, removing keys whose
    // ?    count hits zero. Each valid window's length updates the answer. O(2n)."
    //
    // * DRY RUN ("eceba", k = 2)
    //   r | ch | map after add   | shrink                       | window | len | best
    //   0 | e  | {e:1}           |                              | e      |  1  |  1
    //   1 | c  | {e:1,c:1}       |                              | ec     |  2  |  2
    //   2 | e  | {e:2,c:1}       |                              | ece    |  3  |  3
    //   3 | b  | {e:2,c:1,b:1}   | drop e(1), drop c(0 -> gone) | eb     |  2  |  3
    //   4 | a  | {e:1,b:1,a:1}   | drop e(0 -> gone)            | ba     |  2  |  3
    //
    // * COMPLEXITY: Time O(2n), Space O(k).
    // =================================================================================
    static int longestWindow(String s, int k) {
        Map<Character, Integer> cnt = new HashMap<>();
        int l = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            cnt.merge(s.charAt(r), 1, Integer::sum);
            while (cnt.size() > k) {
                char c = s.charAt(l++);
                if (cnt.merge(c, -1, Integer::sum) == 0) cnt.remove(c);
            }
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: if-shrink (window never shrinks below the best size)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same as before but I move l at most once per step when invalid, keeping the window
    // ?    size; I record only valid windows. O(n)."
    // * COMPLEXITY: Time O(n), Space O(k).
    // =================================================================================
    static int longest(String s, int k) {
        Map<Character, Integer> cnt = new HashMap<>();
        int l = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            cnt.merge(s.charAt(r), 1, Integer::sum);
            if (cnt.size() > k) {
                char c = s.charAt(l++);
                if (cnt.merge(c, -1, Integer::sum) == 0) cnt.remove(c);
            }
            if (cnt.size() <= k) best = Math.max(best, r - l + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        System.out.println(longestBrute("eceba", 2) + " " + longestWindow("eceba", 2) + " " + longest("eceba", 2));   // 3 3 3
        System.out.println(longestBrute("aaabbccd", 2) + " " + longestWindow("aaabbccd", 2) + " " + longest("aaabbccd", 2)); // 5 5 5
    }
}
