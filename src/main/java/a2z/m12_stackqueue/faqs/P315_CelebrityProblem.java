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
    //
    // * DRY RUN (M = [[0, 1, 0], [0, 0, 0], [0, 1, 0]], so 0 knows 1, and 2 knows 1)
    //   A celebrity knows nobody and is known by everyone else: knows[i] == 0 and
    //   knownBy[i] == n - 1, with n = 3 here.
    //   First the whole matrix is tallied, one row at a time:
    //    M[i][j] == 1 at | knows[i]++ | knownBy[j]++
    //      (0, 1)        | knows[0]=1 | knownBy[1]=1
    //      (2, 1)        | knows[2]=1 | knownBy[1]=2
    //   giving knows = [1, 0, 1] and knownBy = [0, 2, 0].
    //   Then the scan for a person matching both conditions:
    //    i | knows[i] == 0 ? | knownBy[i] == 2 ? | verdict
    //    0 | 1 -> no         |  —                | not a celebrity
    //    1 | 0 -> yes        | 2 -> yes          | CELEBRITY -> return 1
    //   -> 1. Both passes read all n^2 cells, which is the cost the elimination
    //   approaches cut to O(n).
    //   ([[0, 1], [1, 0]]: knows = [1, 1], so nobody qualifies -> -1.)
    //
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
    //
    // * DRY RUN (M = [[0, 1, 0], [0, 0, 0], [0, 1, 0]], n = 3)
    //   Every comparison eliminates exactly one person: if a knows b then a cannot be
    //   the celebrity (a celebrity knows nobody); if a does not know b then b cannot be
    //   (a celebrity is known by everyone).
    //   stack starts [2, 1, 0] with 0 on top.
    //    pop a | pop b | M[a][b] | who survives        | stack after
    //      0   |   1   |    1    | 0 knows 1 -> keep 1 | [1, 2]
    //      1   |   2   |    0    | 1 doesn't know 2    |
    //          |       |         | -> keep 1           | [1]
    //   One candidate left, so verify(M, 1) checks row 1 and column 1 in full — the
    //   elimination only proves "nobody else can be it", never that 1 actually is.
    //   -> 1.
    //   n - 1 = 2 comparisons plus one O(n) verification, against n^2 cells for the
    //   counting approach. ([[0, 1], [1, 0]] survives with one candidate too, but the
    //   verification rejects it -> -1, which is why that step is not optional.)
    //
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
