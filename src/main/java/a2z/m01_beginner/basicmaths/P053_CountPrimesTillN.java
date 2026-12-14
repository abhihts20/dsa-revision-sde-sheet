package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #53 Count of Prime Numbers till N
 * https://takeuforward.org/practice/dsa/count-of-prime-numbers-till-n
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many primes lie in [1, n].
 *     Input : 20  ->  Output: 8   (2, 3, 5, 7, 11, 13, 17, 19)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Inclusive of n?" "n up to?" (n up to ~10^7 -> sieve is the way.)
 * 2. Progression: "Test each number with an O(i) check: O(n^2). With an O(√i) check:
 *    O(n√n). Sieve of Eratosthenes: cross out multiples instead of testing each
 *    number, O(n log log n)."
 * 3. KEY INSIGHT: "Instead of asking 'is this number prime?' n times, let each prime
 *    mark its multiples as composite. Whatever stays unmarked is prime."
 * 4. Approaches at a glance:
 *    | Approach              | Time            | Space |
 *    |-----------------------|-----------------|-------|
 *    | O(i) test per number  | O(n^2)          | O(1)  |
 *    | O(√i) test per number | O(n√n)          | O(1)  |
 *    | Sieve of Eratosthenes | O(n log log n)  | O(n)  |
 * =====================================================================================
 */
public class P053_CountPrimesTillN {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check each number by trying all smaller divisors
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every i from 2 to n, I check whether any j between 2 and i-1 divides it. If
    // ?    none does, I count it. That's O(n^2) in the worst case."
    //
    // * DRY RUN (n = 20)
    //    i | inner loop j = 2 .. i-1          | prime ? | count
    //    2 | (empty range, nothing to try)    |  yes    |   1
    //    3 | 3%2=1                            |  yes    |   2
    //    4 | 4%2=0 -> break                   |  no     |   2
    //    5 | 5%2=1, 5%3=2, 5%4=1              |  yes    |   3
    //    6 | 6%2=0 -> break                   |  no     |   3
    //    7 | 7%2..7%6 all nonzero             |  yes    |   4
    //   8, 9, 10 | each hits a divisor early  |  no     |   4
    //   11, 13, 17, 19 | no divisor found     |  yes    |   8
    //   -> 8 (2, 3, 5, 7, 11, 13, 17, 19). Note how 19 costs 17 divisions to clear:
    //   the cost of each test grows with i, which is where the n^2 comes from.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int countBrute(int n) {
        int count = 0;
        for (int i = 2; i <= n; i++) {
            boolean prime = true;
            for (int j = 2; j < i; j++) {
                if (i % j == 0) {
                    prime = false;
                    break;
                }
            }
            if (prime) count++;
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: each test only up to sqrt(i)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Using the square-root bound for each test brings it to O(n sqrt n). Still, each
    // ?    number is tested independently and nothing is shared between tests."
    //
    // * DRY RUN (n = 20, showing the cells where this differs from approach 1)
    //    i | inner loop runs while j*j <= i | tried    | prime ?
    //    2 | 2*2 = 4  > 2  -> never enters  | nothing  |  yes
    //    9 | 2*2 = 4 <= 9, 3*3 = 9 <= 9     | 2, 3     |  no (9 % 3 == 0)
    //   19 | 2,3,4 enter (16 <= 19), 5*5=25 | 2, 3, 4  |  yes
    //   -> 8, the same answer as approach 1.
    //   For 19 that is 3 divisions instead of 17. The reason it is safe: if 19 had a
    //   divisor d above sqrt(19) ~ 4.36, the matching cofactor 19/d would be BELOW
    //   4.36 and would already have been found, so checking past sqrt is redundant.
    //
    // * COMPLEXITY: Time O(n√n), Space O(1).
    // =================================================================================
    static int countSqrt(int n) {
        int count = 0;
        for (int i = 2; i <= n; i++) {
            boolean prime = true;
            for (int j = 2; (long) j * j <= i; j++) {
                if (i % j == 0) {
                    prime = false;
                    break;
                }
            }
            if (prime) count++;
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: Sieve of Eratosthenes
    // =================================================================================
    // ? INTUITION
    // ?   Start by assuming every number >= 2 is prime. Take the smallest unmarked number
    // ?   p. It must be prime, because no smaller prime divides it. Mark all its multiples
    // ?   as composite. Repeat for the next unmarked number.
    // ?   Two optimisations:
    // ?     - Start marking at p*p: any smaller multiple k*p (k < p) has a smaller prime
    // ?       factor and was already marked by it.
    // ?     - Only need p up to sqrt(n): a composite <= n has a prime factor <= sqrt(n).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'd use the Sieve of Eratosthenes. I keep a boolean array of size n+1, all
    // ?    initially 'prime'. For p from 2 while p*p <= n: if p is still unmarked, it's
    // ?    prime, and I mark p*p, p*p + p, and so on up to n as composite. I can start at
    // ?    p*p because smaller multiples were already marked by smaller primes. Finally I
    // ?    count the unmarked numbers from 2 to n. The total marking work is n/2 + n/3 +
    // ?    n/5 + ..., which is O(n log log n), almost linear, with O(n) space."
    //
    // * DRY RUN (n = 20)
    //   p=2: mark 4,6,8,10,12,14,16,18,20
    //   p=3: mark 9,12,15,18
    //   p=4: already marked -> skip
    //   p=5: 25 > 20 -> stop
    //   unmarked: 2,3,5,7,11,13,17,19 -> 8
    //
    // * COMPLEXITY: Time O(n log log n), Space O(n).
    // =================================================================================
    static int countSieve(int n) {
        if (n < 2) return 0;
        boolean[] composite = new boolean[n + 1];   // false = still considered prime
        for (int p = 2; (long) p * p <= n; p++) {
            if (!composite[p]) {                    // p is prime
                for (int m = p * p; m <= n; m += p) {
                    composite[m] = true;            // every multiple of p is composite
                }
            }
        }
        int count = 0;
        for (int i = 2; i <= n; i++) {
            if (!composite[i]) count++;
        }
        return count;
    }

    public static void main(String[] args) {
        System.out.println("Brute: " + countBrute(20) + "  Sqrt: " + countSqrt(20) + "  Sieve: " + countSieve(20)); // 8 8 8
        System.out.println("Sieve(1e6): " + countSieve(1_000_000));                                                // 78498
    }
}
