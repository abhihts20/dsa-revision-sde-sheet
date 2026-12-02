package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #79 Check if a Number is Prime or Not (recursion)
 * https://takeuforward.org/practice/dsa/check-if-a-number-is-prime-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion return true if num is prime.
 *     21 -> false (3 * 7) ; 97 -> true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursive state: the candidate divisor d. Each call tests one d and recurses on d+1.
 * 2. Base cases: num < 2 -> false; d passes the limit -> true; d divides num -> false.
 * 3. Approaches at a glance:
 *    | Approach              | Time   | Stack  |
 *    |-----------------------|--------|--------|
 *    | d up to num-1         | O(n)   | O(n)   |  (stack overflow for big n!)
 *    | d up to sqrt(num)     | O(√n)  | O(√n)  |
 * =====================================================================================
 */
public class P079_PrimeRecursive {

    // =================================================================================
    // * APPROACH 1 — BRUTE recursion: try every d from 2 to num-1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "isPrime(num, d) checks whether d divides num. If it does, num is composite. If d
    // ?    reaches num, no divisor was found, so it's prime. Otherwise recurse with d+1.
    // ?    That's O(n) calls, and for large num it would overflow the stack, which is a
    // ?    good reason to tighten the limit."
    //
    // * DRY RUN (21): d=2 no, d=3 yes -> false
    // * COMPLEXITY: Time O(n), Space O(n) stack.
    // =================================================================================
    static boolean isPrimeBrute(int num, int d) {
        if (num < 2) return false;
        if (d == num) return true;                  // no divisor below num
        if (num % d == 0) return false;             // found a divisor
        return isPrimeBrute(num, d + 1);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL recursion: stop at sqrt(num)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Any factorisation has a factor at most sqrt(num), so once d*d exceeds num I can
    // ?    return true. That cuts both time and recursion depth to O(sqrt n)."
    //
    // * DRY RUN (97): d = 2..9 none divide ; d=10: 100 > 97 -> true
    // * COMPLEXITY: Time O(√n), Space O(√n) stack.
    // =================================================================================
    static boolean isPrime(int num, int d) {
        if (num < 2) return false;
        if ((long) d * d > num) return true;        // all candidates up to sqrt tested
        if (num % d == 0) return false;
        return isPrime(num, d + 1);
    }

    public static void main(String[] args) {
        System.out.println("Brute : 21 -> " + isPrimeBrute(21, 2));                              // false
        System.out.println("Sqrt  : 21 -> " + isPrime(21, 2) + ", 97 -> " + isPrime(97, 2));      // false, true
    }
}
