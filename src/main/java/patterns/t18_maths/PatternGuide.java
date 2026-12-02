package patterns.t18_maths;

/**
 * =====================================================================================
 * PATTERN GUIDE — MATHS FOR CODING INTERVIEWS
 * =====================================================================================
 *
 * | # | Tool                           | Formula / idea                                     | Cost        |
 * |---|--------------------------------|----------------------------------------------------|-------------|
 * | 1 | GCD / LCM (Euclid)             | gcd(a, b) = gcd(b, a % b) ; lcm = a / gcd * b      | O(log min)  |
 * | 2 | Fast (binary) exponentiation   | a^b: square the base, multiply when the bit is set | O(log b)    |
 * | 3 | Modular arithmetic             | (a+b)%m, (a*b)%m with long ; normalise negatives   | O(1)        |
 * |   |                                | ((x % m) + m) % m ; division = multiply by inverse |             |
 * | 4 | Modular inverse (prime m)      | a^(m-2) mod m (Fermat)                             | O(log m)    |
 * | 5 | nCr mod p                      | precompute factorials + inverse factorials         | O(n) prep,  |
 * |   |                                |                                                    | O(1) query  |
 * | 6 | Sieve / SPF                    | primes up to n, fast factorisation                 | O(n log log n) |
 * | 7 | Counting by contribution       | e.g. trailing zeros of n! = sum of n / 5^k         | O(log n)    |
 * | 8 | Base conversion                | repeated div/mod ; watch out for 1-indexed systems | O(log n)    |
 * |   |                                | (Excel columns: subtract 1 before % 26)            |             |
 *
 * WHERE THESE APPEAR IN THE SHEET: #44-#56 basics (digits, gcd, primes, divisors),
 *   #171 pow(x, n), #174 count good numbers (mod pow), #508-#510 sieves.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Super Pow (a^b mod 1337, b as a digit array) -> modular exponentiation
 *   Q02 nCr mod prime for many queries               -> factorials + Fermat inverse
 *   Q03 Factorial Trailing Zeroes                    -> counting by contribution
 *   Q04 Greatest Common Divisor of Strings           -> GCD on lengths
 *   Q05 Excel Sheet Column Title                     -> bijective base-26 conversion
 * =====================================================================================
 */
public class PatternGuide {

    static long gcd(long a, long b) {
        while (b != 0) { long t = a % b; a = b; b = t; }
        return Math.abs(a);
    }

    static long lcm(long a, long b) {
        return a / gcd(a, b) * b;                     // divide first to avoid overflow
    }

    // * PATTERN 2 — binary exponentiation: a^b mod m
    static long powMod(long a, long b, long m) {
        long res = 1 % m;
        a %= m;
        if (a < 0) a += m;
        while (b > 0) {
            if ((b & 1) == 1) res = res * a % m;       // this bit of b contributes a^(2^k)
            a = a * a % m;                            // a^(2^k) -> a^(2^(k+1))
            b >>= 1;
        }
        return res;
    }

    // * PATTERN 4 — modular inverse for a prime modulus (Fermat's little theorem)
    static long inverse(long a, long p) {
        return powMod(a, p - 2, p);
    }

    public static void main(String[] args) {
        System.out.println(gcd(48, 18) + " " + lcm(4, 6));          // 6 12
        System.out.println(powMod(2, 10, 1_000_000_007));          // 1024
        System.out.println(inverse(3, 7) + " " + (3 * inverse(3, 7) % 7));   // 5 1
    }
}
