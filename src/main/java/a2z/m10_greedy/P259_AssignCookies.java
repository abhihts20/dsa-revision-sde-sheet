package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #259 Assign Cookies
 * https://takeuforward.org/practice/dsa/assign-cookies
 * =====================================================================================
 *
 * PROBLEM
 *   student[i] = minimum cookie size student i accepts (greed); cookie[j] = a cookie's
 *   size. Each student gets at most one cookie. Maximise the number of satisfied students.
 *     student = [1, 2], cookie = [1, 2, 3]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW — greedy basics
 * -------------------------------------------------------------------------------------
 * 1. What makes a problem greedy: "Make the locally best choice at each step and never
 *    revisit it, AND be able to argue that this local choice is always part of some
 *    optimal solution (exchange argument)."
 * 2. KEY INSIGHT: "Satisfy the LEAST greedy student with the SMALLEST cookie that works.
 *    Wasting a big cookie on an easy student could leave a hard student unsatisfied;
 *    using the smallest sufficient cookie never hurts."
 * 3. Progression: "Brute: for each student, scan for the smallest unused fitting cookie,
 *    O(n*m). Optimal: sort both and use two pointers, O(n log n + m log m)."
 * 4. Approaches at a glance:
 *    | Approach                        | Time                  | Space |
 *    |---------------------------------|-----------------------|-------|
 *    | For each student scan cookies   | O(n * m) (+ sort)     | O(m)  |
 *    | Sort both + two pointers        | O(n log n + m log m)  | O(1)  |
 * =====================================================================================
 */
public class P259_AssignCookies {

    // =================================================================================
    // * APPROACH 1 — BRUTE-ish: least greedy student first, scan for smallest fitting cookie
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Processing students from least greedy, for each one I scan all unused cookies to
    // ?    find the smallest that satisfies them and mark it used. O(n * m) after sorting
    // ?    the students."
    // * COMPLEXITY: Time O(n log n + n*m), Space O(m).
    // =================================================================================
    static int assignBrute(int[] student, int[] cookie) {
        int[] s = student.clone();
        Arrays.sort(s);
        boolean[] used = new boolean[cookie.length];
        int count = 0;
        for (int g : s) {
            int best = -1;
            for (int j = 0; j < cookie.length; j++) {
                if (!used[j] && cookie[j] >= g && (best == -1 || cookie[j] < cookie[best])) best = j;
            }
            if (best != -1) {
                used[best] = true;
                count++;
            }
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort both, two pointers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the students' greed and the cookie sizes. Pointer l walks cookies and r
    // ?    walks students. If the current cookie satisfies the current student, I assign it
    // ?    and move to the next student. Either way I move to the next cookie, since a cookie
    // ?    too small for this student is too small for every later, greedier student. The
    // ?    count of students reached is the answer. Sorting dominates:
    // ?    O(n log n + m log m)."
    //
    // * DRY RUN (student [1, 2], cookie [1, 2, 3])
    //   cookie 1 vs student 1 -> fits -> satisfied=1
    //   cookie 2 vs student 2 -> fits -> satisfied=2 (all students done)
    //
    // WHY GREEDY IS OPTIMAL (exchange argument)
    //   If an optimal answer gives the least greedy student a bigger cookie, swap it with
    //   the smallest sufficient one: the satisfied set is unchanged or better.
    //
    // * COMPLEXITY: Time O(n log n + m log m), Space O(1) (sorting in place).
    // =================================================================================
    static int assign(int[] student, int[] cookie) {
        int[] s = student.clone(), c = cookie.clone();
        Arrays.sort(s);
        Arrays.sort(c);
        int r = 0;                                   // next student to satisfy
        for (int l = 0; l < c.length && r < s.length; l++) {
            if (c[l] >= s[r]) r++;                   // cookie l satisfies student r
        }
        return r;
    }

    public static void main(String[] args) {
        System.out.println(assignBrute(new int[]{1, 2}, new int[]{1, 2, 3}) + " " + assign(new int[]{1, 2}, new int[]{1, 2, 3})); // 2 2
        System.out.println(assign(new int[]{1, 5, 3, 3, 4}, new int[]{4, 2, 1, 2, 1, 3}));                                       // 3
    }
}
