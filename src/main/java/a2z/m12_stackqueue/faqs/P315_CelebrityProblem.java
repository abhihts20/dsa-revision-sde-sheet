package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #315 Celebrity Problem
 * https://takeuforward.org/practice/dsa/celebrity-problem
 * =====================================================================================
 *
 * PROBLEM
 *   M[i][j] = 1 means i knows j. A celebrity is known by everyone else and knows no one.
 *   Return the celebrity's index, or -1.
 *     M = [[0,1,0],[0,0,0],[0,1,0]]  ->  1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Brute: compute knowsCount and knownByCount for everyone: O(n^2).
 *    - Stack elimination: push everyone; pop two, a and b. If a knows b, a isn't the
 *      celebrity; otherwise b isn't. Push the survivor. One candidate remains: O(n) + verify.
 *    - Optimal two pointers: same elimination with i = 0, j = n-1, no stack: O(n) time,
 *      O(1) space.
 * 2. KEY INSIGHT: "One question 'does a know b?' eliminates ONE person for sure: if yes, a
 *    knows someone -> not a celebrity; if no, b isn't known by a -> not a celebrity."
 * 3. Always VERIFY the final candidate (a celebrity might not exist).
 * 4. Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | Count in/out degrees  | O(n^2) | O(n)  |
 *    | Stack elimination     | O(n)   | O(n)  |
 *    | Two pointers          | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P315_CelebrityProblem {

    // =================================================================================
    // * APPROACH 1 — BRUTE: in-degree / out-degree counting
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every pair I record how many people each person knows and how many people know
    // ?    them. A celebrity knows 0 people and is known by n - 1. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int celebrityBrute(int[][] M) {
        int n = M.length;
        int[] knows = new int[n], knownBy = new int[n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (M[i][j] == 1) { knows[i]++; knownBy[j]++; }
        for (int i = 0; i < n; i++) if (knows[i] == 0 && knownBy[i] == n - 1) return i;
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: stack elimination
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push everyone onto a stack. While more than one person remains, I pop a and b. If
    // ?    a knows b, a can't be the celebrity, so I push b back; otherwise b can't be, since
    // ?    a doesn't know b, so I push a back. The last person standing is the only possible
    // ?    candidate, which I verify with one O(n) check of their row and column."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int celebrityStack(int[][] M) {
        int n = M.length;
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) st.push(i);
        while (st.size() > 1) {
            int a = st.pop(), b = st.pop();
            st.push(M[a][b] == 1 ? b : a);           // eliminate exactly one of them
        }
        return verify(M, st.pop());
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: two pointers elimination
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I use two pointers, top = 0 and down = n-1. If top knows down, top isn't the
    // ?    celebrity, so top++. Otherwise down isn't known by top, so down isn't the
    // ?    celebrity, and down--. When they meet, that's the only candidate. Then I verify
    // ?    that it knows nobody and everybody knows it. O(n) time, O(1) space."
    //
    // * DRY RUN (M = [[0,1,0],[0,0,0],[0,1,0]])
    //   top=0, down=2: M[0][2] = 0 -> down = 1
    //   top=0, down=1: M[0][1] = 1 -> top = 1 -> meet at 1
    //   verify 1: row 1 all 0 ✓, column 1 (excluding self): M[0][1]=1, M[2][1]=1 ✓ -> 1
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int celebrity(int[][] M) {
        int top = 0, down = M.length - 1;
        while (top < down) {
            if (M[top][down] == 1) top++;            // top knows someone -> not a celebrity
            else down--;                             // down is not known by top -> not a celebrity
        }
        return verify(M, top);
    }

    private static int verify(int[][] M, int c) {
        for (int i = 0; i < M.length; i++) {
            if (i == c) continue;
            if (M[c][i] == 1 || M[i][c] == 0) return -1;   // c knows i, or i doesn't know c
        }
        return c;
    }

    public static void main(String[] args) {
        int[][] M = {{0, 1, 0}, {0, 0, 0}, {0, 1, 0}};
        int[][] none = {{0, 1}, {1, 0}};
        System.out.println(celebrityBrute(M) + " " + celebrityStack(M) + " " + celebrity(M));          // 1 1 1
        System.out.println(celebrityBrute(none) + " " + celebrityStack(none) + " " + celebrity(none)); // -1 -1 -1
    }
}
