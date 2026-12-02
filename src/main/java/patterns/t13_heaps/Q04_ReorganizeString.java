package patterns.t13_heaps;

import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q04 Reorganize String                     PATTERN: greedy scheduling with a max-heap
 * (LeetCode 767)
 * =====================================================================================
 *
 * PROBLEM
 *   Rearrange so no two adjacent characters are equal; return "" if impossible.
 *     "aab" -> "aba"      "aaab" -> ""
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Feasible iff maxFreq <= (n + 1) / 2. Greedy: always place the MOST frequent remaining
 * char that differs from the previous one (a max-heap by count), holding the just-used char
 * out for one step. (Same family as Task Scheduler, sheet #382.) An O(n) alternative
 * fills even indices first with the most frequent char, then the rest.
 *
 * | Approach                                      | Time         | Space |
 * |-----------------------------------------------|--------------|-------|
 * | Brute: try permutations                       | O(n!)        | O(n)  |
 * | Better: max-heap greedy                       | O(n log 26)  | O(26) |
 * | Optimal: even/odd index filling               | O(n)         | O(26) |
 * =====================================================================================
 */
public class Q04_ReorganizeString {

    static boolean valid(String s) {
        for (int i = 1; i < s.length(); i++) if (s.charAt(i) == s.charAt(i - 1)) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: max-heap, hold the previous char out for one round
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Count the letters. Max-heap by count. Each step: pop the most frequent char,
    // ?    append it, and push back the char held from the previous step (if it still has a
    // ?    count). Then hold the current one with its decremented count. If the heap is empty
    // ?    while chars remain held, it's impossible."
    // * DRY RUN ("aab"): heap {a2, b1} -> a (hold a1) -> b (push a1, hold b0) -> a -> "aba"
    // =================================================================================
    static String heap(String s) {
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[1] - x[1]);
        for (int i = 0; i < 26; i++) if (cnt[i] > 0) pq.add(new int[]{i, cnt[i]});
        StringBuilder sb = new StringBuilder();
        int[] held = null;
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            sb.append((char) ('a' + cur[0]));
            cur[1]--;
            if (held != null && held[1] > 0) pq.add(held);   // the previous char may be used again
            held = cur;
        }
        return sb.length() == s.length() ? sb.toString() : "";
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: fill even positions first
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the most frequent char appears more than (n+1)/2 times, return "". Otherwise
    // ?    place it at indices 0, 2, 4, ..., then continue filling the remaining chars at the
    // ?    next even slots, wrapping to odd slots (1, 3, ...) once the evens run out. Equal
    // ?    chars are always >= 2 apart. O(n)."
    // * DRY RUN ("aaabbc"): a at 0,2,4 ; b wraps to 1,3 ; c at 5 -> "ababac"
    // * COMPLEXITY: Time O(n), Space O(26).
    // =================================================================================
    static String optimal(String s) {
        int n = s.length();
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        int maxC = 0;
        for (int i = 1; i < 26; i++) if (cnt[i] > cnt[maxC]) maxC = i;
        if (cnt[maxC] > (n + 1) / 2) return "";
        char[] res = new char[n];
        int idx = 0;
        while (cnt[maxC]-- > 0) { res[idx] = (char) ('a' + maxC); idx += 2; }
        for (int c = 0; c < 26; c++)
            while (cnt[c] > 0) {
                if (idx >= n) idx = 1;                 // evens are full -> odds
                res[idx] = (char) ('a' + c);
                idx += 2;
                cnt[c]--;
            }
        return new String(res);
    }

    public static void main(String[] args) {
        for (String s : new String[]{"aab", "aaab", "aaabbc", "vvvlo"}) {
            String h = heap(s), o = optimal(s);
            System.out.print("[" + h + "|" + o + "|" + (h.isEmpty() || valid(h)) + (o.isEmpty() || valid(o)) + "] ");
        }
        System.out.println();
    }
}
