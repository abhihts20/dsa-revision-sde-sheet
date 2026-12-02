package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #55 LCM of two numbers
 * https://takeuforward.org/practice/dsa/lcm-of-two-numbers
 * =====================================================================================
 *
 * PROBLEM
 *   Return the least common multiple of two positive integers.
 *     Input : 6, 8  ->  Output: 24
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Overflow?" a * b can exceed int, so use long and divide first.
 * 2. Progression: "Walk the multiples of the larger number until one is divisible by
 *    the smaller: O(min(a,b)). Use the identity a * b = gcd * lcm: O(log)."
 * 3. KEY INSIGHT: "lcm(a, b) = a / gcd(a, b) * b. Dividing before multiplying keeps the
 *    intermediate value small."
 * 4. Approaches at a glance:
 *    | Approach              | Time              | Space |
 *    |-----------------------|-------------------|-------|
 *    | Multiples of max      | O(min(a,b))       | O(1)  |
 *    | a / gcd * b           | O(log min(a,b))   | O(1)  |
 * =====================================================================================
 */
public class P055_LCM {

    // =================================================================================
    // * APPROACH 1 — BRUTE: walk the multiples of the larger number
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The LCM is a multiple of the larger number. I check max, 2*max, 3*max, and so on
    // ?    until I hit one divisible by the smaller number. At most min(a, b) steps, since
    // ?    a*b always works."
    // * DRY RUN (6, 8): 8 % 6 != 0 ; 16 % 6 != 0 ; 24 % 6 == 0 -> 24
    // * COMPLEXITY: Time O(min(a,b)), Space O(1).
    // =================================================================================
    static long lcmBrute(int a, int b) {
        long big = Math.max(a, b), small = Math.min(a, b);
        long m = big;
        while (m % small != 0) m += big;            // next multiple of the larger number
        return m;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: lcm = a / gcd(a, b) * b
    // =================================================================================
    // ? INTUITION
    // ?   For every prime, gcd takes the MIN exponent and lcm takes the MAX exponent.
    // ?   min + max = sum, so gcd * lcm = a * b.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There's a classic identity: a times b equals gcd times lcm. So lcm = a * b /
    // ?    gcd. To avoid overflow I compute a / gcd first and then multiply by b, in long.
    // ?    GCD by Euclid is O(log min(a, b)), so this is logarithmic."
    //
    // * DRY RUN (6, 8): gcd = 2 -> 6 / 2 * 8 = 24
    // * COMPLEXITY: Time O(log min(a,b)), Space O(1).
    // =================================================================================
    static long lcmGcd(int a, int b) {
        return (long) a / gcd(a, b) * b;            // divide first -> smaller intermediate
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int r = a % b;
            a = b;
            b = r;
        }
        return a;
    }

    public static void main(String[] args) {
        System.out.println("Brute: " + lcmBrute(6, 8));   // 24
        System.out.println("GCD  : " + lcmGcd(6, 8));     // 24
    }
}
