package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #75 Factorial of a Given Number (recursion)
 * https://takeuforward.org/practice/dsa/factorial-of-a-given-number-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion return n! as a 64-bit value.
 *     Input : 6  ->  Output: 720
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Base case: 0! = 1! = 1. Recursive case: n! = n * (n-1)!.
 * 2. Mention: long overflows after 20!; Java has no tail-call optimisation, so deep
 *    recursion can cause StackOverflowError.
 * 3. Approaches at a glance:
 *    | Approach                     | Time | Space (stack) |
 *    |------------------------------|------|---------------|
 *    | Functional n * f(n-1)        | O(n) | O(n)          |
 *    | Parameterised accumulator    | O(n) | O(n)          |
 * =====================================================================================
 */
public class P075_FactorialRecursive {

    // =================================================================================
    // * APPROACH 1 — Functional recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "factorial(n) returns n times factorial(n-1), with factorial of 0 or 1 equal to 1.
    // ?    There are n calls stacked up, so O(n) time and O(n) stack space."
    //
    // * DRY RUN (4): f(4) = 4*f(3) = 4*3*f(2) = 4*3*2*f(1) = 4*3*2*1 = 24
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static long factorial(int n) {
        if (n <= 1) return 1;                       // base: 0! = 1! = 1
        return n * factorial(n - 1);                // multiply on the way back up
    }

    // =================================================================================
    // * APPROACH 2 — Parameterised (tail-style) recursion with an accumulator
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In the accumulator version I carry the product so far: f(n, acc) calls
    // ?    f(n-1, acc*n). Nothing is left to do after the recursive call; that's a tail
    // ?    call. Languages with tail-call optimisation turn it into a loop, but Java
    // ?    doesn't, so it's still O(n) stack."
    //
    // * DRY RUN (4): f(4,1) -> f(3,4) -> f(2,12) -> f(1,24) -> 24
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static long factorialAcc(int n, long acc) {
        if (n <= 1) return acc;
        return factorialAcc(n - 1, acc * n);
    }

    public static void main(String[] args) {
        System.out.println("Functional : " + factorial(6));         // 720
        System.out.println("Accumulator: " + factorialAcc(6, 1));   // 720
        System.out.println("20!        : " + factorial(20));        // 2432902008176640000
    }
}
