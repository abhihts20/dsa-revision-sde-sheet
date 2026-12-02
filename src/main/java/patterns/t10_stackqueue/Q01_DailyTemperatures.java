package patterns.t10_stackqueue;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q01 Daily Temperatures                    PATTERN: monotonic stack (next greater, distance)
 * (LeetCode 739)
 * =====================================================================================
 *
 * PROBLEM
 *   ans[i] = days until a warmer temperature (0 if never).
 *     [73,74,75,71,69,72,76,73]  ->  [1,1,4,2,1,1,0,0]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Next greater element" asking for the DISTANCE means storing indices in the stack.
 *
 * | Approach                                   | Time   | Space |
 * |--------------------------------------------|--------|-------|
 * | Brute: scan right for each day             | O(n^2) | O(1)  |
 * | Better: right-to-left with jumps (ans[j])  | O(n) amortised | O(1) extra |
 * | Optimal: monotonic stack of indices        | O(n)   | O(n)  |
 * =====================================================================================
 */
public class Q01_DailyTemperatures {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int[] brute(int[] t) {
        int[] ans = new int[t.length];
        for (int i = 0; i < t.length; i++)
            for (int j = i + 1; j < t.length; j++) if (t[j] > t[i]) { ans[i] = j - i; break; }
        return ans;
    }

    // =================================================================================
    // * APPROACH 2 — Right-to-left with jumps (no stack)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "From the right, for day i try j = i+1 ; if t[j] <= t[i],
    // ?   jump to j + ans[j] (the next day warmer than t[j]); skipped days can't be the answer.
    // ?   Amortised O(n) with O(1) extra."
    // =================================================================================
    static int[] jumps(int[] t) {
        int n = t.length;
        int[] ans = new int[n];
        for (int i = n - 2; i >= 0; i--) {
            int j = i + 1;
            while (j < n && t[j] <= t[i]) j = ans[j] == 0 ? n : j + ans[j];   // jump over cooler days
            ans[i] = j < n ? j - i : 0;
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: monotonic decreasing stack of indices
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The stack holds days still waiting for a warmer day, with decreasing
    // ?    temperatures. For each new day i, pop every waiting day colder than t[i]; their
    // ?    answer is i - j. Then push i. Each day is pushed and popped at most once: O(n)."
    //
    // * DRY RUN: 73 push ; 74 pops 73 (1) ; 75 pops 74 (1) ; 71, 69 push ; 72 pops 69 (1), 71 (2) ;
    //   76 pops 72 (1), 75 (4) ; 73 push ; leftovers -> 0
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] optimal(int[] t) {
        int[] ans = new int[t.length];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < t.length; i++) {
            while (!st.isEmpty() && t[st.peek()] < t[i]) {
                int j = st.pop();
                ans[j] = i - j;                       // i is j's next warmer day
            }
            st.push(i);
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] t = {73, 74, 75, 71, 69, 72, 76, 73};
        System.out.println(Arrays.toString(brute(t)) + Arrays.toString(jumps(t)) + Arrays.toString(optimal(t)));
    }
}
