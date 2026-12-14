package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #82 Sum of Digits in a Given Number (digital root)
 * https://takeuforward.org/practice/dsa/sum-of-digits-in-a-given-number
 * =====================================================================================
 *
 * PROBLEM
 *   Repeatedly replace num by the sum of its digits until a single digit remains.
 *     9875 -> 9+8+7+5 = 29 -> 2+9 = 11 -> 1+1 = 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Simulate with recursion (or a loop): sum the digits, repeat. Then the
 *    O(1) math: digital root = 1 + (num - 1) % 9."
 * 2. KEY INSIGHT (math): "10 ≡ 1 (mod 9), so every number has the same remainder mod 9
 *    as its digit sum. The process never changes num mod 9, and ends in 1..9."
 * 3. Approaches at a glance:
 *    | Approach        | Time                       | Space        |
 *    |-----------------|----------------------------|--------------|
 *    | Recursion       | O(log n) (first sum dominates) | O(rounds) stack |
 *    | Loop            | O(log n)                   | O(1)         |
 *    | Formula         | O(1)                       | O(1)         |
 * =====================================================================================
 */
public class P082_SumOfDigitsRepeated {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If num is already a single digit, that's the answer. Otherwise I compute its
    // ?    digit sum with the usual % 10 / 10 loop and recurse on that sum. The first sum is
    // ?    O(number of digits), and after that the numbers are tiny, so the total is
    // ?    O(log n)."
    //
    // * DRY RUN (9875)
    //   f(9875): sum = 29 -> f(29): sum = 11 -> f(11): sum = 2 -> f(2) = 2
    //
    // * COMPLEXITY: Time O(log n), Space O(number of rounds) stack.
    // =================================================================================
    static int digitalRootRecursive(int num) {
        if (num < 10) return num;                   // single digit -> done
        int sum = 0;
        while (num > 0) {                           // one round of digit summing
            sum += num % 10;
            num /= 10;
        }
        return digitalRootRecursive(sum);           // repeat on the smaller number
    }

    // =================================================================================
    // * APPROACH 2 — Iterative loop (same idea, no stack)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "The same simulation with a while loop, so no stack."
    //
    // * DRY RUN (num = 9875)
    //   outer pass | num  | inner loop t: digits added     | sum
    //        1     | 9875 | 9875 -> 5, 987 -> 7, 98 -> 8,  |
    //              |      | 9 -> 9                         | 29
    //        2     |  29  | 29 -> 9, 2 -> 2                | 11
    //        3     |  11  | 11 -> 1, 1 -> 1                |  2
    //   num = 2 is below 10, so the while loop exits -> return 2.
    //   The inner loop peels digits with t % 10 and t /= 10, so it runs once per digit:
    //   that is the O(log n) per pass, and the passes shrink the number very fast.
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int digitalRootIterative(int num) {
        while (num >= 10) {
            int sum = 0;
            for (int t = num; t > 0; t /= 10) sum += t % 10;
            num = sum;
        }
        return num;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: digital root formula
    // =================================================================================
    // ? INTUITION
    // ?   num = d_k*10^k + ... + d_0, and 10^k ≡ 1 (mod 9), so num ≡ (sum of digits) mod 9.
    // ?   The process keeps num mod 9 fixed and ends in 1..9 (for num > 0).
    // ?   The single digit with that remainder is: 9 if num % 9 == 0, else num % 9,
    // ?   which is compactly 1 + (num - 1) % 9.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There's a math shortcut. Since 10 leaves remainder 1 when divided by 9, every
    // ?    number has the same remainder mod 9 as the sum of its digits. So the final
    // ?    single digit has the same remainder mod 9 as the original number, and it's
    // ?    between 1 and 9. That's 1 + (num - 1) % 9, which maps multiples of 9 to 9.
    // ?    num = 0 is special and returns 0. O(1)."
    //
    // * DRY RUN (9875): (9875 - 1) % 9 = 9874 % 9 = 1 -> 1 + 1 = 2 ✓
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static int digitalRootMath(int num) {
        if (num == 0) return 0;
        return 1 + (num - 1) % 9;
    }

    public static void main(String[] args) {
        System.out.println("Recursive: " + digitalRootRecursive(9875)); // 2
        System.out.println("Iterative: " + digitalRootIterative(9875)); // 2
        System.out.println("Formula  : " + digitalRootMath(9875));      // 2
    }
}
