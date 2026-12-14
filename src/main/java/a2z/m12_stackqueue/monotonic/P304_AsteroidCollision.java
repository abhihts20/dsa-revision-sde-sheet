package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #304 Asteroid Collision
 * https://takeuforward.org/practice/dsa/asteroid-collision
 * =====================================================================================
 *
 * PROBLEM
 *   Asteroids move at equal speed; sign = direction (+ right, - left), |value| = size.
 *   On collision the smaller explodes (both if equal). Return the survivors.
 *     [5, 10, -5]  ->  [5, 10]
 *     [8, -8]      ->  []
 *     [10, 2, -5]  ->  [10]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Collisions only happen when a RIGHT-moving asteroid is followed by a LEFT-moving one
 *    (+ then -). Left-movers at the start and right-movers at the end never collide.
 * 2. KEY INSIGHT (stack): "Process left to right; the stack holds survivors so far. A new
 *    left-mover fights the right-movers on top of the stack, the most recent first,
 *    exactly LIFO."
 * 3. Approaches at a glance:
 *    | Approach                           | Time   | Space |
 *    |------------------------------------|--------|-------|
 *    | Repeatedly simulate adjacent pairs | O(n^2) | O(n)  |
 *    | Stack of survivors                 | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P304_AsteroidCollision {

    // =================================================================================
    // * APPROACH 1 — BRUTE: repeatedly resolve the first colliding adjacent pair
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a list and repeatedly look for the first adjacent pair (positive, negative),
    // ?    resolve it by removing the smaller or both, and start over, until no such pair
    // ?    exists. Each resolution is O(n) and there are up to n of them: O(n^2)."
    //
    // * DRY RUN (ast = [10, 2, -5])
    //   A collision only happens where a positive sits immediately left of a negative:
    //   those two are moving toward each other. Size compares |value|.
    //   pass | list        | first colliding pair | outcome
    //    1   | [10, 2, -5] | 2 and -5 (at i = 1)  | 2 < 5, so 2 is destroyed
    //    2   | [10, -5]    | 10 and -5 (at i = 0) | 10 > 5, so -5 is destroyed
    //    3   | [10]        | none                 | changed stays false, loop ends
    //   -> [10].
    //   Each pass restarts the scan from index 0 after a single removal, so a list of
    //   n asteroids can take O(n) passes of O(n) work. A stack settles each asteroid
    //   once, because the survivor to the left is always the one on top.
    //   ([8, -8] annihilate each other -> []; [-2, -1, 1, 2] never collides at all,
    //   since every negative is already left of every positive.)
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int[] collideBrute(int[] ast) {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (int a : ast) list.add(a);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i + 1 < list.size(); i++) {
                int a = list.get(i), b = list.get(i + 1);
                if (a > 0 && b < 0) {                // head-on collision
                    if (a > -b) list.remove(i + 1);
                    else if (a < -b) list.remove(i);
                    else { list.remove(i + 1); list.remove(i); }
                    changed = true;
                    break;
                }
            }
        }
        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: stack of survivors
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan left to right with a stack of survivors. A right-moving asteroid is always
    // ?    pushed. A left-moving asteroid collides with right-movers on top of the stack:
    // ?    while the top is positive and smaller than its size, the top explodes and I pop.
    // ?    If the top is positive and equal, both explode. If the top is positive and bigger,
    // ?    the new asteroid explodes. If the stack is empty or its top is also moving left,
    // ?    the new asteroid survives and is pushed. Each asteroid is pushed and popped at most
    // ?    once: O(n)."
    //
    // * DRY RUN ([10, 2, -5])
    //   10 -> push [10] ; 2 -> push [10, 2]
    //   -5: top 2 < 5 -> pop [10] ; top 10 > 5 -> -5 explodes
    //   -> [10]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] asteroidCollision(int[] ast) {
        Deque<Integer> st = new ArrayDeque<>();
        for (int a : ast) {
            if (a > 0) {
                st.push(a);                          // moving right: no collision yet
                continue;
            }
            boolean alive = true;
            while (alive && !st.isEmpty() && st.peek() > 0) {   // a moves left: fight right-movers
                if (st.peek() < -a) {
                    st.pop();                        // top explodes, a keeps going
                } else if (st.peek() == -a) {
                    st.pop();                        // both explode
                    alive = false;
                } else {
                    alive = false;                   // a explodes
                }
            }
            if (alive) st.push(a);
        }
        int[] res = new int[st.size()];
        for (int i = res.length - 1; i >= 0; i--) res[i] = st.pop();   // stack top = rightmost
        return res;
    }

    public static void main(String[] args) {
        int[][] tests = {{5, 10, -5}, {8, -8}, {10, 2, -5}, {-2, -1, 1, 2}};
        for (int[] t : tests) {
            System.out.println(Arrays.toString(t) + " -> " + Arrays.toString(collideBrute(t)) + " " + Arrays.toString(asteroidCollision(t)));
        }
    }
}
