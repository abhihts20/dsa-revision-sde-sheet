package a2z.m07_recursion.implementation;

/**
 * =====================================================================================
 * #174 Count Good Numbers
 * https://takeuforward.org/practice/dsa/count-good-numbers
 * =====================================================================================
 *
 * PROBLEM
 *   A digit string is GOOD if digits at even indices are even (0,2,4,6,8: 5 choices)
 *   and digits at odd indices are prime (2,3,5,7: 4 choices). Return the number of good
 *   strings of length n modulo 1e9+7.
 *     Input : n = 3  ->  Output: 100   (index 0: 5, index 1: 4, index 2: 5 -> 5*4*5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Counting: positions are independent, so multiply choices.
 *    #even indices = ceil(n/2) = (n+1)/2, #odd indices = n/2.
 *    Answer = 5^((n+1)/2) * 4^(n/2) mod 1e9+7.
 * 2. The catch: n can be up to 1e15, so linear multiplication is too slow. Use modular
 *    FAST POWER, O(log n).
 * 3. Approaches at a glance:
 *    | Approach                       | Time     | Space          |
 *    |--------------------------------|----------|----------------|
 *    | Multiply per position          | O(n)     | O(1)           |
 *    | Modular fast power (recursive) | O(log n) | O(log n) stack |
 *    | Modular fast power (iterative) | O(log n) | O(1)           |
 * =====================================================================================
 */
public class P174_CountGoodNumbers {

    static final long MOD = 1_000_000_007L;

    // =================================================================================
    // * APPROACH 1 — BRUTE: multiply the number of choices position by position
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every even index contributes a factor of 5 and every odd index a factor of 4. I
    // ?    loop over the n positions and multiply modulo 1e9+7. O(n), too slow if n is up to
    // ?    1e15."
    // * DRY RUN (n=3): i=0 *5 -> 5 ; i=1 *4 -> 20 ; i=2 *5 -> 100
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long countGoodLinear(long n) {
        long ans = 1;
        for (long i = 0; i < n; i++) {
            ans = ans * (i % 2 == 0 ? 5 : 4) % MOD;
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (recursive): modular fast power
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are (n+1)/2 even positions and n/2 odd ones, so the answer is
    // ?    5^((n+1)/2) * 4^(n/2) mod 1e9+7. I compute each power with recursive fast
    // ?    exponentiation: square the half power and multiply by the base once more if the
    // ?    exponent is odd, taking the modulo at every multiplication so values stay below
    // ?    1e18 and fit in a long. O(log n)."
    //
    // * DRY RUN (n = 3): evens = 2, odds = 1 -> 5^2 * 4^1 = 25 * 4 = 100
    // * COMPLEXITY: Time O(log n), Space O(log n) recursion.
    // =================================================================================
    static long countGood(long n) {
        long evens = (n + 1) / 2, odds = n / 2;
        return powMod(5, evens) * powMod(4, odds) % MOD;
    }

    private static long powMod(long base, long exp) {
        if (exp == 0) return 1;
        long half = powMod(base, exp / 2);
        long res = half * half % MOD;                // both factors < MOD -> fits in long
        if (exp % 2 == 1) res = res * base % MOD;
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (iterative): binary exponentiation with modulo
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same formula with iterative binary exponentiation: multiply the result by the
    // ?    base whenever the low bit of the exponent is set, square the base, and shift.
    // ?    O(log n) time, O(1) space."
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static long countGoodIterative(long n) {
        return powModIter(5, (n + 1) / 2) * powModIter(4, n / 2) % MOD;
    }

    private static long powModIter(long base, long exp) {
        long res = 1;
        base %= MOD;
        while (exp > 0) {
            if ((exp & 1) == 1) res = res * base % MOD;
            base = base * base % MOD;
            exp >>= 1;
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println("Linear   : " + countGoodLinear(3));                         // 100
        System.out.println("Recursive: " + countGood(3) + " " + countGood(4));          // 100 400
        System.out.println("Iterative: " + countGoodIterative(50));                     // 564908303
    }
}
